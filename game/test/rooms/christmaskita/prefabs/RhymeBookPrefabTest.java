package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests the server's check of an arrangement of Fridolin's rhyme book. */
class RhymeBookPrefabTest {

  private static final List<Integer> RHYMES = List.of(1, 1, 2, 2, 3, 3, 4, 4);

  @Test
  void onlyPagesOfTwoRhymingLinesSolveTheBook() {
    assertTrue(RhymeBookPrefab.solved(RHYMES, new int[] {3, 3, 0, 0, 1, 1, 2, 2}));
    assertFalse(RhymeBookPrefab.solved(RHYMES, new int[] {0, 1, 0, 1, 2, 2, 3, 3}));
    assertFalse(RhymeBookPrefab.solved(RHYMES, new int[] {0, 0, 0, 0, 1, 1, 2, 2}));
    assertFalse(RhymeBookPrefab.solved(RHYMES, new int[] {0, 0, 1, 1, 2, 2, 3}));
  }
}
