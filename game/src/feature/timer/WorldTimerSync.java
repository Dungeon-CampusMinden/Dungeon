package feature.timer;

import engine.Entity;
import engine.Game;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;

/**
 * Carries the fixed values of a {@link WorldTimerComponent} through spawns and snapshots. Clients
 * compute the remaining time from their synchronized play clock, so only a start, a duration, a
 * freeze point and the direction travel.
 */
public final class WorldTimerSync implements EntityStateSync {

  /** Active play time at which the countdown began. */
  public static final Attributes.Key<Long> STARTED_AT =
      Attributes.Key.of("worldTimer.startedAt", Long.class);

  /** Countdown length in seconds. */
  public static final Attributes.Key<Integer> DURATION =
      Attributes.Key.of("worldTimer.duration", Integer.class);

  /** Active play time at which the countdown froze, absent while it runs. */
  public static final Attributes.Key<Long> STOPPED_AT =
      Attributes.Key.of("worldTimer.stoppedAt", Long.class);

  /** Whether the timer is a stopwatch. */
  public static final Attributes.Key<Boolean> COUNTS_UP =
      Attributes.Key.of("worldTimer.countsUp", Boolean.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(WorldTimerComponent.class)
        .ifPresent(timer -> {
          state
              .put(STARTED_AT, timer.startedAtActiveMs())
              .put(DURATION, timer.duration())
              .put(COUNTS_UP, timer.countsUp());
          if (timer.stoppedAtActiveMs() != Long.MAX_VALUE) {
            state.put(STOPPED_AT, timer.stoppedAtActiveMs());
          }
        });
  }

  /** Updates the client countdown; an invalid duration leaves the last valid countdown intact. */
  @Override
  public void apply(Entity entity, Attributes state) {
    Long startedAt = state.find(STARTED_AT).orElse(null);
    if (startedAt == null) return;
    WorldTimerComponent received =
        new WorldTimerComponent(
            startedAt,
            state.require(DURATION),
            state.find(STOPPED_AT).orElse(Long.MAX_VALUE),
            state.require(COUNTS_UP));
    if (received.duration() < 0) return;
    if (entity.fetch(WorldTimerComponent.class).filter(received::equals).isEmpty()) {
      entity.add(received);
    }
    // Games that do not set up timers themselves still draw them.
    if (!Game.systems().containsKey(WorldTimerSystem.class)) Game.add(new WorldTimerSystem());
  }
}
