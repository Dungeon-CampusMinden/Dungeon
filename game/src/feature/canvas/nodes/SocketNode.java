package feature.canvas.nodes;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import engine.utils.QuadConsumer;
import engine.utils.logging.DungeonLogger;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasDragContext;
import feature.canvas.CanvasGraphics;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.CanvasSnapshot;
import feature.canvas.CanvasSnapshotCodec;
import feature.canvas.NodeState;
import feature.hud.dialogs.DialogDesign;
import feature.hud.elements.RichLabel;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A labeled node with a fixed number of slots that can adopt other canvas nodes.
 *
 * <p>Empty sockets are rendered as placeholder label-node boxes around the socket node's own
 * content. Accepted nodes are removed from the canvas and rendered in those positions as owned
 * children. Dragging an occupied node releases it back to the canvas at the same visual position.
 *
 * <p>Filters and socket callbacks are attached directly to node prototypes supplied by the canvas
 * definition. They are runtime behavior and are not written into serialized node state.
 */
public class SocketNode extends CanvasNode {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(SocketNode.class);

  /** Stable type id of this node type. */
  public static final String TYPE = "canvas.socket";

  /** Prop key holding the displayed content. */
  public static final String PROP_CONTENT = "content";

  /** Prop key holding the number of sockets. */
  public static final String PROP_SOCKET_COUNT = "socketCount";

  /** Prop key holding the number of sockets before this node's own content. */
  public static final String PROP_PLACE_SELF_BEFORE = "placeSelfBefore";

  private static final String PROP_SOCKET_PREFIX = "socket.";
  private static final String PROP_LOCKED_PREFIX = "locked.";
  private static final Predicate<CanvasNode> ACCEPT_ALL = node -> true;
  private static final QuadConsumer<SocketNode, Integer, CanvasNode, Boolean>
      NO_SOCKET_CHANGED_CALLBACK = (socket, index, node, added) -> {};
  private static final CanvasSnapshotCodec SNAPSHOT_CODEC = new CanvasSnapshotCodec();

  // More sockets than a canvas shows; a state from another client gets no more either.
  private static final int MAX_SOCKETS = 64;
  private static final float BOX_WIDTH = 160f;
  private static final float BOX_HEIGHT = 64f;
  private static final float BOX_SPACING = 12f;
  private static final float GROUP_LINE_Y = 3f;
  private static final float GROUP_LINE_TOP = 10f;
  private static final float GROUP_LINE_THICKNESS = 2f;

  private static final Color DEFAULT_COLOR = LabelNode.DEFAULT_COLOR;
  private static final Color EMPTY_COLOR = new Color(0.20f, 0.28f, 0.42f, 0.35f);
  private static final Color BORDER = new Color(0.85f, 0.88f, 0.95f, 1f);
  private static final Color HIGHLIGHT = new Color(0.25f, 0.82f, 0.38f, 1f);

  private String content;
  private int socketCount;
  private int placeSelfBefore;
  private Predicate<CanvasNode> filter = ACCEPT_ALL;
  private QuadConsumer<SocketNode, Integer, CanvasNode, Boolean> socketChangedCallback =
      NO_SOCKET_CHANGED_CALLBACK;
  private SocketEntry[] sockets;
  private boolean[] lockedSockets;
  private RichLabel label;
  private int highlightedSocket = -1;

  /**
   * Creates a socket node.
   *
   * @param id unique node id within a canvas
   * @param content the rich-label content displayed by this node
   * @param socketCount the number of sockets; between 0 and 64
   */
  public SocketNode(String id, String content, int socketCount) {
    super(id, preferredWidth(socketCount), BOX_HEIGHT + GROUP_LINE_TOP);
    if (socketCount < 0 || socketCount > MAX_SOCKETS) {
      throw new IllegalArgumentException("socketCount must be between 0 and " + MAX_SOCKETS);
    }
    this.content = content == null ? id : content;
    this.socketCount = socketCount;
    this.sockets = new SocketEntry[socketCount];
    this.lockedSockets = new boolean[socketCount];
    this.color(DEFAULT_COLOR);
    resizeToSockets();
  }

  /**
   * Creates a socket node from serialized state.
   *
   * @param state the state to rebuild from
   */
  public SocketNode(NodeState state) {
    this(
        state.id(),
        state.prop(PROP_CONTENT, state.id()),
        Math.clamp(state.intProp(PROP_SOCKET_COUNT, 0), 0, MAX_SOCKETS));
  }

