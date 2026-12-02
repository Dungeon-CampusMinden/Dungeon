package feature.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.utils.Scene2dElementFactory;
import engine.utils.logging.DungeonLogger;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Base class for everything that can be placed on a {@link CanvasArea}.
 *
 * <p>A node <em>is</em> a Scene2D {@link Group}: that is the entire contract between the canvas and
 * its nodes. Subclasses are free to fill themselves with arbitrary actors by overriding {@link
 * #buildContent()}, and to replace the default look by overriding {@link #drawBackground(Batch,
 * float)}. Everything else - positioning, dragging, z ordering, clipping, selection - is handled by
 * the canvas.
 *
 * <p>The base implementation renders a rectangle border with the node id centered inside, which
 * makes a bare {@code CanvasNode} immediately usable as a placeholder.
 *
 * <p>Coordinates are <em>world</em> coordinates. The canvas applies pan and zoom on top, so node
 * coordinates and {@link #bounds()} are independent of the current view.
 *
 * <h2>Interaction hooks</h2>
 *
 * All hooks default to a no-op except {@link #onMove(float, float)}, which moves the node when
 * {@link #movable()} is true. Drag-over feedback and drop handling belong to the receiving node:
 * the canvas reports enter, over, exit and drop events, but does not decide how targets render
 * themselves or whether they accept a drop.
 *
 * <h2>Serialization</h2>
 *
 * Every node type must be identifiable and serializable so that server provided defaults can be
 * sent to the client and local changes can be persisted across closing and reopening the dialog.
 * Subclasses therefore override {@link #typeId()}, {@link #writeProps(NodeState.Props)} and {@link
 * #readProps(NodeState)}, and register a factory with {@link CanvasNodeType}.
 */
public class CanvasNode extends Group {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasNode.class);

  /** Type id used by plain, non specialized nodes. */
  public static final String TYPE_ID = "canvas.node";

  /** Prop key holding the node background color as an RGBA8888 hex string. */
  public static final String PROP_COLOR = "color";

  private final String id;

  private Color color = new Color(Color.WHITE);
  private int z;
  private boolean movable = true;
  private boolean selectable = true;
  private boolean deletable = true;
  private boolean sticky;
  private NodeOrigin origin = NodeOrigin.LOCAL;

  private CanvasArea canvas;
  private boolean selected;
  private boolean contentBuilt;
  private boolean layoutDirty = true;
  private float lastLayoutWidth = Float.NaN;
  private float lastLayoutHeight = Float.NaN;
  private Label defaultLabel;
  // Where the node is drawn while a move another player made glides, see CanvasArea#applyRemote.
  private final Glide glide = new Glide();

  /**
   * Creates a node with the given id and a default size of 120x60 world units.
   *
   * @param id unique id within a canvas; must not be null or blank
   */
  public CanvasNode(String id) {
    this(id, 120f, 60f);
  }

  /**
   * Creates a node with the given id and size.
   *
   * @param id unique id within a canvas; must not be null or blank
   * @param width the node width in world units
   * @param height the node height in world units
   */
  public CanvasNode(String id, float width, float height) {
    Objects.requireNonNull(id, "id");
    if (id.isBlank()) {
      throw new IllegalArgumentException("node id must not be blank");
    }
    this.id = id;
    setSize(width, height);
    setTransform(false);
  }

  /**
   * Returns the unique id of this node within its canvas.
   *
   * @return the node id
   */
  public String id() {
    return id;
  }

  /**
   * Returns the world x coordinate of this node.
   *
   * @return the x coordinate
   */
  public float x() {
    return getX();
  }

  /**
   * Returns the world y coordinate of this node.
   *
   * @return the y coordinate
   */
  public float y() {
    return getY();
  }

  /**
   * Moves this node to an absolute world position.
   *
   * @param newX the new x coordinate
   * @param newY the new y coordinate
   * @return this node for chaining
   */
  public CanvasNode position(float newX, float newY) {
    if (getX() != newX || getY() != newY) {
      setPosition(newX, newY);
      notifyStateChanged();
    }
    return this;
  }

  /**
   * Returns the render order of this node. Higher values are drawn in front.
   *
   * @return the z value
   */
  public int z() {
    return z;
  }

  /**
   * Sets the render order of this node and reorders it within its canvas.
   *
   * @param newZ the new z value; higher values are drawn in front
   * @return this node for chaining
   */
  public CanvasNode z(int newZ) {
    if (this.z == newZ) {
      return this;
    }
    this.z = newZ;
    if (canvas != null) {
      canvas.invalidateOrder();
    }
    notifyStateChanged();
    return this;
  }

  /**
   * Returns the node width in world units.
   *
   * @return the width
   */
  public float width() {
    return getWidth();
  }

  /**
   * Returns the node height in world units.
   *
   * @return the height
   */
  public float height() {
    return getHeight();
  }

  /**
   * Resizes this node.
   *
   * @param newWidth the new width in world units
   * @param newHeight the new height in world units
   * @return this node for chaining
   */
  public CanvasNode size(float newWidth, float newHeight) {
    if (getWidth() != newWidth || getHeight() != newHeight) {
      setSize(newWidth, newHeight);
      invalidateLayout();
      notifyStateChanged();
    }
    return this;
  }

  /**
   * Returns this node's background color.
   *
   * @return the color
   */
  public Color color() {
    return color;
  }

  /**
   * Sets this node's background color.
   *
   * @param value the new color; must not be null
   * @return this node for chaining
   */
  public CanvasNode color(Color value) {
    this.color = new Color(Objects.requireNonNull(value, "color"));
    notifyStateChanged();
    return this;
  }

  /**
   * Returns whether this node can be dragged by the player.
   *
   * @return true if the node is movable
   */
  public boolean movable() {
    return movable;
  }

  /**
   * Sets whether this node can be dragged by the player.
   *
   * @param value true to make the node movable
   * @return this node for chaining
   */
  public CanvasNode movable(boolean value) {
    this.movable = value;
    return this;
  }

  /**
   * Returns whether this node can be selected.
   *
   * @return true if the node is selectable
   */
  public boolean selectable() {
    return selectable;
  }

  /**
   * Sets whether this node can be selected.
   *
   * @param value true to make the node selectable
   * @return this node for chaining
   */
  public CanvasNode selectable(boolean value) {
    this.selectable = value;
    return this;
  }

  /**
   * Returns whether this node can be deleted by the player.
   *
   * @return true if the node is deletable
   */
  public boolean deletable() {
    return deletable;
  }

  /**
   * Sets whether this node can be deleted by the player.
   *
   * @param value true to make the node deletable
   * @return this node for chaining
   */
  public CanvasNode deletable(boolean value) {
    this.deletable = value;
    return this;
  }

  /**
   * Returns whether this node is pinned to the viewport.
   *
   * <p>A sticky node ignores pan and zoom: it always renders at the same size at the same place
   * inside the canvas viewport, which effectively makes it part of the canvas overlay. Its
   * position, size and bounds are therefore expressed in <em>area</em> coordinates instead of world
   * coordinates. Sticky nodes always render in front of the non sticky ones.
   *
   * @return true if the node is pinned to the viewport
   */
  public boolean sticky() {
    return sticky;
  }

  /**
   * Sets whether this node is pinned to the viewport.
   *
   * <p>Switching the flag while the node is on a canvas re-parents it and keeps the point it was
   * anchored to visually stable by converting its coordinates between world and area space.
   *
   * @param value true to pin the node to the viewport
   * @return this node for chaining
   */
  public CanvasNode sticky(boolean value) {
    if (this.sticky == value) {
      return this;
    }
    this.sticky = value;
    if (canvas != null) {
      canvas.stickyChanged(this);
    }
    notifyStateChanged();
    return this;
  }

  /**
   * Returns whether this node came from the server defaults or was created locally.
   *
   * @return the node origin
   */
  public NodeOrigin origin() {
    return origin;
  }

  /**
   * Sets the origin of this node.
   *
   * <p>This is managed by the framework; puzzle code normally does not call it.
   *
   * @param value the new origin; must not be null
   * @return this node for chaining
   */
  public CanvasNode origin(NodeOrigin value) {
    this.origin = Objects.requireNonNull(value, "origin");
    return this;
  }

  /**
   * Returns the canvas this node currently belongs to.
   *
   * @return the owning canvas, or null when the node is not on a canvas
   */
  public CanvasArea canvas() {
    return canvas;
  }

  /**
   * Returns whether this node is currently selected.
   *
   * @return true if selected
   */
  public boolean selected() {
    return selected;
  }

  /**
   * Returns the world space bounds of this node.
   *
   * @return a new rectangle describing the node bounds
   */
  public Rectangle bounds() {
    return new Rectangle(getX(), getY(), getWidth(), getHeight());
  }

  /**
   * Returns the world x coordinate of this node's center.
   *
   * @return the center x coordinate
   */
  public float centerX() {
    return getX() + getWidth() / 2f;
  }

  /**
   * Returns the world y coordinate of this node's center.
   *
   * @return the center y coordinate
   */
  public float centerY() {
    return getY() + getHeight() / 2f;
  }

  // ---------------------------------------------------------------- interaction hooks

  /**
   * Called when the node is clicked.
   *
   * <p>Default implementation does nothing.
   *
   * @param localX the click x coordinate relative to the node
   * @param localY the click y coordinate relative to the node
   * @param button the mouse button, see {@link com.badlogic.gdx.Input.Buttons}
   */
  public void onClick(float localX, float localY, int button) {}

  /**
   * Called while the node is dragged.
   *
   * <p>Default implementation moves the node by the given delta when {@link #movable()} is true and
   * does nothing otherwise.
   *
   * @param dx the movement along x in world units
   * @param dy the movement along y in world units
   */
  public void onMove(float dx, float dy) {
    if (movable) {
      position(getX() + dx, getY() + dy);
    }
  }

  /**
   * Called after the node has been added to a canvas.
   *
   * <p>Default implementation does nothing.
   *
   * @param area the canvas the node was added to
   */
  public void onAdd(CanvasArea area) {}

  /**
   * Called after the node has been removed from a canvas.
   *
   * <p>Default implementation does nothing.
   *
   * @param area the canvas the node was removed from
   */
  public void onRemove(CanvasArea area) {}

  /**
   * Called when a drag of this node ends.
   *
   * <p>Default implementation does nothing. This is the natural place to inspect {@link
   * CanvasArea#intersectsOther(CanvasNode)} and react to being dropped onto another node.
   *
   * @param worldX the world x coordinate the pointer was released at
   * @param worldY the world y coordinate the pointer was released at
   */
  public void onDrop(float worldX, float worldY) {}

  /**
   * Called when another node starts overlapping this node during a drag.
   *
   * <p>Default implementation does nothing.
   *
   * @param context information about the current drag
   */
  public void onDragEnter(CanvasDragContext context) {}

  /**
   * Called while another dragged node overlaps this node.
   *
   * <p>Default implementation does nothing.
   *
   * @param context information about the current drag
   */
  public void onDragOver(CanvasDragContext context) {}

  /**
   * Called when another dragged node stops overlapping this node.
   *
   * <p>Default implementation does nothing.
   *
   * @param context information about the current drag
   */
  public void onDragExit(CanvasDragContext context) {}

  /**
   * Called when the drag of this node ends without a drop, because another player holds the node or
   * one dragged with it, see {@link CanvasSync}. The node takes the state the server has right
   * after.
   *
   * <p>Default implementation does nothing; a node that looks different while dragged resets that.
   */
  public void onDragCancel() {}

  /**
   * Gives this node the opportunity to consume a node dropped onto it.
   *
   * <p>Default implementation rejects the drop. An accepting implementation is responsible for
   * applying the resulting state change, including removing or re-parenting the dragged node.
   *
   * @param context information about the completed drag
   * @return true if this node consumed the drop
   */
  public boolean onNodeDropped(CanvasDragContext context) {
    return false;
  }

  /**
   * Releases a node owned and rendered inside this node so the canvas can continue dragging it.
   *
   * <p>Default implementation returns {@code null}, indicating that this node does not own the
   * requested child. Implementations should re-add a successfully released node to their canvas at
   * the same visual position.
   *
   * @param node the nested node the player started dragging
   * @return the canvas-owned node to continue dragging, or null if it could not be released
   */
  public CanvasNode releaseOwnedNodeForDrag(CanvasNode node) {
    return null;
  }

  /**
   * Lets go of a node owned and rendered inside this node, without a gesture: the shared state of
   * the canvas has the node somewhere else. The caller puts it there.
   *
   * <p>Default implementation returns empty, indicating that this node does not own such a node.
   *
   * @param nodeId the id of the owned node
   * @return the released node in the size it had outside of this node, if this node owned it
   */
  public Optional<CanvasNode> releaseOwnedNode(String nodeId) {
    return Optional.empty();
  }

  /**
   * Called when the selection state of this node changes.
   *
   * <p>Default implementation does nothing; the selection outline itself is drawn by the canvas.
   *
   * @param isSelected the new selection state
   */
  public void onSelectionChanged(boolean isSelected) {}

  // ---------------------------------------------------------------- rendering

  /**
   * Builds the visual content of this node.
   *
   * <p>Called lazily before the node is drawn for the first time, so nodes can safely be
   * constructed on a headless server where no graphics context exists. The base implementation adds
   * a centered label showing the node id.
   */
  protected void buildContent() {
    defaultLabel = Scene2dElementFactory.createLabel(id, 16, Color.BLACK);
    defaultLabel.setAlignment(Align.center);
    addActor(defaultLabel);
  }

  /**
   * Discards and rebuilds the visual content of this node.
   *
   * <p>Use this after changing state that {@link #buildContent()} depends on.
   */
  protected void rebuildContent() {
    clearChildren();
    defaultLabel = null;
    contentBuilt = false;
    invalidateLayout();
  }

  /** Builds this node's content immediately when it has not been built yet. */
  protected final void ensureContentBuilt() {
    if (!contentBuilt) {
      contentBuilt = true;
      buildContent();
      invalidateLayout();
    }
  }

  /**
   * Returns whether this node's visual content has been built.
   *
   * @return true when the content has been built
   */
  protected final boolean isContentBuilt() {
    return contentBuilt;
  }

  /**
   * Draws the node background before its children.
   *
   * <p>The base implementation fills the node with its configured color and draws a black border.
   * Override with an empty body to render nothing but the child actors.
   *
   * @param batch the batch to draw with
   * @param parentAlpha the inherited alpha
   */
  protected void drawBackground(Batch batch, float parentAlpha) {
    CanvasGraphics.fill(batch, color, parentAlpha, getX(), getY(), getWidth(), getHeight());
    CanvasGraphics.outline(batch, BORDER, parentAlpha, getX(), getY(), getWidth(), getHeight(), 2f);
  }

  private static final Color BORDER = new Color(0f, 0f, 0f, 1f);
  private static final float HELD_ALPHA = 0.5f;

  @Override
  public void draw(Batch batch, float parentAlpha) {
    ensureContentBuilt();
    if (layoutDirty || lastLayoutWidth != getWidth() || lastLayoutHeight != getHeight()) {
      layoutDirty = false;
      lastLayoutWidth = getWidth();
      lastLayoutHeight = getHeight();
      layoutContent();
    }
    // A node another player drags shows faded.
    float alpha =
        canvas != null && canvas.heldByOthers(this) ? parentAlpha * HELD_ALPHA : parentAlpha;
    // A gliding node is drawn where the glide is, with its content; it is back at its position
    // exactly, to the bit, before anything else reads it.
    float x = getX();
    float y = getY();
    setPosition(x + glide.x(), y + glide.y());
    try {
      drawBackground(batch, alpha);
      super.draw(batch, alpha);
    } finally {
      setPosition(x, y);
    }
  }

  /**
   * Returns how this node is drawn behind a move another player made; called by the canvas only.
   *
   * @return the glide of this node
   */
  Glide glide() {
    return glide;
  }

  /**
   * Positions the child actors of this node.
   *
   * <p>Called before the node is drawn whenever its size changed or {@link #invalidateLayout()} was
   * called. The base implementation stretches the default id label across the whole node.
   */
  protected void layoutContent() {
    if (defaultLabel != null) {
      defaultLabel.setSize(getWidth(), getHeight());
      defaultLabel.setPosition(0f, 0f);
    }
  }

  /** Marks the child layout of this node as outdated. */
  protected void invalidateLayout() {
    layoutDirty = true;
  }

  // ---------------------------------------------------------------- serialization

  /**
   * Returns the stable type identifier of this node.
   *
   * <p>Must match the id the node type was registered with in {@link CanvasNodeType}.
   *
   * @return the type identifier
   */
  public String typeId() {
    return TYPE_ID;
  }

  /**
   * Captures the full state of this node.
   *
   * <p>The common fields are written by this method; type specific state is contributed by {@link
   * #writeProps(NodeState.Props)}.
   *
   * @return the serializable state of this node
   */
  public final NodeState toState() {
    NodeState.Props props = NodeState.propsBuilder();
    writeProps(props);
    props.put(PROP_COLOR, color.toString());
    return new NodeState(
        typeId(),
        id,
        origin,
        getX(),
        getY(),
        z,
        getWidth(),
        getHeight(),
        movable,
        deletable,
        sticky,
        false,
        props.build());
  }

  /**
   * Restores the state of this node.
   *
   * <p>Applies the common fields and then hands the state to the type-specific state reader. The
   * node id is not changed; states are always applied to the node they belong to.
   *
   * @param state the state to apply; must not be null
   */
  public final void applyState(NodeState state) {
    applyState(state, Map.of());
  }

  /**
   * Restores the state of this node, allowing container nodes to resolve prototypes from the
   * complete canvas definition.
   *
   * @param state the state to apply; must not be null
   * @param prototypesById callback-bearing prototypes indexed by node id; must not be null
   */
  public final void applyState(NodeState state, Map<String, CanvasNode> prototypesById) {
    Objects.requireNonNull(state, "state");
    Objects.requireNonNull(prototypesById, "prototypesById");
    // A node keeps its type; the server checked a state against the type it names.
    if (!typeId().equals(state.typeId())) {
      LOGGER.warn(
          "Node '{}' of type '{}' ignores a state of type '{}'", id(), typeId(), state.typeId());
      return;
    }
    setPosition(state.x(), state.y());
    setSize(state.width(), state.height());
    this.z = state.z();
    this.movable = state.movable();
    this.deletable = state.deletable();
    this.sticky = state.sticky();
    this.origin = state.origin();
    readColor(state);
    readProps(state, prototypesById);
    invalidateLayout();
    if (canvas != null) {
      canvas.invalidateOrder();
    }
  }

  /**
   * Writes type specific state.
   *
   * <p>Default implementation writes nothing.
   *
   * @param props the props builder to write to
   */
  protected void writeProps(NodeState.Props props) {}

  /**
   * Reads type specific state.
   *
   * <p>Default implementation reads nothing.
   *
   * @param state the state to read from
   */
  protected void readProps(NodeState state) {}

  /**
   * Reads type-specific state with access to callback-bearing prototypes from the complete canvas
   * definition.
   *
   * <p>The default implementation delegates to {@link #readProps(NodeState)} so existing node types
   * do not need to know about the prototype context.
   *
   * @param state the state to read
   * @param prototypesById callback-bearing prototypes indexed by node id
   */
  protected void readProps(NodeState state, Map<String, CanvasNode> prototypesById) {
    readProps(state);
  }

  private void readColor(NodeState state) {
    String hex = state.prop(PROP_COLOR, null);
    if (hex == null) {
      return;
    }
    try {
      this.color = Color.valueOf(hex);
    } catch (IllegalArgumentException ignored) {
      // Keep the default color when the stored value is invalid.
    }
  }

  // ---------------------------------------------------------------- framework internals

  /**
   * Notifies the owning canvas that persistent node state changed.
   *
   * <p>Subclasses should call this after mutating state that {@link #writeProps(NodeState.Props)}
   * writes, so the change is captured in the local overlay.
   */
  protected void notifyStateChanged() {
    if (canvas != null) {
      canvas.onNodeStateChanged(this);
    }
  }

  /**
   * Called when the canvas context of this node changes.
   *
   * <p>Container nodes can override this to propagate the context to nodes they own.
   *
   * @param area the new canvas context, or null when fully detached
   */
  protected void onCanvasChanged(CanvasArea area) {}

  /**
   * Returns the ids of the nodes this node owns in a state of it, like the nodes in its sockets. A
   * shared canvas sees by it which nodes another player put into this node.
   *
   * @param state a state of this node
   * @return the ids of the owned nodes; empty for ordinary nodes
   */
  protected Set<String> ownedIds(NodeState state) {
    return Set.of();
  }

  /**
   * Visits nodes owned by this node.
   *
   * <p>Container node types override this hook to expose their nested canvas nodes. Ordinary nodes
   * do not own any canvas nodes.
   *
   * @param visitor receives each owned node
   */
  protected void forEachOwnedNode(Consumer<CanvasNode> visitor) {
    Objects.requireNonNull(visitor, "visitor");
  }

  /**
   * Propagates a canvas context to a node owned by this node.
   *
   * @param node the owned node
   * @param area the canvas context, or null when detached
   */
  protected final void attachOwnedNode(CanvasNode node, CanvasArea area) {
    Objects.requireNonNull(node, "node");
    node.attach(area);
  }

  /**
   * Sets the owning canvas. Called by {@link CanvasArea} only.
   *
   * @param area the owning canvas, or null when removed
   */
  void attach(CanvasArea area) {
    // A node that comes or goes shows where it is.
    glide.stop();
    this.canvas = area;
    onCanvasChanged(area);
  }

  /**
   * Updates the selection flag and fires {@link #onSelectionChanged(boolean)} on change.
   *
   * @param value the new selection state
   */
  void setSelectedInternal(boolean value) {
    if (this.selected == value) {
      return;
    }
    this.selected = value;
    onSelectionChanged(value);
  }
}
