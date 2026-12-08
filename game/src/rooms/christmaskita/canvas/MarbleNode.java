package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.MUTED;
import static rooms.christmaskita.canvas.KitaArt.RED;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import feature.canvas.CanvasNode;
import feature.canvas.NodeState;
import java.util.List;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * A marble run on a grid, see {@link MarbleBoard}. Clicking a loose tile picks it, clicking a
 * second one swaps the two, and clicking the picked tile again turns it by a quarter. The button
 * lets the marble roll from the left; it has to reach the star.
 *
 * <p>With a fuse, a cord left of the grid burns down and lets the marble roll by itself. If it gets
 * stuck then, the loose tiles are mixed anew and the fuse starts again.
 */
public final class MarbleNode extends CanvasNode {

  static final String TYPE = "kita.marble";
  private static final float CELL = 76f;
  private static final float SPEED = 3.5f;
  private static final Color CHANNEL = Color.valueOf("e8d3a8ff");

  private int columns = 5;
  private int rows = 4;
  private long seed;
  // Seconds of the fuse, 0 for none, and the seconds it still burns.
  private float fuse;
  private float burning;
  private int attempt;
  private MarbleBoard board = MarbleBoard.of(columns, rows, seed);
  private int selected = -1;
  private int cursor;
  private List<Integer> route = List.of();
  private boolean reached;
  private float rolled = -1f;
  private boolean finished;

  MarbleNode(String id) {
    super(id, 400f, 300f);
  }

  /**
   * Creates a marble run.
   *
   * @param columns grid columns, at least 3
   * @param rows grid rows
   * @param seed seed of the path, the decoys and the mix
   * @param fuse seconds until the marble rolls by itself, 0 for no fuse
   * @return the marble run
   */
  public static MarbleNode of(int columns, int rows, long seed, float fuse) {
    MarbleNode marble = KitaCanvasNodes.fixed(new MarbleNode("marble"));
    marble.columns = columns;
    marble.rows = rows;
    marble.seed = seed;
    marble.fuse = fuse;
    marble.build();
    return marble;
  }

  private void build() {
    size(columns * CELL, rows * CELL);
    board = MarbleBoard.of(columns, rows, seed);
    burning = fuse;
    cursor = board.startRow() * columns;
  }

  @Override
  public String typeId() {
    return TYPE;
  }

  private boolean busy() {
    return rolled >= 0f || finished;
  }

  @Override
  public void onClick(float localX, float localY, int button) {
    int column = (int) (localX / CELL);
    int row = rows - 1 - (int) (localY / CELL);
    if (column < 0 || column >= columns || row < 0 || row >= rows) return;
    cursor = row * columns + column;
    pick(cursor);
  }

  // Picks a tile, swaps it with the picked one, or turns the picked one.
  private void pick(int cell) {
    if (busy()) return;
    if (!board.movable(cell)) {
      selected = -1;
    } else if (selected < 0) {
      selected = cell;
    } else if (selected == cell) {
      board.rotate(cell);
    } else {
      board.swap(selected, cell);
      selected = -1;
    }
  }

  /**
   * Moves the keyboard cursor by one tile.
   *
   * @param dx -1 left, 1 right
   * @param dy -1 down, 1 up
   * @return false if the cursor would leave the grid
   */
  boolean moveCursor(int dx, int dy) {
    int column = cursor % columns + dx;
    int row = cursor / columns - dy;
    if (column < 0 || column >= columns || row < 0 || row >= rows) return false;
    cursor = row * columns + column;
    return true;
  }

  /** Clicks the tile under the keyboard cursor. */
  void pressCursor() {
    pick(cursor);
  }

  /**
   * Returns the tile under the keyboard cursor.
   *
   * @return its bounds in the coordinates of the canvas
   */
  Rectangle cursor() {
    return new Rectangle(cellX(cursor), cellY(cursor), CELL, CELL);
  }

  /**
   * Checks whether the marble run still takes moves.
   *
   * @return false while the marble rolls and after it reached the star
   */
  boolean playable() {
    return !busy();
  }

  /** Lets the marble roll and works out how far it gets. */
  void release() {
    if (busy()) return;
    selected = -1;
    MarbleBoard.Run run = board.roll();
    route = run.cells();
    reached = run.reached();
    rolled = 0f;
    KitaCanvasNodes.say(this, KitaText.text("canvas.marble-rolling"), Mood.NEUTRAL);
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    if (finished || canvas() == null) return;
    if (rolled < 0f) {
      if (fuse <= 0f) return;
      burning -= delta;
      if (burning <= 0f) release();
      return;
    }
    rolled += delta * SPEED;
    if (rolled < route.size()) return;
    rolled = -1f;
    if (reached) {
      finished = true;
      KitaCanvasNodes.say(this, KitaText.text("canvas.marble-hit"), Mood.GOOD);
      canvas().fireServerEvent(KitaCanvasNodes.EVENT_DONE);
    } else if (fuse > 0f) {
      // A new try: the same path, but the tiles mixed anew and a fresh fuse.
      board.shuffle(new Random(seed + ++attempt));
      burning = fuse;
      KitaCanvasNodes.say(this, KitaText.text("workshop.shuffled"), Mood.BAD);
    } else {
      KitaCanvasNodes.say(this, KitaText.text("canvas.marble-stuck"), Mood.BAD);
    }
  }

  @Override
  protected void buildContent() {
    // The marble run shows no text.
  }