  /** Registers this node type with the {@link CanvasNodeType} registry. */
  public static void registerType() {
    CanvasNodeType.register(TYPE, SocketNode::new, SocketNode::takes);
  }

  /**
   * Uses the given filter for nodes dragged over this socket node.
   *
   * @param value the filter to apply
   * @return this node for chaining
   */
  public SocketNode filter(Predicate<CanvasNode> value) {
    this.filter = Objects.requireNonNull(value, "value");
    notifyStateChanged();
    return this;
  }

  /**
   * Uses the given callback after a node enters or leaves a socket.
   *
   * @param callback the callback to invoke
   * @return this node for chaining
   */
  public SocketNode onSocketChanged(
      QuadConsumer<SocketNode, Integer, CanvasNode, Boolean> callback) {
    socketChangedCallback = Objects.requireNonNull(callback, "callback");
    notifyStateChanged();
    return this;
  }

  /**
   * Returns the displayed content.
   *
   * @return the rich-label content
   */
  public String content() {
    return content;
  }

  /**
   * Sets the displayed content.
   *
   * @param value the new content
   * @return this node for chaining
   */
  public SocketNode content(String value) {
    this.content = value == null ? id() : value;
    if (label != null) {
      label.setText(this.content);
    }
    notifyStateChanged();
    return this;
  }

  /**
   * Returns the number of available sockets.
   *
   * @return the socket count
   */
  public int socketCount() {
    return socketCount;
  }

  /**
   * Returns the socket index before which this node's own content is rendered.
   *
   * <p>The default value is {@code 0}, which renders the own content before every socket.
   *
   * @return the number of sockets rendered before this node's own content
   */
  public int placeSelfBefore() {
    return placeSelfBefore;
  }

  /**
   * Sets the socket index before which this node's own content is rendered.
   *
   * @param value the number of sockets rendered before this node's own content; must be between
   *     zero and {@link #socketCount()}, inclusive
   * @return this node for chaining
   */
  public SocketNode placeSelfBefore(int value) {
    if (value < 0 || value > socketCount) {
      throw new IllegalArgumentException(
          "placeSelfBefore must be between 0 and socketCount, inclusive");
    }
    if (placeSelfBefore == value) {
      return this;
    }
    placeSelfBefore = value;
    invalidateLayout();
    notifyStateChanged();
    return this;
  }

  /**
   * Returns the node occupying a socket.
   *
   * @param index zero-based socket index
   * @return the occupying node, if the socket is filled
   */
  public Optional<CanvasNode> socket(int index) {
    checkSocketIndex(index);
    SocketEntry entry = sockets[index];
    return entry == null ? Optional.empty() : Optional.of(entry.node());
  }

  /**
   * Returns all currently socketed nodes in socket order.
   *
   * @return the socketed nodes
   */
  public List<CanvasNode> socketedNodes() {
    return Arrays.stream(sockets).filter(Objects::nonNull).map(SocketEntry::node).toList();
  }

  /**
   * Returns whether a socket is locked against removal.
   *
   * @param index zero-based socket index
   * @return true if an occupying node cannot be dragged out
   */
  public boolean socketLocked(int index) {
    checkSocketIndex(index);
    return lockedSockets[index];
  }

  /**
   * Locks or unlocks a socket against removal.
   *
   * <p>Locking an empty socket does not prevent it from being filled.
   *
   * @param index zero-based socket index
   * @param locked whether the socket should be locked
   * @return this node for chaining
   */
  public SocketNode lockSocket(int index, boolean locked) {
    checkSocketIndex(index);
    lockedSockets[index] = locked;
    notifyStateChanged();
    return this;
  }

  /**
   * Returns whether the node can currently be accepted into an empty socket.
   *
   * @param node the candidate node
   * @return true if the filter accepts the node and a socket is empty
   */
  public boolean accepts(CanvasNode node) {
    return node != null && node != this && nearestEmptySocket(node) >= 0 && filter.test(node);
  }

  /**
   * Moves a canvas-owned node into the nearest empty socket.
   *
   * @param node the node to adopt
   * @return true if the node was accepted and socketed
   */
  public boolean trySocket(CanvasNode node) {
    if (!accepts(node)) {
      return false;
    }
    return trySocket(nearestEmptySocket(node), node);
  }

