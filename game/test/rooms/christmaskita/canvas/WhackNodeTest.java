package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests the speed of Hau den Fridolin and which hill a number key hits. */
class WhackNodeTest {

  @Test
  void fridolinGetsFasterWithEveryHitAndKeysCountFromTheTopLeft() {
    assertEquals(1f, WhackNode.speed(0));
    for (int hits = 1; hits <= 5; hits++) {
      assertTrue(WhackNode.speed(hits) > WhackNode.speed(hits - 1));
    }
    // Hills count rows from the bottom; keys 1 to 3 are the top row.
    assertEquals(6, WhackNode.hillOf(1));
    assertEquals(8, WhackNode.hillOf(3));
    assertEquals(4, WhackNode.hillOf(5));
    assertEquals(0, WhackNode.hillOf(7));
    assertEquals(2, WhackNode.hillOf(9));
  }
}
