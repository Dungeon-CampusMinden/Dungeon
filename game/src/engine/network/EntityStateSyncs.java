package engine.network;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.EntitySpawnEvent;
import engine.utils.logging.DungeonLogger;
import feature.collision.CollideSync;
import feature.interaction.InteractionSync;
import feature.interaction.combinationlock.CombinationLockSync;
import feature.interaction.keypad.KeypadSync;
import feature.puzzle.PuzzleNetworkSync;
import feature.save.SaveSync;
import feature.timer.WorldTimerSync;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The registered {@link EntityStateSync}s: the engine's, plus those of the running room.
 *
 * <p>A room passes its syncs to its starter, which registers them in every runtime through {@link
 * #use(List)}. Spawn events and snapshots write and apply entity state only through this list.
 */
public final class EntityStateSyncs {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(EntityStateSyncs.class);

  // The syncs of the engine's features, registered in every game.
  private static final List<EntityStateSync> ENGINE =
      List.of(
          new InteractionSync(),
          new CollideSync(),
          new ControlsLockSync(),
          new PuzzleNetworkSync(),
          new KeypadSync(),
          new CombinationLockSync(),
          new SaveSync(),
          new WorldTimerSync());

  private static volatile List<EntityStateSync> syncs = ENGINE;

  private EntityStateSyncs() {}

  /**
   * Registers the syncs of a room next to the engine's, replacing those of an earlier call.
   *
   * @param roomSyncs the room's syncs, empty for none
   */
  public static void use(List<EntityStateSync> roomSyncs) {
    List<EntityStateSync> all = new ArrayList<>(ENGINE);
    all.addAll(roomSyncs);
    syncs = List.copyOf(all);
  }

  /**
   * Returns whether the server replicates an entity to the clients: a non-local entity with a
   * position and a draw component, or one a registered sync {@link EntityStateSync#claims claims}.
   *
   * @param entity server-side entity
   * @return true if clients get spawn events and snapshot state for the entity
   */
  public static boolean replicates(Entity entity) {
    if (entity.isLocal()) return false;
    if (entity.isPresent(PositionComponent.class) && entity.isPresent(DrawComponent.class)) {
      return true;
    }
    return syncs.stream().anyMatch(sync -> sync.claims(entity));
  }

  /**
   * Builds the spawn event of an entity the server replicates, with the state the registered syncs
   * write (server).
   *
   * @param entity server-side entity, already selected by {@link #replicates}
   * @return the entity's spawn event
   */
  public static EntitySpawnEvent spawnEvent(Entity entity) {
    return new EntitySpawnEvent(entity, write(entity));
  }

  /**
   * Writes the state of an entity with every registered sync (server).
   *
   * @param entity server-side entity
   * @return the written values
   */
  public static Attributes write(Entity entity) {
    Attributes.Builder state = Attributes.builder();
    each("write the state of entity", entity.id(), sync -> sync.write(entity, state));
    return state.build();
  }

  /**
   * Prepares the resources of a spawned entity with every registered sync (client).
   *
   * @param state the entity's synchronized state
   */
  public static void prepare(Attributes state) {
    each("prepare", state, sync -> sync.prepare(state));
  }

  /**
   * Applies the complete state of an entity with every registered sync (client).
   *
   * @param entity client-side entity
   * @param state the entity's synchronized state
   */
  public static void apply(Entity entity, Attributes state) {
    each("apply the state of entity", entity.id(), sync -> sync.apply(entity, state));
  }

  // Runs the call for every sync; a sync that fails, e.g. on an invalid value, is logged and
  // leaves the others unaffected.
  private static void each(String action, Object subject, Consumer<EntityStateSync> call) {
    for (EntityStateSync sync : syncs) {
      try {
        call.accept(sync);
      } catch (RuntimeException e) {
        LOGGER.warn("{} could not {} {}", sync.getClass().getSimpleName(), action, subject, e);
      }
    }
  }
}