  /**
   * Moves a canvas-owned node into a specific empty socket.
   *
   * @param index zero-based socket index
   * @param node the node to adopt
   * @return true if the node was accepted and socketed
   */
  public boolean trySocket(int index, CanvasNode node) {
    checkSocketIndex(index);
    CanvasArea area = canvas();
    if (area == null
        || node == null
        || node.canvas() != area
        || sockets[index] != null
        || node == this
        || !filter.test(node)) {
      return false;
    }
    NodeState unsocketedState = node.toState();
    if (!area.transferNodeToOwner(node)) {
      return false;
    }
    installNode(index, node, unsocketedState);
    return true;
  }

  /**
   * Places a node into a specific socket during setup.
   *
   * <p>This method can be used before the socket node is added to a canvas to define initially
   * filled or forced slots. It intentionally bypasses the interaction filter.
   *
   * @param index zero-based socket index
   * @param node the node to place
   * @return this node for chaining
   */
  public SocketNode socket(int index, CanvasNode node) {
    checkSocketIndex(index);
    Objects.requireNonNull(node, "node");
    if (node == this || sockets[index] != null) {
      throw new IllegalArgumentException("Socket " + index + " is not available");
    }
    CanvasArea area = canvas();
    if (node.canvas() != null && node.canvas() != area) {
      throw new IllegalArgumentException("Node belongs to a different canvas");
    }
    NodeState unsocketedState = node.toState();
    if (node.canvas() == area && area != null && !area.transferNodeToOwner(node)) {
      throw new IllegalArgumentException("Node is not a top-level member of this canvas");
    }
    if (node.getParent() != null) {
      throw new IllegalArgumentException("Node is already owned by another actor");
    }
    installNode(index, node, unsocketedState);
    attachOwnedNode(node, area);
    return this;
  }

  @Override
  public String typeId() {
    return TYPE;
  }

  @Override
  public void onDragEnter(CanvasDragContext context) {
    highlightedSocket = accepts(context) ? nearestEmptySocket(context.draggedNode()) : -1;
  }

  @Override
  public void onDragOver(CanvasDragContext context) {
    highlightedSocket = accepts(context) ? nearestEmptySocket(context.draggedNode()) : -1;
  }

  @Override
  public void onDragExit(CanvasDragContext context) {
    highlightedSocket = -1;
  }

  @Override
  public boolean onNodeDropped(CanvasDragContext context) {
    int targetSocket = accepts(context) ? nearestEmptySocket(context.draggedNode()) : -1;
    boolean accepted = targetSocket >= 0 && trySocket(targetSocket, context.draggedNode());
    highlightedSocket = -1;
    return accepted;
  }

  private boolean accepts(CanvasDragContext context) {
    return context.draggedNodes().size() == 1 && accepts(context.draggedNode());
  }

  @Override
  public CanvasNode releaseOwnedNodeForDrag(CanvasNode node) {
    int index = indexOf(node);
    CanvasArea area = canvas();
    if (index < 0 || area == null || lockedSockets[index] || !node.movable()) {
      return null;
    }
    SocketEntry entry = sockets[index];
    Vector2 areaCenter =
        node.localToActorCoordinates(area, new Vector2(node.width() / 2f, node.height() / 2f));
    Vector2 positionCenter =
        node.sticky() ? areaCenter : area.areaToWorld(areaCenter.x, areaCenter.y);

    removeActor(node);
    sockets[index] = null;
    node.size(entry.originalWidth(), entry.originalHeight());
    node.position(positionCenter.x - node.width() / 2f, positionCenter.y - node.height() / 2f);
    area.addNode(node);
    resizeToSockets();
    invalidateLayout();
    notifyStateChanged();
    socketChangedCallback.accept(this, index, node, false);
    return node;
  }

  @Override
  protected void buildContent() {
    label =
        new RichLabel(
            content, DialogDesign.DIALOG_FONT_SPEC_NORMAL.withSize(18).withColor(Color.WHITE));
    label.setAlignment(Align.center);
    label.setWrap(true);
    addActorAt(0, label);
  }

  @Override
  protected void layoutContent() {
    for (int i = 0; i < sockets.length; i++) {
      SocketEntry entry = sockets[i];
      if (entry != null
          && entry.node() instanceof LabelNode labelNode
          && labelNode.autoSizeIfContentUnbuilt()) {
        sockets[i] = new SocketEntry(labelNode, labelNode.width(), labelNode.height());
      }
    }
    resizeToSockets();
    super.layoutContent();
    if (label != null) {
      label.setBounds(boxX(placeSelfBefore) + 4f, GROUP_LINE_TOP, BOX_WIDTH - 8f, rowHeight());
    }
    for (int i = 0; i < sockets.length; i++) {
      SocketEntry entry = sockets[i];
      if (entry != null) {
        layoutSocket(i, entry);
      }
    }
  }

