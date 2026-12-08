package rooms.christmaskita.meta;

import engine.Game;
import engine.level.elements.ILevel;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabRuntime;
import feature.timer.WorldTimerComponent;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import rooms.christmaskita.KitaText;

/**
 * Puts the time of day at which the party was saved into the first page of the closing text.
 *
 * <p>The game starts at 15:00, so the time is 15:00 plus the time the countdown used, never later
 * than 15:59. The page gets a transport key whose arguments are the time in both formats, the
 * German text uses {@code $1}, the English one {@code $2}.
 */
final class KitaClock {

  private static final String COUNTDOWN = "countdown";
  private static final String ENDING = "abschluss";
  private static final String FIRST_PAGE_KEY = "level.abschluss.page-1";
  private static final PrefabProperty<String> FIRST_PAGE =
      PrefabProperty.string("page-1", "Seite 1", "", value -> true);
  private static final long MINUTE_MS = 60_000;

  private KitaClock() {}

  /**
   * Updates the closing text with the time of day the countdown stands at.
   *
   * @param level current level
   */
  static void showEndTime(ILevel level) {
    countdown()
        .ifPresent(timer -> {
          long usedMs = timer.duration() * 1000L - timer.remainingMs();
          String page = KitaText.key(FIRST_PAGE_KEY, times(usedMs).toArray());
          PrefabRuntime.update(level, ENDING, instance -> instance.with(FIRST_PAGE, page));
        });
  }

  /**
   * Returns the countdown of the level.
   *
   * @return the timer of the countdown instance, empty if the level has none
   */
  static Optional<WorldTimerComponent> countdown() {
    return Game.levelEntities(Set.of(WorldTimerComponent.class))
        .filter(entity -> entity.name().equals(COUNTDOWN))
        .findFirst()
        .flatMap(entity -> entity.fetch(WorldTimerComponent.class));
  }

  /**
   * Returns the time of day after the given play time, in German and English format.
   *
   * @param usedMs milliseconds the countdown ran
   * @return e.g. {@code 15:42} and {@code 3:42}, at most {@code 15:59} and {@code 3:59}
   */
  static List<String> times(long usedMs) {
    String minutes = String.format(Locale.ROOT, "%02d", Math.min(59, usedMs / MINUTE_MS));
    return List.of("15:" + minutes, "3:" + minutes);
  }
}
