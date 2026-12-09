package engine.network.delta;

import engine.level.utils.Coordinate;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.DeltaSnapshotMessage;
import engine.network.messages.s2c.DoorTileState;
import engine.network.messages.s2c.EntityDelta;
import engine.network.messages.s2c.EntityState;
import engine.network.messages.s2c.EntityStateField;
import engine.network.messages.s2c.InventorySlotState;
import engine.network.messages.s2c.LevelState;
import engine.network.messages.s2c.ShaderComponentState;
import engine.network.messages.s2c.SnapshotMessage;
import engine.utils.Point;
import engine.utils.Vector2;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

/** Builds and applies field-level deltas between full snapshot baselines and current snapshots. */
public final class SnapshotDeltaCompressor {

  private SnapshotDeltaCompressor() {}

  /**
   * Creates a delta from a full baseline snapshot to the current full snapshot.
   *
   * @param baseline full snapshot used as the delta base
   * @param current current full snapshot
   * @return the delta from the baseline; without changes when nothing changed
   */
  public static DeltaSnapshotMessage compress(SnapshotMessage baseline, SnapshotMessage current) {
    Objects.requireNonNull(baseline, "baseline");
    return compress(baseline, current, entitiesById(baseline).keySet());
  }

  /**
   * Creates a delta from a full baseline snapshot to the current full snapshot.
   *
   * <p>The known entity IDs include all entities sent to the client since the current full
   * baseline. This lets the delta report removals for entities that were created after the baseline
   * and removed before the next full snapshot.
   *
   * @param baseline full snapshot used as the delta base
   * @param current current full snapshot
   * @param knownEntityIds entity IDs sent to the client since the full baseline
   * @return the delta from the baseline; without changes when nothing changed
   */
  public static DeltaSnapshotMessage compress(
      SnapshotMessage baseline, SnapshotMessage current, Collection<Integer> knownEntityIds) {
    Objects.requireNonNull(baseline, "baseline");
    Objects.requireNonNull(current, "current");
    Objects.requireNonNull(knownEntityIds, "knownEntityIds");

    Map<Integer, EntityState> baselineEntities = entitiesById(baseline);
    Map<Integer, EntityState> currentEntities = entitiesById(current);

    List<EntityDelta> entityDeltas = new ArrayList<>();
    for (EntityState currentState : current.entities()) {
      EntityState baselineState = baselineEntities.get(currentState.entityId());
      if (baselineState == null) {
        entityDeltas.add(new EntityDelta(currentState.entityId(), copyOf(currentState), Set.of()));
        continue;
      }
      createEntityDelta(baselineState, currentState).ifPresent(entityDeltas::add);
    }

    Set<Integer> removableEntityIds = new LinkedHashSet<>(baselineEntities.keySet());
    removableEntityIds.addAll(knownEntityIds);
    List<Integer> removedEntityIds =
        removableEntityIds.stream().filter(id -> !currentEntities.containsKey(id)).toList();
    LevelState levelStateDelta = levelStateDelta(baseline.levelState(), current.levelState());

    return new DeltaSnapshotMessage(
        baseline.serverTick(),
        current.serverTick(),
        entityDeltas,
        removedEntityIds,
        levelStateDelta);
  }

  /**
   * Materializes a complete snapshot by applying a delta to a retained full baseline.
   *
   * @param baseline full snapshot used as the delta base
   * @param delta delta snapshot to apply
   * @return full snapshot representing {@code delta.serverTick()}
   */
  public static SnapshotMessage materializeSnapshot(
      SnapshotMessage baseline, DeltaSnapshotMessage delta) {
    Objects.requireNonNull(baseline, "baseline");
    Objects.requireNonNull(delta, "delta");
    if (baseline.serverTick() != delta.baseTick()) {
      throw new IllegalArgumentException(
          "Delta base tick "
              + delta.baseTick()
              + " does not match baseline tick "
              + baseline.serverTick()
              + ".");
    }

    Map<Integer, EntityState> materializedEntities = entitiesById(baseline);
    delta.removedEntityIds().forEach(materializedEntities::remove);
    for (EntityDelta entityDelta : delta.entityDeltas()) {
      EntityState baselineState = materializedEntities.get(entityDelta.entityId());
      EntityState materializedState =
          baselineState == null
              ? copyOf(entityDelta.changedState())
              : mergeEntityState(baselineState, entityDelta);
      materializedEntities.put(entityDelta.entityId(), materializedState);
    }

    LevelState materializedLevelState =
        materializeLevelState(baseline.levelState(), delta.levelStateDelta());
    return new SnapshotMessage(
        delta.serverTick(), new ArrayList<>(materializedEntities.values()), materializedLevelState);
  }

