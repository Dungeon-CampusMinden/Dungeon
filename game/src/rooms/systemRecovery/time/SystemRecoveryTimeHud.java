package rooms.systemRecovery.time;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.System;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.timer.WorldTimerComponent;
import feature.timer.WorldTimerSystem;
import java.util.Optional;
import rooms.systemRecovery.util.SystemRecoveryText;

/**
 * Client HUD at the top edge with the time left until system deletion, read from the synchronized
 * world timer, and a short notice whenever the server reports a newly reached warning threshold.
 * Once the countdown has run out, it shows the passed deadline instead of a time.
 *
 * <p>It stays in front of the computer and story dialogs, so the countdown remains visible while
 * typing, and hides while a cutscene or survey covers the screen.
 */
public final class SystemRecoveryTimeHud extends System {

  private static final FontSpec FONT_TIME = FontSpec.of(28, Color.WHITE, 2f, Color.BLACK);
  private static final FontSpec FONT_WARNING =
      FontSpec.of(26, new Color(1f, 0.4f, 0.3f, 1f), 2f, Color.BLACK);
  private static final float SCREEN_MARGIN = 8f;
  private static final float WARNING_SECONDS = 8f;

  private Table hud;
  private Label time;
  private Label warning;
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
          if (hud == null) hud = buildHud();
          if (hud.getStage() != stage) stage.addActor(hud);
          Optional<WorldTimerComponent> timer =
              filteredEntityStream()
                  .findFirst()
                  .flatMap(entity -> entity.fetch(WorldTimerComponent.class));
          hud.setVisible(timer.isPresent() && Game.player().isPresent() && !fullScreenDialogOpen());
          if (!hud.isVisible()) return;

          WorldTimerComponent countdown = timer.orElseThrow();
          time.setText(
              countdown.remainingMs() > 0
                  ? SystemRecoveryText.text("hud.time", WorldTimerSystem.text(countdown))
                  : SystemRecoveryText.text("hud.expired"));
          hud.pack();
          hud.setPosition(stage.getWidth() / 2f, stage.getHeight() - SCREEN_MARGIN, Align.top);
          hud.toFront();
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
    if (hud == null) hud = buildHud();
    warning.setText(
        minutes == 1
            ? SystemRecoveryText.text("timer.remaining-one")
            : SystemRecoveryText.text("timer.remaining", minutes));
    warning.clearActions();
    warning.getColor().a = 1f;
    warning.setVisible(true);
    warning.addAction(
        Actions.sequence(
            Actions.delay(WARNING_SECONDS), Actions.fadeOut(0.5f), Actions.visible(false)));
  }

  private Table buildHud() {
    time = Scene2dElementFactory.createLabel("", FONT_TIME);
    warning = Scene2dElementFactory.createLabel("", FONT_WARNING);
    warning.setVisible(false);
    Table table = new Table();
    table.setTouchable(Touchable.disabled);
    table.add(time).row();
    table.add(warning).padTop(4f);
    return table;
  }

  private static boolean fullScreenDialogOpen() {
    return Game.entities()
        .flatMap(entity -> entity.fetch(UIComponent.class).stream())
        .map(UIComponent::dialogContext)
        .anyMatch(context ->
            context.dialogType() == DialogType.DefaultTypes.TEXT_CUTSCENE
                || context
                    .find(DialogContextKeys.BLOCKS_GAMEPLAY_INPUT, Boolean.class)
                    .orElse(false));
  }

  @Override
  public void stop() {
    // The countdown keeps running while the computer dialog is open.
  }
}
