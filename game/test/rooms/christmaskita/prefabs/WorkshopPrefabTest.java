package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import rooms.christmaskita.KitaText;

/** Tests which rounds a workshop with fewer rounds plays. */
class WorkshopPrefabTest {

  @Test
  void fewerRoundsPlayTheLastRunsAndCountFromOne() {
    assertEquals(2, WorkshopPrefab.firstRound(1));
    assertEquals("", WorkshopPrefab.progress(2, 1));
    assertEquals(1, WorkshopPrefab.firstRound(2));
    assertEquals(KitaText.key("workshop.progress", 1, 2), WorkshopPrefab.progress(1, 2));
    assertEquals(KitaText.key("workshop.progress", 2, 2), WorkshopPrefab.progress(2, 2));
  }
}
