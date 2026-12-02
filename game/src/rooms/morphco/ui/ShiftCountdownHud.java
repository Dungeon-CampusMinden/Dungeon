package rooms.morphco.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.System;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import feature.timer.WorldTimerComponent;
import feature.timer.WorldTimerSystem;
import java.util.Optional;
import rooms.morphco.util.MorphCoText;

/**
 * Client-side HUD text in the top-left corner with the time left until the automatic total stop.
 *
 * <p>The time comes from the countdown of the shift clock, which the server synchronizes. Every
 * client counts it down on its synchronized play clock, so all players see the same time. The text
 * takes no input and lies behind every dialog.
 */
public final class ShiftCountdownHud extends System {

  private static final float SCREEN_MARGIN = 16f;
  private static final FontSpec FONT = FontSpec.of(28, Color.WHITE, 2f, Color.BLACK);

  private Label label;
  private String shownText;
  private float shownHeight = -1;

  /** Creates the countdown HUD system. */
  public ShiftCountdownHud() {
    super(AuthoritativeSide.CLIENT);
  }

  @Override
  public void execute() {
    Game.stage()
        .ifPresent(stage -> {
          if (label == null) {
            label = Scene2dElementFactory.createLabel("", FONT);
            label.setTouchable(Touchable.disabled);
          }
          if (label.getStage() != stage) {
            stage.addActor(label);
            label.toBack();
            shownHeight = -1;
          }
          Optional<WorldTimerComponent> countdown = countdown();
          label.setVisible(countdown.isPresent() && Game.player().isPresent());
          if (!label.isVisible()) return;

          String text = MorphCoText.text("hud.countdown", WorldTimerSystem.text(countdown.get()));
          if (!text.equals(shownText)) {
            shownText = text;
            label.setText(text);
            label.pack();
          }
          if (stage.getHeight() != shownHeight) {
            shownHeight = stage.getHeight();
            label.setPosition(SCREEN_MARGIN, shownHeight - SCREEN_MARGIN, Align.topLeft);
          }
        });
  }

  private static Optional<WorldTimerComponent> countdown() {
    return Game.entities()
        .flatMap(entity -> entity.fetch(WorldTimerComponent.class).stream())
        .filter(timer -> !timer.countsUp())
        .findFirst();
  }
}
