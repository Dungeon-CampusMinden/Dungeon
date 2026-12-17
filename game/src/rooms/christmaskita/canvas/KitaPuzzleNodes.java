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

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.List;
import java.util.Optional;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * Canvas node types of the Christmas Kita puzzles: laying pieces into slots, the buttons of the
 * workshop, the observation cards of a play scene and the pages of Fridolin's rhyme book. The
 * marble run itself is {@link MarbleNode}.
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

  // ------------------------------------------------------------------ Fridolin's rhyme book

  /** A line of one of Fridolin's rhymes, found somewhere in the Kita. */
  public static final class LineNode extends LabeledNode {

    static final String TYPE = "kita.line";

    private int index;
    private int rhyme;
    private String text = "";
    private float homeX = Float.NaN;
    private float homeY;
    // Page the line lies on; only the client that lays the lines knows it.
    private PageNode page;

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
      line.index = index;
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
    public void onMove(float dx, float dy) {
      super.onMove(dx, dy);
      // Taking a line off its page frees its place there.
      if (page != null) {
        page.remove(this);
        page = null;
      }
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (canvas() == null) return;
      float cx = x() + getWidth() / 2f;
      float cy = y() + getHeight() / 2f;
      PageNode target =
          KitaCanvasNodes.all(this, PageNode.class).stream()
              .filter(candidate -> candidate.bounds().contains(cx, cy))
              .findFirst()
              .orElse(null);
      if (target == null) return;
      int place = target.freePlace();
      if (place < 0) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.page-full"), Mood.BAD);
        position(homeX, homeY);
        return;
      }
      target.lines[place] = this;
      page = target;
      float top = target.y() + target.getHeight() - getHeight() - 10f;
      position(
          target.x() + (target.getWidth() - getWidth()) / 2f, top - place * (getHeight() + 8f));
      check();
    }

    // Once every page holds two lines, tells whether they rhyme; the server checks the
    // arrangement again before it counts the book as done. A wrong book says not which page.
    private void check() {
      List<PageNode> pages = KitaCanvasNodes.all(this, PageNode.class);
      if (!pages.stream().allMatch(PageNode::full)) {
        if (page.freePlace() >= 0) {
          KitaCanvasNodes.say(this, KitaText.text("canvas.rhyme-next"), Mood.GOOD);
        }
        return;
      }
      if (!pages.stream().allMatch(PageNode::rhymes)) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.rhymes-wrong"), Mood.BAD);
        return;
      }
      List<LineNode> lines = KitaCanvasNodes.all(this, LineNode.class);
      int[] placed = new int[lines.size()];
      for (LineNode line : lines) {
        placed[line.index] = pages.indexOf(line.page);
        line.movable(false);
        line.selectable(false);
      }
      pages.forEach(p -> p.complete = true);
      KitaCanvasNodes.say(this, KitaText.text("canvas.rhymes-done"), Mood.GOOD);
      canvas()
          .fireServerEvent(KitaCanvasNodes.EVENT_DONE, new DialogResponseMessage.IntList(placed));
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
      props.put("index", index);
      props.put("rhyme", rhyme);
      props.put("text", text);
    }

    @Override
    protected void readProps(NodeState state) {
      index = state.intProp("index", 0);
      rhyme = state.intProp("rhyme", 0);
      text = state.prop("text", "");
      rebuildContent();
    }
  }

  /**
   * A page of the rhyme book with two places for lines. Any line fits on any page; the book is done
   * once every page holds two lines that rhyme with each other.
   */
  public static final class PageNode extends CanvasNode {

    static final String TYPE = "kita.page";

    private final LineNode[] lines = new LineNode[2];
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

    // Index of the first free place, or -1 if the page is full.
    private int freePlace() {
      for (int place = 0; place < lines.length; place++) {
        if (lines[place] == null) return place;
      }
      return -1;
    }

    private boolean full() {
      return freePlace() < 0;
    }

    private boolean rhymes() {
      return full() && lines[0].rhyme == lines[1].rhyme;
    }

    private void remove(LineNode line) {
      for (int place = 0; place < lines.length; place++) {
        if (lines[place] == line) lines[place] = null;
      }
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
      // Only a solved book marks its pages, so a full page tells nothing about its rhyme.
      KitaArt.panel(batch, PAGE, alpha, x, y, w, h);
      for (float line = y + 30f; line < y + h - 10f; line += 30f) {
        KitaArt.fill(batch, SNOW_SHADE, alpha * 0.6f, x + 14f, line, w - 28f, 1f);
      }
      // Bottom right, where a page high enough leaves room below the second line.
      if (complete) KitaArt.sprite(batch, KitaArt.STAR, alpha, x + w - 34f, y + 6f, 3f);
      KitaArt.outline(batch, complete ? GO : INK, alpha, x, y, w, h, complete ? 3f : 2f);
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
