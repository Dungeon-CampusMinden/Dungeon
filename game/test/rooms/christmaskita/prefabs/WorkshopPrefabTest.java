package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import rooms.christmaskita.KitaText;

/** Tests which rounds a workshop with fewer rounds plays. */
class WorkshopPrefabTest {

  @Test
  void fewerRoundsPlayTheLastRunsAndCountFromOne() {
    assertEquals(3, WorkshopPrefab.firstRound(1));
    assertEquals("", WorkshopPrefab.progress(3, 1));
    assertEquals(2, WorkshopPrefab.firstRound(2));
    assertEquals(KitaText.key("workshop.progress", 1, 2), WorkshopPrefab.progress(2, 2));
    assertEquals(KitaText.key("workshop.progress", 3, 3), WorkshopPrefab.progress(3, 3));
  }
}
