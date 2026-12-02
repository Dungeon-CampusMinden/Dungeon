package feature.canvas;

import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.server.DialogTracker;
import engine.network.server.DialogTracker.Viewer;
import engine.utils.logging.DungeonLogger;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Shares the nodes of a canvas between the players who have its puzzle open.
 *
 * <p>The server keeps the last state of every node a player changed in the {@link DialogState} of
 * the puzzle and passes each change on to the other players. A dialog that opens later, or whose
 * client reconnects, gets all of them and applies them to the nodes it was opened with.
 *
 * <p>On the client one instance belongs to a {@link CanvasArea}. A few times per second it compares
 * the nodes with the state it last sent or received and sends those that differ as one numbered
 * {@link CanvasEdit}: moved, added, removed and changed nodes alike, so the canvas needs no hook
 * per kind of change. The server confirms the number. Until then the canvas keeps its own state of
 * the nodes in that edit and skips what the server sends for them: that is older than the edit, and
 * the server answers in order. So two players who change the same node end with the state of the
 * edit the server took last. A node that does not take a state from the server, like one the player
 * holds, is sent again as it is, and so is a node whose edit was still on its way when the server
 * sent all its nodes. A node another player put into a node, like a chip into a socket, whose own
 * change the server took later stays out of it and is sent again too, as long as one of the two
 * players has the canvas open when the other's change arrives.
 *
 * <p>A dialog shares one canvas: the nodes and the confirmations are kept per dialog.
 *
 * <p>What the canvas shares is set by {@link CanvasOptions#sharing()}.
 */
public final class CanvasSync {

  /** Callback key under which a canvas sends a {@link CanvasEdit} to the server. */
  public static final String EDIT = "canvasEdit";

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasSync.class);
  // What the server keeps of one canvas at most: a client that sends more is not playing it.
  private static final int MAX_ID_LENGTH = 128;
  private static final int MAX_NODES = 1024;

  // Changes of a node that is being dragged go out this often.
  private static final float INTERVAL = 1 / 15f;
  private static final String NODE = "canvasNode:";
  static final Attributes.Key<Integer> CONFIRMED =
      Attributes.Key.of("canvasEditConfirmed", Integer.class);

  private final CanvasArea area;
  private final boolean geometry;
  private final Consumer<CanvasEdit> send;
  // Per node the state the server has, as far as this canvas knows; a removed node as deletion.
  private final Map<String, NodeState> known = new HashMap<>();
  // The nodes the canvas started with, in the state the server has without any edit.
  private final Map<String, NodeState> initial = new HashMap<>();
  // Per node the number of the last edit of this canvas that changed it and is not yet confirmed.
  private final Map<String, Integer> pending = new HashMap<>();
  // Nodes that just took a state from the server and may still fit their size to it.
  private final Set<String> settling = new HashSet<>();
  private int sent;
  private int confirmed;
  private float sinceCheck;
  private boolean started;

  /**
   * Creates the sharing of a canvas.
   *
   * @param area the canvas
   * @param send sends an edit to the server
   */
  CanvasSync(CanvasArea area, Consumer<CanvasEdit> send) {
    this.area = area;
    this.geometry = area.options().sharing() == CanvasSharing.NODES;
    this.send = send;
  }

  /** Registers how the server takes the edits of shared canvases; called by the starter. */
  public static void register() {
    DialogTracker.instance().registerEdit(EDIT, CanvasSync::store);
  }

  // Server: the last edit of a node counts; the others get it, the editor the confirmation.
  private static void store(
      UIComponent dialog, Viewer editor, DialogResponseMessage.Payload payload) {
    if (!(payload instanceof CanvasEdit edit)) return;
    if (fits(dialog, edit)) {
      Attributes.Builder change = Attributes.builder();
      edit.nodes().forEach(node -> change.put(key(node.id()), node));
      DialogState.of(dialog).put(change.build(), editor);
    } else {
      LOGGER.warn("Dropped a canvas edit of client {} that exceeds the limits", editor.clientId());
    }
    DialogTracker.instance()
        .sendState(editor, Attributes.builder().put(CONFIRMED, edit.number()).build(), false);
  }

  // Server: whether the state of the puzzle stays within what a canvas can have with the edit.
  private static boolean fits(UIComponent dialog, CanvasEdit edit) {
    if (edit.nodes().stream().anyMatch(node -> node.id().length() > MAX_ID_LENGTH)) return false;
    Set<String> names = new HashSet<>();
    DialogState.find(DialogState.keyOf(dialog.dialogContext()))
        .ifPresent(state -> names.addAll(state.values().names()));
    names.removeIf(name -> !name.startsWith(NODE));
    edit.nodes().forEach(node -> names.add(NODE + node.id()));
    return names.size() <= MAX_NODES;
  }

  static Attributes.Key<NodeState> key(String nodeId) {
    return Attributes.Key.of(NODE + nodeId, NodeState.class);
  }

  /**
   * Looks for changed nodes at the sharing interval and sends them. Called with every frame once
   * the canvas was drawn, so that the nodes have the size of their content.
   *
   * @param delta seconds since the last frame
   */
  void act(float delta) {
    sinceCheck += delta;
    if (sinceCheck < INTERVAL) return;
    sinceCheck = 0;
    sendChanges();
  }

  /** Sends the nodes that differ from what the server has, without waiting for the interval. */
  void sendChanges() {
    List<NodeState> changed = new ArrayList<>();
    Set<String> live = new HashSet<>();
    for (CanvasNode node : area.nodes()) {
      NodeState now = stateOf(node);
      live.add(node.id());
      NodeState before = known.get(node.id());
      if (now.equals(before)) continue;
      known.put(node.id(), now);
      // A node the canvas starts with is what the server has; so is one that only fitted its size.
      if (before == null && !started) initial.put(node.id(), now);
      else if (before == null || !settling.contains(node.id()) || !sameButSize(now, before))
        changed.add(now);
    }
    // Which nodes there are is shared together with where they are.
    if (geometry) {
      known.forEach((id, before) -> {
        if (!live.contains(id) && !before.deleted()) changed.add(NodeState.deletion(id));
      });
    }
    started = true;
    settling.clear();
    if (changed.isEmpty()) return;
    sent++;
    for (NodeState state : changed) {
      if (state.deleted()) known.put(state.id(), state);
      pending.put(state.id(), sent);
    }
    send.accept(new CanvasEdit(sent, changed));
  }

  /**
   * Takes a look before the dialog applies shared state from the server: what changed here since
   * the last look is newer than what the server sends, so it goes out first and then counts as
   * pending.
   *
   * @param full whether the state that follows is all nodes anyone changed so far
   */
  void beforeReceive(boolean full) {
    if (!full && started) sendChanges();
  }

  /**
   * Takes shared state from the server: the confirmation of an edit and the nodes others changed.
   * The dialog may have built nodes from the same state before, like the parts on a tray: those are
   * what the server has.
   *
   * @param values the state values
   * @param full whether these are all nodes anyone changed so far
   */
  void receive(Attributes values, boolean full) {
    values.find(CONFIRMED).ifPresent(number -> confirmed = Math.max(confirmed, number));
    pending.values().removeIf(number -> number <= confirmed);
    // The full state lacks the edits that were still on their way to the server, and an edit sent
    // over a lost connection never gets its confirmation: the canvas keeps those nodes as they are
    // and takes the full state as what the server has, so the next look sends them again.
    Set<String> unconfirmed = full ? new HashSet<>(pending.keySet()) : Set.of();
    if (full) pending.clear();

    Set<String> received = new HashSet<>();
    List<NodeState> states = new ArrayList<>();
    Set<String> keptOut = new HashSet<>();
    for (String name : values.names()) {
      if (!name.startsWith(NODE)) continue;
      NodeState state = values.require(Attributes.Key.of(name, NodeState.class));
      received.add(state.id());
      boolean own = unconfirmed.contains(state.id()) || pending.containsKey(state.id());
      if (!own) {
        states.add(state);
        continue;
      }
      if (unconfirmed.contains(state.id())) known.put(state.id(), shared(state));
      // A change from the server is one edit, so a deletion in it belongs to the same move; the
      // full state mixes the edits of all players.
      if (geometry && !full)
        area.nodeById(state.id()).ifPresent(node -> keptOut.addAll(node.ownedIds(state)));
    }
    // Another player put a node into one this canvas changed itself, like a chip into a socket,
    // and the server then took the own change. The node is not gone but kept out: it stays where
    // it is here and goes out again, so it is not lost to the players.
    states.removeIf(state -> {
      if (!state.deleted() || !keptOut.contains(state.id()) || !area.holds(state.id())) {
        return false;
      }
      known.put(state.id(), state);
      return true;
    });
    // A canvas that shares props only may build a node from the props of another one: the state of
    // such a node is taken once the others made it.
    List<NodeState> built = new ArrayList<>();
    for (NodeState state : states) {
      if (!geometry && area.nodeById(state.id()).isEmpty()) built.add(state);
      else area.applyRemote(state, geometry);
    }
    built.forEach(state -> area.applyRemote(state, false));
    // A node that keeps its own state, like one the player holds, differs from what the server has
    // now: the next look sends it, so all players end with the same node.
    for (NodeState state : states) {
      boolean there = area.nodeById(state.id()).isPresent();
      known.put(state.id(), there ? shared(state) : NodeState.deletion(state.id()));
      settling.add(state.id());
    }
    // A node the dialog built from the state after the look before it is what the server has.
    for (CanvasNode node : area.nodes()) {
      if (known.containsKey(node.id())) continue;
      NodeState state = stateOf(node);
      known.put(node.id(), state);
      initial.put(node.id(), state);
      settling.add(node.id());
    }
    if (full) {
      // What the server does not have was lost on the way to it and goes out again.
      known.keySet().removeIf(id -> !received.contains(id) && !initial.containsKey(id));
      initial.forEach((id, state) -> {
        if (!received.contains(id)) known.put(id, state);
      });
    }
  }

  /**
   * Returns whether the canvas changed a node in an edit the server has not confirmed yet.
   *
   * @param nodeId the id of the node
   * @return true if the canvas keeps its own state of the node for now
   */
  boolean pending(String nodeId) {
    return pending.containsKey(nodeId);
  }

  private static boolean sameButSize(NodeState now, NodeState before) {
    return now.withSize(before.width(), before.height()).equals(before);
  }

  private NodeState stateOf(CanvasNode node) {
    return shared(node.toState());
  }

  // The part of a state the canvas shares.
  private NodeState shared(NodeState state) {
    return geometry ? state : state.withPosition(0, 0).withSize(0, 0).withZ(0).withSticky(false);
  }
}