  @Override
  protected void drawBackground(Batch batch, float parentAlpha) {
    float x = getX();
    float y = getY() + GROUP_LINE_TOP;
    float rowHeight = rowHeight();
    float ownX = x + boxX(placeSelfBefore);
    CanvasGraphics.fill(batch, color(), parentAlpha, ownX, y, BOX_WIDTH, rowHeight);
    CanvasGraphics.outline(batch, BORDER, parentAlpha, ownX, y, BOX_WIDTH, rowHeight, 2f);

    for (int i = 0; i < sockets.length; i++) {
      if (sockets[i] != null) {
        continue;
      }
      float socketX = x + boxX(visualIndexForSocket(i));
      float socketWidth = slotWidth(i);
      CanvasGraphics.fill(batch, EMPTY_COLOR, parentAlpha, socketX, y, socketWidth, rowHeight);
      Color outline = i == highlightedSocket ? HIGHLIGHT : BORDER;
      float thickness = i == highlightedSocket ? 4f : 2f;
      CanvasGraphics.outline(
          batch, outline, parentAlpha, socketX, y, socketWidth, rowHeight, thickness);
    }

    float firstCenter = x + boxCenterX(0);
    float lastCenter = x + boxCenterX(socketCount);
    CanvasGraphics.fill(
        batch,
        BORDER,
        parentAlpha,
        firstCenter,
        getY() + GROUP_LINE_Y,
        lastCenter - firstCenter,
        GROUP_LINE_THICKNESS);
    for (int i = 0; i <= socketCount; i++) {
      float center = x + boxCenterX(i);
      CanvasGraphics.fill(
          batch,
          BORDER,
          parentAlpha,
          center,
          getY() + GROUP_LINE_Y,
          GROUP_LINE_THICKNESS,
          GROUP_LINE_TOP - GROUP_LINE_Y);
    }
  }

  @Override
  protected void writeProps(NodeState.Props props) {
    props.put(PROP_CONTENT, content);
    props.put(PROP_SOCKET_COUNT, socketCount);
    props.put(PROP_PLACE_SELF_BEFORE, placeSelfBefore);
    for (int i = 0; i < sockets.length; i++) {
      SocketEntry entry = sockets[i];
      props.put(PROP_LOCKED_PREFIX + i, lockedSockets[i]);
      if (entry == null) {
        continue;
      }
      NodeState state =
          entry.node().toState().withSize(entry.originalWidth(), entry.originalHeight());
      byte[] encoded = SNAPSHOT_CODEC.encode(new CanvasSnapshot(List.of(state)));
      props.put(PROP_SOCKET_PREFIX + i, Base64.getEncoder().encodeToString(encoded));
    }
  }

  @Override
  protected void readProps(NodeState state) {
    readProps(state, Map.of());
  }

  // Runs before the node is on a canvas, to build it from a state, and on the canvas, when another
  // player changed it. There the sockets take their nodes from where they are on the canvas, nodes
  // that lose their socket go back onto it, and the socket callback runs like after a gesture.
  @Override
  protected void readProps(NodeState state, Map<String, CanvasNode> prototypesById) {
    content = state.prop(PROP_CONTENT, id());
    if (label != null) {
      label.setText(content);
    }
    CanvasArea area = canvas();
    SocketEntry[] previous = sockets;
    socketCount = state.intProp(PROP_SOCKET_COUNT, socketCount);
    placeSelfBefore =
        Math.max(0, Math.min(state.intProp(PROP_PLACE_SELF_BEFORE, placeSelfBefore), socketCount));
    SocketEntry[] next = new SocketEntry[socketCount];
    lockedSockets = new boolean[socketCount];

    for (int i = 0; i < socketCount; i++) {
      lockedSockets[i] = state.boolProp(PROP_LOCKED_PREFIX + i, false);
      String encoded = state.prop(PROP_SOCKET_PREFIX + i, null);
      if (encoded == null) {
        continue;
      }
      try {
        CanvasSnapshot snapshot = SNAPSHOT_CODEC.decode(Base64.getDecoder().decode(encoded));
        if (snapshot.size() != 1) {
          LOGGER.warn("Socket {} of node '{}' contains an invalid node snapshot", i, id());
          continue;
        }
        NodeState childState = snapshot.nodes().getFirst();
        CanvasNode child = socketed(previous, childState.id());
        if (child == null && area != null && area.holds(childState.id())) {
          child = area.give(childState.id(), this).orElse(null);
          // The canvas keeps the node where it is; the socket stays empty.
          if (child == null) continue;
        }
        if (child == null) child = matchingPrototype(prototypesById, childState);
        if (child == null) {
          child = CanvasNodeType.create(childState, prototypesById);
        } else {
          child.applyState(childState, prototypesById);
        }
        next[i] = new SocketEntry(child, childState.width(), childState.height());
      } catch (IllegalArgumentException | IllegalStateException exception) {
        LOGGER.warn(
            "Could not restore socket {} of node '{}': {}", i, id(), exception.getMessage());
      }
    }

    sockets = next;
    for (SocketEntry entry : previous) {
      if (entry != null && indexOf(entry.node()) < 0) {
        removeActor(entry.node());
      }
    }
    for (SocketEntry entry : next) {
      if (entry != null) {
        addActor(entry.node());
        if (area != null) attachOwnedNode(entry.node(), area);
      }
    }
    resizeToSockets();
    invalidateLayout();
    if (area != null) {
      socketsChanged(previous, area);
    }
  }

