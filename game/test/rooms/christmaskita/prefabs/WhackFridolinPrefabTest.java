package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests how many hits a round of Hau den Fridolin needs. */
class WhackFridolinPrefabTest {

  @Test
  void everyFurtherRoundNeedsMoreHitsUpToTheMost() {
    assertEquals(3, WhackFridolinPrefab.hits(3, 1, 0));
    assertEquals(4, WhackFridolinPrefab.hits(3, 1, 1));
    assertEquals(WhackFridolinPrefab.MAX_HITS, WhackFridolinPrefab.hits(3, 1, 2));
    assertEquals(WhackFridolinPrefab.MAX_HITS, WhackFridolinPrefab.hits(3, 1, 7));
    assertEquals(3, WhackFridolinPrefab.hits(3, 0, 4));
  }
}
