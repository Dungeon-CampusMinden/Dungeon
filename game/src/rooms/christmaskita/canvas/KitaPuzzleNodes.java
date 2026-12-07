package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.CARTON;
import static rooms.christmaskita.canvas.KitaArt.CARTON_STURDY;
import static rooms.christmaskita.canvas.KitaArt.GO;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.MEADOW;
import static rooms.christmaskita.canvas.KitaArt.MUTED;
import static rooms.christmaskita.canvas.KitaArt.PAGE;
import static rooms.christmaskita.canvas.KitaArt.PAPER;
import static rooms.christmaskita.canvas.KitaArt.RED;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;
import static rooms.christmaskita.canvas.KitaArt.STOP;
import static rooms.christmaskita.canvas.KitaArt.WATER;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * Canvas node types of the Christmas Kita puzzles: laying pieces into slots, a marble run, the
 * observation cards of a play scene and the pages of Fridolin's rhyme book.
 *
 * <p>Like {@link KitaCanvasNodes}, every node reads its content from its state and tells the server
 * only the outcome through {@link KitaCanvasNodes#EVENT_DONE}.
 */
public final class KitaPuzzleNodes {

  private KitaPuzzleNodes() {}

  /** Registers the node types; called by {@link KitaCanvasNodes#register()}. */
  static void register() {
    CanvasNodeType.register(SlotNode.TYPE, state -> new SlotNode(state.id()));
    CanvasNodeType.register(PieceNode.TYPE, state -> new PieceNode(state.id()));
    CanvasNodeType.register(ButtonNode.TYPE, state -> new ButtonNode(state.id()));
    CanvasNodeType.register(SledNode.TYPE, state -> new SledNode(state.id()));
    CanvasNodeType.register(ObservationNode.TYPE, state -> new ObservationNode(state.id()));
    CanvasNodeType.register(MarbleNode.TYPE, state -> new MarbleNode(state.id()));
    CanvasNodeType.register(LineNode.TYPE, state -> new LineNode(state.id()));
    CanvasNodeType.register(PageNode.TYPE, state -> new PageNode(state.id()));
  }

  private static void done(CanvasNode node) {
    if (node.canvas() != null) node.canvas().fireServerEvent(KitaCanvasNodes.EVENT_DONE);
  }

  /** A node with one wrapping label, drawn by the subclass. */
  private abstract static class LabeledNode extends CanvasNode {
    private Label label;

    LabeledNode(String id, float width, float height) {
      super(id, width, height);
    }

    abstract String text();

    int fontSize() {
      return 15;
    }

    Color fontColor() {
      return INK;
    }

    float padding() {
      return 8f;
    }

    /**
     * Space on the left kept free for a picture.
     *
     * @return inset in pixels
     */
    float leftInset() {
      return 0f;
    }

    @Override
    protected void buildContent() {
      label = KitaArt.label(text(), fontSize(), fontColor(), true);
      label.setWrap(true);
      label.setAlignment(Align.center);
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      if (label == null) return;
      float left = padding() + leftInset();
      label.setBounds(left, padding(), getWidth() - left - padding(), getHeight() - 2f * padding());
    }

    void refresh() {
      if (label != null) {
        label.setText(KitaCanvasNodes.local(text()));
        label.setColor(fontColor());
      }
    }
  }

  // ------------------------------------------------------------------ laying pieces into slots

  /**
   * A place a piece is laid into. It takes pieces of its kind, or, as a free cell of a building
   * field, any piece: a row of free cells is a river or a meadow where players build what they
   * like.
   */
  public static final class SlotNode extends LabeledNode {

    static final String TYPE = "kita.slot";

    private String kind = "";
    private String hint = "";
    private boolean free;
    private boolean water;
    private Color tint = SNOW_SHADE;
    private PieceNode piece;
    private boolean broken;

    SlotNode(String id) {
      super(id, 120f, 80f);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates a slot that takes one kind of piece.
     *
     * @param index index of the slot, also its id
     * @param kind kind of piece it takes
     * @param hint text in the empty slot
     * @param width width
     * @param height height
     * @param tint color of the empty slot
     * @return the slot
     */
    public static SlotNode of(
        int index, String kind, String hint, float width, float height, Color tint) {
      SlotNode slot = KitaCanvasNodes.fixed(new SlotNode("slot-" + index));
      slot.kind = kind;
      slot.hint = hint;
      slot.tint = tint;
      slot.size(width, height);
      slot.z(-300);
      return slot;
    }

    /**
     * Creates a free cell of a building field. It takes any piece and shows no text; a long piece
     * covers several cells of its row.
     *
     * @param index index of the cell, also its id
     * @param width width
     * @param height height
     * @param water whether the cell is water of a river or a patch of meadow
     * @return the cell
     */
    public static SlotNode cell(int index, float width, float height, boolean water) {
      SlotNode slot = of(index, "", "", width, height, water ? WATER : MEADOW);
      slot.free = true;
      slot.water = water;
      return slot;
    }

    boolean takes(PieceNode candidate) {
      return free || candidate.kind.equals(kind);
    }

    Optional<PieceNode> piece() {
      return Optional.ofNullable(piece);
    }

    @Override
    String text() {
      return piece == null ? hint : "";
    }

    @Override
    int fontSize() {
      return 13;
    }

    @Override
    Color fontColor() {
      return MUTED;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      if (water) {
        // Water of the river with a few light waves.
        KitaArt.fill(batch, tint, alpha, x, y, w, h);
        for (int i = 0; i < 3; i++) {
          float wy = y + h * (0.25f + i * 0.25f);
          for (float wx = x + 6f + (i % 2) * 14f; wx < x + w - 18f; wx += 30f) {
            KitaArt.fill(batch, SNOW, alpha * 0.45f, wx, wy, 12f, 2f);
          }
        }
      } else {
        KitaArt.fill(batch, tint, alpha * 0.55f, x, y, w, h);
      }
      // Free cells show no green frame: the field tells nothing about right or wrong.
      Color border = broken ? STOP : piece != null && !free ? GO : INK;
      float shown = broken || piece != null && !free ? 1f : free ? 0.25f : 0.5f;
      KitaArt.outline(batch, border, alpha * shown, x, y, w, h, 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("kind", kind);
      props.put("hint", hint);
      props.put("free", free);
      props.put("water", water);
      props.put("tint", tint.toString());
    }

    @Override
    protected void readProps(NodeState state) {
      kind = state.prop("kind", "");
      hint = state.prop("hint", "");
      free = state.boolProp("free", false);
      water = state.boolProp("water", false);
      tint = Color.valueOf(state.prop("tint", SNOW_SHADE.toString()));
      rebuildContent();
    }
  }

  /**
   * A piece players drag into a slot. A piece that fits snaps into the slot, one that does not
   * jumps back. Pieces stay movable, so a piece can be taken out again, e.g. to swap a weak box.
   *
   * <p>On a building field the piece snaps into free cells of one row, as many as it is long, and
   * stays where it is dropped outside the field.
   */
  public static final class PieceNode extends LabeledNode {

    static final String TYPE = "kita.piece";

    private String kind = "";
    private String label = "";
    private String icon = "";
    private Color color = CARD;
    private Color rib = CARD;
    private int length;
    private int strength;
    private String wrongText = "";
    private float homeX = Float.NaN;
    private float homeY;
    private SlotNode slot;

    PieceNode(String id) {
      super(id, 120f, 70f);
    }

    /**
     * Creates a piece.
     *
     * @param index index of the piece, also its id
     * @param kind kind of slot it belongs in, or a kind no slot takes for a distractor
     * @param label text on the piece
     * @param icon picture on the piece, or empty
     * @param color color of the piece
     * @param width width
     * @param height height
     * @return the piece
     */
    public static PieceNode of(
        int index, String kind, String label, String icon, Color color, float width, float height) {
      PieceNode piece = new PieceNode("piece-" + index);
      piece.kind = kind;
      piece.label = label;
      piece.icon = icon;
      piece.fill(color);
      piece.size(width, height);
      piece.selectable(true);
      piece.deletable(false);
      return piece;
    }

    /**
     * Creates a cardboard box of a bridge; sturdy boxes are darker.
     *
     * @param index index of the piece, also its id
     * @param sturdy whether it is a sturdy box
     * @param width width
     * @param height height
     * @return the piece, still without length and strength, see {@link #box(int, int)}
     */
    public static PieceNode carton(int index, boolean sturdy, float width, float height) {
      return of(index, "", "", "", sturdy ? CARTON_STURDY : CARTON, width, height);
    }

    // Corrugated cardboard shows darker ribs across the box.
    private void fill(Color newColor) {
      color = newColor;
      rib = newColor.cpy().mul(0.85f, 0.85f, 0.85f, 1f);
    }

    /**
     * Gives the piece a length in cells and a strength, like a box of a bridge. The board shows
     * neither; players find them by building and testing.
     *
     * @param newLength length in cells
     * @param newStrength load it carries
     * @return this piece
     */
    public PieceNode box(int newLength, int newStrength) {
      length = newLength;
      strength = newStrength;
      return this;
    }

    /**
     * Sets what the board says when the piece is dropped into a slot it does not fit.
     *
     * @param text message
     * @return this piece
     */
    public PieceNode wrongText(String text) {
      wrongText = text;
      return this;
    }

    int strength() {
      return strength;
    }

    @Override
    String text() {
      return label;
    }

    @Override
    int fontSize() {
      return 14;
    }

    @Override
    float padding() {
      return 8f;
    }

    @Override
    float leftInset() {
      return icon.isBlank() ? 0f : getHeight() - 8f;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onAdd(CanvasArea area) {
      if (Float.isNaN(homeX)) {
        homeX = x();
        homeY = y();
      }
    }

    @Override
    public void onMove(float dx, float dy) {
      super.onMove(dx, dy);
      if (slot != null) {
        for (SlotNode cell : KitaCanvasNodes.all(this, SlotNode.class)) {
          if (cell.piece != this) continue;
          cell.piece = null;
          cell.broken = false;
          cell.refresh();
        }
        slot = null;
      }
    }

    /** Takes the piece out of its slot and lays it back where it started. */
    void home() {
      onMove(0f, 0f);
      position(homeX, homeY);
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (canvas() == null) return;
      float cx = x() + getWidth() / 2f;
      float cy = y() + getHeight() / 2f;
      SlotNode target =
          KitaCanvasNodes.all(this, SlotNode.class).stream()
              .filter(candidate -> candidate.bounds().contains(cx, cy))
              .findFirst()
              .orElse(null);
      if (target == null) return;
      if (target.free) {
        build(target);
        return;
      }
      if (!target.takes(this) || target.piece != null) {
        KitaCanvasNodes.say(
            this,
            target.piece != null
                ? KitaText.text("canvas.occupied")
                : wrongText.isBlank() ? KitaText.text("canvas.wrong-place") : wrongText,
            Mood.BAD);
        position(homeX, homeY);
        return;
      }
      slot = target;
      target.piece = this;
      target.refresh();
      position(
          target.x() + (target.getWidth() - getWidth()) / 2f,
          target.y() + (target.getHeight() - getHeight()) / 2f);
      boolean full =
          KitaCanvasNodes.all(this, SlotNode.class).stream().allMatch(s -> s.piece != null);
      if (full) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.all-placed"), Mood.GOOD);
        done(this);
      } else {
        KitaCanvasNodes.say(this, KitaText.text("canvas.placed"), Mood.GOOD);
      }
    }

    // Lays the piece into the free cells of the target's row, starting at the cell under its left
    // end; the board says nothing about whether the build is good, the test shows that.
    private void build(SlotNode target) {
      List<SlotNode> row =
          KitaCanvasNodes.all(this, SlotNode.class).stream()
              .filter(cell -> cell.free && cell.y() == target.y())
              .sorted((a, b) -> Float.compare(a.x(), b.x()))
              .toList();
      int span = Math.max(1, length);
      float cellWidth = target.getWidth();
      int first =
          Math.round((x() - (cellWidth * span - getWidth()) / 2f - row.getFirst().x()) / cellWidth);
      first = Math.clamp(first, 0, Math.max(0, row.size() - span));
      List<SlotNode> cells = row.subList(first, Math.min(row.size(), first + span));
      if (cells.size() < span || cells.stream().anyMatch(cell -> cell.piece != null)) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.occupied"), Mood.BAD);
        position(homeX, homeY);
        return;
      }
      cells.forEach(cell -> cell.piece = this);
      slot = cells.getFirst();
      position(
          slot.x() + (cellWidth * span - getWidth()) / 2f,
          slot.y() + (slot.getHeight() - getHeight()) / 2f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      KitaArt.shadow(batch, alpha, x, y, w, h, selected() ? 7f : 3f);
      KitaArt.fill(batch, color, alpha, x, y, w, h);
      if (length > 0) {
        for (float rx = x + 6f; rx < x + w - 4f; rx += 10f) {
          KitaArt.fill(batch, rib, alpha, rx, y + 3f, 3f, h - 6f);
        }
      }
      if (!icon.isBlank()) {
        float size = h - 16f;
        KitaArt.image(batch, icon, alpha, x + 8f, y + 8f, size, size);
      }
      KitaArt.outline(batch, INK, alpha, x, y, w, h, 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("kind", kind);
      props.put("label", label);
      props.put("icon", icon);
      props.put("fill", color.toString());
      props.put("length", length);
      props.put("strength", strength);
      props.put("wrong", wrongText);
    }

    @Override
    protected void readProps(NodeState state) {
      kind = state.prop("kind", "");
      label = state.prop("label", "");
      icon = state.prop("icon", "");
      fill(Color.valueOf(state.prop("fill", CARD.toString())));
      length = state.intProp("length", 0);
      strength = state.intProp("strength", 0);
      wrongText = state.prop("wrong", "");
      rebuildContent();
    }
  }

  /** A button on the board. It tests a bridge, ends a free build or lets the marble roll. */
  public static final class ButtonNode extends LabeledNode {

    static final String TYPE = "kita.button";

    /** Tests the bridge against a load. */
    public static final String MODE_BRIDGE = "bridge";

    /** Lets the marble of the marble run roll. */
    public static final String MODE_MARBLE = "marble";

    /** Ends a free build once enough pieces lie on the field. */
    public static final String MODE_BUILT = "built";

    private String mode = MODE_BRIDGE;
    private String label = "";
    private int load;

    ButtonNode(String id) {
      super(id, 220f, 54f);
    }

    /**
     * Creates the button of the marble run.
     *
     * @param label text on the button
     * @return the button
     */
    public static ButtonNode of(String label) {
      return of(MODE_MARBLE, label, 0);
    }

    /**
     * Creates a button that tests a bridge or ends a free build.
     *
     * @param mode what it does, {@link #MODE_BRIDGE} or {@link #MODE_BUILT}
     * @param label text on the button
     * @param load load of the bridge test, or the pieces a free build needs before the button shows
     * @return the button
     */
    public static ButtonNode of(String mode, String label, int load) {
      ButtonNode button = KitaCanvasNodes.fixed(new ButtonNode("button"));
      button.mode = mode;
      button.label = label;
      button.load = load;
      return button;
    }

    @Override
    String text() {
      return label;
    }

    @Override
    int fontSize() {
      return 17;
    }

    @Override
    Color fontColor() {
      return SNOW;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    /**
     * Whether the button shows: the button of a free build waits for enough pieces on the field.
     *
     * @return whether it shows and takes presses
     */
    boolean shown() {
      return !mode.equals(MODE_BUILT) || built() >= load;
    }

    private long built() {
      return KitaCanvasNodes.all(this, SlotNode.class).stream()
          .map(cell -> cell.piece)
          .filter(piece -> piece != null)
          .distinct()
          .count();
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (canvas() != null) setVisible(shown());
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      // The canvas finds nodes under the mouse also while they are hidden.
      if (!shown()) return;
      switch (mode) {
        case MODE_MARBLE ->
            KitaCanvasNodes.all(this, MarbleNode.class).forEach(MarbleNode::release);
        case MODE_BUILT -> done(this);
        default -> testBridge();
      }
    }

    // The load rolls over the river from the left: a gap stops it, the first weak box breaks.
    private void testBridge() {
      List<SlotNode> river =
          KitaCanvasNodes.all(this, SlotNode.class).stream()
              .sorted((a, b) -> Float.compare(a.x(), b.x()))
              .toList();
      for (SlotNode cell : river) {
        if (cell.piece == null) {
          KitaCanvasNodes.say(this, KitaText.text("canvas.bridge-gap"), Mood.BAD);
          return;
        }
        if (cell.piece.strength() < load) {
          PieceNode weak = cell.piece;
          river.stream().filter(c -> c.piece == weak).forEach(c -> c.broken = true);
          KitaCanvasNodes.say(this, KitaText.text("canvas.bridge-broken"), Mood.BAD);
          return;
        }
      }
      KitaCanvasNodes.say(this, KitaText.text("canvas.bridge-holds"), Mood.GOOD);
      // The sled crosses the finished bridge before the board closes.
      KitaCanvasNodes.all(this, SledNode.class).stream()
          .findFirst()
          .ifPresentOrElse(sled -> sled.cross(river), () -> done(this));
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.shadow(batch, alpha, x, y, getWidth(), getHeight(), 4f);
      KitaArt.fill(batch, GO, alpha, x, y, getWidth(), getHeight());
      KitaArt.outline(batch, INK, alpha, x, y, getWidth(), getHeight(), 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("mode", mode);
      props.put("label", label);
      props.put("load", load);
    }

    @Override
    protected void readProps(NodeState state) {
      mode = state.prop("mode", MODE_BRIDGE);
      label = state.prop("label", "");
      load = state.intProp("load", 0);
      rebuildContent();
    }
  }

  /** The sled waiting on the bank, the load of the bridge; it crosses a bridge that holds. */
  public static final class SledNode extends CanvasNode {

    static final String TYPE = "kita.sled";
    private static final float PIXEL = 3f;
    private static final float SPEED = 260f;

    private float goal = Float.NaN;

    SledNode(String id) {
      super(id, KitaArt.spriteWidth(KitaArt.SLED, PIXEL), KitaArt.SLED.height() * PIXEL);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates the sled.
     *
     * @return the sled, above the boxes
     */
    public static SledNode of() {
      SledNode sled = KitaCanvasNodes.fixed(new SledNode("sled"));
      sled.z(100);
      return sled;
    }

    // Lets the sled ride over the river; the board closes once it reached the far bank.
    void cross(List<SlotNode> river) {
      SlotNode last = river.getLast();
      goal = last.x() + last.getWidth() + 10f;
      // Dragged boxes were raised above the sled; it rides on top of them.
      canvas().bringToFront(this);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (Float.isNaN(goal)) return;
      position(Math.min(goal, x() + SPEED * delta), y());
      if (x() >= goal) {
        goal = Float.NaN;
        done(this);
      }
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      // The sled shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      KitaArt.sprite(batch, KitaArt.SLED, alpha, getX(), getY(), PIXEL);
    }
  }

  // ------------------------------------------------------------------ observing a play scene

  /** Something to observe in a play scene; clicking it shows what one sees there. */
  public static final class ObservationNode extends LabeledNode {

    static final String TYPE = "kita.observation";

    private String title = "";
    private String text = "";
    private String icon = "";
    private boolean seen;

    ObservationNode(String id) {
      super(id, 230f, 210f);
    }

    /**
     * Creates an observation card.
     *
     * @param index index of the card, also its id
     * @param title what is observed, e.g. a child's name
     * @param text what one sees
     * @param icon picture on the card
     * @return the card
     */
    public static ObservationNode of(int index, String title, String text, String icon) {
      ObservationNode card = KitaCanvasNodes.fixed(new ObservationNode("observation-" + index));
      card.title = title;
      card.text = text;
      card.icon = icon;
      return card;
    }

    /**
     * Marks the card as looked at, e.g. when the scene opens again after a repair.
     *
     * @param newSeen whether the card was looked at
     * @return this card
     */
    public ObservationNode seen(boolean newSeen) {
      seen = newSeen;
      return this;
    }

    boolean seen() {
      return seen;
    }

    @Override
    String text() {
      return title;
    }

    @Override
    int fontSize() {
      return 17;
    }

    @Override
    protected void layoutContent() {
      super.layoutContent();
      if (getChildren().size > 0) {
        getChildren().first().setBounds(8f, 8f, getWidth() - 16f, 40f);
      }
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      seen = true;
      KitaCanvasNodes.say(this, title + ": " + text, Mood.NEUTRAL);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      KitaArt.panel(batch, CARD, alpha, x, y, w, h);
      KitaArt.fill(
          batch,
          seen ? Color.valueOf("e3f4e7ff") : Color.valueOf("fdf2d0ff"),
          alpha,
          x + 2f,
          y + 2f,
          w - 4f,
          46f);
      KitaArt.disc(batch, SNOW_SHADE, alpha * 0.6f, x + w / 2f, y + h / 2f + 22f, 60f);
      KitaArt.image(batch, icon, alpha, x + w / 2f - 52f, y + h / 2f - 30f, 104f, 104f);
      if (seen) KitaArt.sprite(batch, KitaArt.STAR, alpha, x + w - 30f, y + h - 28f, 2f);
      else KitaArt.disc(batch, GOLD, alpha, x + w - 22f, y + h - 20f, 8f);
      KitaArt.outline(batch, seen ? GO : INK, alpha, x, y, w, h, seen ? 3f : 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("title", title);
      props.put("text", text);
      props.put("icon", icon);
      props.put("seen", seen);
    }

    @Override
    protected void readProps(NodeState state) {
      title = state.prop("title", "");
      text = state.prop("text", "");
      icon = state.prop("icon", "");
      seen = state.boolProp("seen", false);
      rebuildContent();
    }
  }

  // ------------------------------------------------------------------ the marble run

  /**
   * A marble run on a grid. Clicking a light tile turns it by a quarter; the button lets the marble
   * roll from the left along the open sides of the tiles. It has to reach the star.
   *
   * <p>A level is a path from the start: R, D and U move right, down and up. The tiles on the path
   * are straights and curves turned away from their solution; the other tiles are snow or loose
   * tiles that lead nowhere.
   */
  public static final class MarbleNode extends CanvasNode {

    static final String TYPE = "kita.marble";
    private static final float CELL = 76f;
    // Open sides as bits: 1 = right, 2 = down, 4 = left, 8 = up.
    private static final int RIGHT = 1;
    private static final int DOWN = 2;
    private static final int LEFT = 4;
    private static final int UP = 8;
    private static final float SPEED = 3.5f;

    private String path = "RR";
    private int columns = 4;
    private int rows = 3;
    private int startRow;
    private long seed;
    // Per cell: base openings (0 = snow) and the number of quarter turns.
    private int[] base = new int[0];
    private int[] turns = new int[0];
    private int goal;
    private List<int[]> route = new ArrayList<>();
    private float rolled = -1f;
    private boolean finished;

    MarbleNode(String id) {
      super(id, 400f, 300f);
    }

    /**
     * Creates a marble run.
     *
     * @param path moves from the start, e.g. "RRDDR"
     * @param columns grid columns
     * @param rows grid rows
     * @param startRow row the marble enters from the left
     * @param seed seed of the scrambled tiles
     * @return the marble run
     */
    public static MarbleNode of(String path, int columns, int rows, int startRow, long seed) {
      MarbleNode marble = KitaCanvasNodes.fixed(new MarbleNode("marble"));
      marble.path = path;
      marble.columns = columns;
      marble.rows = rows;
      marble.startRow = startRow;
      marble.seed = seed;
      marble.build();
      return marble;
    }

    private static int rotate(int openings, int quarters) {
      int result = openings;
      for (int i = 0; i < Math.floorMod(quarters, 4); i++) {
        result = ((result << 1) | (result >> 3)) & 15;
      }
      return result;
    }

    private static int opposite(int side) {
      return rotate(side, 2);
    }

    private static int side(char move) {
      return switch (move) {
        case 'D' -> DOWN;
        case 'U' -> UP;
        default -> RIGHT;
      };
    }

    private void build() {
      size(columns * CELL, rows * CELL);
      base = new int[columns * rows];
      turns = new int[columns * rows];
      Random random = new Random(seed);
      int column = 0;
      int row = startRow;
      int in = LEFT;
      boolean[] onPath = new boolean[base.length];
      for (int i = 0; i <= path.length(); i++) {
        int index = row * columns + column;
        int out = i < path.length() ? side(path.charAt(i)) : RIGHT;
        int solved = in | out;
        // Every tile is a straight (left-right) or a curve (left-down) turned into place.
        boolean straight = solved == (LEFT | RIGHT) || solved == (UP | DOWN);
        int shape = straight ? LEFT | RIGHT : LEFT | DOWN;
        int quarters = 0;
        while (rotate(shape, quarters) != solved) quarters++;
        base[index] = shape;
        turns[index] = i == path.length() ? quarters : quarters + 1 + random.nextInt(3);
        onPath[index] = true;
        goal = index;
        if (i == path.length()) break;
        char move = path.charAt(i);
        if (move == 'R') column++;
        else if (move == 'D') row++;
        else row--;
        in = opposite(out);
      }
      // The goal tile is fixed; it only marks where the star is.
      for (int index = 0; index < base.length; index++) {
        if (onPath[index]) continue;
        base[index] =
            random.nextInt(3) == 0 ? 0 : (random.nextBoolean() ? LEFT | RIGHT : LEFT | DOWN);
        turns[index] = random.nextInt(4);
      }
    }

    private int openings(int index) {
      return rotate(base[index], turns[index]);
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (rolled >= 0f || finished) return;
      int column = (int) (localX / CELL);
      int row = rows - 1 - (int) (localY / CELL);
      if (column < 0 || column >= columns || row < 0 || row >= rows) return;
      int index = row * columns + column;
      if (base[index] == 0 || index == goal) return;
      turns[index] = (turns[index] + 1) % 4;
    }

    /** Lets the marble roll and works out how far it gets. */
    void release() {
      if (rolled >= 0f || finished) return;
      route = new ArrayList<>();
      int column = 0;
      int row = startRow;
      int from = LEFT;
      // Curves can form a loop; the marble stops after it passed every tile twice.
      for (int steps = 0; steps < 2 * columns * rows; steps++) {
        if (column < 0 || column >= columns || row < 0 || row >= rows) break;
        int index = row * columns + column;
        int open = openings(index);
        if ((open & from) == 0) break;
        route.add(new int[] {column, row});
        if (index == goal) break;
        int out = open & ~from;
        if (out == RIGHT) column++;
        else if (out == LEFT) column--;
        else if (out == DOWN) row++;
        else row--;
        from = opposite(out);
      }
      rolled = 0f;
      KitaCanvasNodes.say(this, KitaText.text("canvas.marble-rolling"), Mood.NEUTRAL);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (rolled < 0f || finished) return;
      rolled += delta * SPEED;
      if (rolled < route.size()) return;
      boolean reached =
          !route.isEmpty() && route.getLast()[1] * columns + route.getLast()[0] == goal;
      if (reached) {
        finished = true;
        KitaCanvasNodes.say(this, KitaText.text("canvas.marble-hit"), Mood.GOOD);
        done(this);
      } else {
        rolled = -1f;
        KitaCanvasNodes.say(this, KitaText.text("canvas.marble-stuck"), Mood.BAD);
      }
    }

    @Override
    protected void buildContent() {
      // The marble run shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.shadow(batch, alpha, x, y, getWidth(), getHeight(), 6f);
      KitaArt.fill(batch, WOOD_DARK, alpha, x - 8f, y - 8f, getWidth() + 16f, getHeight() + 16f);
      for (int row = 0; row < rows; row++) {
        for (int column = 0; column < columns; column++) {
          int index = row * columns + column;
          float cx = x + column * CELL;
          float cy = y + (rows - 1 - row) * CELL;
          if (base[index] == 0) {
            KitaArt.fill(batch, SNOW, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f);
            KitaArt.disc(batch, SNOW_SHADE, alpha, cx + CELL / 2f, cy + CELL / 2f, 18f);
            continue;
          }
          KitaArt.fill(batch, WOOD, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f);
          drawChannel(batch, alpha, cx, cy, openings(index));
          if (index == goal) {
            float starWidth = KitaArt.spriteWidth(KitaArt.STAR, 4f);
            KitaArt.sprite(batch, KitaArt.STAR, alpha, cx + (CELL - starWidth) / 2f, cy + 22f, 4f);
          }
        }
      }
      // The entry on the left.
      float entryY = y + (rows - 1 - startRow) * CELL + CELL / 2f;
      KitaArt.fill(batch, CARD, alpha, x - 30f, entryY - 9f, 30f, 18f);
      float ballX;
      float ballY;
      if (rolled >= 0f && !route.isEmpty()) {
        int step = Math.min(route.size() - 1, (int) rolled);
        int[] cell = route.get(step);
        ballX = x + cell[0] * CELL + CELL / 2f;
        ballY = y + (rows - 1 - cell[1]) * CELL + CELL / 2f;
      } else if (finished && !route.isEmpty()) {
        int[] cell = route.getLast();
        ballX = x + cell[0] * CELL + CELL / 2f;
        ballY = y + (rows - 1 - cell[1]) * CELL + CELL / 2f;
      } else {
        ballX = x - 16f;
        ballY = entryY;
      }
      KitaArt.disc(batch, Color.BLACK, alpha * 0.3f, ballX + 3f, ballY - 3f, 12f);
      KitaArt.disc(batch, RED, alpha, ballX, ballY, 12f);
      KitaArt.disc(batch, SNOW, alpha * 0.7f, ballX - 4f, ballY + 4f, 4f);
    }

    private void drawChannel(Batch batch, float alpha, float cx, float cy, int open) {
      float mid = CELL / 2f;
      float half = 11f;
      Color channel = Color.valueOf("e8d3a8ff");
      KitaArt.fill(batch, channel, alpha, cx + mid - half, cy + mid - half, 2f * half, 2f * half);
      if ((open & RIGHT) != 0)
        KitaArt.fill(batch, channel, alpha, cx + mid, cy + mid - half, mid, 2f * half);
      if ((open & LEFT) != 0)
        KitaArt.fill(batch, channel, alpha, cx, cy + mid - half, mid, 2f * half);
      if ((open & UP) != 0)
        KitaArt.fill(batch, channel, alpha, cx + mid - half, cy + mid, 2f * half, mid);
      if ((open & DOWN) != 0)
        KitaArt.fill(batch, channel, alpha, cx + mid - half, cy, 2f * half, mid);
      KitaArt.outline(batch, WOOD_DARK, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f, 1f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("path", path);
      props.put("columns", columns);
      props.put("rows", rows);
      props.put("startRow", startRow);
      props.put("seed", String.valueOf(seed));
    }

    @Override
    protected void readProps(NodeState state) {
      path = state.prop("path", "RR");
      columns = state.intProp("columns", 4);
      rows = state.intProp("rows", 3);
      startRow = state.intProp("startRow", 0);
      seed = Long.parseLong(state.prop("seed", "0"));
      build();
    }
  }

  // ------------------------------------------------------------------ Fridolin's rhyme book

  /** A line of one of Fridolin's rhymes, found somewhere in the Kita. */
  public static final class LineNode extends LabeledNode {

    static final String TYPE = "kita.line";

    private int rhyme;
    private String text = "";
    private float homeX = Float.NaN;
    private float homeY;

    LineNode(String id) {
      super(id, 360f, 56f);
    }

    /**
     * Creates a line.
     *
     * @param index index of the line, also its id
     * @param rhyme rhyme the line belongs to
     * @param text text of the line
     * @return the line
     */
    public static LineNode of(int index, int rhyme, String text) {
      LineNode line = new LineNode("line-" + index);
      line.rhyme = rhyme;
      line.text = text;
      line.selectable(true);
      line.deletable(false);
      return line;
    }

    @Override
    String text() {
      return text;
    }

    @Override
    int fontSize() {
      return 14;
    }

    @Override
    float padding() {
      return 6f;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onAdd(CanvasArea area) {
      if (Float.isNaN(homeX)) {
        homeX = x();
        homeY = y();
      }
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (canvas() == null) return;
      float cx = x() + getWidth() / 2f;
      float cy = y() + getHeight() / 2f;
      PageNode page =
          KitaCanvasNodes.all(this, PageNode.class).stream()
              .filter(candidate -> candidate.bounds().contains(cx, cy))
              .findFirst()
              .orElse(null);
      if (page == null) return;
      if (page.lines.size() >= 2) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.page-full"), Mood.BAD);
        position(homeX, homeY);
        return;
      }
      if (!page.lines.isEmpty() && page.lines.getFirst().rhyme != rhyme) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.no-rhyme"), Mood.BAD);
        position(homeX, homeY);
        return;
      }
      page.lines.add(this);
      movable(false);
      selectable(false);
      float top = page.y() + page.getHeight() - getHeight() - 10f;
      position(
          page.x() + (page.getWidth() - getWidth()) / 2f,
          top - (page.lines.size() - 1) * (getHeight() + 8f));
      boolean complete =
          KitaCanvasNodes.all(this, PageNode.class).stream().allMatch(p -> p.lines.size() == 2);
      if (complete) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.rhymes-done"), Mood.GOOD);
        done(this);
      } else {
        KitaCanvasNodes.say(
            this,
            KitaText.text(page.lines.size() == 2 ? "canvas.rhyme-whole" : "canvas.rhyme-next"),
            Mood.GOOD);
      }
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.shadow(batch, alpha, x, y, getWidth(), getHeight(), selected() ? 7f : 3f);
      KitaArt.fill(batch, PAPER, alpha, x, y, getWidth(), getHeight());
      KitaArt.fill(batch, RED, alpha, x, y, 6f, getHeight());
      KitaArt.outline(batch, INK, alpha * 0.7f, x, y, getWidth(), getHeight(), 1f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("rhyme", rhyme);
      props.put("text", text);
    }

    @Override
    protected void readProps(NodeState state) {
      rhyme = state.intProp("rhyme", 0);
      text = state.prop("text", "");
      rebuildContent();
    }
  }

  /** A page of the rhyme book that takes two lines rhyming with each other. */
  public static final class PageNode extends CanvasNode {

    static final String TYPE = "kita.page";

    private final List<LineNode> lines = new ArrayList<>();
    private boolean complete;

    PageNode(String id) {
      super(id, 400f, 160f);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates a page.
     *
     * @param index index of the page, also its id
     * @param complete whether the rhyme was put together before
     * @return the page
     */
    public static PageNode of(int index, boolean complete) {
      PageNode page = KitaCanvasNodes.fixed(new PageNode("page-" + index));
      page.complete = complete;
      page.z(-300);
      return page;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      // A page shows its lines as nodes.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      boolean full = complete || lines.size() == 2;
      KitaArt.panel(batch, PAGE, alpha, x, y, w, h);
      for (float line = y + 30f; line < y + h - 10f; line += 30f) {
        KitaArt.fill(batch, SNOW_SHADE, alpha * 0.6f, x + 14f, line, w - 28f, 1f);
      }
      // Bottom right, where a page high enough leaves room below the second line.
      if (full) KitaArt.sprite(batch, KitaArt.STAR, alpha, x + w - 34f, y + 6f, 3f);
      KitaArt.outline(batch, full ? GO : INK, alpha, x, y, w, h, full ? 3f : 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("complete", complete);
    }

    @Override
    protected void readProps(NodeState state) {
      complete = state.boolProp("complete", false);
    }
  }
}
