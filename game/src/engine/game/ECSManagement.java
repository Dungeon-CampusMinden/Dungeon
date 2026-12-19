package engine.game;

import com.badlogic.gdx.Gdx;
import engine.Component;
import engine.Entity;
import engine.Game;
import engine.System;
import engine.components.PlayerComponent;
import engine.network.EntityStateSyncs;
import engine.network.messages.s2c.EntityDespawnEvent;
import engine.network.server.SoundTracker;
import engine.systems.DrawSystem;
import engine.systems.FrictionSystem;
import engine.systems.LevelSystem;
import engine.systems.MoveSystem;
import engine.systems.PositionSystem;
import engine.systems.SoundSystem;
import engine.systems.VelocitySystem;
import engine.utils.EntityIdProvider;
import engine.utils.EntitySystemMapper;
import engine.utils.logging.DungeonLogger;
import feature.achievements.AchievementPopupSystem;
import feature.interaction.InteractionFeedbackSystem;
import feature.questlog.QuestLogSyncSystem;
import feature.shader.ShaderSyncSystem;
import feature.shader.ShaderSystem;
import feature.systems.AttachmentSystem;
import feature.systems.CollisionSystem;
import feature.systems.EventScheduler;
import feature.systems.HudSystem;
import feature.systems.LevelTickSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * The class responsible for managing the ECS (Entity-Component-System) in the game.
 *
 * <p>It stores the {@link System systems} and the {@link Entity entities}.
 *
 * <p>For Entity management use: {@link #add(Entity)}, {@link #remove(Entity)} or {@link
 * #removeAllEntities()}
 *
 * <p>For System management use: {@link #add(System)}, {@link #remove(Class)} or {@link
 * #removeAllSystems()}
 *
 * <p>Get access via: {@link #entities()}, {@link #systems()}
 *
 * <p>All API methods can also be accessed via the {@link engine.Game} class.
 */
public final class ECSManagement {
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(ECSManagement.class);
  private static final Map<Class<? extends System>, System> SYSTEMS = new LinkedHashMap<>();
  private static final Map<Integer, Entity> allEntities = new LinkedHashMap<>();
  // System callbacks can add mappers via entities(Set), so the mappers are informed from a copy.
  private static final Set<EntitySystemMapper> entityFilters = new HashSet<>();

  private static int currentTick = 0;
  private static System.AuthoritativeSide currentExecutionSide = System.AuthoritativeSide.BOTH;

  /**
   * Essential systems that are always added to the game, in every runtime.
   *
   * <p>Essential systems are systems that are required for the game to function properly. {@link
   * SystemOrder} decides when each of them executes.
   */
  private static final System[] ESSENTIAL_SYSTEMS = {
    new LevelSystem(),
    new SoundSystem(),
    ShaderSystem.getInstance(),
    new ShaderSyncSystem(),
    DrawSystem.getInstance(),
    new EventScheduler(),
    new LevelTickSystem(),
    new InteractionFeedbackSystem(),
    new QuestLogSyncSystem(),
    new AchievementPopupSystem(),
    HudSystem.getInstance(),
    new PositionSystem(),
    new FrictionSystem(),
    new VelocitySystem(),
    new MoveSystem(),
    new CollisionSystem(),
    new AttachmentSystem()
  };

  static {
    entityFilters.add(new EntitySystemMapper());
    for (System system : ESSENTIAL_SYSTEMS) {
      ECSManagement.add(system);
    }
  }

  /**
   * Inform each {@link System} that the given Entity has changes on component bases.
   *
   * <p>If necessary, the {@link System}s will trigger {@link System#triggerOnAdd(Entity)} or {@link
   * System#triggerOnRemove(Entity)}.
   *
   * @param entity the entity that has changes in its Component Collection.
   */
  public static void informAboutChanges(Entity entity) {
    if (entities().anyMatch(entity1 -> entity1.equals(entity))) {
      List.copyOf(entityFilters).forEach(f -> f.update(entity));
      LOGGER.info(entity + " informed the Game about component changes.");
    }
  }

  /**
   * The given entity will be added to the game.
   *
   * <p>If given entity has an id that is already used by another entity, an {@link
   * IllegalArgumentException} will be thrown.
   *
   * <p>For each {@link System}, it will be checked if the {@link System} will process this entity.
   *
   * <p>If necessary, the {@link System} will trigger {@link System#triggerOnAdd(Entity)} .
   *
   * @param entity the entity to add.
   * @return added entity for chaining
   * @throws IllegalArgumentException if an entity with the same id already exists in the game.
   */
  public static Entity add(Entity entity) {
    // Prevent duplicate IDs for different entity instances
    boolean duplicateIdExists = allEntities.containsKey(entity.id());
    if (duplicateIdExists)
      throw new IllegalArgumentException(
          "An Entity with id " + entity.id() + " already exists in the game.");

    // Ensure the provider knows about this id (idempotent).
    EntityIdProvider.ensureRegistered(entity.id());
    allEntities.put(entity.id(), entity);
    List.copyOf(entityFilters).forEach(f -> f.add(entity));
    LOGGER.info(entity + " will be added to the Game.");

    try {
      if (Game.network().isServer() && EntityStateSyncs.replicates(entity)) {
        Game.network().broadcast(EntityStateSyncs.spawnEvent(entity), true);
      }
    } catch (IllegalStateException e) {
      LOGGER.error("Failed to broadcast entity spawn for {}: {}", entity, e.getMessage());
      // Continue without broadcasting, for unit tests
    }

    return entity;
  }

  /**
   * The given entity will be removed from the game.
   *
   * <p>If necessary, the {@link System}s will trigger {@link System#triggerOnAdd(Entity)} .
   *
   * <p>On a multiplayer server, the entity's looping sounds stop on the clients that play them, and
   * clients remove the entity if it {@link EntityStateSyncs#replicates replicates}.
   *
   * @param entity the entity to remove
   * @return removed entity for chaining
   */
  public static Entity remove(Entity entity) {
    if (allEntities.remove(entity.id(), entity)) {
      List.copyOf(entityFilters).forEach(f -> f.remove(entity));
      EntityIdProvider.unregister(entity.id());
      SoundTracker.instance().entityRemoved(entity.id());
      LOGGER.info(entity + " will be removed from the Game.");
    }

    try {
      // Entities that do not replicate never reached the clients, e.g. a dialog's owner entity,
      // or snapshots already removed them there after they stopped replicating.
      if (Game.network().isServer() && EntityStateSyncs.replicates(entity)) {
        Game.network()
            .broadcast(new EntityDespawnEvent(entity.id(), "Entity removed from game"), true);
      }
    } catch (IllegalStateException e) {
      LOGGER.error("Failed to broadcast entity despawn for {}: {}", entity, e.getMessage());
      // Continue without broadcasting, for unit tests
    }

    return entity;
  }

  /**
   * Create a new {@link EntitySystemMapper} with the given filter rules.
   *
   * <p>The {@link EntitySystemMapper} will be added to {@link #entityFilters}.
   *
   * <p>Every entity in the game will be tried to add with {@link EntitySystemMapper#add(Entity)},
   * including one that is still being added and not yet known to the other mappers.
   *
   * <p>This function will not check if an {@link EntitySystemMapper} with the same rules already
   * exists. If an {@link EntitySystemMapper} exists, it will not be replaced, and the {@link
   * EntitySystemMapper} created in this function will be lost.
   *
   * @param filter Set of Component classes that define the filter rules.
   * @return the created {@link EntitySystemMapper}.
   */
  private static EntitySystemMapper createNewEntitySystemMapper(
      Set<Class<? extends Component>> filter) {
    EntitySystemMapper mapper = new EntitySystemMapper(filter);
    entityFilters.add(mapper);
    allEntities.values().forEach(mapper::add);
    return mapper;
  }

  /**
   * Add a {@link System} to the game.
   *
   * <p>If a System is added to the game, the {@link System#execute} method will be called every
   * world tick, or every frame if the system {@link System#runsPerFrame() runs per frame}.
   *
   * <p>Additionally, the system will be informed about all new, changed, and removed entities.
   *
   * <p>The game can only store one system of each system type. A system of a type that is already
   * stored replaces the stored one.
   *
   * <p>{@link SystemOrder} decides when the system executes, regardless of when it is added.
   *
   * @param system the System to add
   * @return an optional that contains the previous existing system of the given system class, if
   *     one exists
   * @see System
   * @see Optional
   */
  public static Optional<System> add(final System system) {
    System currentSystem = SYSTEMS.put(system.getClass(), system);
    if (currentSystem == system) return Optional.of(currentSystem);
    if (currentSystem != null) List.copyOf(entityFilters).forEach(f -> f.remove(currentSystem));
    sortSystems();
    // add to existing filter or create new filter if no matching exists
    Optional<EntitySystemMapper> filter =
        entityFilters.stream().filter(f -> f.equals(system.filterRules())).findFirst();
    filter.ifPresentOrElse(
        f -> f.add(system), () -> createNewEntitySystemMapper(system.filterRules()).add(system));
    LOGGER.info("A new {} was added to the game", system.getClass().getName());
    return Optional.ofNullable(currentSystem);
  }

  /**
   * Puts the systems into the order of {@link SystemOrder}.
   *
   * <p>The sort is stable: systems {@link SystemOrder} does not name keep the order they were added
   * in.
   */
  private static void sortSystems() {
    List<System> ordered = new ArrayList<>(SYSTEMS.values());
    ordered.sort(Comparator.comparingInt(SystemOrder::rank));
    SYSTEMS.clear();
    ordered.forEach(system -> SYSTEMS.put(system.getClass(), system));
  }

  /**
   * Get all Systems.
   *
   * @return a copy of the map that stores all registered {@link System} in the game.
   */
  public static Map<Class<? extends System>, System> systems() {
    return new LinkedHashMap<>(SYSTEMS);
  }

  /**
   * If a system instance of the specified type is present, performs the given action on it.
   *
   * @param <T> the type of the system, which must extend {@link System}
   * @param s the class object of the desired system type
   * @param c the {@link Consumer} to execute with the system instance if present
   */
  @SuppressWarnings("unchecked")
  public static <T extends System> void system(Class<T> s, Consumer<T> c) {
    if (SYSTEMS.containsKey(s)) {
      c.accept((T) SYSTEMS.get(s));
    } else {
      LOGGER.warn("Tried to access system of type {}, but it is not registered.", s.getName());
    }
  }

  /** Remove all registered systems from the game. */
  public static void removeAllSystems() {
    new HashSet<>(SYSTEMS.keySet()).forEach(ECSManagement::remove);
  }

  /**
   * Use this stream if you want to iterate over all entities.
   *
   * @return a stream of all entities currently in the level
   */
  public static Stream<Entity> entities() {
    return entities(new HashSet<>());
  }

  /**
   * Use this stream if you want to iterate over all entities that contain the necessary Components
   * to be processed by the given system.
   *
   * @param system the system that processes the entities.
   * @return a stream of all entities currently in the game that should be processed by the given
   *     system.
   */
  public static Stream<Entity> entities(final System system) {
    return entities(system.filterRules());
  }

  /**
   * Use this stream if you want to iterate over all entities in the current level, that contain the
   * given components.
   *
   * @param filter Set of Component classes that define the filter rules.
   * @return a stream of all entities currently in the game, that contains the given components.
   */
  public static Stream<Entity> entities(Set<Class<? extends Component>> filter) {
    Stream<Entity> returnStream;
    Optional<EntitySystemMapper> rf =
        entityFilters.stream().filter(f -> f.equals(filter)).findFirst();

    if (rf.isEmpty()) {
      EntitySystemMapper newMapper = createNewEntitySystemMapper(filter);
      returnStream = newMapper.stream();
    } else returnStream = rf.get().stream();
    return returnStream;
  }

  /**
   * Searches the current level for the first local player character.
   *
   * <p>A player entity is defined as an entity that has a {@link PlayerComponent} with {@link
   * PlayerComponent#isLocal()} returning true.
   *
   * @return the local player character, can be empty if no local player is present.
   * @see PlayerComponent
   * @see #allPlayers()
   */
  public static Optional<Entity> player() {
    return allPlayers()
        .filter(e -> e.fetch(PlayerComponent.class).map(PlayerComponent::isLocal).orElse(false))
        .findFirst();
  }

  /**
   * Searches the current level for all player characters.
   *
   * <p>A player entity is defined as an entity that has a {@link PlayerComponent}.
   *
   * <p>This includes both local and remote player characters.
   *
   * @return a stream of all player characters in the current level
   * @see PlayerComponent
   */
  public static Stream<Entity> allPlayers() {
    return entities().filter(e -> e.isPresent(PlayerComponent.class));
  }

  /**
   * Remove the stored system of the given class from the game. If the System is successfully
   * removed, the {@link System#triggerOnRemove(Entity)} method of the System will be called for
   * each existing Entity that was associated with the removed System.
   *
   * @param system the class of the system to remove
   */
  public static void remove(final Class<? extends System> system) {
    System systemInstance = SYSTEMS.remove(system);
    if (systemInstance != null) List.copyOf(entityFilters).forEach(f -> f.remove(systemInstance));
  }

  /**
   * Remove all entities from the game.
   *
   * <p>This will also remove all entities from each system.
   */
  public static void removeAllEntities() {
    entities().forEach(ECSManagement::remove);
    LOGGER.info("All entities will be removed from the game.");
  }

  /**
   * Finds the entity that contains the given component instance.
   *
   * <p>This searches across all entities in the game, not just those in the current level.
   *
   * @param component the component instance whose owning entity should be located
   * @return an {@link Optional} containing the found entity, or an empty {@code Optional} if none
   *     is found
   */
  public static Optional<Entity> findInAll(final Component component) {
    return entities()
        .filter(entity -> entity.fetch(component.getClass()).map(component::equals).orElse(false))
        .findFirst();
  }

  /**
   * Tries to find the given entity in the game.
   *
   * <p>This searches in the current level.
   *
   * @param entity the entity to search for
   * @return {@code true} if the entity is found, {@code false} otherwise
   */
  public static boolean exist(Entity entity) {
    return allEntities.containsKey(entity.id());
  }

  private static boolean isAuthoritative(System.AuthoritativeSide side, System system) {
    System.AuthoritativeSide systemSide = system.authoritativeSide();
    return side == System.AuthoritativeSide.BOTH
        || systemSide == System.AuthoritativeSide.BOTH
        || systemSide == side;
  }

  /**
   * Checks whether a system is part of the current execution side selected by the ECS runner.
   *
   * @param system the system to check
   * @return true if the system would be considered for execution on the current side
   */
  public static boolean isAuthoritativeInCurrentTick(System system) {
    return isAuthoritative(currentExecutionSide, system);
  }

  /**
   * Returns the current tick number, incremented each time {@link
   * #executeTick(System.AuthoritativeSide)} is called.
   *
   * @return the current tick number
   */
  public static int currentTick() {
    return currentTick;
  }

  /**
   * Executes one world tick of the ECS.
   *
   * <p>This will call the {@link System#execute()} method of each registered {@link System} that
   * runs per tick, if the system is running and the required number of ticks has passed since its
   * last execution.
   *
   * @param side the authoritative side for which to execute systems ({@link
   *     System.AuthoritativeSide#BOTH for all systems})
   */
  public static void executeTick(System.AuthoritativeSide side) {
    execute(side, false);
    currentTick++;
  }

  /**
   * Executes one rendered frame of the ECS.
   *
   * <p>This will call the {@link System#execute()} method of each registered {@link System} that
   * {@link System#runsPerFrame() runs per frame}, if the system is running and the required number
   * of frames has passed since its last execution.
   *
   * <p>Afterwards, if an OpenGL context is available, it will call the {@link System#render(float)}
   * method of each registered {@link System}.
   *
   * @param side the authoritative side for which to execute systems ({@link
   *     System.AuthoritativeSide#BOTH for all systems})
   */
  public static void executeFrame(System.AuthoritativeSide side) {
    execute(side, true);

    if (!Game.isHeadless() && Game.windowHeight() > 0 && Game.windowWidth() > 0) {
      float delta = Gdx.graphics.getDeltaTime();
      systems().values().forEach(system -> system.render(delta));
    }
  }

  private static void execute(System.AuthoritativeSide side, boolean perFrame) {
    currentExecutionSide = side;
    List<System> due =
        ECSManagement.systems().values().stream()
            .filter(sys -> sys.runsPerFrame() == perFrame && isAuthoritative(side, sys))
            .toList();

    for (System system : due) {
      system.lastExecuteInFrames(system.lastExecuteInFrames() + 1);

      if (system.isRunning() && system.lastExecuteInFrames() >= system.executeEveryXFrames()) {
        system.execute();
        system.lastExecuteInFrames(0);
      }
    }
  }

  /**
   * Finds an entity by its unique ID.
   *
   * @param entityId The unique ID of the entity to find.
   * @return An {@link Optional} containing the found entity, or an empty {@code Optional} if no
   *     entity with the given ID exists.
   */
  public static Optional<Entity> findEntityById(int entityId) {
    return Optional.ofNullable(allEntities.get(entityId));
  }
}
