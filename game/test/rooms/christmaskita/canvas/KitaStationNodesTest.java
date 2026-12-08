package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** Tests the rules of the dice and photo minigames at the Kita stations. */
class KitaStationNodesTest {

  @Test
  void rollsFitOnTheBoardAndTheLastOneEndsOnTheGoal() {
    for (long seed = 0; seed < 200; seed++) {
      int[] rolls = KitaStationNodes.rolls(seed);
      assertEquals(KitaStationNodes.ROLLS, rolls.length);
      assertTrue(Arrays.stream(rolls).allMatch(roll -> roll >= 2 && roll <= 6));
      int fields = KitaStationNodes.fields(rolls);
      assertEquals(Arrays.stream(rolls).sum(), fields - 1);
      assertTrue(fields <= KitaStationNodes.MAX_FIELDS);
    }
  }

  @Test
  void mixedPhotoIsNeverRightAndOnlyTheWholePhotoIs() {
    for (long seed = 0; seed < 200; seed++) {
      int[][] mixed = KitaStationNodes.mixPhoto(seed);
      assertFalse(KitaStationNodes.photoRight(mixed[0], mixed[1]));
      for (int piece = 0; piece < KitaStationNodes.TILES; piece++) {
        assertTrue(mixed[0][piece] != piece);
      }
    }
    int[] places = {0, 1, 2, 3};
    assertTrue(KitaStationNodes.photoRight(places, new int[] {0, 4, 0, 8}));
    assertFalse(KitaStationNodes.photoRight(places, new int[] {0, 0, 3, 0}));
    assertFalse(KitaStationNodes.photoRight(new int[] {1, 0, 2, 3}, new int[4]));
  }
}
