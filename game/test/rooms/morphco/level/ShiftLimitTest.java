package rooms.morphco.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.Game;
import engine.utils.Point;
import feature.timer.WorldTimerComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import rooms.morphco.MorphCo;

class ShiftLimitTest {

  @AfterEach
  void tearDown() {
    Game.playClock().synchronize(0, false);
  }

  @Test
  void aContinuedRunKeepsOnlyTheRestOfTheHour() {
    Game.playClock().restore(20 * 60_000);

    Entity clock = MorphCoObjects.shiftClock("shift-clock", new Point(0, 0), 0).getFirst();

    assertEquals(40 * 60_000, clock.fetch(WorldTimerComponent.class).orElseThrow().remainingMs());
    assertFalse(MorphCoLevel.shiftOver());
  }

  @Test
  void theShiftIsOverAfterOneHour() {
    Game.playClock().restore(MorphCo.TIME_LIMIT_MS - 1);
    assertFalse(MorphCoLevel.shiftOver());

    Game.playClock().restore(MorphCo.TIME_LIMIT_MS);
    assertTrue(MorphCoLevel.shiftOver());
  }
}
