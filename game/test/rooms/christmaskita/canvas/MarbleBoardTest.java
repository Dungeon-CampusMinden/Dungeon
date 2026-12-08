package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests that marble runs can always be solved and that only loose tiles move. */
class MarbleBoardTest {

  @Test
  void mixedBoardsAreUnsolvedButHoldTheTilesOfTheirSolution() {
    int[][] sizes = {{5, 4}, {7, 5}};
    for (int[] size : sizes) {
      for (long seed = 0; seed < 300; seed++) {
        MarbleBoard solution = MarbleBoard.solved(size[0], size[1], new Random(seed));
        MarbleBoard mixed = MarbleBoard.of(size[0], size[1], seed);
        assertTrue(solution.roll().reached(), "seed " + seed);
        assertFalse(mixed.roll().reached(), "seed " + seed);
        assertEquals(solution.startRow(), mixed.startRow());
        assertEquals(solution.goal(), mixed.goal());
        List<Integer> solutionShapes = new ArrayList<>();
        List<Integer> mixedShapes = new ArrayList<>();
        for (int cell = 0; cell < size[0] * size[1]; cell++) {
          assertEquals(solution.movable(cell), mixed.movable(cell));
          if (!solution.movable(cell)) {
            assertEquals(solution.openings(cell), mixed.openings(cell), "fixed cell " + cell);
          } else {
            solutionShapes.add(shape(solution.openings(cell)));
            mixedShapes.add(shape(mixed.openings(cell)));
          }
        }
        // Swaps and turns only move the loose tiles, so they can be put back.
        solutionShapes.sort(null);
        mixedShapes.sort(null);
        assertEquals(solutionShapes, mixedShapes, "seed " + seed);
        assertTrue(solutionShapes.contains(shape(0b0111)), "a T-piece");
        assertTrue(solutionShapes.contains(15), "a crossing");
      }
    }
  }

  @Test
  void swapAndTurnMoveOnlyLooseTiles() {
    int columns = 5;
    MarbleBoard board = MarbleBoard.of(columns, 4, 7L);
    int start = board.startRow() * columns;
    List<Integer> loose = new ArrayList<>();
    for (int cell = 0; cell < 20; cell++) {
      if (board.movable(cell)) loose.add(cell);
    }
    int first = loose.getFirst();
    int second = loose.getLast();
    int firstOpenings = board.openings(first);
    int secondOpenings = board.openings(second);

    assertTrue(board.swap(first, second));
    assertEquals(secondOpenings, board.openings(first));
    assertEquals(firstOpenings, board.openings(second));

    int startOpenings = board.openings(start);
    assertFalse(board.swap(start, first));
    assertFalse(board.swap(first, start));
    assertFalse(board.rotate(board.goal()));
    assertEquals(startOpenings, board.openings(start));
    assertEquals(secondOpenings, board.openings(first));

    assertTrue(board.rotate(first));
    assertEquals(((secondOpenings << 1) | (secondOpenings >> 3)) & 15, board.openings(first));
  }

  // The tile regardless of its turn: the smallest of its four turned openings.
  private static int shape(int openings) {
    int smallest = openings;
    int turned = openings;
    for (int turn = 0; turn < 3; turn++) {
      turned = ((turned << 1) | (turned >> 3)) & 15;
      smallest = Math.min(smallest, turned);
    }
    return smallest;
  }
}
