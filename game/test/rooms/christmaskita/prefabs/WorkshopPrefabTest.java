package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests which rounds a workshop with fewer rounds plays. */
class WorkshopPrefabTest {

  @Test
  void fewerRoundsPlayTheLastRunsAndCountFromOne() {
    assertEquals(3, WorkshopPrefab.firstRound(1));
    assertEquals("", WorkshopPrefab.progress("Bahn", 3, 1));
    assertEquals(2, WorkshopPrefab.firstRound(2));
    assertEquals("Bahn 1 von 2: ", WorkshopPrefab.progress("Bahn", 2, 2));
    assertEquals("Fahrt 3 von 3: ", WorkshopPrefab.progress("Fahrt", 3, 3));
  }
}
