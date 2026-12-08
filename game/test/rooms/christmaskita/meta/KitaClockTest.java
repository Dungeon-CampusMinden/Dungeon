package rooms.christmaskita.meta;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests the time of day in the closing text. */
class KitaClockTest {

  @Test
  void addsTheUsedMinutesToThreeOClockAndStopsBeforeFour() {
    assertEquals(List.of("15:00", "3:00"), KitaClock.times(59_999));
    assertEquals(List.of("15:42", "3:42"), KitaClock.times(42 * 60_000 + 59_999));
    assertEquals(List.of("15:59", "3:59"), KitaClock.times(75 * 60_000));
  }
}
