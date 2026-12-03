package feature.canvas;

import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.server.DialogTracker;
import engine.network.server.DialogTracker.Viewer;
import engine.utils.logging.DungeonLogger;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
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
 * <p>A node a player drags is held: the canvas names it in its edits from the first move until the
 * drop, and the server gives it to the first player who names it. No one else can grab it then, and
 * the server takes no edit that names it from anyone else. A player who grabbed it at the same
 * time, or changed it otherwise, like with a node dropped into it, is refused: the drag ends and
 * the nodes of the edit take the state the server has. An edit the player sent before the refusal
 * reached it may still be taken once the node is free: the canvas then tells the server it holds
 * nothing and sends those nodes as it shows them again. The server frees the node when the player
 * drops it, closes the dialog or loses the connection.
 *
 * <p>A node another player moved glides to where it is now, see {@link Glide}: the canvas has it
 * there at once, only draws it behind, and so sends nothing back. With all nodes at once, as when
 * the dialog opens or the client reconnects, the nodes show where they are at once.
 *
 * <p>A dialog shares one canvas: the nodes and the confirmations are kept per dialog.
 *
 * <p>What the canvas shares comes from its dialog, see {@link #sharing(DialogContext)}; the server
 * and the client read it alike. The server takes an edit only for a dialog whose canvas shares, and
 * only with node states their types can take, see {@link CanvasNodeType#valid}.
 */
public final class CanvasSync {

  /** Callback key under which a canvas sends a {@link CanvasEdit} to the server. */
  public static final String EDIT = "canvasEdit";

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasSync.class);
  // What the server keeps of one canvas at most: a client that sends more is not playing it.
  static final int MAX_NODES = 1024;
  // The full state goes to a player in one message, which must stay below its size limit.
  private static final int MAX_BYTES = 512 * 1024;
  // Server: the size of a stored node on the wire, so that a check does not encode every node of
  // the canvas again. An entry goes with the state it was made for.
  private static final Map<NodeState, Integer> SIZES =
      Collections.synchronizedMap(new WeakHashMap<>());

  // The canvas sends changed nodes and its cursor this often, see CanvasArea#act.
  static final float INTERVAL = 1 / 15f;
  private static final String NODE = "canvasNode:";
  private static final String CONFIRMED_NAME = "canvasEditConfirmed";
  private static final String HELD_NAME = "canvasHeld";
  private static final String HOLDERS_NAME = "canvasHolders";
  static final Attributes.Key<Integer> CONFIRMED = Attributes.Key.of(CONFIRMED_NAME, Integer.class);
  // The nodes players hold, and at the same index the viewer who holds each.
  static final Attributes.Key<List<String>> HELD = Attributes.Key.strings(HELD_NAME);
  private static final Attributes.Key<List<String>> HOLDERS = Attributes.Key.strings(HOLDERS_NAME);
  // Sent with the full state to a player whose edit the server refused: all nodes the edit names.
  static final Attributes.Key<List<String>> REFUSED = Attributes.Key.strings("canvasHoldRefused");
  // Values that change no node.
  private static final Set<String> QUIET = Set.of(CONFIRMED_NAME, HELD_NAME, HOLDERS_NAME);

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
  // The nodes the player drags, and as the server last got them.
  private final Set<String> holding = new HashSet<>();
  // What the server knows the player holds, and whether the next look must tell it in any case.
  private Set<String> holdingSent = Set.of();
  private boolean holdingDue;
  // Refused nodes that edits still on their way named, and the edit after which all of those are
  // confirmed; 0 when none is in doubt.
  private final Set<String> doubted = new HashSet<>();
  private int doubtUntil;
  // The nodes other players hold.
  private final Set<String> heldByOthers = new HashSet<>();
  private int sent;
  private int confirmed;
  private boolean started;

  /**
   * Creates the sharing of a canvas.
   *
   * @param area the canvas
   * @param sharing what the canvas shares; not {@link CanvasSharing#NONE}
   * @param send sends an edit to the server
   */
  CanvasSync(CanvasArea area, CanvasSharing sharing, Consumer<CanvasEdit> send) {
    this.area = area;
    this.geometry = sharing == CanvasSharing.NODES;
    this.send = send;
  }

  /** Registers how the server takes the edits of shared canvases; called by the starter. */
  public static void register() {
    DialogTracker.instance().registerEdit(EDIT, CanvasSync::store);
    DialogTracker.instance().registerLeave(CanvasSync::leave);
  }

  /**
   * Returns what the canvas of a dialog shares: what its layout says, otherwise what its type
   * declares, see {@link DialogType#canvasSharing()}.
   *
   * @param context the context of the dialog
   * @return what the canvas shares
   */
  public static CanvasSharing sharing(DialogContext context) {
    return context
        .find(CanvasDialog.KEY_LAYOUT, CanvasLayout.class)
        .map(layout -> layout.options().sharing())
        .orElseGet(() -> context.dialogType().canvasSharing());
  }

  // Server: the last edit of a node counts; the others get it, the editor the confirmation. A node
  // goes to the first player who holds it; an edit that names a node someone else holds is
  // refused as a whole, and the editor gets the full state with the confirmation.
  private static void store(
      UIComponent dialog, Viewer editor, DialogResponseMessage.Payload payload) {
    if (!(payload instanceof CanvasEdit edit)) return;
    if (!accepts(dialog.dialogContext(), holder(editor), edit)) {
      LOGGER.warn(
          "Dropped a canvas edit of client {} that its dialog cannot take", editor.clientId());
      DialogTracker.instance()
          .sendState(editor, Attributes.builder().put(CONFIRMED, edit.number()).build(), false);
      return;
    }
    DialogState state = DialogState.of(dialog);
    Map<String, String> holders = holders(state);
    String me = holder(editor);
    List<String> refused = refused(holders, me, edit);
    // A refused player holds nothing, as its canvas lets go of what it grabbed.
    Map<String, String> next = hold(holders, me, refused.isEmpty() ? edit.held() : List.of());
    Attributes.Builder change = Attributes.builder();
    if (refused.isEmpty()) edit.nodes().forEach(node -> change.put(key(node.id()), node));
    if (!next.equals(holders)) held(change, next);
    Attributes values = change.build();
    if (!values.isEmpty()) state.put(values, editor);
    Attributes.Builder reply = Attributes.builder();
    if (!refused.isEmpty()) reply.putAll(state.values()).put(REFUSED, refused);
    // The others get who holds what with the change; the editor needs it too, or a node it let go
    // stays held for it by the list it last got.
    else if (!next.equals(holders)) held(reply, next);
    reply.put(CONFIRMED, edit.number());
    DialogTracker.instance().sendState(editor, reply.build(), !refused.isEmpty());
  }

  /**
   * Returns the nodes of an edit the server refuses: none, or all the edit names once another
   * player holds one of them, also when the player could hold the nodes it grabs. An edit is one
   * move of the player, like a node dropped into a socket and gone from the canvas, or one taken
   * out of a socket, so the server takes all of it or nothing.
   *
   * @param holders per held node its holder
   * @param holder the player
   * @param edit the edit of the player
   * @return the ids of the refused nodes; empty if the server takes the edit
   */
  static List<String> refused(Map<String, String> holders, String holder, CanvasEdit edit) {
    Set<String> named = new LinkedHashSet<>(edit.held());
    edit.nodes().forEach(node -> named.add(node.id()));
    return named.stream().allMatch(id -> holder.equals(holders.getOrDefault(id, holder)))
        ? List.of()
        : List.copyOf(named);
  }

  /**
   * Returns who holds which node once a player names the nodes it holds now. The player gets them
   * if no one else holds one of them, and otherwise holds nothing.
   *
   * @param holders per held node its holder
   * @param holder the player
   * @param nodeIds the nodes the player holds now
   * @return per held node its holder
   */
  static Map<String, String> hold(
      Map<String, String> holders, String holder, Collection<String> nodeIds) {
    Map<String, String> next = new LinkedHashMap<>(holders);
    next.values().removeIf(holder::equals);
    if (nodeIds.stream().allMatch(id -> holder.equals(holders.getOrDefault(id, holder)))) {
      nodeIds.forEach(id -> next.put(id, holder));
    }
    return next;
  }

  // Server: a player who leaves the puzzle drops what it holds.
  private static void leave(UIComponent dialog, Viewer viewer) {
    Optional<DialogState> found = DialogState.find(DialogState.keyOf(dialog.dialogContext()));
    if (found.isEmpty()) return;
    DialogState state = found.get();
    Map<String, String> holders = holders(state);
    if (!holders.values().removeIf(holder(viewer)::equals)) return;
    Attributes.Builder change = Attributes.builder();
    held(change, holders);
    state.put(change.build(), viewer);
  }

  private static Map<String, String> holders(DialogState state) {
    List<String> held = state.find(HELD).orElse(List.of());
    List<String> holders = state.find(HOLDERS).orElse(List.of());
    Map<String, String> byNode = new LinkedHashMap<>();
    for (int i = 0; i < Math.min(held.size(), holders.size()); i++) {
      byNode.put(held.get(i), holders.get(i));
    }
    return byNode;
  }

  private static void held(Attributes.Builder change, Map<String, String> holders) {
    change.put(HELD, List.copyOf(holders.keySet())).put(HOLDERS, List.copyOf(holders.values()));
  }

  private static String holder(Viewer viewer) {
    return viewer.clientId() + "/" + viewer.dialogId();
  }

  // Server: whether a player at the dialog can make the edit. The canvas of the dialog shares,
  // every node takes its state, a canvas that shares props keeps its nodes, all players together
  // hold no more than there are and the puzzle stays within what a canvas has, in nodes and in
  // bytes: its nodes with their keys and who holds what, all of which go out in one message.
  static boolean accepts(DialogContext context, String holder, CanvasEdit edit) {
    CanvasSharing sharing = sharing(context);
    if (sharing == CanvasSharing.NONE) return false;
    for (NodeState node : edit.nodes()) {
      if (!CanvasNodeType.valid(node)) return false;
      if (node.deleted() && sharing == CanvasSharing.PROPS) return false;
    }
    if (!edit.held().stream().allMatch(CanvasNodeType::name)) return false;
    Optional<DialogState> state = DialogState.find(DialogState.keyOf(context));
    // Per held node its holder, with the nodes the player holds after the edit.
    Map<String, String> holders = state.map(CanvasSync::holders).orElseGet(LinkedHashMap::new);
    holders.values().removeIf(holder::equals);
    edit.held().forEach(id -> holders.putIfAbsent(id, holder));
    if (holders.size() > MAX_NODES) return false;
    // Per node its key and state on the wire, with the edit.
    Map<String, Integer> sizes = new HashMap<>();
    state
        .map(DialogState::values)
        .ifPresent(values ->
            values.names().stream()
                .filter(name -> name.startsWith(NODE))
                .forEach(name ->
                    sizes.put(
                        name,
                        bytes(name)
                            + size(values.require(Attributes.Key.of(name, NodeState.class))))));
    edit.nodes().forEach(node -> sizes.put(NODE + node.id(), bytes(NODE + node.id()) + size(node)));
    int held =
        holders.entrySet().stream()
            .mapToInt(entry -> bytes(entry.getKey()) + bytes(entry.getValue()))
            .sum();
    return sizes.size() <= MAX_NODES
        && sizes.values().stream().mapToInt(Integer::intValue).sum() + held <= MAX_BYTES;
  }

  private static int bytes(String text) {
    return text.getBytes(StandardCharsets.UTF_8).length;
  }

  private static int size(NodeState state) {
    return SIZES.computeIfAbsent(
        state, node -> CanvasSnapshotCodec.toProto(node).getSerializedSize());
  }

  static Attributes.Key<NodeState> key(String nodeId) {
    return Attributes.Key.of(NODE + nodeId, NodeState.class);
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
    if (changed.isEmpty() && !holdingDue && holding.equals(holdingSent)) return;
    sent++;
    for (NodeState state : changed) {
      if (state.deleted()) known.put(state.id(), state);
      pending.put(state.id(), sent);
    }
    holdingSent = Set.copyOf(holding);
    holdingDue = false;
    send.accept(new CanvasEdit(sent, changed, List.copyOf(holding)));
  }

  /**
   * Holds the nodes the player drags, or lets them go, and tells the server at once.
   *
   * @param nodeIds the ids of the nodes the player drags now; empty after the drop
   */
  void hold(Collection<String> nodeIds) {
    holding.clear();
    holding.addAll(nodeIds);
    sendChanges();
  }

  /**
   * Returns whether another player holds a node, so that this player cannot drag it.
   *
   * @param nodeId the id of the node
   * @return true if the node is held by someone else
   */
  boolean heldByOthers(String nodeId) {
    return heldByOthers.contains(nodeId) && !holding.contains(nodeId);
  }

  /**
   * Takes a look before the dialog applies shared state from the server: what changed here since
   * the last look is newer than what the server sends, so it goes out first and then counts as
   * pending. Values that change no node take no look, see {@link #quiet}.
   *
   * @param values the state values that follow
   * @param full whether the state that follows is all nodes anyone changed so far
   */
  void beforeReceive(Attributes values, boolean full) {
    if (!full && started && !quiet(values, full)) sendChanges();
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
    applyConfirmation(values, full);
    if (!quiet(values, full)) {
      List<String> refused = values.find(REFUSED).orElse(List.of());
      if (!refused.isEmpty()) applyRefusal(refused);
      applyNodes(values, full, refused);
    }
    resolveDoubts();
  }

  // Whether the values change no node: a confirmation, who holds what, or the cursors of others.
  // The canvas takes no look for them and leaves its nodes as they are, so a node the player
  // changed since the last look goes out at the next tick, together with the cursor.
  private static boolean quiet(Attributes values, boolean full) {
    return !full
        && !values.isEmpty()
        && values.names().stream()
            .allMatch(name -> QUIET.contains(name) || name.startsWith(CanvasCursors.PREFIX));
  }

  // The confirmed edit is no longer pending, and who holds what comes with a change of it.
  private void applyConfirmation(Attributes values, boolean full) {
    values.find(CONFIRMED).ifPresent(number -> confirmed = Math.max(confirmed, number));
    pending.values().removeIf(number -> number <= confirmed);
    if (full) heldByOthers.clear();
    values
        .find(HELD)
        .ifPresent(held -> {
          heldByOthers.clear();
          heldByOthers.addAll(held);
        });
  }

  // Another player holds what this one grabbed or changed: the drag ends, and the nodes take what
  // the server has, which comes with the refusal as the full state.
  private void applyRefusal(List<String> refused) {
    if (area.cancelDrag(refused)) holding.clear();
    else holding.removeAll(refused);
    // The next look tells the server what the player holds, so that it frees what an edit still on
    // its way gave the player after all.
    holdingDue = true;
    refused.stream().filter(pending::containsKey).forEach(doubted::add);
    refused.forEach(pending::remove);
    doubtUntil = sent + 1;
  }

  // Applies the nodes others changed, keeping what this canvas changed itself and has not been
  // confirmed yet.
  private void applyNodes(Attributes values, boolean full, List<String> refused) {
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
        area.nodeById(state.id())
            .filter(node -> node.typeId().equals(state.typeId()))
            .ifPresent(node -> keptOut.addAll(node.ownedIds(state)));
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
    // A node glides only from where it was before this change: one that another node of the same
    // change gives out, like a node taken out of a socket, shows where it is at once.
    Set<String> shown = new HashSet<>();
    if (!full) area.nodes().forEach(node -> shown.add(node.id()));
    for (NodeState state : states) {
      if (!geometry && area.nodeById(state.id()).isEmpty()) built.add(state);
      else area.applyRemote(state, geometry, shown.contains(state.id()));
    }
    built.forEach(state -> area.applyRemote(state, false, false));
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
    // A refused node the server has no state of is as the canvas started with it.
    for (String id : refused) {
      NodeState start = initial.get(id);
      if (!received.contains(id) && start != null) area.applyRemote(start, geometry, false);
    }
    if (full) {
      // What the server does not have was lost on the way to it and goes out again.
      known.keySet().removeIf(id -> !received.contains(id) && !initial.containsKey(id));
      initial.forEach((id, state) -> {
        if (!received.contains(id)) known.put(id, state);
      });
    }
  }

  // The edits that were on their way with a refusal are confirmed. The server took them if their
  // nodes were free by then, unlike the canvas: it sends what it shows of those nodes again, unless
  // another player holds them now.
  private void resolveDoubts() {
    if (doubtUntil == 0 || confirmed < doubtUntil) return;
    doubted.stream()
        .filter(id -> !heldByOthers.contains(id) && area.nodeById(id).isPresent())
        .forEach(known::remove);
    doubted.clear();
    doubtUntil = 0;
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

  // The part of a state the canvas shares: all of it, or its props, see CanvasSharing.
  private NodeState shared(NodeState state) {
    if (geometry || state.deleted()) return state;
    return NodeState.of(state.typeId(), state.id(), state.origin(), 0, 0, 0, 0)
        .withProps(state.props());
  }
}
