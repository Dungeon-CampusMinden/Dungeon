package feature.achievements;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.TimeUtils;
import engine.Game;
import engine.System;
import java.util.function.Supplier;

/**
 * Displays locally received achievement notifications and other notice cards one at a time, on top
 * of the UI and hidden while dialogs are suppressed.
 */
public final class AchievementPopupSystem extends System {

  private final AchievementPopupQueue queue = new AchievementPopupQueue();
  private Group visibleCard;

  /** Creates the client-side achievement popup system. */
  public AchievementPopupSystem() {
    super(AuthoritativeSide.CLIENT);
  }

  /** Achievement popups keep running while a pausing dialog is open. */
  @Override
  public void stop() {}

  void enqueue(String id, String imagePath) {
    queue.enqueue(id, imagePath);
  }

  /**
   * Queues another notice card, e.g. for a new item, behind the waiting achievements.
   *
   * @param id name of the notice
   * @param durationMs how long the card stays, in milliseconds
   * @param card builds the card when its turn comes
   */
  public void enqueue(String id, long durationMs, Supplier<Group> card) {
    queue.enqueue(id, durationMs, card);
  }

  @Override
  public void execute() {
    if (Game.isHeadless()) {
      return;
    }
    Stage stage = Game.stage().orElse(null);
    if (stage == null) {
      return;
    }
    AchievementPopupQueue.Transition transition = queue.advance(TimeUtils.millis());
    transition.finished().ifPresent(ignored -> removeCard());
    transition.started().ifPresent(entry -> showCard(entry, stage));
    if (visibleCard != null) {
      visibleCard.setVisible(!Game.hud().dialogsSuppressed());
      visibleCard.toFront();
    }
  }

  private void showCard(AchievementPopupQueue.Entry entry, Stage stage) {
    visibleCard = entry.card().get();
    stage.addActor(visibleCard);
  }

  private void removeCard() {
    if (visibleCard != null) {
      visibleCard.remove();
      visibleCard = null;
    }
  }
}
