package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import rooms.christmaskita.KitaText;

/** Tests which rounds a workshop with fewer rounds plays. */
class WorkshopPrefabTest {

  @Test
  void fewerRoundsPlayTheLastRunsAndCountFromOne() {
    assertEquals(2, WorkshopPrefab.firstRound(1));
    assertEquals(KitaText.key("workshop.run-2"), WorkshopPrefab.title(2, 1));
    assertEquals(1, WorkshopPrefab.firstRound(2));
    assertEquals(
        KitaText.key("workshop.progress", 1, 2, KitaText.key("workshop.run-1")),
        WorkshopPrefab.title(1, 2));
    assertEquals(
        KitaText.key("workshop.progress", 2, 2, KitaText.key("workshop.run-2")),
        WorkshopPrefab.title(2, 2));
  }
}
