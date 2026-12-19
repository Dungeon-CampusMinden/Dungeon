package feature.entities;

import engine.Entity;
import engine.Game;
import engine.components.PlayerComponent;
import engine.components.PositionComponent;
import engine.components.VelocityComponent;
import engine.level.Tile;
import engine.level.elements.tile.FloorTile;
import engine.level.utils.LevelUtils;
import engine.network.input.InputCommandRouter;
import engine.network.messages.c2s.InputMessage;
import engine.network.server.ClientState;
import engine.utils.Point;
import engine.utils.Tuple;
import engine.utils.Vector2;
import engine.utils.components.MissingComponentException;
import engine.utils.logging.DungeonLogger;
import feature.bugreport.BugReport;
import feature.components.CharacterClassComponent;
import feature.components.InventoryComponent;
import feature.components.SkillComponent;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
import feature.interaction.InteractionComponent;
import feature.inventory.Item;
import feature.questlog.QuestLogUI;
import feature.skills.cursor.CursorSkill;
import feature.skills.projectile.ProjectileSkill;
import feature.systems.EventScheduler;
import feature.utils.EntityUtils;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

/**
 * Controller class for handling hero entity actions such as movement, skill usage, and
 * interactions.
 *
 * <p>Provides static methods to manipulate the hero entity based on input commands, including
 * moving in a direction, following a path, using skills, and interacting with entities.
 *
 * <p>Also manages an input queue for processing client inputs in a server-authoritative manner.
 *
 * @see HeroBuilder HeroFactory for creating hero entities
 */
public class HeroController {
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(HeroController.class);
  private static final Queue<Tuple<ClientState, InputMessage>> inputQueue =
      new ConcurrentLinkedQueue<>();

  /** The ID for the movement force. */
  public static final String MOVEMENT_ID = "Movement";

  /**
   * Time after the last refresh until a held movement direction expires. Clients refresh it every
   * frame while a movement key is held, so this ends movement of a client that stops sending, e.g.
   * because it froze or disconnected. Below 4 client FPS the direction also expires between
   * refreshes.
   */
  private static final long HELD_MOVE_TIMEOUT_NANOS = TimeUnit.MILLISECONDS.toNanos(250);

  /** Movement direction each client currently holds, applied on every server tick. */
  private static final Map<ClientState, HeldMove> heldMoves = new HashMap<>();

  /** Delay after a disconnect before the hero inventory drops, matching the reconnect grace. */
  private static final long DISCONNECT_ITEM_DROP_DELAY_MS = 30_000;

  static {
    registerDefaultInputHandlers();
  }

  private HeroController() {}

  /**
   * Moves the hero entity in the specified direction by applying a force to its VelocityComponent.
   *
   * <p>The direction may combine both axes for diagonal movement, and its length selects the speed:
   * length 1 is full speed, a half tilted stick moves at half speed. Longer directions are limited
   * to length 1. The movement force replaces the previous one, so applying the same direction
   * several times in one tick has no extra effect.
   *
   * @param hero the hero entity to move
   * @param direction the direction to move the hero; non-finite components count as 0
   * @param speed the speed vector to scale the movement force
   */
  public static void moveHero(Entity hero, Vector2 direction, Vector2 speed) {
    LOGGER.debug("Moving hero {} in direction {}", hero.id(), direction);

    if (controlsLocked(hero)) {
      LOGGER.debug("Hero {} controls are locked, cannot move.", hero.id());
      return;
    }

    Vector2 limited = Vector2.of(finite(direction.x()), finite(direction.y())).clampLength(1);
    Vector2 force = Vector2.of(limited.x() * speed.x(), limited.y() * speed.y());
    if (force.lengthSquared() == 0) {
      LOGGER.debug("Hero {} has no movement in direction {}.", hero.id(), direction);
      return;
    }

    VelocityComponent vc =
        hero.fetch(VelocityComponent.class)
            .orElseThrow(() -> MissingComponentException.build(hero, VelocityComponent.class));
    // Diagonal movement keeps the speed of a single axis.
    double axisSpeed =
        Math.max(
            limited.x() == 0 ? 0 : Math.abs(speed.x()), limited.y() == 0 ? 0 : Math.abs(speed.y()));
    vc.applyForce(MOVEMENT_ID, force.normalize().scale(axisSpeed * limited.length()));
  }

  /**
   * Checks whether the server locks the controls of a hero.
   *
   * @param hero the hero
   * @return true while its gameplay input has no effect
   */
  public static boolean controlsLocked(Entity hero) {
    return hero.fetch(PlayerComponent.class).map(PlayerComponent::controlsLocked).orElse(false);
  }

