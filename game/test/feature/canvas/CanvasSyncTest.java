package feature.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import engine.network.codec.Attributes;
import engine.network.server.DialogTracker;
import engine.utils.Cursors;
import feature.canvas.nodes.LabelNode;
import feature.canvas.nodes.SocketNode;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Tests for {@link CanvasSync}: two canvases of one puzzle, the test plays the server. */
public class CanvasSyncTest {

  private final List<CanvasEdit> fromFirst = new ArrayList<>();
  private final List<CanvasEdit> fromSecond = new ArrayList<>();
  private final CanvasArea first = canvas();
  private final CanvasArea second = canvas();
  private final CanvasSync firstSync = new CanvasSync(first, CanvasSharing.NODES, fromFirst::add);
  private final CanvasSync secondSync =
      new CanvasSync(second, CanvasSharing.NODES, fromSecond::add);

  /**
   * A canvas sends what the player changed, and what it takes from the server it sends nowhere: a
   * node another player moved is where they put it at once and only drawn behind while it glides.
   */
  @Test
  public void changesReachTheOtherCanvasOnce() {
    start();
    first.nodeById("node").orElseThrow().position(40, 20);
    first.removeNode("other");
    first.addNode(new CanvasNode("added"));
    firstSync.sendChanges();

    CanvasEdit edit = fromFirst.getLast();
    assertEquals(1, edit.number());
    assertEquals(3, edit.nodes().size());
    secondSync.receive(changes(edit), false);
    assertEquals(-40, second.nodeById("node").orElseThrow().glide().x(), 1e-4);
    secondSync.sendChanges();

    assertEquals(40, second.nodeById("node").orElseThrow().x());
    assertTrue(second.nodeById("other").isEmpty());
    assertTrue(second.nodeById("added").isPresent());
    assertTrue(fromSecond.isEmpty());
  }

  /**
   * Both players move the same node and the server takes the second player's edit last. The server
   * answers in order, so the second player gets the first one's state before the confirmation of
   * its own edit: that state is older than the edit and is skipped.
   */
  @Test
  public void editorsOfOneNodeEndWithTheLastEditTheServerTook() {
    start();
    first.nodeById("node").orElseThrow().position(40, 0);
    second.nodeById("node").orElseThrow().position(90, 0);
    firstSync.sendChanges();
    secondSync.sendChanges();
    Attributes confirmed = Attributes.builder().put(CanvasSync.CONFIRMED, 1).build();

    firstSync.receive(confirmed, false);
    firstSync.receive(changes(fromSecond.getLast()), false);
    secondSync.receive(changes(fromFirst.getLast()), false);
    secondSync.receive(confirmed, false);

    assertEquals(90, first.nodeById("node").orElseThrow().x());
    assertEquals(90, second.nodeById("node").orElseThrow().x());
  }

  /**
   * A canvas that places its nodes itself shares their props and keeps its own layout and which of
   * its nodes move.
   */
  @Test
  public void propsAreSharedWithoutTheLayout() {
    CanvasArea placed = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    CanvasArea other = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    List<CanvasEdit> fromPlaced = new ArrayList<>();
    CanvasSync placedSync = new CanvasSync(placed, CanvasSharing.PROPS, fromPlaced::add);
    CanvasSync otherSync = new CanvasSync(other, CanvasSharing.PROPS, edit -> {});
    CanvasNode node = placed.addNode(new CanvasNode("node"));
    other.addNode(new CanvasNode("node")).position(7, 7);
    placedSync.sendChanges();
    otherSync.sendChanges();

    node.position(40, 20);
    node.movable(false);
    placedSync.sendChanges();
    assertTrue(fromPlaced.isEmpty());
    node.color(Color.RED);
    placedSync.sendChanges();
    otherSync.receive(changes(fromPlaced.getLast()), false);

    CanvasNode shown = other.nodeById("node").orElseThrow();
    assertEquals(Color.RED, shown.color());
    assertEquals(7, shown.x());
    assertTrue(shown.movable());
  }

