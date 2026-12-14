package rooms.systemRecovery.time;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.System;
import engine.utils.FontHelper;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.interaction.InteractionDialogColors;
import feature.timer.WorldTimerComponent;
import feature.timer.WorldTimerSystem;
import java.util.Optional;
import java.util.Set;
import rooms.systemRecovery.modules.computer.SystemRecoveryComputerDialog;
import rooms.systemRecovery.util.SystemRecoveryText;

/**
 * Client HUD at the top edge with the time left until system deletion, read from the synchronized
 * world timer, and a short notice whenever the server reports a newly reached warning threshold.
 * Once the countdown has run out, it shows the passed deadline instead of a time.
 *
 * <p>It stays in front of the computer and story dialogs, so the countdown remains visible while
 * typing. With the computer open, it moves next to the computer's exit button and shows a warning
 * beside the time, so it covers neither tabs nor tab content. It hides while the pause menu, a
 * cutscene or the survey covers the screen.
 */
public final class SystemRecoveryTimeHud extends System {

  private static final Color WARNING_COLOR = new Color(1f, 0.4f, 0.3f, 1f);
  private static final FontSpec FONT_TIME = FontSpec.of(28, Color.WHITE, 2f, Color.BLACK);
  private static final FontSpec FONT_WARNING = FontSpec.of(26, WARNING_COLOR, 2f, Color.BLACK);
  // The computer dialog is light grey, so beside it the clock is dark without an outline.
  private static final FontSpec FONT_TIME_ON_LIGHT = FontSpec.of(28, InteractionDialogColors.INK);
  private static final FontSpec FONT_WARNING_ON_LIGHT =
      FontSpec.of(26, InteractionDialogColors.STOP);
  private static final float SCREEN_MARGIN = 8f;
  private static final float WARNING_SECONDS = 8f;

  private Table hud;
  private Label time;
  private Label warning;
  private String shownTime;
  private boolean besideComputer;
  // -1 until the first report, which only sets the baseline for later changes.
  private int reportedWarning = -1;

  /** Creates the client-side countdown HUD. */
  public SystemRecoveryTimeHud() {
    super(AuthoritativeSide.CLIENT, WorldTimerComponent.class);
  }

  @Override
  public void execute() {
    Game.stage()
        .ifPresent(stage -> {
          buildHudOnce();
          if (hud.getStage() != stage) stage.addActor(hud);
          Optional<WorldTimerComponent> timer =
              filteredEntityStream()
                  .findFirst()
                  .flatMap(entity -> entity.fetch(WorldTimerComponent.class));
          hud.setVisible(timer.isPresent() && Game.player().isPresent() && !coveringDialogOpen());
          if (!hud.isVisible()) return;

          Optional<SystemRecoveryComputerDialog> computer = openComputer(stage);
          if (computer.isPresent() != besideComputer) arrange(computer.isPresent());
          String text = timeText(timer.orElseThrow());
          if (!text.equals(shownTime)) {
            shownTime = text;
            time.setText(text);
            hud.pack();
          }
          if (computer.isPresent()) {
            Vector2 spot = computer.orElseThrow().besideExitButton();
            hud.setPosition(spot.x - SCREEN_MARGIN, spot.y, Align.right);
          } else {
            hud.setPosition(stage.getWidth() / 2f, stage.getHeight() - SCREEN_MARGIN, Align.top);
          }
          if (stage.getActors().peek() != hud) hud.toFront();
        });
  }

  /**
   * Shows a notice when the server reports a newly reached warning threshold. The first report only
   * sets the baseline, so a continued run or a joining player is not warned about thresholds that
   * passed before.
   *
   * @param minutes last warning threshold the server's countdown reached, 0 for none
   */
  public void warn(int minutes) {
    if (reportedWarning >= 0 && minutes > 0 && minutes != reportedWarning) showWarning(minutes);
    reportedWarning = minutes;
  }

  private void showWarning(int minutes) {
    buildHudOnce();
    warning.setText(
        minutes == 1
            ? SystemRecoveryText.text("timer.remaining-one")
            : SystemRecoveryText.text("timer.remaining", minutes));
    hud.pack();
    warning.clearActions();
    warning.getColor().a = 1f;
    warning.setVisible(true);
    warning.addAction(
        Actions.sequence(
            Actions.delay(WARNING_SECONDS), Actions.fadeOut(0.5f), Actions.visible(false)));
  }

  private static String timeText(WorldTimerComponent countdown) {
    if (countdown.remainingMs() <= 0) return SystemRecoveryText.text("hud.expired");
    return SystemRecoveryText.text("hud.time", WorldTimerSystem.text(countdown));
  }

  private void buildHudOnce() {
    if (hud != null) return;
    time = Scene2dElementFactory.createLabel("", FONT_TIME);
    warning = Scene2dElementFactory.createLabel("", FONT_WARNING);
    warning.setVisible(false);
    hud = new Table();
    hud.setTouchable(Touchable.disabled);
    arrange(false);
  }

  private void arrange(boolean besideComputer) {
    this.besideComputer = besideComputer;
    time.setStyle(
        new Label.LabelStyle(
            FontHelper.getFont(besideComputer ? FONT_TIME_ON_LIGHT : FONT_TIME), null));
    warning.setStyle(
        new Label.LabelStyle(
            FontHelper.getFont(besideComputer ? FONT_WARNING_ON_LIGHT : FONT_WARNING), null));
    hud.clearChildren();
    if (besideComputer) {
      // One row, so the warning stays out of the tab content below.
      hud.add(warning).padRight(SCREEN_MARGIN);
      hud.add(time);
    } else {
      hud.add(time).row();
      hud.add(warning).padTop(4f);
    }
    hud.pack();
  }

  private static Optional<SystemRecoveryComputerDialog> openComputer(Stage stage) {
    for (Actor actor : stage.getActors()) {
      if (actor instanceof SystemRecoveryComputerDialog computer && computer.isVisible()) {
        return Optional.of(computer);
      }
    }
    return Optional.empty();
  }

  /**
   * Unlike {@link feature.systems.HudSystem#blocksGameplayInput}, dialogs that only pause the game,
   * such as the computer and story dialogs, do not count, so the countdown stays visible there.
   *
   * @return whether the pause menu, a cutscene or a dialog blocking gameplay input is open
   */
  private static boolean coveringDialogOpen() {
    return Game.entities(Set.of(UIComponent.class))
        .flatMap(entity -> entity.fetch(UIComponent.class).stream())
        .map(UIComponent::dialogContext)
        .anyMatch(context ->
            context.dialogType() == DialogType.DefaultTypes.PAUSE_MENU
                || context.dialogType() == DialogType.DefaultTypes.TEXT_CUTSCENE
                || context
                    .find(DialogContextKeys.BLOCKS_GAMEPLAY_INPUT, Boolean.class)
                    .orElse(false));
  }

  @Override
  public void stop() {
    // Cannot be stopped, so the countdown stays visible while the computer dialog is open.
  }
}