  /**
   * Locks or unlocks the controls of a hero. A new lock ends the stored movement at once; gameplay
   * input arriving during the lock is dropped for good, while dialog answers and allowed UI
   * commands still pass. The lock is server state: clients learn it through snapshots, and this
   * call changes nothing there.
   *
   * @param hero the hero
   * @param locked true to lock
   */
  public static void controlsLocked(Entity hero, boolean locked) {
    if (Game.isMultiplayerClient()) return;
    hero.fetch(PlayerComponent.class).ifPresent(player -> player.controlsLocked(locked));
    if (!locked) return;
    heldMoves.keySet().removeIf(client -> client.playerEntity().filter(hero::equals).isPresent());
    hero.fetch(VelocityComponent.class).ifPresent(velocity -> velocity.removeForce(MOVEMENT_ID));
  }

  /**
   * Uses the hero's active main skill targeting the specified point. If the active main skill is a
   * CursorSkill or ProjectileSkill, sets the target position accordingly before executing the
   * skill.
   *
   * @param hero the hero entity using the skill
   * @param target the target point for the skill (can be null if not applicable)
   */
  public static void useMainSkill(Entity hero, Point target) {
    LOGGER.debug("Hero {} using main skill at point {}", hero.id(), target);
    hero.fetch(SkillComponent.class)
        .flatMap(SkillComponent::activeMainSkill)
        .ifPresentOrElse(
            skill -> {
              if (skill instanceof CursorSkill cursorSkill) {
                cursorSkill.cursorPositionSupplier(() -> target);
              } else if (skill instanceof ProjectileSkill projSkill) {
                projSkill.endPointSupplier(() -> target);
              }
              skill.execute(hero);
            },
            () -> LOGGER.debug("Hero {} has no active skill to use.", hero.id()));
  }

  /**
   * Uses the hero's active second skill targeting the specified point. If the active second skill
   * is a CursorSkill or ProjectileSkill, sets the target position accordingly before executing the
   * skill.
   *
   * @param hero the hero entity using the skill
   * @param target the target point for the skill (can be null if not applicable)
   */
  public static void useSecondSkill(Entity hero, Point target) {
    LOGGER.debug("Hero {} using second skill at point {}", hero.id(), target);
    hero.fetch(SkillComponent.class)
        .flatMap(SkillComponent::activeSecondSkill)
        .ifPresent(skill -> {
          if (skill instanceof CursorSkill cursorSkill) {
            cursorSkill.cursorPositionSupplier(() -> target);
          } else if (skill instanceof ProjectileSkill projSkill) {
            projSkill.endPointSupplier(() -> target);
          }
          skill.execute(hero);
        });
  }

  /**
   * Handles interaction between the hero and an interactable entity using a cursor-first model. The
   * entity under the cursor (determined via {@link EntityUtils#isPointOverEntity}) is selected
   * first, then checked against the hero's interaction range. If the entity under the cursor is out
   * of range, no interaction occurs — even if other interactable entities are nearby.
   *
   * @param hero the hero entity attempting the interaction
   * @param point the target point where the interaction is attempted (e.g., cursor position)
   */
  public static void interact(Entity hero, Point point) {
    LOGGER.debug("Hero {} interacting at point {}", hero.id(), point);

    // Abort interaction if hero has Dialogs open
    if (hero.isPresent(UIComponent.class)) {
      LOGGER.debug("Hero {} has dialogs open, cannot interact.", hero.id());
      return;
    }

    Optional<Entity> target = findInteractable(hero, point);

    // Trigger interaction if entity found
    target.ifPresentOrElse(
        entity -> {
          InteractionComponent ic = entity.fetch(InteractionComponent.class).orElseThrow();
          LOGGER.trace("Hero {} interacting with entity {}", hero.id(), entity.id());
          ic.triggerInteraction(entity, hero);
        },
        () -> LOGGER.trace("No interactable entity found for hero {} to interact with", hero.id()));
  }

  /**
   * Handles a local-only interaction on multiplayer clients, otherwise sends the authoritative
   * interaction command through the network.
   *
   * @param hero local player entity
   * @param point interaction target
   */
  public static void requestInteraction(Entity hero, Point point) {
    if (Game.isMultiplayerClient() && interactWithLocalEntity(hero, point)) {
      return;
    }
    Game.network().sendInput(InputMessage.interact(point));
  }

  private static boolean interactWithLocalEntity(Entity hero, Point point) {
    if (hero.isPresent(UIComponent.class)) return true;

    Point heroPos = EntityUtils.getPosition(hero);
    Optional<Entity> target =
        EntityUtils.findEntityAtPoint(
                point,
                Game.entities(Set.of(PositionComponent.class, InteractionComponent.class))
                    .filter(Entity::isLocal))
            .filter(entity -> {
              float range =
                  entity.fetch(InteractionComponent.class).orElseThrow().interaction().range();
              return heroPos.distanceSquared(EntityUtils.getPosition(entity)) <= range * range;
            });
    target.ifPresent(entity ->
        entity.fetch(InteractionComponent.class).orElseThrow().triggerInteraction(entity, hero));
    return target.isPresent();
  }

