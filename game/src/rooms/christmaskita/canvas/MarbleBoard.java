package rooms.christmaskita.canvas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The tiles of a marble run: a grid of chutes, the marble enters from the left of the start row and
 * has to reach the star in the right column. Players swap two loose tiles or turn one by a quarter;
 * the start, the goal and the snow stay in place.
 *
 * <p>A new board lays a random path from the start to the goal, puts straights and curves on it and
 * fills the rest with snow and decoys, among them a T-piece and a crossing. Then it mixes the loose
 * tiles with the same swaps and turns players make, so they can always be put back.
 *
 * <p>Cells count row by row from the top left. Open sides are bits: {@link #RIGHT}, {@link #DOWN},
 * {@link #LEFT} and {@link #UP}.
 */
final class MarbleBoard {

  static final int RIGHT = 1;
  static final int DOWN = 2;
  static final int LEFT = 4;
  static final int UP = 8;
  private static final int STRAIGHT = LEFT | RIGHT;
  private static final int CURVE = LEFT | DOWN;
  private static final int TEE = LEFT | RIGHT | DOWN;
  private static final int CROSS = LEFT | RIGHT | DOWN | UP;

  /**
   * Where a released marble rolls.
   *
   * @param cells the cells it passes, in order
   * @param reached whether it reaches the star
   */
  record Run(List<Integer> cells, boolean reached) {}

  private final int columns;
  private final int rows;
  private final int startRow;
  private final int goal;
  // Per cell: the openings before any turn (0 = snow), the quarter turns, and whether it is fixed.
  private final int[] base;
  private final int[] turns;
  private final boolean[] fixed;

  private MarbleBoard(int columns, int rows, int startRow, int goal) {
    this.columns = columns;
    this.rows = rows;
    this.startRow = startRow;
    this.goal = goal;
    base = new int[columns * rows];
    turns = new int[columns * rows];
    fixed = new boolean[columns * rows];
  }

  /**
   * Creates a mixed board; the same arguments give the same board.
   *
   * @param columns grid columns, at least 3
   * @param rows grid rows
   * @param seed source of the path, the decoys and the mix
   * @return the board, never solved at the start
   */
  static MarbleBoard of(int columns, int rows, long seed) {
    Random random = new Random(seed);
    MarbleBoard board = solved(columns, rows, random);
    board.shuffle(random);
    return board;
  }

  /**
   * Creates a board whose tiles already lead the marble to the star.
   *
   * @param columns grid columns, at least 3
   * @param rows grid rows
   * @param random source of the path and the decoys
   * @return the solved board
   */
  static MarbleBoard solved(int columns, int rows, Random random) {
    List<Integer> path = new ArrayList<>();
    int startRow;
    // Column by column: down or up to a random row, then on to the right; the last column ends at
    // the goal. The path never crosses itself and leaves room for the T-piece and the crossing.
    do {
      path.clear();
      startRow = random.nextInt(rows);
      int row = startRow;
      for (int column = 0; column < columns; column++) {
        int target = random.nextInt(rows);
        int step = Integer.signum(target - row);
        path.add(row * columns + column);
        while (row != target) {
          row += step;
          path.add(row * columns + column);
        }
      }
    } while (columns * rows - path.size() < 2);
    MarbleBoard board = new MarbleBoard(columns, rows, startRow, path.getLast());
    for (int index = 0; index < path.size(); index++) {
      int cell = path.get(index);
      int in = index == 0 ? LEFT : board.side(cell, path.get(index - 1));
      int out = index == path.size() - 1 ? RIGHT : board.side(cell, path.get(index + 1));
      board.base[cell] = in == opposite(out) ? STRAIGHT : CURVE;
      while (board.openings(cell) != (in | out)) board.turns[cell]++;
    }
    board.fixed[path.getFirst()] = true;
    board.fixed[path.getLast()] = true;
    List<Integer> rest = new ArrayList<>();
    for (int cell = 0; cell < board.base.length; cell++) {
      if (!path.contains(cell)) rest.add(cell);
    }
    Collections.shuffle(rest, random);
    // A T-piece and a crossing lure first, then snow, curves, straights and more of both.
    int[] decoys = {CURVE, CURVE, STRAIGHT, TEE, TEE, CROSS};
    for (int index = 0; index < rest.size(); index++) {
      int cell = rest.get(index);
      board.turns[cell] = random.nextInt(4);
      if (index > 1 && random.nextInt(5) == 0) {
        board.fixed[cell] = true;
        continue;
      }
      board.base[cell] =
          switch (index) {
            case 0 -> TEE;
            case 1 -> CROSS;
            default -> decoys[random.nextInt(decoys.length)];
          };
    }
    return board;
  }

  /**
   * Mixes the loose tiles with swaps and turns until the marble no longer reaches the star.
   *
   * @param random source of the mix
   */
  void shuffle(Random random) {
    List<Integer> loose = new ArrayList<>();
    for (int cell = 0; cell < base.length; cell++) {
      if (movable(cell)) loose.add(cell);
    }
    if (loose.isEmpty()) return;
    do {
      for (int index = loose.size() - 1; index > 0; index--) {
        swap(loose.get(index), loose.get(random.nextInt(index + 1)));
      }
      for (int cell : loose) {
        for (int turn = random.nextInt(4); turn > 0; turn--) rotate(cell);
      }
    } while (roll().reached());
  }

  int columns() {
    return columns;
  }

  int rows() {
    return rows;
  }

  int startRow() {
    return startRow;
  }

  int goal() {
    return goal;
  }

  /**
   * Returns the open sides of a cell as it is turned now.
   *
   * @param cell the cell
   * @return the open sides, 0 for snow
   */
  int openings(int cell) {
    int result = base[cell];
    for (int i = 0; i < turns[cell] % 4; i++) result = ((result << 1) | (result >> 3)) & 15;
    return result;
  }

  /**
   * Checks whether players can swap or turn a tile.
   *
   * @param cell the cell
   * @return false for the start, the goal and snow
   */
  boolean movable(int cell) {
    return !fixed[cell] && base[cell] != 0;
  }

  /**
   * Swaps two loose tiles with their turns.
   *
   * @param first one tile
   * @param second the other tile
   * @return whether both tiles were loose and swapped
   */
  boolean swap(int first, int second) {
    if (!movable(first) || !movable(second)) return false;
    int piece = base[first];
    base[first] = base[second];
    base[second] = piece;
    int turn = turns[first];
    turns[first] = turns[second];
    turns[second] = turn;
    return true;
  }

  /**
   * Turns a loose tile by a quarter clockwise.
   *
   * @param cell the tile
   * @return whether the tile was loose and turned
   */
  boolean rotate(int cell) {
    if (!movable(cell)) return false;
    turns[cell] = (turns[cell] + 1) % 4;
    return true;
  }

  /**
   * Lets the marble roll from the start. It runs straight on where it can; a T-piece it enters from
   * the stem leaves it two ways, so it stops there. It also stops at a closed side, at the edge and
   * after a loop.
   *
   * @return the cells it passes and whether it reaches the star
   */
  Run roll() {
    List<Integer> cells = new ArrayList<>();
    int column = 0;
    int row = startRow;
    int from = LEFT;
    for (int steps = 0; steps < 2 * base.length; steps++) {
      if (column < 0 || column >= columns || row < 0 || row >= rows) break;
      int cell = row * columns + column;
      int open = openings(cell);
      if ((open & from) == 0) break;
      cells.add(cell);
      if (cell == goal) return new Run(cells, true);
      int out = exit(open, from);
      if (out == RIGHT) column++;
      else if (out == LEFT) column--;
      else if (out == DOWN) row++;
      else if (out == UP) row--;
      else break;
      from = opposite(out);
    }
    return new Run(cells, false);
  }

  private static int exit(int open, int from) {
    int straight = opposite(from);
    if ((open & straight) != 0) return straight;
    int others = open & ~from;
    return Integer.bitCount(others) == 1 ? others : 0;
  }

  private static int opposite(int side) {
    return side < 4 ? side << 2 : side >> 2;
  }

  // The side of a cell its neighbour lies on.
  private int side(int cell, int neighbour) {
    if (neighbour == cell + 1) return RIGHT;
    if (neighbour == cell - 1) return LEFT;
    return neighbour > cell ? DOWN : UP;
  }
}