  private float cellX(int cell) {
    return getX() + (cell % columns) * CELL;
  }

  private float cellY(int cell) {
    return getY() + (rows - 1 - cell / columns) * CELL;
  }

  @Override
  protected void drawBackground(Batch batch, float alpha) {
    float x = getX();
    float y = getY();
    KitaArt.shadow(batch, alpha, x, y, getWidth(), getHeight(), 6f);
    KitaArt.fill(batch, WOOD_DARK, alpha, x - 8f, y - 8f, getWidth() + 16f, getHeight() + 16f);
    for (int cell = 0; cell < columns * rows; cell++) {
      float cx = cellX(cell);
      float cy = cellY(cell);
      int open = board.openings(cell);
      if (open == 0) {
        KitaArt.fill(batch, SNOW, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f);
        KitaArt.disc(batch, SNOW_SHADE, alpha, cx + CELL / 2f, cy + CELL / 2f, 18f);
        continue;
      }
      KitaArt.fill(batch, WOOD, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f);
      drawChannel(batch, alpha, cx, cy, open);
      if (!board.movable(cell)) drawNails(batch, alpha, cx, cy);
      if (cell == board.goal()) {
        float starWidth = KitaArt.spriteWidth(KitaArt.STAR, 4f);
        KitaArt.sprite(batch, KitaArt.STAR, alpha, cx + (CELL - starWidth) / 2f, cy + 22f, 4f);
      }
    }
    if (selected >= 0) {
      KitaArt.outline(batch, GOLD, alpha, cellX(selected), cellY(selected), CELL, CELL, 4f);
    }
    // The entry on the left.
    float entryY = y + (rows - 1 - board.startRow()) * CELL + CELL / 2f;
    KitaArt.fill(batch, CARD, alpha, x - 30f, entryY - 9f, 30f, 18f);
    if (fuse > 0f) drawFuse(batch, alpha, x - 56f, y);
    float ballX = x - 16f;
    float ballY = entryY;
    if ((rolled >= 0f || finished) && !route.isEmpty()) {
      int cell = route.get(Math.min(route.size() - 1, (int) Math.max(0f, rolled)));
      if (finished) cell = route.getLast();
      ballX = cellX(cell) + CELL / 2f;
      ballY = cellY(cell) + CELL / 2f;
    }
    KitaArt.disc(batch, Color.BLACK, alpha * 0.3f, ballX + 3f, ballY - 3f, 12f);
    KitaArt.disc(batch, RED, alpha, ballX, ballY, 12f);
    KitaArt.disc(batch, SNOW, alpha * 0.7f, ballX - 4f, ballY + 4f, 4f);
  }

  private void drawChannel(Batch batch, float alpha, float cx, float cy, int open) {
    float mid = CELL / 2f;
    float half = 11f;
    KitaArt.fill(batch, CHANNEL, alpha, cx + mid - half, cy + mid - half, 2f * half, 2f * half);
    if ((open & MarbleBoard.RIGHT) != 0)
      KitaArt.fill(batch, CHANNEL, alpha, cx + mid, cy + mid - half, mid, 2f * half);
    if ((open & MarbleBoard.LEFT) != 0)
      KitaArt.fill(batch, CHANNEL, alpha, cx, cy + mid - half, mid, 2f * half);
    if ((open & MarbleBoard.UP) != 0)
      KitaArt.fill(batch, CHANNEL, alpha, cx + mid - half, cy + mid, 2f * half, mid);
    if ((open & MarbleBoard.DOWN) != 0)
      KitaArt.fill(batch, CHANNEL, alpha, cx + mid - half, cy, 2f * half, mid);
    KitaArt.outline(batch, WOOD_DARK, alpha, cx + 2f, cy + 2f, CELL - 4f, CELL - 4f, 1f);
  }

  // Fixed tiles are nailed down in their corners.
  private static void drawNails(Batch batch, float alpha, float cx, float cy) {
    for (float nx : new float[] {9f, CELL - 9f}) {
      for (float ny : new float[] {9f, CELL - 9f}) {
        KitaArt.disc(batch, WOOD_DARK, alpha, cx + nx, cy + ny, 4f);
      }
    }
  }

  // A cord along the left of the grid that burns down from the top.
  private void drawFuse(Batch batch, float alpha, float fx, float y) {
    float length = getHeight() * Math.max(0f, burning) / fuse;
    KitaArt.fill(batch, MUTED, alpha * 0.4f, fx - 2f, y, 4f, getHeight());
    KitaArt.fill(batch, WOOD_DARK, alpha, fx - 4f, y, 8f, length);
    if (rolled >= 0f || finished) return;
    // The spark flickers at the burning end.
    float flicker = 7f + 3f * (float) Math.sin(burning * 20f);
    KitaArt.disc(batch, RED, alpha * 0.8f, fx, y + length, flicker + 3f);
    KitaArt.disc(batch, GOLD, alpha, fx, y + length, flicker);
  }

  @Override
  protected void writeProps(NodeState.Props props) {
    props.put("columns", columns);
    props.put("rows", rows);
    props.put("seed", String.valueOf(seed));
    props.put("fuse", String.valueOf(fuse));
  }

  @Override
  protected void readProps(NodeState state) {
    columns = state.intProp("columns", 5);
    rows = state.intProp("rows", 4);
    seed = Long.parseLong(state.prop("seed", "0"));
    fuse = Float.parseFloat(state.prop("fuse", "0"));
    build();
  }
}