  /**
   * Finds the interactable entity under the given point using a cursor-first model. Uses {@link
   * EntityUtils#isPointOverEntity} to determine which entity the point is over, then verifies the
   * entity is within the hero's interaction range. If the entity under the cursor is out of range,
   * {@link Optional#empty()} is returned even if other entities are in range.
   *
   * @param hero the hero entity attempting the interaction
   * @param point the target point where the interaction is attempted (e.g., cursor position)
   * @return an Optional containing the found entity, or Optional.empty() if no interactable entity
   *     was found under the cursor within range
   */
  public static Optional<Entity> findInteractable(Entity hero, Point point) {
    Point heroPos = EntityUtils.getPosition(hero);

    return EntityUtils.findEntityAtPoint(
            point, Game.levelEntities(Set.of(PositionComponent.class, InteractionComponent.class)))
        .filter(e -> {
          float range = e.fetch(InteractionComponent.class).orElseThrow().interaction().range();
          return heroPos.distanceSquared(EntityUtils.getPosition(e)) <= range * range;
        });
  }

  /**
   * Finds all interactable entities within the interaction range of the hero.
   *
   * @param hero the entity for which to find interactables in range
   * @return a list of entities in range
   */
  public static List<Entity> findInteractablesInRange(Entity hero) {
    Point heroPos = EntityUtils.getPosition(hero);
    return Game.levelEntities(Set.of(PositionComponent.class, InteractionComponent.class))
        .filter(e ->
            heroPos.distanceSquared(EntityUtils.getPosition(e))
                <= e.fetch(InteractionComponent.class).orElseThrow().interaction().range()
                    * e.fetch(InteractionComponent.class).orElseThrow().interaction().range())
        .toList();
  }

  /**
   * Finds the entity a key press uses: the interactable entity under the point as {@link
   * #findInteractable} finds it, otherwise the interactable entity in range closest to the hero.
   *
   * @param hero the hero entity attempting the interaction
   * @param point the cursor position
   * @return the entity to use, or {@link Optional#empty()} if none is in range
   */
  public static Optional<Entity> findInteractableOrNearest(Entity hero, Point point) {
    Point heroPos = EntityUtils.getPosition(hero);
    return findInteractable(hero, point)
        .or(() ->
            findInteractablesInRange(hero).stream()
                .min(
                    Comparator.comparingDouble(
                        e -> heroPos.distanceSquared(EntityUtils.getPosition(e)))));
  }

  /**
   * Changes the active main skill of the hero entity. If nextSkill is true, switches to the next
   * skill; otherwise, switches to the previous skill.
   *
   * @param hero the hero entity whose skill is to be changed
   * @param nextSkill if true, switch to the next skill; if false, switch to the previous skill
   */
  public static void changeMainSkill(Entity hero, boolean nextSkill) {
    LOGGER.debug("Hero {} changing main skill, nextSkill={}", hero.id(), nextSkill);
    hero.fetch(SkillComponent.class)
        .ifPresent(skillComponent -> {
          if (nextSkill) skillComponent.nextMainSkill();
          else skillComponent.prevMainSkill();
        });
  }

  /**
   * Changes the active skill of the hero entity. If nextSkill is true, switches to the next skill;
   * otherwise, switches to the previous skill.
   *
   * @param hero the hero entity whose skill is to be changed
   * @param nextSkill if true, switch to the next skill; if false, switch to the previous skill
   */
  public static void changeSecondSkill(Entity hero, boolean nextSkill) {
    LOGGER.debug("Hero {} changing second skill, nextSecondSkill={}", hero.id(), nextSkill);
    hero.fetch(SkillComponent.class)
        .ifPresent(skillComponent -> {
          if (nextSkill) skillComponent.nextSecondSkill();
          else skillComponent.prevSecondSkill();
        });
  }

  /**
   * Returns whether the inventory UI is currently open for the given hero entity.
   *
   * @param hero the hero entity to check
   * @return true if the inventory UI is open, false otherwise
   * @see #shownOwnInventory(Entity)
   */
  public static boolean isInventoryOpen(Entity hero) {
    return shownOwnInventory(hero).isPresent();
  }