  private static Optional<EntityDelta> createEntityDelta(
      EntityState baseline, EntityState current) {
    EntityState.Builder builder = EntityState.builder().entityId(current.entityId());
    EnumSet<EntityStateField> clearedFields = EnumSet.noneOf(EntityStateField.class);
    boolean hasChangedFields = false;

    hasChangedFields |=
        diffOptional(
            baseline.entityName(),
            current.entityName(),
            builder::entityName,
            clearedFields,
            EntityStateField.ENTITY_NAME);
    hasChangedFields |=
        diffOptional(
            baseline.position(),
            current.position(),
            builder::position,
            clearedFields,
            EntityStateField.POSITION);
    hasChangedFields |=
        diffOptional(
            baseline.viewDirection(),
            current.viewDirection(),
            builder::viewDirection,
            clearedFields,
            EntityStateField.VIEW_DIRECTION);
    hasChangedFields |=
        diffOptional(
            baseline.rotation(),
            current.rotation(),
            builder::rotation,
            clearedFields,
            EntityStateField.ROTATION);
    hasChangedFields |=
        diffOptional(
            baseline.scale(),
            current.scale(),
            builder::scale,
            clearedFields,
            EntityStateField.SCALE,
            SnapshotDeltaCompressor::vectorEquals);
    hasChangedFields |=
        diffOptional(
            baseline.currentHealth(),
            current.currentHealth(),
            builder::currentHealth,
            clearedFields,
            EntityStateField.CURRENT_HEALTH);
    hasChangedFields |=
        diffOptional(
            baseline.maxHealth(),
            current.maxHealth(),
            builder::maxHealth,
            clearedFields,
            EntityStateField.MAX_HEALTH);
    hasChangedFields |=
        diffOptional(
            baseline.currentMana(),
            current.currentMana(),
            builder::currentMana,
            clearedFields,
            EntityStateField.CURRENT_MANA);
    hasChangedFields |=
        diffOptional(
            baseline.maxMana(),
            current.maxMana(),
            builder::maxMana,
            clearedFields,
            EntityStateField.MAX_MANA);
    hasChangedFields |=
        diffOptional(
            baseline.stateName(),
            current.stateName(),
            builder::stateName,
            clearedFields,
            EntityStateField.STATE_NAME);
    hasChangedFields |=
        diffOptional(
            baseline.tintColor(),
            current.tintColor(),
            builder::tintColor,
            clearedFields,
            EntityStateField.TINT_COLOR);
    hasChangedFields |= diffInventory(baseline, current, builder, clearedFields);
    hasChangedFields |= diffAttributes(baseline, current, builder, clearedFields);
    hasChangedFields |=
        diffOptional(
            baseline.shaderComponent(),
            current.shaderComponent(),
            builder::shaderComponent,
            clearedFields,
            EntityStateField.SHADER_COMPONENT);

    if (!hasChangedFields && clearedFields.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(new EntityDelta(current.entityId(), builder.build(), clearedFields));
  }

  private static boolean diffAttributes(
      EntityState baseline,
      EntityState current,
      EntityState.Builder builder,
      Set<EntityStateField> clearedFields) {
    Attributes before = baseline.attributes();
    Attributes after = current.attributes();
    if (before.equals(after)) return false;
    if (!after.names().containsAll(before.names())) {
      // Reset before applying replacements when values disappeared from the baseline.
      clearedFields.add(EntityStateField.ATTRIBUTES);
      builder.attributes(after);
    } else {
      builder.attributes(after.changedFrom(before));
    }
    return true;
  }

  private static boolean diffInventory(
      EntityState baseline,
      EntityState current,
      EntityState.Builder builder,
      Set<EntityStateField> clearedFields) {
    Optional<List<InventorySlotState>> before = baseline.inventory();
    Optional<List<InventorySlotState>> after = current.inventory();
    if (before.isEmpty() || after.isEmpty()) {
      return diffOptional(
          before, after, builder::inventorySlots, clearedFields, EntityStateField.INVENTORY);
    }
    if (before.get().size() != after.get().size()) {
      // Reset before applying the new slots when the inventory changed its size.
      clearedFields.add(EntityStateField.INVENTORY);
      builder.inventorySlots(after.get());
      return true;
    }
    // Only the changed slots: a whole inventory of items with data rarely fits a datagram.
    List<InventorySlotState> changed =
        after.get().stream().filter(slot -> !before.get().contains(slot)).toList();
    if (changed.isEmpty()) return false;
    builder.inventorySlots(changed);
    return true;
  }

  private static <T> boolean diffOptional(
      Optional<T> baseline,
      Optional<T> current,
      Consumer<T> setter,
      Set<EntityStateField> clearedFields,
      EntityStateField field) {
    return diffOptional(baseline, current, setter, clearedFields, field, Objects::equals);
  }

  private static <T> boolean diffOptional(
      Optional<T> baseline,
      Optional<T> current,
      Consumer<T> setter,
      Set<EntityStateField> clearedFields,
      EntityStateField field,
      BiPredicate<T, T> equality) {
    if (current.isPresent()) {
      T currentValue = current.orElseThrow();
      if (baseline.isEmpty() || !equality.test(baseline.orElseThrow(), currentValue)) {
        setter.accept(currentValue);
        return true;
      }
    } else if (baseline.isPresent()) {
      clearedFields.add(field);
    }
    return false;
  }

  private static EntityState mergeEntityState(EntityState baseline, EntityDelta delta) {
    MutableEntityState mutable = MutableEntityState.from(baseline);
    delta.clearedFields().forEach(mutable::clear);
    mutable.apply(delta.changedState());
    return mutable.build();
  }

  private static EntityState copyOf(EntityState state) {
    return MutableEntityState.from(state).build();
  }

  private static Map<Integer, EntityState> entitiesById(SnapshotMessage snapshot) {
    Map<Integer, EntityState> result = new LinkedHashMap<>();
    for (EntityState entityState : snapshot.entities()) {
      result.put(entityState.entityId(), entityState);
    }
    return result;
  }

  private static LevelState levelStateDelta(LevelState baseline, LevelState current) {
    Map<Coordinate, DoorTileState> baselineDoors = doorStatesByCoordinate(baseline);
    Set<DoorTileState> changedDoorStates = new LinkedHashSet<>();
    for (DoorTileState currentDoor : current.doorStates()) {
      DoorTileState baselineDoor = baselineDoors.get(currentDoor.coordinate());
      if (baselineDoor == null || baselineDoor.open() != currentDoor.open()) {
        changedDoorStates.add(currentDoor);
      }
    }
    return changedDoorStates.isEmpty() ? null : new LevelState(changedDoorStates);
  }

  private static Map<Coordinate, DoorTileState> doorStatesByCoordinate(LevelState levelState) {
    Map<Coordinate, DoorTileState> result = new LinkedHashMap<>();
    for (DoorTileState doorState : levelState.doorStates()) {
      result.put(doorState.coordinate(), doorState);
    }
    return result;
  }

  private static LevelState materializeLevelState(LevelState baseline, LevelState delta) {
    if (delta == null) {
      return baseline;
    }
    Map<Coordinate, DoorTileState> materializedDoors = doorStatesByCoordinate(baseline);
    for (DoorTileState doorState : delta.doorStates()) {
      materializedDoors.put(doorState.coordinate(), doorState);
    }
    return new LevelState(new LinkedHashSet<>(materializedDoors.values()));
  }

  private static boolean vectorEquals(Vector2 left, Vector2 right) {
    return Float.compare(left.x(), right.x()) == 0 && Float.compare(left.y(), right.y()) == 0;
  }

  private static final class MutableEntityState {
    private int entityId;
    private String entityName;
    private Point position;
    private String viewDirection;
    private Float rotation;
    private Vector2 scale;
    private Integer currentHealth;
    private Integer maxHealth;
    private Float currentMana;
    private Float maxMana;
    private String stateName;
    private Integer tintColor;
    private List<InventorySlotState> inventory;
    private Attributes attributes = Attributes.EMPTY;
    private ShaderComponentState shaderComponent;

    static MutableEntityState from(EntityState state) {
      MutableEntityState mutable = new MutableEntityState();
      mutable.entityId = state.entityId();
      mutable.apply(state);
      return mutable;
    }

    void apply(EntityState state) {
      state.entityName().ifPresent(value -> entityName = value);
      state.position().ifPresent(value -> position = value);
      state.viewDirection().ifPresent(value -> viewDirection = value);
      state.rotation().ifPresent(value -> rotation = value);
      state.scale().ifPresent(value -> scale = value);
      state.currentHealth().ifPresent(value -> currentHealth = value);
      state.maxHealth().ifPresent(value -> maxHealth = value);
      state.currentMana().ifPresent(value -> currentMana = value);
      state.maxMana().ifPresent(value -> maxMana = value);
      state.stateName().ifPresent(value -> stateName = value);
      state.tintColor().ifPresent(value -> tintColor = value);
      state.inventory().ifPresent(this::applyInventory);
      if (!state.attributes().isEmpty()) {
        attributes = Attributes.builder().putAll(attributes).putAll(state.attributes()).build();
      }
      state.shaderComponent().ifPresent(value -> shaderComponent = value);
    }

    private void applyInventory(List<InventorySlotState> slots) {
      if (inventory == null) {
        inventory = List.copyOf(slots);
        return;
      }
      List<InventorySlotState> merged = new ArrayList<>(inventory);
      slots.forEach(slot -> merged.set(slot.slotIndex(), slot));
      inventory = List.copyOf(merged);
    }

    void clear(EntityStateField field) {
      switch (field) {
        case ENTITY_NAME -> entityName = null;
        case POSITION -> position = null;
        case VIEW_DIRECTION -> viewDirection = null;
        case ROTATION -> rotation = null;
        case SCALE -> scale = null;
        case CURRENT_HEALTH -> currentHealth = null;
        case MAX_HEALTH -> maxHealth = null;
        case CURRENT_MANA -> currentMana = null;
        case MAX_MANA -> maxMana = null;
        case STATE_NAME -> stateName = null;
        case TINT_COLOR -> tintColor = null;
        case INVENTORY -> inventory = null;
        case ATTRIBUTES -> attributes = Attributes.EMPTY;
        case SHADER_COMPONENT -> shaderComponent = null;
      }
    }

    EntityState build() {
      EntityState.Builder builder = EntityState.builder().entityId(entityId);
      setIfNotNull(entityName, builder::entityName);
      setIfNotNull(position, builder::position);
      setIfNotNull(viewDirection, builder::viewDirection);
      setIfNotNull(rotation, builder::rotation);
      setIfNotNull(scale, builder::scale);
      setIfNotNull(currentHealth, builder::currentHealth);
      setIfNotNull(maxHealth, builder::maxHealth);
      setIfNotNull(currentMana, builder::currentMana);
      setIfNotNull(maxMana, builder::maxMana);
      setIfNotNull(stateName, builder::stateName);
      setIfNotNull(tintColor, builder::tintColor);
      setIfNotNull(inventory, builder::inventorySlots);
      builder.attributes(attributes);
      setIfNotNull(shaderComponent, builder::shaderComponent);
      return builder.build();
    }

    private static <T> void setIfNotNull(T value, Consumer<T> setter) {
      if (value != null) {
        setter.accept(value);
      }
    }
  }
}
