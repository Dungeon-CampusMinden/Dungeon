package feature.timer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import engine.Entity;
import engine.network.codec.Attributes;
import org.junit.jupiter.api.Test;

/** Tests for the world timer sync. */
class WorldTimerSyncTest {

  /** A stopwatch reaches the client as a stopwatch, not as a countdown. */
  @Test
  void stopwatchReachesTheClientAsStopwatch() {
    WorldTimerSync sync = new WorldTimerSync();
    Entity serverClock = new Entity("shift-clock");
    serverClock.add(WorldTimerComponent.stopwatch(1_234));
    Attributes.Builder state = Attributes.builder();
    sync.write(serverClock, state);
    Entity clientClock = new Entity("shift-clock");
    clientClock.add(WorldTimerComponent.stopwatch(0));

    sync.apply(clientClock, state.build());

    assertEquals(
        WorldTimerComponent.stopwatch(1_234),
        clientClock.fetch(WorldTimerComponent.class).orElseThrow());
  }

  /** A countdown reaches the client with its start and length. */
  @Test
  void countdownReachesTheClientWithItsLength() {
    WorldTimerSync sync = new WorldTimerSync();
    Entity serverClock = new Entity("shift-clock");
    serverClock.add(new WorldTimerComponent(1_234, 3600));
    Attributes.Builder state = Attributes.builder();
    sync.write(serverClock, state);
    Entity clientClock = new Entity("shift-clock");
    clientClock.add(WorldTimerComponent.stopwatch(0));

    sync.apply(clientClock, state.build());

    assertEquals(
        new WorldTimerComponent(1_234, 3600),
        clientClock.fetch(WorldTimerComponent.class).orElseThrow());
  }
}