  /**
   * Opens the inventory UI for the hero entity. If the inventory UI is already open, it will do
   * nothing.
   *
   * @param hero the hero entity whose inventory UI is to be opened
   */
  public static void openInventory(Entity hero) {
    LOGGER.debug("Hero {} opening inventory UI", hero.id());
    Optional<InventoryComponent> invComp = hero.fetch(InventoryComponent.class);
    Optional<PlayerComponent> playerComp = hero.fetch(PlayerComponent.class);
    if (invComp.isEmpty() || playerComp.isEmpty()) {
      LOGGER.error("Trying to open inventory for non-player entity or entity without inventory.");
      return;
    }
    boolean hasOpenUi = Game.hud().hasOpenUI(hero);
    if (hasOpenUi && !isInventoryOpen(hero)) {
      LOGGER.debug("Player {} has other dialogs open, cannot toggle inventory.", hero.id());
      return;
    }

    DialogContext context =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.INVENTORY)
            .put(DialogContextKeys.ENTITY, hero.id())
            .put(DialogContextKeys.OWNER_ENTITY, hero.id())
            .build();

    DialogFactory.show(context, false, true, hero.id());
  }

  /**
   * Closes the inventory UI for the hero entity. If the inventory UI is not open, it will do
   * nothing.
   *
   * @param hero the hero entity whose inventory UI is to be closed
   */
  public static void closeInventory(Entity hero) {
    LOGGER.debug("Hero {} closing inventory UI", hero.id());
    Optional<InventoryComponent> invComp = hero.fetch(InventoryComponent.class);
    if (invComp.isEmpty()) {
      LOGGER.error("Trying to close inventory for non-player entity or entity without inventory.");
      return;
    }
    Optional<UIComponent> uiComp = hero.fetch(UIComponent.class);
    if (uiComp.isEmpty()) {
      LOGGER.debug("Hero {} has no UI component, cannot close inventory.", hero.id());
      return;
    }

    if (shownOwnInventory(hero).isPresent()) UIUtils.closeDialog(uiComp.get());
  }

  /**
   * Toggles the inventory UI for the hero entity. If the inventory UI is open, it will be closed;
   * if it is closed, it will be opened.
   *
   * @param hero the hero entity whose inventory UI is to be toggled
   */
  public static void toggleInventory(Entity hero) {
    if (isInventoryOpen(hero)) {
      closeInventory(hero);
    } else {
      openInventory(hero);
    }
  }

  /**
   * Adds an input message from a client to the input queue for processing.
   *
   * @param clientState The state of the client sending the input.
   * @param msg The input message to enqueue.
   */
  public static void enqueueInput(ClientState clientState, InputMessage msg) {
    inputQueue.add(Tuple.of(clientState, msg));
  }

  private static void registerDefaultInputHandlers() {
    registerDefaultHandler(InputMessage.Action.MOVE, false, HeroController::handleMove);
    registerDefaultHandler(InputMessage.Action.CAST_SKILL, false, HeroController::handleCastSkill);
    registerDefaultHandler(InputMessage.Action.INTERACT, false, HeroController::handleInteract);
    registerDefaultHandler(
        InputMessage.Action.NEXT_SKILL, false, HeroController::handleSkillChange);
    registerDefaultHandler(
        InputMessage.Action.PREV_SKILL, false, HeroController::handleSkillChange);
    registerDefaultHandler(
        InputMessage.Action.TOGGLE_INVENTORY,
        false,
        HeroController::handleToggleInventory); // TODO: cant close inventory if paused
    registerDefaultHandler(InputMessage.Action.INV_DROP, true, HeroController::handleInventoryDrop);
    registerDefaultHandler(InputMessage.Action.INV_MOVE, true, HeroController::handleInventoryMove);
    registerDefaultHandler(InputMessage.Action.INV_USE, true, HeroController::handleInventoryUse);
    registerDefaultHandler(
        QuestLogUI.COMMAND_SHOW_QUESTLOG, true, HeroController::handleShowQuestLog);
    registerDefaultHandler(
        QuestLogUI.COMMAND_SELECT_QUESTLOG_TAB, true, HeroController::handleSelectQuestLogTab);
    registerDefaultHandler(BugReport.COMMAND, true, BugReport::handle);
  }

  private static void registerDefaultHandler(
      InputMessage.Action action,
      boolean ignorePause,
      InputCommandRouter.InputCommandHandler handler) {
    InputCommandRouter.register(InputCommandRouter.routeKey(action), ignorePause, handler);
  }

  private static void registerDefaultHandler(
      String route, boolean ignorePause, InputCommandRouter.InputCommandHandler handler) {
    InputCommandRouter.register(route, ignorePause, handler);
  }

  private static void handleMove(InputCommandRouter.InputCommandContext context) {
    InputMessage.Move move = context.payloadAs(InputMessage.Move.class);
    if (move.direction().isZero()) {
      heldMoves.remove(context.clientState());
      // A force applied earlier in this tick must not move the hero after the release.
      context
          .playerEntity()
          .fetch(VelocityComponent.class)
          .ifPresent(velocity -> velocity.removeForce(MOVEMENT_ID));
    } else {
      heldMoves.put(
          context.clientState(),
          new HeldMove(move.direction(), context.message().sequence(), System.nanoTime()));
    }
  }

  /**
   * Replaces non-finite direction components from a client by 0.
   *
   * @param value the direction component
   * @return the value, or 0 if it is not finite
   */
  private static double finite(double value) {
    return Double.isFinite(value) ? value : 0;
  }

  /**
   * Applies every held movement direction for this tick and drops expired or blocked ones.
   *
   * <p>A held direction keeps the hero moving on ticks without a fresh client input, so the
   * movement speed does not depend on the client frame rate or on input packet timing.
   */
  private static void applyHeldMoves() {
    long now = System.nanoTime();
    heldMoves.entrySet().removeIf(entry -> !applyHeldMove(entry.getKey(), entry.getValue(), now));
  }

  private static boolean applyHeldMove(ClientState clientState, HeldMove heldMove, long now) {
    if (now - heldMove.refreshedNanos() > HELD_MOVE_TIMEOUT_NANOS) return false;
    Entity hero = clientState.playerEntity().orElse(null);
    // A disconnected client keeps its hero entity, which is no longer in the game.
    if (hero == null || !Game.existInGame(hero) || Game.hud().blocksGameplayInput(hero)) {
      return false;
    }
    try {
      CharacterClass heroClass =
          hero.fetch(CharacterClassComponent.class).orElseThrow().characterClass();
      moveHero(hero, heldMove.direction(), heroClass.speed());
      return true;
    } catch (RuntimeException e) {
      LOGGER.warn("Dropping held movement for client {}: {}", clientState, e.getMessage(), e);
      return false;
    }
  }

  /**
   * Ends a held move whose stop arrived after a newer input of another action, e.g. the TCP copy of
   * a stop whose UDP copy got lost. The sequence check alone would drop that stop as stale.
   *
   * @param clientState the client that sent the input
   * @param msg the input the sequence check rejected
   */
  private static void releaseOvertakenStop(ClientState clientState, InputMessage msg) {
    if (msg.payload() instanceof InputMessage.Move move && move.direction().isZero()) {
      heldMoves.computeIfPresent(
          clientState,
          (state, held) -> ClientState.isNewerSeq(msg.sequence(), held.sequence()) ? null : held);
    }
  }

  private record HeldMove(Vector2 direction, int sequence, long refreshedNanos) {}

  private static void handleCastSkill(InputCommandRouter.InputCommandContext context) {
    InputMessage.CastSkill castSkill = context.payloadAs(InputMessage.CastSkill.class);
    boolean mainSkill = castSkill.mainSkill();
    if (mainSkill) {
      HeroController.useMainSkill(context.playerEntity(), castSkill.target());
    } else {
      HeroController.useSecondSkill(context.playerEntity(), castSkill.target());
    }
  }

  private static void handleInteract(InputCommandRouter.InputCommandContext context) {
    InputMessage.Interact interact = context.payloadAs(InputMessage.Interact.class);
    HeroController.interact(context.playerEntity(), interact.target());
  }

  private static void handleSkillChange(InputCommandRouter.InputCommandContext context) {
    InputMessage.SkillChange change = context.payloadAs(InputMessage.SkillChange.class);
    boolean mainSkill = change.mainSkill();
    if (mainSkill) {
      HeroController.changeMainSkill(context.playerEntity(), change.nextSkill());
    } else {
      HeroController.changeSecondSkill(context.playerEntity(), change.nextSkill());
    }
  }

  private static void handleToggleInventory(InputCommandRouter.InputCommandContext context) {
    context.payloadAs(InputMessage.ToggleInventory.class);
    HeroController.toggleInventory(context.playerEntity());
  }

  private static void handleInventoryDrop(InputCommandRouter.InputCommandContext context) {
    Entity player = context.playerEntity();
    Optional<InventoryComponent> playerInv = shownOwnInventory(player);
    if (playerInv.isEmpty()) {
      LOGGER.warn("No open inventory of entity {} to drop an item from", player.id());
      return;
    }
    InputMessage.InventoryDrop drop = context.payloadAs(InputMessage.InventoryDrop.class);
    // A client may send a second drop for a slot before it sees the slot empty.
    if (playerInv.get().get(drop.slotIndex()).isEmpty()) {
      return;
    }
    HeroController.dropItem(player, playerInv.get(), drop.slotIndex());
  }

  /**
   * Finds the player's own inventory while a dialog of the player shows it, whichever place it has
   * in that dialog. Dropping and closing act on this inventory.
   *
   * @param player the player entity
   * @return the player's inventory, or empty while no dialog shows it
   */
  static Optional<InventoryComponent> shownOwnInventory(Entity player) {
    return shownInventory(player, player);
  }

  // Finds the inventory of an entity, if a dialog of the player shows it and it is in reach.
  private static Optional<InventoryComponent> shownInventory(Entity player, Entity owner) {
    if (!inReach(player, owner)) {
      return Optional.empty();
    }
    return owner
        .fetch(InventoryComponent.class)
        .filter(inventory ->
            player.fetch(UIComponent.class).stream()
                .flatMap(UIUtils::getInventoriesFromUI)
                .anyMatch(shown -> shown == inventory));
  }

  // A dialog stays open on the server until the client closes it, so a container counts only
  // while the player stands within the range from which it can be interacted with, measured as
  // the interaction measures it. An entity without an interaction, such as the player with their
  // own inventory, is always in reach.
  private static boolean inReach(Entity player, Entity owner) {
    return owner
        .fetch(InteractionComponent.class)
        .map(component -> EntityUtils.getDistance(owner, player) <= component.interaction().range())
        .orElse(true);
  }

  private static void handleInventoryMove(InputCommandRouter.InputCommandContext context) {
    InputMessage.InventoryMove move = context.payloadAs(InputMessage.InventoryMove.class);
    HeroController.moveItem(
        context.playerEntity(),
        move.fromEntityId(),
        move.fromSlot(),
        move.toEntityId(),
        move.toSlot());
  }

  private static void handleInventoryUse(InputCommandRouter.InputCommandContext context) {
    InputMessage.InventoryUse use = context.payloadAs(InputMessage.InventoryUse.class);
    HeroController.useItem(context.playerEntity(), use.entityId(), use.slotIndex());
  }

  private static void handleShowQuestLog(InputCommandRouter.InputCommandContext context) {
    QuestLogUI.requestQuestLog(context.playerEntity());
  }

  private static void handleSelectQuestLogTab(InputCommandRouter.InputCommandContext context) {
    InputMessage.Custom request = context.payloadAs(InputMessage.Custom.class);
    String tab = new String(request.payload(), StandardCharsets.UTF_8);
    if (tab.isBlank() || request.payload().length > 256) {
      LOGGER.warn(
          "Ignoring invalid quest log tab request from entity {}", context.playerEntity().id());
      return;
    }
    QuestLogUI.showQuestLogForPlayers(tab, context.playerEntity().id());
  }

  /**
   * Drops the item at the specified inventory slot from the hero entity's inventory.
   *
   * @param entity the hero entity dropping the item
   * @param sourceInv the target inventory component from which to drop the item
   * @param itemSlot the inventory slot index of the item to drop
   * @throws IllegalArgumentException if there is no item in the specified slot
   */
  public static void dropItem(Entity entity, InventoryComponent sourceInv, int itemSlot) {
    LOGGER.debug("Entity {} dropping item from slot {}", entity.id(), itemSlot);

    Item item =
        sourceInv
            .remove(itemSlot)
            .orElseThrow(() -> new IllegalArgumentException("No item in slot " + itemSlot));

    Point dropPosition = Game.positionOf(entity).orElseThrow();
    boolean success = item.drop(dropPosition).isPresent();
    if (success) {
      sourceInv.recordMove(entity);
    } else {
      LOGGER.warn("Failed to drop item {} from slot {} for entity {}", item, itemSlot, entity.id());
      returnItemToInventory(sourceInv, item, itemSlot, entity);
    }
  }

  /**
   * Drops the inventory of a disconnected hero around its last position, unless the hero rejoins
   * within 30 seconds. This keeps items, such as task items, in the game for the remaining players.
   *
   * <p>Edge case: if the player rejoins and disconnects again within the delay, the items may drop
   * earlier than the delay after the second disconnect.
   *
   * @param hero the hero entity removed after its client disconnected
   */
  public static void dropInventoryAfterDisconnect(Entity hero) {
    EventScheduler.scheduleAction(
        () -> {
          if (Game.allPlayers().anyMatch(hero::equals)) {
            return;
          }
          InventoryComponent inventory = hero.fetch(InventoryComponent.class).orElse(null);
          PositionComponent position = hero.fetch(PositionComponent.class).orElse(null);
          if (inventory == null || position == null) {
            return;
          }
          List<Point> floor =
              LevelUtils.accessibleTilesInRange(position.position(), 2).stream()
                  .filter(FloorTile.class::isInstance)
                  .filter(LevelUtils::isFreeTile)
                  .map(Tile::position)
                  .toList();
          Item[] items = inventory.items();
          for (int slot = 0; slot < items.length; slot++) {
            Point target =
                floor.isEmpty()
                    ? position.position()
                    : floor.get(Item.RANDOM.nextInt(floor.size()));
            if (items[slot] != null && items[slot].drop(target).isPresent()) {
              inventory.remove(slot);
            }
          }
        },
        DISCONNECT_ITEM_DROP_DELAY_MS);
  }

  /**
   * Moves an item from one inventory slot to another, in the same inventory or in two, e.g. the
   * player's own and that of a chest. An item in the target slot takes the source slot in exchange.
   *
   * <p>Both inventories must be shown in a dialog of the player, and the player must stand within
   * the interaction range of a container they name; a move that names another inventory, a slot
   * outside its inventory, a {@link InventoryComponent#lock locked} slot or an empty source slot
   * changes nothing.
   *
   * @param player the player entity performing the item movement
   * @param fromEntityId the id of the entity that owns the source inventory
   * @param fromSlot the source slot index
   * @param toEntityId the id of the entity that owns the target inventory
   * @param toSlot the target slot index
   * @return true if the move/swap was successful, false otherwise
   */
  public static boolean moveItem(
      Entity player, int fromEntityId, int fromSlot, int toEntityId, int toSlot) {
    LOGGER.debug(
        "Entity {} moving item from slot {} of entity {} to slot {} of entity {}",
        player.id(),
        fromSlot,
        fromEntityId,
        toSlot,
        toEntityId);

    Optional<InventoryComponent> shownSource =
        Game.findEntityById(fromEntityId).flatMap(owner -> shownInventory(player, owner));
    Optional<InventoryComponent> shownTarget =
        Game.findEntityById(toEntityId).flatMap(owner -> shownInventory(player, owner));
    if (shownSource.isEmpty() || shownTarget.isEmpty()) {
      LOGGER.debug(
          "Entity {} has no dialog showing the inventories of entities {} and {} in reach",
          player.id(),
          fromEntityId,
          toEntityId);
      return false;
    }
    InventoryComponent source = shownSource.get();
    InventoryComponent target = shownTarget.get();

    if (fromSlot < 0
        || fromSlot >= source.items().length
        || toSlot < 0
        || toSlot >= target.items().length) {
      LOGGER.debug(
          "Invalid slot indices for entity {}: fromSlot {}, toSlot {}",
          player.id(),
          fromSlot,
          toSlot);
      return false;
    }

    if (source.isLocked(fromSlot) || target.isLocked(toSlot)) {
      LOGGER.debug("Slot {} or {} is locked for entity {}", fromSlot, toSlot, player.id());
      return false;
    }

    if (source.get(fromSlot).isEmpty()) {
      LOGGER.debug("No item in slot {} of source inventory for entity {}", fromSlot, player.id());
      return false;
    }
    // Rearranging slots does not change what an inventory holds, so it fires no callbacks.
    if (source == target) {
      return source.swap(fromSlot, toSlot);
    }
    // Recorded before the move, so the inventory callbacks already know the moving player.
    InventoryComponent own = player.fetch(InventoryComponent.class).orElse(null);
    if (source != own) {
      source.recordMove(player);
    }
    if (target != own) {
      target.recordMove(player);
    }

    Optional<Item> itemToMove = source.remove(fromSlot);
    // Take the target item out first, so every item fires a removed callback before it is added.
    target
        .remove(toSlot)
        .ifPresentOrElse(
            existingItem -> {
              // Slot occupied, swap items
              boolean suc = source.set(fromSlot, existingItem);
              if (!suc) {
                LOGGER.error(
                    "Failed to swap items between inventories for entity {}: could not set item in source slot {}",
                    player.id(),
                    fromSlot);
                source.set(fromSlot, itemToMove.get()); // revert source
                target.set(toSlot, existingItem); // revert target
                return;
              }
              suc = target.set(toSlot, itemToMove.get());
              if (!suc) {
                LOGGER.error(
                    "Failed to swap items between inventories for entity {}: could not set item in target slot {}",
                    player.id(),
                    toSlot);
                source.set(fromSlot, itemToMove.get()); // revert source
                target.set(toSlot, existingItem); // revert target
                return;
              }
              LOGGER.debug(
                  "Swapped items between inventories in slots {} and {} for entity {}",
                  fromSlot,
                  toSlot,
                  player.id());
            },
            () -> {
              boolean suc = target.set(toSlot, itemToMove.get());
              if (!suc) {
                LOGGER.error(
                    "Failed to move item to target inventory for entity {}: could not set item in slot {}",
                    player.id(),
                    toSlot);
                source.set(fromSlot, itemToMove.get()); // revert source
                return;
              }
              LOGGER.debug(
                  "Moved item to slot {} of target inventory for entity {}", toSlot, player.id());
            });
    return true;
  }

  /**
   * Uses the item at a slot of the player's own inventory or of a container, e.g. a chest. The
   * player takes an item of a container into a free slot of their own inventory first and uses it
   * from there, so an item that removes itself from its user's inventory when used does not stay in
   * the container.
   *
   * <p>An item of a container is taken only if it has a use ({@link Item#useHint()}), the own
   * inventory has a free slot and {@link #moveItem} allows the move; otherwise nothing changes.
   *
   * @param player the player using the item
   * @param entityId the id of the entity that owns the inventory of the item
   * @param itemSlot the slot index of the item in that inventory
   * @return true if the item was used, false if nothing changed
   */
  public static boolean useItem(Entity player, int entityId, int itemSlot) {
    LOGGER.debug("Entity {} using item from slot {} of entity {}", player.id(), itemSlot, entityId);

    InventoryComponent inventory =
        player
            .fetch(InventoryComponent.class)
            .orElseThrow(() -> MissingComponentException.build(player, InventoryComponent.class));
    int ownSlot = itemSlot;
    if (entityId != player.id()) {
      ownSlot = inventory.findNextAvailableSlot();
      boolean hasUse =
          Game.findEntityById(entityId)
              .flatMap(owner -> owner.fetch(InventoryComponent.class))
              .flatMap(container -> container.get(itemSlot))
              .flatMap(Item::useHint)
              .isPresent();
      if (!hasUse || ownSlot < 0 || !moveItem(player, entityId, itemSlot, player.id(), ownSlot)) {
        LOGGER.debug(
            "Entity {} cannot take the item in slot {} of entity {} to use it",
            player.id(),
            itemSlot,
            entityId);
        return false;
      }
    }
    Item item = inventory.get(ownSlot).orElse(null);
    if (item == null) {
      LOGGER.debug("No item in slot {} for entity {}", ownSlot, player.id());
      return false;
    }

    item.use(player);
    return true;
  }

  /**
   * Attempts to return the item to the inventory, preferring the original slot if empty.
   *
   * <p>If the original slot is occupied, tries to add the item to any available slot. If both
   * attempts fail, logs an error.
   *
   * @param inventory the inventory component
   * @param item the item to return
   * @param itemSlot the original slot index
   * @param entity the entity for logging
   */
  private static void returnItemToInventory(
      InventoryComponent inventory, Item item, int itemSlot, Entity entity) {
    try {
      if (inventory.get(itemSlot).isEmpty()) {
        boolean suc = inventory.set(itemSlot, item);
        if (!suc) {
          throw new RuntimeException("Failed to return item to original slot");
        }
      } else if (!inventory.add(item)) {
        throw new RuntimeException("No space to return item to inventory");
      }
    } catch (RuntimeException e) {
      LOGGER.error(
          "Failed to return item {} to inventory for entity {}: {}",
          item,
          entity.id(),
          e.getMessage(),
          e);
    }
  }

  /**
   * Drains the input queue and applies valid inputs to the corresponding hero entities. Processes
   * messages in arrival order (FIFO), but discards stale/duplicate inputs based on sequence
   * numbers. Afterwards, applies the movement direction each client currently holds. Intended to be
   * called per server tick in the AuthoritativeServerLoop or equivalent.
   */
  public static void drainAndApplyInputs() {
    Tuple<ClientState, InputMessage> tuple;
    while ((tuple = inputQueue.poll()) != null) {
      ClientState clientState = tuple.a();
      InputMessage msg = tuple.b();

      // TODO: Reconcile inputs based on clientTick vs serverTick and RTT

      // Get hero entity
      Entity playerEntity = clientState.playerEntity().orElse(null);
      if (playerEntity == null) {
        LOGGER.warn("No hero entity for client {}", clientState);
        continue;
      }

      boolean paused = Game.hud().blocksGameplayInput(playerEntity) || controlsLocked(playerEntity);
      if (!clientState.advanceProcessedSeq(msg.sequence())) {
        releaseOvertakenStop(clientState, msg);
        LOGGER.debug(
            "Ignoring stale or duplicate input sequence {} for client {}",
            msg.sequence(),
            clientState);
        clientState.updateLastActivity();
        continue;
      }
      try {
        applyInput(clientState, msg, playerEntity, paused);
      } catch (Exception e) {
        LOGGER.warn("Failed to apply input for client {}: {}", clientState, e.getMessage(), e);
      }
      clientState.updateLastActivity();
    }
    applyHeldMoves();
  }

  private static void applyInput(
      ClientState clientState, InputMessage msg, Entity playerEntity, boolean paused) {
    boolean executed = InputCommandRouter.dispatch(clientState, playerEntity, msg, paused);
    if (executed) {
      LOGGER.trace("Applied input for client {} (action: {})", clientState, msg.action());
    }
  }
}
