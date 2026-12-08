package feature.input.systems;

import engine.Entity;
import engine.Game;
import engine.System;
import engine.input.CoreActions;
import engine.input.CursorUtils;
import engine.input.GameInput;
import engine.input.InputContext;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.InputMessage;
import engine.utils.Point;
import engine.utils.Vector2;
import feature.entities.HeroController;
import feature.hud.dialogs.PauseDialog;
import feature.questlog.QuestLogUI;
import feature.utils.EntityUtils;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Turns the gameplay actions of the local player into network input.
 *
 * <p>Owns the {@code gameplay} context, which exists while a local hero exists and starts over on a
 * level change, and mirrors the server's control lock as a blocking context above it. Held actions
 * are read every frame, so a blocking context above stops them at once. Movement goes out once per
 * frame while the hero moves; the stop goes out over UDP for low latency and over TCP so it cannot
 * get lost, and the server applies whichever copy arrives first.
 */
public final class GameplayInputSystem extends System {
  private final InputContext gameplay = new InputContext(CoreActions.GAMEPLAY);
  private final InputContext serverLock = new InputContext(CoreActions.SERVER_LOCK);
  private ILevel lastLevel;
  private boolean moving;

  /** Creates the system and the reactions of the {@code gameplay} context. */
  public GameplayInputSystem() {
    super(AuthoritativeSide.CLIENT);
    gameplay
        .onPress(CoreActions.SKILL_MAIN_NEXT, () -> send(InputMessage.nextSkill(true)))
        .onPress(CoreActions.SKILL_MAIN_PREV, () -> send(InputMessage.prevSkill(true)))
        .onPress(CoreActions.SKILL_SECOND_NEXT, () -> send(InputMessage.nextSkill(false)))
        .onPress(CoreActions.SKILL_SECOND_PREV, () -> send(InputMessage.prevSkill(false)))
        .onPress(CoreActions.INVENTORY, () -> send(InputMessage.toggleInventory()))
        .onPress(CoreActions.INTERACT, () -> withHero(GameplayInputSystem::interact))
        .onPress(CoreActions.PAUSE_MENU, () -> withHero(PauseDialog::showPauseDialog))
        .onPress(CoreActions.QUESTLOG, () -> withHero(QuestLogUI::requestQuestLog))
        .onPress(CoreActions.SHOW_CONTROLS, () -> withHero(GameplayInputSystem::showControls));
  }

  private static void send(InputMessage message) {
    Game.network().sendInput(message);
  }

  private static void withHero(Consumer<Entity> action) {
    Game.player().ifPresent(action);
  }

  private static void showControls(Entity hero) {
    Game.system(ControlsDialogSystem.class, system -> system.showControlsFor(hero));
  }

  // A click uses only what lies under the cursor, so a click beside an object does nothing. A key
  // or pad button falls back to the nearest object in range, for players who walk without aiming
  // the mouse. It sends the centre of that object, which the server resolves to it as to a click.
  private static void interact(Entity hero) {
    Point cursor = CursorUtils.positionInWorld();
    Point target =
        GameInput.pressedByMouse(CoreActions.INTERACT)
            ? cursor
            : HeroController.findInteractableOrNearest(hero, cursor)
                .map(EntityUtils::getPosition)
                .orElse(cursor);
    HeroController.requestInteraction(hero, target);
  }

  @Override
  public void execute() {
    Optional<Entity> hero = Game.player();
    if (hero.isEmpty()) {
      GameInput.deactivate(gameplay);
      GameInput.deactivate(serverLock);
      moving = false;
      return;
    }
    // Input held across a level change belongs to the old level.
    ILevel level = Game.currentLevel().orElse(null);
    if (level != lastLevel) {
      lastLevel = level;
      GameInput.deactivate(gameplay);
    }
    GameInput.activate(gameplay);
    GameInput.active(serverLock, HeroController.controlsLocked(hero.get()));
    sendMovement();
    if (GameInput.pressed(CoreActions.SKILL_MAIN)) {
      send(InputMessage.castSkill(CursorUtils.positionInWorld(), true));
    }
    if (GameInput.pressed(CoreActions.SKILL_SECOND)) {
      send(InputMessage.castSkill(CursorUtils.positionInWorld(), false));
    }
  }

  private void sendMovement() {
    Vector2 direction = CoreActions.move();
    if (!direction.isZero()) {
      moving = true;
      send(InputMessage.move(direction));
    } else if (moving) {
      moving = false;
      InputMessage stop = InputMessage.move(Vector2.ZERO);
      send(stop);
      Game.network().send((short) 0, stop, true);
    }
  }

  /** Input must keep flowing while the game is paused, so a release is never lost. */
  @Override
  public void stop() {
    this.run = true;
  }
}
