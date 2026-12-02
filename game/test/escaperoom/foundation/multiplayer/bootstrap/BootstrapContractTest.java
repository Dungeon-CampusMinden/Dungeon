package escaperoom.foundation.multiplayer.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.components.PositionComponent;
import engine.network.EntityStateSyncs;
import engine.network.MessageDispatcher;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.EntitySpawnBatch;
import engine.network.messages.s2c.EntitySpawnEvent;
import engine.utils.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Room-identity marker and normal initial-batch bootstrap contracts. */
final class BootstrapContractTest {
  private static final String ROOM_INPUT_SHA_256 = "a".repeat(64);

  @AfterEach
  void resetSyncs() {
    EntityStateSyncs.use(List.of());
  }

  @Test
  void roomIdentityIsRawCanonicalMarkerMetadata() {
    Entity markerEntity = new Entity("foundation-bootstrap-marker");
    EntityStateSyncs.use(List.of(new BootstrapMarkerSync(markerEntity, ROOM_INPUT_SHA_256)));

    assertTrue(EntityStateSyncs.replicates(markerEntity));
    EntitySpawnEvent marker = EntityStateSyncs.spawnEvent(markerEntity);
    assertEquals(
        Attributes.builder().put(BootstrapMarker.KEY, ROOM_INPUT_SHA_256).build(),
        marker.attributes());
    assertEquals(ROOM_INPUT_SHA_256, BootstrapMarker.decode(marker));
    assertThrows(
        IllegalArgumentException.class,
        () -> new BootstrapMarkerSync(markerEntity, ROOM_INPUT_SHA_256.toUpperCase()));
    assertThrows(
        IllegalArgumentException.class, () -> BootstrapMarker.decode(marker(50, "a".repeat(63))));
  }

  @Test
  void buffersUntilMarkerAndPreservesOrdinaryEntityOrderAcrossBatches() {
    MessageDispatcher dispatcher = new MessageDispatcher();
    List<EntitySpawnEvent> released = new ArrayList<>();
    List<String> failures = new ArrayList<>();
    dispatcher.registerHandler(EntitySpawnEvent.class, (session, event) -> released.add(event));
    AtomicReference<String> receivedIdentity = new AtomicReference<>();
    ClientBootstrapCoordinator coordinator =
        new ClientBootstrapCoordinator(dispatcher, receivedIdentity::set, failures::add);
    coordinator.install();
    EntitySpawnEvent marker = marker(50, ROOM_INPUT_SHA_256);
    EntitySpawnEvent first = EntitySpawnEvent.builder().entityId(1).build();
    EntitySpawnEvent second =
        EntitySpawnEvent.builder()
            .entityId(2)
            .positionComponent(new PositionComponent(new Point(4, 5)))
            .build();
    EntitySpawnEvent third =
        EntitySpawnEvent.builder()
            .entityId(3)
            .attributes(
                Attributes.builder()
                    .put(Attributes.Key.of("ordinary", String.class), "state")
                    .build())
            .build();
    EntitySpawnEvent fourth = EntitySpawnEvent.builder().entityId(4).build();

    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(first, second)));

    assertTrue(released.isEmpty());
    assertFalse(coordinator.bootstrapComplete());
    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(third, marker, fourth)));

    assertEquals(List.of(first, second, third, marker, fourth), released);
    assertEquals(ROOM_INPUT_SHA_256, receivedIdentity.get());
    assertTrue(failures.isEmpty());
    assertTrue(coordinator.bootstrapComplete());

    EntitySpawnEvent followup = EntitySpawnEvent.builder().entityId(5).build();
    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(followup)));

    assertEquals(List.of(first, second, third, marker, fourth, followup), released);
  }

  @Test
  void resetDropsOldBufferedSpawnsAndRetainsRoomIdentity() {
    MessageDispatcher dispatcher = new MessageDispatcher();
    List<EntitySpawnEvent> released = new ArrayList<>();
    List<String> failures = new ArrayList<>();
    dispatcher.registerHandler(EntitySpawnEvent.class, (session, event) -> released.add(event));
    ClientBootstrapCoordinator coordinator =
        new ClientBootstrapCoordinator(dispatcher, roomInputSha256 -> {}, failures::add);
    coordinator.install();
    EntitySpawnEvent marker = marker(50, ROOM_INPUT_SHA_256);
    EntitySpawnEvent abandoned = EntitySpawnEvent.builder().entityId(1).build();
    EntitySpawnEvent current = EntitySpawnEvent.builder().entityId(2).build();

    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(marker)));
    coordinator.resetConnection();
    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(abandoned)));
    coordinator.resetConnection();
    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(current, marker)));

    assertEquals(List.of(marker, current, marker), released);
    assertTrue(failures.isEmpty());
    assertTrue(coordinator.bootstrapComplete());

    EntitySpawnEvent changedMarker = marker(51, "b".repeat(64));
    EntitySpawnEvent rejected = EntitySpawnEvent.builder().entityId(3).build();
    coordinator.resetConnection();
    dispatcher.dispatch(null, new EntitySpawnBatch(List.of(rejected, changedMarker)));

    assertEquals(List.of(marker, current, marker), released);
    assertEquals(1, failures.size());
    assertFalse(coordinator.bootstrapComplete());
  }

  // A spawn event that carries the marker attribute alone.
  private static EntitySpawnEvent marker(final int entityId, final String roomInputSha256) {
    return EntitySpawnEvent.builder()
        .entityId(entityId)
        .attributes(Attributes.builder().put(BootstrapMarker.KEY, roomInputSha256).build())
        .build();
  }
}