  /**
   * A canvas that shares props builds a node from the props of another one. The state of the built
   * node is taken although it stands before the state it is built from.
   */
  @Test
  public void stateOfANodeBuiltFromPropsIsTaken() {
    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    CanvasSync sync = new CanvasSync(area, CanvasSharing.PROPS, edit -> {});
    area.addNode(
        new CanvasNode("maker") {
          @Override
          protected void readProps(NodeState state) {
            if (area.nodeById("made").isEmpty()) area.addNode(new CanvasNode("made"));
          }
        });
    sync.sendChanges();

    NodeState made = new CanvasNode("made").color(Color.RED).toState();
    NodeState maker = new CanvasNode("maker").color(Color.BLUE).toState();
    Attributes change =
        Attributes.builder()
            .put(CanvasSync.key("made"), made)
            .put(CanvasSync.key("maker"), maker)
            .build();
    sync.receive(change, false);

    assertEquals(Color.RED, area.nodeById("made").orElseThrow().color());
  }

  /**
   * The dialog builds a node from the state before the canvas takes it, like a part on a tray. All
   * players build it alike, so the canvas does not send it.
   */
  @Test
  public void nodeBuiltFromTheStateIsNotSent() {
    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    List<CanvasEdit> sent = new ArrayList<>();
    CanvasSync sync = new CanvasSync(area, CanvasSharing.PROPS, sent::add);
    sync.sendChanges();

    sync.beforeReceive(Attributes.EMPTY, false);
    area.addNode(new CanvasNode("part"));
    sync.receive(Attributes.EMPTY, false);
    sync.sendChanges();

    assertTrue(sent.isEmpty());
  }

  /**
   * A node that keeps its own state when the server sends another one, like a piece the player
   * holds, goes out again: the server never keeps a state that a canvas does not show.
   */
  @Test
  public void nodeThatKeepsItsStateIsSentAgain() {
    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    List<CanvasEdit> sent = new ArrayList<>();
    CanvasSync sync = new CanvasSync(area, CanvasSharing.PROPS, sent::add);
    area.addNode(
        new CanvasNode("held") {
          @Override
          protected void writeProps(NodeState.Props props) {
            props.put("place", "hand");
          }
        });
    sync.sendChanges();

    NodeState tossed =
        area.nodeById("held").orElseThrow().toState().withProps(Map.of("place", "floor"));
    sync.receive(Attributes.builder().put(CanvasSync.key("held"), tossed).build(), false);
    sync.sendChanges();

    assertEquals("hand", sent.getLast().nodes().getFirst().prop("place", ""));
  }

  /**
   * The full state of the server lacks an edit that was still on its way: the canvas keeps the node
   * as the player left it and sends it again.
   */
  @Test
  public void editOnItsWayStaysWhenTheFullStateArrives() {
    start();
    NodeState before = first.nodeById("node").orElseThrow().toState();
    first.nodeById("node").orElseThrow().position(40, 0);
    firstSync.sendChanges();

    firstSync.receive(Attributes.builder().put(CanvasSync.key("node"), before).build(), true);
    firstSync.sendChanges();

    assertEquals(40, first.nodeById("node").orElseThrow().x());
    assertEquals(2, fromFirst.getLast().number());
    assertEquals(40, fromFirst.getLast().nodes().getFirst().x());
  }

  /**
   * A socket another player filled takes the node from the canvas, and a node another player took
   * out of it lies on the canvas again: the node is never there twice or lost.
   */
  @Test
  public void socketedNodeMovesBetweenCanvasAndSocket() {
    SocketNode socket = first.addNode(new SocketNode("socket", "socket", 1));
    SocketNode shown = second.addNode(new SocketNode("socket", "socket", 1));
    LabelNode label = first.addNode(new LabelNode("label", "label"));
    second.addNode(new LabelNode("label", "label"));
    start();

    assertTrue(socket.trySocket(0, label));
    firstSync.sendChanges();
    secondSync.receive(changes(fromFirst.getLast()), false);
    assertEquals("label", shown.socket(0).orElseThrow().id());
    assertTrue(second.nodeById("label").isEmpty());

    socket.releaseOwnedNodeForDrag(label).position(300, 200);
    firstSync.sendChanges();
    secondSync.receive(changes(fromFirst.getLast()), false);
    assertTrue(shown.socket(0).isEmpty());
    assertEquals(300, second.nodeById("label").orElseThrow().x());
    secondSync.sendChanges();
    assertTrue(fromSecond.isEmpty());
  }

