package engine.network.delta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.level.utils.Coordinate;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.DeltaSnapshotMessage;
import engine.network.messages.s2c.DoorTileState;
import engine.network.messages.s2c.EntityDelta;
import engine.network.messages.s2c.EntityState;
import engine.network.messages.s2c.EntityStateField;
import engine.network.messages.s2c.InventorySlotState;
import engine.network.messages.s2c.ItemState;
import engine.network.messages.s2c.LevelState;
import engine.network.messages.s2c.SnapshotMessage;
import engine.utils.Direction;
import engine.utils.Point;
import feature.inventory.HealthPotionType;
import feature.inventory.Item;
import feature.inventory.items.ItemPotionHealth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests for field-level snapshot delta compression. */
public class SnapshotDeltaCompressorTest {
  /** Verifies unchanged snapshots produce a delta without changes that leads to the new tick. */
  @Test
  void compressReturnsADeltaWithoutChangesWhenNothingChanged() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).position(new Point(1, 2)).build()),
            new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            11,
            List.of(EntityState.builder().entityId(1).position(new Point(1, 2)).build()),
            new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);

    assertTrue(delta.entityDeltas().isEmpty());
    assertTrue(delta.removedEntityIds().isEmpty());
    assertTrue(delta.levelStateDeltaOptional().isEmpty());
    assertEquals(11, SnapshotDeltaCompressor.materializeSnapshot(baseline, delta).serverTick());
  }

  /** Verifies changed fields are sent without unrelated unchanged fields. */
  @Test
  void compressIncludesOnlyChangedEntityFields() {
    Attributes baselineAttributes = text(Map.of("ui", "unchanged".repeat(300), "step", "1"));
    Attributes currentAttributes =
        text(Map.of("ui", "unchanged".repeat(300), "step", "2", "feedback", "ready"));
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder()
                    .entityId(1)
                    .position(new Point(1, 2))
                    .viewDirection(Direction.LEFT)
                    .currentHealth(5)
                    .attributes(baselineAttributes)
                    .build()),
            new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            11,
            List.of(
                EntityState.builder()
                    .entityId(1)
                    .position(new Point(3, 4))
                    .viewDirection(Direction.LEFT)
                    .currentHealth(5)
                    .attributes(currentAttributes)
                    .build()),
            new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);
    EntityDelta entityDelta = delta.entityDeltas().getFirst();

    assertEquals(1, entityDelta.entityId());
    assertEquals(new Point(3, 4), entityDelta.changedState().position().orElseThrow());
    assertTrue(entityDelta.changedState().viewDirection().isEmpty());
    assertTrue(entityDelta.changedState().currentHealth().isEmpty());
    assertEquals(
        text(Map.of("step", "2", "feedback", "ready")), entityDelta.changedState().attributes());

    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);
    EntityState merged = materialized.entities().getFirst();
    assertEquals(new Point(3, 4), merged.position().orElseThrow());
    assertEquals("LEFT", merged.viewDirection().orElseThrow());
    assertEquals(5, merged.currentHealth().orElseThrow());
    assertEquals(currentAttributes, merged.attributes());
    assertEquals(baselineAttributes, baseline.entities().getFirst().attributes());
  }

  /** Verifies equal typed values in a new snapshot produce no delta. */
  @Test
  void compressSendsNothingForEqualAttributes() {
    SnapshotMessage baseline =
        new SnapshotMessage(10, List.of(typedState()), new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(11, List.of(typedState()), new LevelState(Set.of()));

    assertTrue(SnapshotDeltaCompressor.compress(baseline, current).entityDeltas().isEmpty());
  }

  // A fresh entity state with values of several types, equal to every other one it builds.
  private static EntityState typedState() {
    return EntityState.builder()
        .entityId(1)
        .attributes(
            Attributes.builder()
                .put(Attributes.Key.of("count", Integer.class), 3)
                .put(Attributes.Key.of("since", Long.class), 1234L)
                .put(Attributes.Key.ints("cells"), new ArrayList<>(List.of(1, 2, 3)))
                .build())
        .build();
  }

  private static Attributes text(Map<String, String> values) {
    Attributes.Builder builder = Attributes.builder();
    values.forEach((name, value) -> builder.put(Attributes.Key.of(name, String.class), value));
    return builder.build();
  }

  /** Verifies fields can be explicitly cleared by a delta. */
  @Test
  void compressMarksRemovedFieldsAsCleared() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).tintColor(0x11223344).build()),
            new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            11, List.of(EntityState.builder().entityId(1).build()), new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);
    assertTrue(
        delta.entityDeltas().getFirst().clearedFields().contains(EntityStateField.TINT_COLOR));

    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);
    assertTrue(materialized.entities().getFirst().tintColor().isEmpty());
  }

  /** Verifies removals and level changes are represented in deltas. */
  @Test
  void compressIncludesRemovedEntitiesAndLevelDelta() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder().entityId(1).build(),
                EntityState.builder().entityId(2).build()),
            new LevelState(Set.of(new DoorTileState(new Coordinate(4, 7), false))));
    SnapshotMessage current =
        new SnapshotMessage(
            11,
            List.of(EntityState.builder().entityId(1).build()),
            new LevelState(Set.of(new DoorTileState(new Coordinate(4, 7), true))));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);

    assertEquals(List.of(2), delta.removedEntityIds());
    DoorTileState doorState =
        delta.levelStateDeltaOptional().orElseThrow().doorStates().iterator().next();
    assertEquals(new Coordinate(4, 7), doorState.coordinate());
    assertTrue(doorState.open());
  }

  /** Verifies delta removals include entities created after the full baseline. */
  @Test
  void compressRemovesKnownEntitiesCreatedAfterBaseline() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10, List.of(EntityState.builder().entityId(1).build()), new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            12, List.of(EntityState.builder().entityId(1).build()), new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current, List.of(1, 2));

    assertEquals(List.of(2), delta.removedEntityIds());
  }

  /** Verifies materialized snapshots retain unchanged entities. */
  @Test
  void materializeSnapshotIncludesUnchangedEntities() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder().entityId(1).position(new Point(1, 1)).build(),
                EntityState.builder().entityId(2).position(new Point(2, 2)).build()),
            new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            11,
            List.of(
                EntityState.builder().entityId(1).position(new Point(3, 3)).build(),
                EntityState.builder().entityId(2).position(new Point(2, 2)).build()),
            new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);
    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);

    assertEquals(2, materialized.entities().size());
    assertEquals(new Point(2, 2), entity(materialized, 2).position().orElseThrow());
  }

  /** Verifies materialized snapshots remove deleted entities. */
  @Test
  void materializeSnapshotRemovesEntities() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder().entityId(1).build(),
                EntityState.builder().entityId(2).build()),
            new LevelState(Set.of()));
    DeltaSnapshotMessage delta =
        new DeltaSnapshotMessage(10, 11, List.of(), List.of(2), new LevelState(Set.of()));

    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);

    assertEquals(1, materialized.entities().size());
    assertEquals(1, materialized.entities().getFirst().entityId());
  }

  /** Verifies entity deltas are applied into full materialized entity state. */
  @Test
  void materializeSnapshotAppliesEntityDeltas() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).position(new Point(1, 1)).build()),
            new LevelState(Set.of()));
    DeltaSnapshotMessage delta =
        new DeltaSnapshotMessage(
            10,
            11,
            List.of(
                new EntityDelta(
                    1, EntityState.builder().entityId(1).currentHealth(7).build(), Set.of())),
            List.of(),
            null);

    EntityState materialized =
        SnapshotDeltaCompressor.materializeSnapshot(baseline, delta).entities().getFirst();

    assertEquals(new Point(1, 1), materialized.position().orElseThrow());
    assertEquals(7, materialized.currentHealth().orElseThrow());
  }

  /** Verifies level-state deltas override baseline door states. */
  @Test
  void materializeSnapshotMergesLevelState() {
    Coordinate changed = new Coordinate(1, 2);
    Coordinate unchanged = new Coordinate(3, 4);
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(),
            new LevelState(
                Set.of(new DoorTileState(changed, false), new DoorTileState(unchanged, true))));
    DeltaSnapshotMessage delta =
        new DeltaSnapshotMessage(
            10, 11, List.of(), List.of(), new LevelState(Set.of(new DoorTileState(changed, true))));

    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);

    assertTrue(door(materialized, changed).open());
    assertTrue(door(materialized, unchanged).open());
  }

  /** Verifies position reverts are detected against the acknowledged baseline. */
  @Test
  void compressDetectsPositionRevertAgainstAckedBaseline() {
    SnapshotMessage snapshotA =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).position(new Point(1, 1)).build()),
            new LevelState(Set.of()));
    SnapshotMessage snapshotB =
        new SnapshotMessage(
            11,
            List.of(EntityState.builder().entityId(1).position(new Point(2, 2)).build()),
            new LevelState(Set.of()));

    SnapshotMessage materializedB =
        SnapshotDeltaCompressor.materializeSnapshot(
            snapshotA, SnapshotDeltaCompressor.compress(snapshotA, snapshotB));
    DeltaSnapshotMessage revert = SnapshotDeltaCompressor.compress(materializedB, snapshotA);

    assertEquals(
        new Point(1, 1), revert.entityDeltas().getFirst().changedState().position().orElseThrow());
  }

  /** Verifies door reverts are detected against the acknowledged baseline. */
  @Test
  void compressDetectsDoorRevertAgainstAckedBaseline() {
    Coordinate coordinate = new Coordinate(1, 2);
    SnapshotMessage snapshotA =
        new SnapshotMessage(
            10, List.of(), new LevelState(Set.of(new DoorTileState(coordinate, false))));
    SnapshotMessage snapshotB =
        new SnapshotMessage(
            11, List.of(), new LevelState(Set.of(new DoorTileState(coordinate, true))));

    SnapshotMessage materializedB =
        SnapshotDeltaCompressor.materializeSnapshot(
            snapshotA, SnapshotDeltaCompressor.compress(snapshotA, snapshotB));
    DeltaSnapshotMessage revert = SnapshotDeltaCompressor.compress(materializedB, snapshotA);

    assertFalse(
        revert.levelStateDeltaOptional().orElseThrow().doorStates().iterator().next().open());
  }

  /** Verifies cleared fields are applied in the materialized data snapshot. */
  @Test
  void materializeSnapshotAppliesClearedFieldsAtDataLevel() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder()
                    .entityId(1)
                    .attributes(text(Map.of("state", "active")))
                    .build()),
            new LevelState(Set.of()));
    DeltaSnapshotMessage delta =
        new DeltaSnapshotMessage(
            10,
            11,
            List.of(
                new EntityDelta(
                    1,
                    EntityState.builder().entityId(1).build(),
                    Set.of(EntityStateField.ATTRIBUTES))),
            List.of(),
            null);

    EntityState materialized =
        SnapshotDeltaCompressor.materializeSnapshot(baseline, delta).entities().getFirst();

    assertTrue(materialized.attributes().isEmpty());
  }

  /** Verifies known entity removals are emitted after the baseline. */
  @Test
  void compressIncludesKnownEntityRemovalAfterBaseline() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10, List.of(EntityState.builder().entityId(1).build()), new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            12, List.of(EntityState.builder().entityId(1).build()), new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current, Set.of(1, 2));

    assertEquals(List.of(2), delta.removedEntityIds());
  }

  /** Verifies inventory item-data changes are detected. */
  @Test
  void compressDetectsInventoryItemDataChanges() {
    ItemPotionHealth baselineItem = new ItemPotionHealth(HealthPotionType.WEAK);
    ItemPotionHealth currentItem = new ItemPotionHealth(HealthPotionType.GREATER);
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).inventory(new Item[] {baselineItem}).build()),
            new LevelState(Set.of()));
    SnapshotMessage current =
        new SnapshotMessage(
            11,
            List.of(EntityState.builder().entityId(1).inventory(new Item[] {currentItem}).build()),
            new LevelState(Set.of()));

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);

    assertTrue(delta.entityDeltas().getFirst().changedState().inventory().isPresent());
    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);
    ItemState materializedItem =
        entity(materialized, 1).inventory().orElseThrow().getFirst().item();
    assertEquals(currentItem.itemData(), materializedItem.itemData());
  }

  /** Verifies a delta carries only the changed inventory slots and keeps the others. */
  @Test
  void compressSendsOnlyChangedInventorySlots() {
    Item kept = new ItemPotionHealth(HealthPotionType.WEAK);
    Item added = new ItemPotionHealth(HealthPotionType.GREATER);
    SnapshotMessage baseline = inventorySnapshot(10, kept, null, kept);
    SnapshotMessage current = inventorySnapshot(11, kept, added, null);

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);

    List<InventorySlotState> sent =
        delta.entityDeltas().getFirst().changedState().inventory().orElseThrow();
    assertEquals(List.of(1, 2), sent.stream().map(InventorySlotState::slotIndex).toList());
    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);
    assertEquals(entity(current, 1).inventory(), entity(materialized, 1).inventory());
  }

  /** Verifies an inventory that changed its size replaces the baseline slots. */
  @Test
  void compressReplacesInventoryWithAnotherSize() {
    Item item = new ItemPotionHealth(HealthPotionType.WEAK);
    SnapshotMessage baseline = inventorySnapshot(10, item, item, item);
    SnapshotMessage current = inventorySnapshot(11, item);

    DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);
    SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);

    assertEquals(entity(current, 1).inventory(), entity(materialized, 1).inventory());
  }

  /** Verifies removed attributes clear the baseline before applying remaining values. */
  @Test
  void compressClearsAttributesWhenValuesDisappear() {
    SnapshotMessage baseline =
        new SnapshotMessage(
            10,
            List.of(
                EntityState.builder()
                    .entityId(1)
                    .attributes(text(Map.of("state", "active")))
                    .build()),
            new LevelState(Set.of()));
    for (Attributes attributes : List.of(Attributes.EMPTY, text(Map.of("other", "new")))) {
      SnapshotMessage current =
          new SnapshotMessage(
              11,
              List.of(EntityState.builder().entityId(1).attributes(attributes).build()),
              new LevelState(Set.of()));
      DeltaSnapshotMessage delta = SnapshotDeltaCompressor.compress(baseline, current);
      assertTrue(
          delta.entityDeltas().getFirst().clearedFields().contains(EntityStateField.ATTRIBUTES));
      SnapshotMessage materialized = SnapshotDeltaCompressor.materializeSnapshot(baseline, delta);
      assertEquals(attributes, entity(materialized, 1).attributes());
    }
  }

  /** Regression test for client/server delta flow across A -> B -> A. */
  @Test
  void materializedDeltaFlowSupportsRevertToPreviousState() {
    SnapshotHistory serverHistory = new SnapshotHistory(4);
    SnapshotMessage snapshotA =
        new SnapshotMessage(
            10,
            List.of(EntityState.builder().entityId(1).position(new Point(1, 1)).build()),
            new LevelState(Set.of()));
    SnapshotMessage snapshotB =
        new SnapshotMessage(
            11,
            List.of(EntityState.builder().entityId(1).position(new Point(2, 2)).build()),
            new LevelState(Set.of()));
    serverHistory.add(snapshotA);

    DeltaSnapshotMessage deltaAB =
        SnapshotDeltaCompressor.compress(serverHistory.snapshot(10).orElseThrow(), snapshotB);
    SnapshotMessage materializedB = SnapshotDeltaCompressor.materializeSnapshot(snapshotA, deltaAB);
    serverHistory.add(snapshotB);

    DeltaSnapshotMessage deltaBA =
        SnapshotDeltaCompressor.compress(serverHistory.snapshot(11).orElseThrow(), snapshotA);
    SnapshotMessage materializedA =
        SnapshotDeltaCompressor.materializeSnapshot(materializedB, deltaBA);

    assertEquals(new Point(1, 1), entity(materializedA, 1).position().orElseThrow());
  }

  private static SnapshotMessage inventorySnapshot(int serverTick, Item... slots) {
    return new SnapshotMessage(
        serverTick,
        List.of(EntityState.builder().entityId(1).inventory(slots).build()),
        new LevelState(Set.of()));
  }

  private static EntityState entity(SnapshotMessage snapshot, int entityId) {
    return snapshot.entities().stream()
        .filter(entity -> entity.entityId() == entityId)
        .findFirst()
        .orElseThrow();
  }

  private static DoorTileState door(SnapshotMessage snapshot, Coordinate coordinate) {
    return snapshot.levelState().doorStates().stream()
        .filter(door -> door.coordinate().equals(coordinate))
        .findFirst()
        .orElseThrow();
  }
}
