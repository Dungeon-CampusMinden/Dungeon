package feature.achievements;

import com.badlogic.gdx.scenes.scene2d.Group;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Controls the order and display time of achievement notifications and other notice cards; the
 * cards are only built when their turn comes.
 */
final class AchievementPopupQueue {

  static final long DISPLAY_DURATION_MS = 4500L;

  record Entry(String id, long durationMs, Supplier<Group> card) {}

  record Transition(Optional<Entry> finished, Optional<Entry> started) {}

  private final Deque<Entry> pending = new ArrayDeque<>();
  private Entry active;
  private long activeSince;

  void enqueue(String id, String imagePath) {
    enqueue(id, DISPLAY_DURATION_MS, () -> AchievementPopup.buildCard(imagePath, id));
  }

  void enqueue(String id, long durationMs, Supplier<Group> card) {
    pending.addLast(new Entry(id, durationMs, card));
  }

  Transition advance(long now) {
    Entry finished = null;
    if (active != null && now - activeSince >= active.durationMs()) {
      finished = active;
      active = null;
    }

    Entry started = null;
    if (active == null && !pending.isEmpty()) {
      started = pending.removeFirst();
      active = started;
      activeSince = now;
    }
    return new Transition(Optional.ofNullable(finished), Optional.ofNullable(started));
  }
}