  /**
   * Two players drop a node into the same socket at once and the server takes the second drop last.
   * The node of the first drop lies on the second player's canvas again and goes out, so a player
   * who opens the canvas later has both nodes.
   */
  @Test
  public void nodeOfALostDropIsNotLost() {
    SocketNode socket = first.addNode(new SocketNode("socket", "socket", 1));
    SocketNode other = second.addNode(new SocketNode("socket", "socket", 1));
    LabelNode a = first.addNode(new LabelNode("a", "a"));
    second.addNode(new LabelNode("a", "a"));
    first.addNode(new LabelNode("b", "b"));
    LabelNode b = second.addNode(new LabelNode("b", "b"));
    start();
    Map<String, NodeState> server = new LinkedHashMap<>();

    assertTrue(socket.trySocket(0, a));
    assertTrue(other.trySocket(0, b));
    firstSync.sendChanges();
    secondSync.sendChanges();
    fromFirst.getLast().nodes().forEach(node -> server.put(node.id(), node));
    fromSecond.getLast().nodes().forEach(node -> server.put(node.id(), node));
    secondSync.receive(changes(fromFirst.getLast()), false);
    secondSync.sendChanges();
    fromSecond.getLast().nodes().forEach(node -> server.put(node.id(), node));

    CanvasArea late = canvas();
    late.addNode(new SocketNode("socket", "socket", 1));
    late.addNode(new LabelNode("a", "a"));
    late.addNode(new LabelNode("b", "b"));
    CanvasSync lateSync = new CanvasSync(late, CanvasSharing.NODES, edit -> {});
    lateSync.sendChanges();
    Attributes.Builder full = Attributes.builder();
    server.values().forEach(node -> full.put(CanvasSync.key(node.id()), node));
    lateSync.receive(full.build(), true);

    assertTrue(late.holds("a"));
    assertTrue(late.holds("b"));
  }

  /** A node goes to the first player who holds it; a second one is refused the whole grab. */
  @Test
  public void nodeGoesToTheFirstPlayerWhoHoldsIt() {
    Map<String, String> first = CanvasSync.hold(Map.of(), "a", List.of("node"));
    Map<String, String> second = CanvasSync.hold(first, "b", List.of("node", "other"));

    assertEquals(Map.of("node", "a"), second);
    assertEquals(Map.of(), CanvasSync.hold(second, "a", List.of()));
  }

  /**
   * A player drops a node into a socket another player holds. The server refuses the whole edit, so
   * the dropped node is not gone for the others, and the canvas takes back what the server has.
   */
  @Test
  public void dropIntoAHeldNodeIsRefusedWhole() {
    SocketNode socket = first.addNode(new SocketNode("socket", "socket", 1));
    LabelNode label = first.addNode(new LabelNode("label", "label"));
    start();
    assertTrue(socket.trySocket(0, label));
    firstSync.sendChanges();
    CanvasEdit drop = fromFirst.getLast();

    List<String> refused = CanvasSync.refused(Map.of("socket", "b"), "a", drop);
    assertEquals(Set.of("socket", "label"), Set.copyOf(refused));
    firstSync.receive(
        Attributes.builder()
            .put(CanvasSync.REFUSED, refused)
            .put(CanvasSync.CONFIRMED, drop.number())
            .build(),
        true);

    assertTrue(socket.socket(0).isEmpty());
    assertTrue(first.nodeById("label").isPresent());
    assertTrue(CanvasSync.refused(Map.of("other", "b"), "a", drop).isEmpty());
  }

  /**
   * A player whose grab the server refused takes the state of the player who holds the node and
   * holds nothing. Its next move was already on its way and is taken once the holder let go: the
   * canvas then sends the node as it shows it, so all players end with the same node.
   */
  @Test
  public void refusedGrabTakesTheStateOfTheHolder() {
    start();
    firstSync.hold(List.of("node"));
    first.nodeById("node").orElseThrow().position(40, 0);
    firstSync.sendChanges();
    int grab = fromFirst.getLast().number();
    first.nodeById("node").orElseThrow().position(50, 0);
    firstSync.sendChanges();
    NodeState held = new CanvasNode("node").position(90, 0).toState();

    firstSync.receive(
        Attributes.builder()
            .put(CanvasSync.key("node"), held)
            .put(CanvasSync.REFUSED, List.of("node"))
            .put(CanvasSync.CONFIRMED, grab)
            .build(),
        true);
    fromFirst.clear();
    firstSync.sendChanges();
    assertEquals(90, first.nodeById("node").orElseThrow().x());
    CanvasEdit release = fromFirst.getLast();
    assertTrue(release.held().isEmpty() && release.nodes().isEmpty());

    firstSync.receive(
        Attributes.builder()
            .put(CanvasSync.HELD, List.of())
            .put(CanvasSync.CONFIRMED, release.number())
            .build(),
        false);
    firstSync.sendChanges();
    assertEquals(90, fromFirst.getLast().nodes().getFirst().x());
  }