  @Override
  protected Set<String> ownedIds(NodeState state) {
    Set<String> ids = new HashSet<>();
    for (int i = 0; i < state.intProp(PROP_SOCKET_COUNT, socketCount); i++) {
      String encoded = state.prop(PROP_SOCKET_PREFIX + i, null);
      if (encoded == null) continue;
      try {
        SNAPSHOT_CODEC
            .decode(Base64.getDecoder().decode(encoded))
            .nodes()
            .forEach(node -> ids.add(node.id()));
      } catch (IllegalArgumentException | IllegalStateException exception) {
        // readProps reports a socket it cannot read.
      }
    }
    return ids;
  }

  // A state from a client: content that names only assets of the game, as many sockets as a socket
  // node can have, and in each one node that is there and can take its state. A node reads its
  // sockets up to the count it has without one in the state, so every socket in the state counts.
  private static boolean takes(NodeState state) {
    int count = state.intProp(PROP_SOCKET_COUNT, 0);
    if (count < 0 || count > MAX_SOCKETS) return false;
    if (!LabelNode.namesOnlyAssets(state.prop(PROP_CONTENT, ""))) return false;
    for (Map.Entry<String, String> prop : state.props().entrySet()) {
      if (!prop.getKey().startsWith(PROP_SOCKET_PREFIX)) continue;
      String encoded = prop.getValue();
      try {
        CanvasSnapshot snapshot = SNAPSHOT_CODEC.decode(Base64.getDecoder().decode(encoded));
        NodeState node = snapshot.size() == 1 ? snapshot.nodes().getFirst() : null;
        if (node == null || node.deleted() || !CanvasNodeType.valid(node)) return false;
      } catch (IllegalArgumentException | IllegalStateException exception) {
        return false;
      }
    }
    return true;
  }

  private static CanvasNode socketed(SocketEntry[] entries, String nodeId) {
    for (SocketEntry entry : entries) {
      if (entry != null && entry.node().id().equals(nodeId)) {
        return entry.node();
      }
    }
    return null;
  }

  // What a gesture would have done after the sockets changed on the canvas.
  private void socketsChanged(SocketEntry[] previous, CanvasArea area) {
    for (int i = 0; i < Math.max(previous.length, sockets.length); i++) {
      SocketEntry before = i < previous.length ? previous[i] : null;
      SocketEntry after = i < sockets.length ? sockets[i] : null;
      CanvasNode left = before == null ? null : before.node();
      CanvasNode entered = after == null ? null : after.node();
      if (left == entered) continue;
      if (left != null) {
        if (indexOf(left) < 0 && !area.holds(left.id())) {
          // No other node took it: it lies below this node until someone moves it.
          left.size(before.originalWidth(), before.originalHeight());
          left.sticky(sticky());
          left.position(x(), y() - left.height() - BOX_SPACING);
          area.addNode(left);
        }
        socketChangedCallback.accept(this, i, left, false);
      }
      if (entered != null) socketChangedCallback.accept(this, i, entered, true);
    }
  }

  @Override
  public Optional<CanvasNode> releaseOwnedNode(String nodeId) {
    for (int i = 0; i < sockets.length; i++) {
      SocketEntry entry = sockets[i];
      if (entry == null || !entry.node().id().equals(nodeId)) continue;
      removeActor(entry.node());
      sockets[i] = null;
      entry.node().size(entry.originalWidth(), entry.originalHeight());
      resizeToSockets();
      invalidateLayout();
      socketChangedCallback.accept(this, i, entry.node(), false);
      return Optional.of(entry.node());
    }
    return Optional.empty();
  }

