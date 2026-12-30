package rooms.systemRecovery.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import engine.time.PlayClock;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Tests the warning thresholds the server reports for the System Recovery time budget. */
class SystemRecoveryTimeLimitTest {

  @Test
  void warningMinutesNamesTheLastThresholdReached() {
    assertEquals(0, warningWithRemaining(Duration.ofMinutes(31)));
    assertEquals(30, warningWithRemaining(Duration.ofMinutes(30)));
    assertEquals(15, warningWithRemaining(Duration.ofMinutes(5).plusSeconds(1)));
    assertEquals(1, warningWithRemaining(Duration.ofSeconds(30)));
  }

  private static int warningWithRemaining(Duration remaining) {
    PlayClock playClock = new PlayClock(() -> 0L);
    playClock.restore(
        Duration.ofSeconds(SystemRecoveryTimeLimit.TOTAL_SECONDS).minus(remaining).toMillis());
    return new SystemRecoveryTimeLimit(Duration.ofMinutes(4), () -> playClock).warningMinutes();
  }
}
