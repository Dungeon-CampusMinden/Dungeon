package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.RED;
import static rooms.christmaskita.canvas.KitaArt.RED_DARK;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * Canvas node types of the minigames that follow an item put back at its station: rolling the die
 * at the board game table, the children dressing up at the clothes rack (with the pieces and slots
 * of {@link KitaPuzzleNodes}) and setting the photo in the picture frame right.
 *
 * <p>Like {@link KitaCanvasNodes}, every node reads its content from its state and tells the server
 * only the outcome through {@link KitaCanvasNodes#EVENT_DONE}.
 */
public final class KitaStationNodes {

  /** Number of rolls of the die until the pawn reaches the goal. */
  public static final int ROLLS = 3;

  /** Highest number of fields of the board game: the start and three rolls of six. */
  public static final int MAX_FIELDS = ROLLS * 6 + 1;

  /** Number of tiles the photo is cut into, two by two. */
  public static final int TILES = 4;

  /** Highest number of children to dress up. */
  public static final int FIGURES = 3;

  private KitaStationNodes() {}

  /** Registers the node types; called by {@link KitaCanvasNodes#register()}. */
  static void register() {
    CanvasNodeType.register(DieNode.TYPE, state -> new DieNode(state.id()));
    CanvasNodeType.register(FieldNode.TYPE, state -> new FieldNode(state.id()));
    CanvasNodeType.register(FigureNode.TYPE, state -> new FigureNode(state.id()));
    CanvasNodeType.register(TileNode.TYPE, state -> new TileNode(state.id()));
  }

  // Prototypes of the nodes each board may contain, so a client can build them from the state.
  static List<CanvasNode> dice(List<CanvasNode> nodes) {
    nodes.add(new DieNode("die"));
    for (int index = 0; index < MAX_FIELDS; index++) nodes.add(new FieldNode("field-" + index));
    return nodes;
  }

  static List<CanvasNode> dress(List<CanvasNode> nodes) {
    for (int index = 0; index < FIGURES; index++) {
      nodes.add(new FigureNode("figure-" + index));
      nodes.add(new KitaPuzzleNodes.SlotNode("slot-" + index));
      nodes.add(new KitaPuzzleNodes.PieceNode("piece-" + index));
    }
    return nodes;
  }

  static List<CanvasNode> photo(List<CanvasNode> nodes) {
    for (int index = 0; index < TILES; index++) nodes.add(new TileNode("tile-" + index));
    return nodes;
  }

  private static void done(CanvasNode node) {
    if (node.canvas() != null) node.canvas().fireServerEvent(KitaCanvasNodes.EVENT_DONE);
  }

  private static Label centered(int size) {
    Label label = KitaArt.label("", size, INK, true);
    label.setWrap(true);
    label.setAlignment(Align.center);
    return label;
  }

  /**
   * A node the keyboard frame of {@link KitaKeysNode} presses, like a click with the mouse.
   *
   * <p>The photo tiles answer a press differently from a click: the first press picks a tile, a
   * second one turns it or swaps it with the picked one.
   */
  interface Pressable {

    /**
     * Returns whether a press would do something now.
     *
     * @return true if the frame may mark the node
     */
    boolean pressable();

    /** Acts as if the node was pressed. */
    void press();
  }

  // ------------------------------------------------------------------ rolling the die

  /**
   * Returns the rolls of one game: values from two to six, so the board stays short.
   *
   * @param seed seed of the game
   * @return {@link #ROLLS} values
   */
  public static int[] rolls(long seed) {
    Random random = new Random(seed);
    int[] rolls = new int[ROLLS];
    for (int i = 0; i < ROLLS; i++) rolls[i] = 2 + random.nextInt(5);
    return rolls;
  }

  /**
   * Returns the number of fields of a board: the start and one field per point rolled, so the last
   * roll ends on the goal.
   *
   * @param rolls rolls of the game
   * @return number of fields
   */
  public static int fields(int[] rolls) {
    return Arrays.stream(rolls).sum() + 1;
  }

  /**
   * The die of the board game. Clicking it rolls the next of its given values; the pawn then moves
   * exactly that many fields when players click the field it lands on. The pawn stands on a field
   * of the die, and the fields ask the die where it is.
   */
  public static final class DieNode extends CanvasNode implements Pressable {

    static final String TYPE = "kita.die";
    private static final float SIZE = 120f;
    // Pips of the faces on a 3x3 grid, read row by row from the top.
    private static final String[] FACES = {
      "", "....o....", "o.......o", "o...o...o", "o.o...o.o", "o.o.o.o.o", "o.oo.oo.o"
    };

    private int[] rolls = new int[0];
    private int next;
    private int value;
    private boolean pending;
    private int pawn;

    DieNode(String id) {
      super(id, SIZE, SIZE);
    }

    /**
     * Creates the die.
     *
     * @param rolls values it shows, one per roll, see {@link KitaStationNodes#rolls(long)}
     * @return the die
     */
    public static DieNode of(int[] rolls) {
      DieNode die = KitaCanvasNodes.fixed(new DieNode("die"));
      die.rolls = rolls.clone();
      return die;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    int pawn() {
      return pawn;
    }

    boolean rolled() {
      return pending;
    }

    private boolean finished() {
      return next >= rolls.length;
    }

    @Override
    public boolean pressable() {
      return !pending && !finished();
    }

    @Override
    public void press() {
      onClick(0f, 0f, 0);
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (finished()) return;
      if (pending) {
        KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-move", value), Mood.NEUTRAL);
        return;
      }
      value = rolls[next];
      pending = true;
      KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-rolled", value), Mood.NEUTRAL);
    }

    void move(int field) {
      if (!pending) {
        if (!finished()) {
          KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-first"), Mood.NEUTRAL);
        }
        return;
      }
      if (field != pawn + value) {
        // A wrong field costs nothing: the pawn stays and players count again.
        KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-wrong", value), Mood.BAD);
        return;
      }
      pawn = field;
      pending = false;
      next++;
      if (finished()) {
        KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-goal"), Mood.GOOD);
        done(this);
      } else {
        KitaCanvasNodes.say(this, KitaText.text("ablagespiele.dice-moved"), Mood.GOOD);
      }
    }

    @Override
    protected void buildContent() {
      // The die shows its pips only.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.shadow(batch, alpha, x, y, SIZE, SIZE, pressable() ? 7f : 3f);
      KitaArt.fill(batch, SNOW, alpha, x, y, SIZE, SIZE);
      KitaArt.outline(batch, pressable() ? GOLD : INK, alpha, x, y, SIZE, SIZE, 3f);
      if (value == 0) {
        // Before the first roll the die shows a question mark of pips.
        for (int i = 0; i < 3; i++)
          KitaArt.disc(batch, INK, alpha * 0.3f, x + 36f + i * 24f, y + 60f, 7f);
        return;
      }
      String face = FACES[value];
      float cell = SIZE / 4f;
      for (int i = 0; i < face.length(); i++) {
        if (face.charAt(i) != 'o') continue;
        float cx = x + cell * (1 + i % 3);
        float cy = y + SIZE - cell * (1 + i / 3);
        KitaArt.disc(batch, INK, alpha, cx, cy, 10f);
      }
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("rolls", String.join(",", Arrays.stream(rolls).mapToObj(String::valueOf).toList()));
    }

    @Override
    protected void readProps(NodeState state) {
      String text = state.prop("rolls", "");
      rolls =
          text.isEmpty()
              ? new int[0]
              : Arrays.stream(text.split(",")).mapToInt(Integer::parseInt).toArray();
      next = 0;
      value = 0;
      pending = false;
      pawn = 0;
      rebuildContent();
    }
  }

  /**
   * A field of the board game. Clicking it moves the pawn there if the die says so; the first field
   * is the start, the last one the goal.
   */
  public static final class FieldNode extends CanvasNode implements Pressable {

    static final String TYPE = "kita.field";
    private static final float SIZE = 70f;

    private int index;
    private boolean goal;
    private Label label;

    FieldNode(String id) {
      super(id, SIZE, SIZE);
    }

    /**
     * Creates a field.
     *
     * @param index place of the field on the path, also its id; 0 is the start
     * @param goal whether it is the last field
     * @return the field
     */
    public static FieldNode of(int index, boolean goal) {
      FieldNode field = KitaCanvasNodes.fixed(new FieldNode("field-" + index));
      field.index = index;
      field.goal = goal;
      return field;
    }

    private Optional<DieNode> die() {
      return KitaCanvasNodes.all(this, DieNode.class).stream().findFirst();
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public boolean pressable() {
      return die().map(DieNode::rolled).orElse(false);
    }

    @Override
    public void press() {
      onClick(0f, 0f, 0);
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      die().ifPresent(die -> die.move(index));
    }

    @Override
    protected void buildContent() {
      label = centered(13);
      if (index == 0) label.setText(KitaText.text("ablagespiele.dice-start"));
      if (goal) label.setText(KitaText.text("ablagespiele.dice-goal-field"));
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      label.setBounds(0f, 2f, SIZE, 22f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      boolean end = index == 0 || goal;
      KitaArt.disc(batch, INK, alpha, x + SIZE / 2f, y + SIZE / 2f, SIZE / 2f);
      KitaArt.disc(batch, end ? GOLD : CARD, alpha, x + SIZE / 2f, y + SIZE / 2f, SIZE / 2f - 3f);
      if (die().map(DieNode::pawn).orElse(-1) == index) {
        // The pawn: a red cone with a round head.
        float cx = x + SIZE / 2f;
        KitaArt.disc(batch, RED_DARK, alpha, cx, y + 30f, 15f);
        KitaArt.fill(batch, RED, alpha, cx - 10f, y + 22f, 20f, 22f);
        KitaArt.disc(batch, RED, alpha, cx, y + 50f, 10f);
      }
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("index", index);
      props.put("goal", goal);
    }

    @Override
    protected void readProps(NodeState state) {
      index = state.intProp("index", 0);
      goal = state.boolProp("goal", false);
      rebuildContent();
    }
  }

  // ------------------------------------------------------------------ dressing up

  /**
   * A child of the theater group waiting for its costume, with its name and the role it wants to
   * play. The slot for its hat lies above it, see {@link KitaPuzzleNodes.SlotNode}.
   */
  public static final class FigureNode extends CanvasNode {

    static final String TYPE = "kita.figure";
    private static final float WIDTH = 170f;
    private static final float HEIGHT = 200f;
    // Side of one frame of a Kita child; the first frame stands facing down.
    private static final int FRAME = 32;

    private String sprite = "";
    private String name = "";
    private String role = "";
    private Label label;

    FigureNode(String id) {
      super(id, WIDTH, HEIGHT);
    }

    /**
     * Creates a child.
     *
     * @param index index of the child, also its id
     * @param sprite sprite sheet of the child
     * @param name name of the child
     * @param role role it wants to play
     * @return the child
     */
    public static FigureNode of(int index, String sprite, String name, String role) {
      FigureNode figure = KitaCanvasNodes.fixed(new FigureNode("figure-" + index));
      figure.sprite = sprite;
      figure.name = name;
      figure.role = role;
      return figure;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      label = centered(15);
      label.setText(KitaCanvasNodes.local(name) + "\n" + KitaCanvasNodes.local(role));
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      label.setBounds(6f, 6f, WIDTH - 12f, 48f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.panel(batch, CARD, alpha, x, y, WIDTH, HEIGHT);
      float size = 4f * FRAME;
      KitaArt.region(batch, sprite, alpha, 0, 0, FRAME, x + (WIDTH - size) / 2f, y + 58f, size, 0f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("sprite", sprite);
      props.put("name", name);
      props.put("role", role);
    }

    @Override
    protected void readProps(NodeState state) {
      sprite = state.prop("sprite", "");
      name = state.prop("name", "");
      role = state.prop("role", "");
      rebuildContent();
    }
  }

  // ------------------------------------------------------------------ setting the photo right

  /**
   * Returns whether the photo is right: every tile lies in its own place and stands upright.
   *
   * @param slots place of every tile, indexed by the part of the photo it shows
   * @param turns quarter turns of every tile, indexed the same way
   * @return true if the photo is whole again
   */
  public static boolean photoRight(int[] slots, int[] turns) {
    for (int piece = 0; piece < slots.length; piece++) {
      if (slots[piece] != piece || turns[piece] % 4 != 0) return false;
    }
    return true;
  }

  /**
   * Returns a mixed up photo: the places are swapped and most tiles are turned.
   *
   * @param seed seed of the opening
   * @return places of the tiles in the first row, their quarter turns in the second
   */
  public static int[][] mixPhoto(long seed) {
    Random random = new Random(seed);
    // Swapping in two pairs leaves no tile in its place.
    int[] slots = random.nextBoolean() ? new int[] {3, 2, 1, 0} : new int[] {1, 0, 3, 2};
    int[] turns = new int[TILES];
    for (int i = 0; i < TILES; i++) turns[i] = random.nextInt(4);
    if (Arrays.stream(turns).allMatch(turn -> turn == 0)) turns[0] = 1;
    return new int[][] {slots, turns};
  }

  /**
   * A tile of the photo in the picture frame, two by two. Clicking it turns it a quarter clockwise,
   * dragging it onto another tile swaps the two. With the keyboard the first press picks a tile and
   * a second press turns it, or swaps it with the tile pressed next. The photo is done once every
   * tile lies upright in its place.
   */
  public static final class TileNode extends CanvasNode implements Pressable {

    static final String TYPE = "kita.tile";
    // Width of the picture frame around the photo.
    private static final float FRAME = 22f;

    private String image = "";
    private int cropX;
    private int cropSize;
    private int piece;
    private int slot;
    private int turns;
    private boolean picked;
    private boolean finished;
    private float homeX = Float.NaN;
    private float homeY;

    TileNode(String id) {
      super(id, 150f, 150f);
    }

    /**
     * Creates a tile.
     *
     * @param piece part of the photo it shows, 0 to 3 row by row from the top left, also its id
     * @param slot place it starts in, numbered like the parts
     * @param turns quarter turns clockwise at the start
     * @param image picture of the photo
     * @param cropX left edge of the square part of the picture that is cut into tiles
     * @param cropSize side of that square in picture pixels
     * @param size side of a tile on the board
     * @return the tile, still to be placed at its slot
     */
    public static TileNode of(
        int piece, int slot, int turns, String image, int cropX, int cropSize, float size) {
      TileNode tile = new TileNode("tile-" + piece);
      tile.piece = piece;
      tile.slot = slot;
      tile.turns = turns;
      tile.image = image;
      tile.cropX = cropX;
      tile.cropSize = cropSize;
      tile.size(size, size);
      tile.selectable(true);
      tile.deletable(false);
      return tile;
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

    private List<TileNode> tiles() {
      return KitaCanvasNodes.all(this, TileNode.class);
    }

    @Override
    public boolean pressable() {
      return !finished;
    }

    @Override
    public void press() {
      if (finished) return;
      Optional<TileNode> other = tiles().stream().filter(tile -> tile.picked).findFirst();
      if (other.isEmpty()) {
        picked = true;
        KitaCanvasNodes.say(this, KitaText.text("ablagespiele.photo-picked"), Mood.NEUTRAL);
        return;
      }
      other.get().picked = false;
      if (other.get() == this) turn();
      else swap(other.get());
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (!finished) turn();
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (finished) return;
      float cx = x() + getWidth() / 2f;
      float cy = y() + getHeight() / 2f;
      Optional<TileNode> target =
          tiles().stream()
              .filter(tile -> tile != this && tile.bounds().contains(cx, cy))
              .findFirst();
      if (target.isPresent()) swap(target.get());
      else position(homeX, homeY);
    }

    private void turn() {
      turns = (turns + 1) % 4;
      check();
    }

    private void swap(TileNode other) {
      int otherSlot = other.slot;
      float otherX = other.homeX;
      float otherY = other.homeY;
      other.slot = slot;
      other.homeX = homeX;
      other.homeY = homeY;
      slot = otherSlot;
      homeX = otherX;
      homeY = otherY;
      position(homeX, homeY);
      other.position(other.homeX, other.homeY);
      check();
    }

    private void check() {
      List<TileNode> tiles = tiles();
      int[] slots = new int[tiles.size()];
      int[] turned = new int[tiles.size()];
      for (TileNode tile : tiles) {
        if (tile.piece >= slots.length) return;
        slots[tile.piece] = tile.slot;
        turned[tile.piece] = tile.turns;
      }
      if (!photoRight(slots, turned)) return;
      tiles.forEach(tile -> {
        tile.finished = true;
        tile.movable(false);
      });
      KitaCanvasNodes.say(this, KitaText.text("ablagespiele.photo-right"), Mood.GOOD);
      done(this);
    }

    @Override
    protected void buildContent() {
      // The tile shows its part of the photo only.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float size = getWidth();
      int part = cropSize / 2;
      if (!Float.isNaN(homeX)) {
        // The frame around the photo: every tile draws the part on its outer sides.
        float fx = slot % 2 == 0 ? homeX - FRAME : homeX;
        float fy = slot / 2 == 1 ? homeY - FRAME : homeY;
        KitaArt.fill(batch, finished ? GOLD : WOOD, alpha, fx, fy, size + FRAME, size + FRAME);
      }
      KitaArt.shadow(batch, alpha, x, y, size, size, selected() ? 7f : 2f);
      KitaArt.region(
          batch,
          image,
          alpha,
          cropX + (piece % 2) * part,
          (piece / 2) * part,
          part,
          x,
          y,
          size,
          -90f * turns);
      if (finished) return;
      KitaArt.outline(batch, picked ? GOLD : WOOD_DARK, alpha, x, y, size, size, picked ? 4f : 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("image", image);
      props.put("crop-x", cropX);
      props.put("crop-size", cropSize);
      props.put("piece", piece);
      props.put("slot", slot);
      props.put("turns", turns);
    }

    @Override
    protected void readProps(NodeState state) {
      image = state.prop("image", "");
      cropX = state.intProp("crop-x", 0);
      cropSize = state.intProp("crop-size", 0);
      piece = state.intProp("piece", 0);
      slot = state.intProp("slot", 0);
      turns = state.intProp("turns", 0);
      picked = false;
      finished = false;
      rebuildContent();
    }
  }
}