  /**
   * A canvas shares what the type of its dialog declares; a dialog of an undeclared type shares
   * nothing, even with options that would share, since the server would not take its edits.
   */
  @Test
  public void canvasSharesWhatItsDialogTypeDeclares() {
    assertEquals(
        CanvasSharing.PROPS,
        CanvasSync.sharing(DialogContext.builder().type(DialogType.DefaultTypes.SORTING).build()));

    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    area.dialog(DialogContext.builder().type(() -> "test.ownCanvas").build());

    assertFalse(area.shared());
  }

  /**
   * The server takes an edit only for a canvas that shares, keeps the nodes of a canvas that shares
   * props, and takes no more nodes than a canvas has.
   */
  @Test
  public void serverTakesOnlyWhatTheCanvasOfTheDialogCanHave() {
    DialogContext props = DialogContext.builder().type(DialogType.DefaultTypes.SORTING).build();
    CanvasEdit move = new CanvasEdit(1, List.of(new CanvasNode("node").toState()), List.of());
    List<NodeState> tooMany =
        IntStream.rangeClosed(0, CanvasSync.MAX_NODES)
            .mapToObj(i -> new CanvasNode("node" + i).toState())
            .toList();
    // One node of valid props that together weigh more than a canvas may.
    NodeState node = new CanvasNode("node").toState();
    Map<String, String> heavy = new LinkedHashMap<>();
    IntStream.range(0, 100).forEach(i -> heavy.put("prop" + i, "x".repeat(8000)));
    NodeState tooBig =
        new NodeState(
            node.typeId(),
            node.id(),
            node.origin(),
            node.x(),
            node.y(),
            node.z(),
            node.width(),
            node.height(),
            node.movable(),
            node.deletable(),
            node.sticky(),
            false,
            heavy);

    assertTrue(CanvasSync.accepts(props, "1/dialog", move));
    assertFalse(
        CanvasSync.accepts(
            DialogContext.builder().type(() -> "test.ownCanvas").build(), "1/dialog", move));
    assertFalse(
        CanvasSync.accepts(
            props, "1/dialog", new CanvasEdit(1, List.of(NodeState.deletion("node")), List.of())));
    assertFalse(CanvasSync.accepts(props, "1/dialog", new CanvasEdit(1, tooMany, List.of())));
    assertFalse(
        CanvasSync.accepts(props, "1/dialog", new CanvasEdit(1, List.of(tooBig), List.of())));
    assertFalse(
        CanvasSync.accepts(
            props, "1/dialog", new CanvasEdit(1, List.of(), List.of("n".repeat(129)))));
  }

  /**
   * The cursors of the other players and a confirmation change no node: they take no look, so the
   * player's changes go out at the sharing interval, together with the cursor, and a node the
   * player added before them is still sent.
   */
  @Test
  public void valuesThatChangeNoNodeLeaveTheNodesAlone() {
    start();
    first.addNode(new CanvasNode("added"));
    Attributes cursor =
        Attributes.builder()
            .put(
                CanvasCursors.key(new DialogTracker.Viewer((short) 2, "dialog")),
                new CanvasCursor(1, true, 5, 5, Cursors.GRAB))
            .build();
    Attributes confirmation = Attributes.builder().put(CanvasSync.CONFIRMED, 0).build();

    for (Attributes values : List.of(cursor, confirmation)) {
      firstSync.beforeReceive(values, false);
      firstSync.receive(values, false);
    }
    assertTrue(fromFirst.isEmpty());
    firstSync.sendChanges();

    assertEquals("added", fromFirst.getLast().nodes().getFirst().id());
  }

  // Both canvases take the nodes they start with as what the server has.
  private void start() {
    firstSync.sendChanges();
    secondSync.sendChanges();
    assertTrue(fromFirst.isEmpty() && fromSecond.isEmpty());
  }

  private static CanvasArea canvas() {
    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());
    area.addNode(new CanvasNode("node"));
    area.addNode(new CanvasNode("other"));
    return area;
  }

  // What the server passes on to the other players for an edit.
  private static Attributes changes(CanvasEdit edit) {
    Attributes.Builder change = Attributes.builder();
    edit.nodes().forEach(node -> change.put(CanvasSync.key(node.id()), node));
    return change.build();
  }
}