  private CanvasNode matchingPrototype(Map<String, CanvasNode> prototypesById, NodeState state) {
    CanvasNode prototype = prototypesById.get(state.id());
    if (prototype != null
        && prototype.typeId().equals(state.typeId())
        && (prototype.getParent() == null || prototype.getParent() == this)) {
      return prototype;
    }
    return null;
  }

  @Override
  protected void onCanvasChanged(CanvasArea area) {
    for (SocketEntry entry : sockets) {
      if (entry != null) {
        attachOwnedNode(entry.node(), area);
      }
    }
  }

  @Override
  protected void forEachOwnedNode(Consumer<CanvasNode> visitor) {
    Objects.requireNonNull(visitor, "visitor");
    for (SocketEntry entry : sockets) {
      if (entry != null) {
        visitor.accept(entry.node());
      }
    }
  }

  private int indexOf(CanvasNode node) {
    for (int i = 0; i < sockets.length; i++) {
      SocketEntry entry = sockets[i];
      if (entry != null && entry.node() == node) {
        return i;
      }
    }
    return -1;
  }

  private int nearestEmptySocket(CanvasNode node) {
    int nearest = -1;
    float nearestDistance = Float.POSITIVE_INFINITY;
    for (int i = 0; i < sockets.length; i++) {
      if (sockets[i] != null) {
        continue;
      }
      float dx = node.centerX() - (x() + boxX(visualIndexForSocket(i)) + slotWidth(i) / 2f);
      float dy = node.centerY() - (y() + GROUP_LINE_TOP + rowHeight() / 2f);
      float distance = dx * dx + dy * dy;
      if (distance < nearestDistance) {
        nearest = i;
        nearestDistance = distance;
      }
    }
    return nearest;
  }

  private void installNode(int index, CanvasNode node, NodeState unsocketedState) {
    SocketEntry entry = new SocketEntry(node, unsocketedState.width(), unsocketedState.height());
    sockets[index] = entry;
    addActor(node);
    resizeToSockets();
    layoutSocket(index, entry);
    highlightedSocket = -1;
    invalidateLayout();
    notifyStateChanged();
    socketChangedCallback.accept(this, index, node, true);
  }

  private void checkSocketIndex(int index) {
    if (index < 0 || index >= sockets.length) {
      throw new IndexOutOfBoundsException(index);
    }
  }

  private void layoutSocket(int index, SocketEntry entry) {
    float y = GROUP_LINE_TOP + (rowHeight() - entry.node().height()) / 2f;
    entry.node().position(boxX(visualIndexForSocket(index)), y);
  }

  private void resizeToSockets() {
    float width = BOX_WIDTH;
    for (int i = 0; i < sockets.length; i++) {
      width += BOX_SPACING + slotWidth(i);
    }
    size(width, GROUP_LINE_TOP + rowHeight());
  }

  private float rowHeight() {
    float height = BOX_HEIGHT;
    for (SocketEntry entry : sockets) {
      if (entry != null) {
        height = Math.max(height, entry.node().height());
      }
    }
    return height;
  }

  private float slotWidth(int index) {
    SocketEntry entry = sockets[index];
    return entry == null ? BOX_WIDTH : entry.node().width();
  }

  private static float preferredWidth(int socketCount) {
    if (socketCount < 0) {
      throw new IllegalArgumentException("socketCount must not be negative");
    }
    return (socketCount + 1) * BOX_WIDTH + socketCount * BOX_SPACING;
  }

  private float boxX(int visualIndex) {
    float x = 0f;
    for (int i = 0; i < visualIndex; i++) {
      x += boxWidth(i) + BOX_SPACING;
    }
    return x;
  }

  private float boxCenterX(int visualIndex) {
    return boxX(visualIndex) + boxWidth(visualIndex) / 2f;
  }

  private float boxWidth(int visualIndex) {
    if (visualIndex == placeSelfBefore) {
      return BOX_WIDTH;
    }
    int socketIndex = visualIndex < placeSelfBefore ? visualIndex : visualIndex - 1;
    return slotWidth(socketIndex);
  }

  private int visualIndexForSocket(int socketIndex) {
    return socketIndex < placeSelfBefore ? socketIndex : socketIndex + 1;
  }

  private record SocketEntry(CanvasNode node, float originalWidth, float originalHeight) {}
}
