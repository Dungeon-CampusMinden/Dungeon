package rooms.systemRecovery.story;

import engine.Entity;
import engine.Game;
import feature.components.UIComponent;
import feature.hints.Hint;
import feature.hints.HintSystem;
import feature.hud.dialogs.DialogFactory;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import rooms.systemRecovery.SystemRecovery;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.petrinet.SystemRecoveryHintCatalog;
import rooms.systemRecovery.petrinet.SystemRecoveryLearningStep;
import rooms.systemRecovery.petrinet.SystemRecoveryProgressNet;
import rooms.systemRecovery.util.SystemRecoveryQuestLogUtil;
import rooms.systemRecovery.util.SystemRecoveryText;
import rooms.systemRecovery.util.tracking.SystemRecoveryPuzzleEvents;

/**
 * Telephone front end for the shared System Recovery hint sequence.
 *
 * <p>The phone asks the server-side {@link HintSystem} for the next hint. The hint index is shared
 * by the whole room, matching the shared quest log. Declining a confirmation does not advance the
 * index; accepting it writes the revealed hint into the matching quest-log tab.
 */
public final class SystemRecoveryHintPhone {

  private SystemRecoveryHintPhone() {}

  /**
   * Opens the next-hint conversation for the player who interacted with the phone.
   *
   * @param player player who requested the hint
   */
  public static void request(Entity player) {
    if (player == null) return;

    Game.system(
        HintSystem.class,
        hintSystem -> {
          Optional<Hint> nextHint = hintSystem.peekSharedHint();
          Optional<SystemRecoveryLearningStep> activeStep = SystemRecoveryProgressNet.activeStep();
          if (nextHint.isEmpty() || activeStep.isEmpty()) {
            DialogFactory.showDialogDialog(
                SystemRecoveryText.echoCall("hint-none"), () -> {}, player.id());
            return;
          }

          Hint hint = nextHint.orElseThrow();
          SystemRecoveryLearningStep step = activeStep.orElseThrow();
          OptionalInt placeEntityId = SystemRecoveryProgressNet.hintEntityId(step);
          if (placeEntityId.isEmpty()) {
            DialogFactory.showDialogDialog(
                SystemRecoveryText.echoCall("hint-none"), () -> {}, player.id());
            return;
          }
          HintOffer offer = new HintOffer(step, placeEntityId.orElseThrow(), hint);
          String conversation =
              SystemRecoveryText.echoCall(
                  hint.solution() ? "hint-solution-warning" : "hint-offer",
                  SystemRecoveryHintCatalog.stage(step, hint),
                  SystemRecoveryHintCatalog.hints(step).length);
          DialogFactory.showDialogDialog(
              conversation, () -> showConfirmation(hintSystem, player, offer), player.id());
        });
  }

  /**
   * Delivers the next shared hint without confirmation after the inactivity deadline.
   *
   * <p>Open dialogs are not interrupted, the computer included: a click on a hint above the code
   * editor takes the keyboard focus from it, and the next keys would close the hint instead of
   * reaching the code. The hint stays due and follows once the dialogs are closed.
   *
   * @return whether a hint was consumed and shown to the connected players
   */
  public static boolean deliverAutomaticHint() {
    List<Entity> players = Game.allPlayers().toList();
    if (players.isEmpty()) return false;
    // Only dialogs of connected players block; a disconnected player's dialog stays behind.
    Set<Integer> playerIds = players.stream().map(Entity::id).collect(Collectors.toSet());
    boolean blockingDialog =
        Game.entities()
            .flatMap(entity -> entity.fetch(UIComponent.class).stream())
            .anyMatch(ui ->
                ui.willPauseGame()
                    && (ui.targetEntityIds().length == 0
                        || Arrays.stream(ui.targetEntityIds()).anyMatch(playerIds::contains)));
    if (blockingDialog) return false;

    boolean[] delivered = {false};
    Game.system(
        HintSystem.class,
        hints -> {
          Optional<SystemRecoveryLearningStep> step = SystemRecoveryProgressNet.activeStep();
          Optional<Hint> nextHint = hints.peekSharedHint();
          if (step.isEmpty() || nextHint.isEmpty()) return;
          OptionalInt place = SystemRecoveryProgressNet.hintEntityId(step.orElseThrow());
          if (place.isEmpty()) return;
          hints
              .acceptSharedHint(place.orElseThrow(), nextHint.orElseThrow())
              .ifPresent(accepted -> {
                // Tracking needs a participant; the first player stands in for the room.
                deliver(step.orElseThrow(), accepted, players.getFirst(), true, players);
                delivered[0] = true;
              });
        });
    return delivered[0];
  }

  private static void showConfirmation(HintSystem hintSystem, Entity player, HintOffer offer) {
    boolean solution = offer.hint().solution();
    String message =
        solution
            ? SystemRecoveryText.key("hints.solution-confirm")
            : SystemRecoveryText.key("hints.next-confirm");
    String title =
        solution
            ? SystemRecoveryText.key("hints.solution-confirm-title")
            : SystemRecoveryText.key("hints.next-confirm-title");
    DialogFactory.showYesNoDialog(
        message,
        title,
        () ->
            SystemRecoveryProgressNet.activeStep()
                .filter(offer.step()::equals)
                .flatMap(
                    ignored -> hintSystem.acceptSharedHint(offer.placeEntityId(), offer.hint()))
                .ifPresentOrElse(
                    accepted -> deliver(offer.step(), accepted, player, false, List.of(player)),
                    () -> request(player)),
        () -> {},
        player.id());
  }

  /**
   * Tracks a consumed hint, writes it to the matching quest log and shows it.
   *
   * @param step learning step whose hint sequence was consumed
   * @param accepted consumed hint
   * @param trackedPlayer participant the hint event is attributed to
   * @param automatic whether the hint was shown without a player request
   * @param recipients players who see the hint dialog
   */
  private static void deliver(
      SystemRecoveryLearningStep step,
      Hint accepted,
      Entity trackedPlayer,
      boolean automatic,
      List<Entity> recipients) {
    String hintId = SystemRecoveryHintCatalog.hintId(step, accepted);
    step.puzzle()
        .ifPresent(puzzle -> {
          if (automatic) {
            SystemRecoveryPuzzleEvents.automaticHintUsed(puzzle, hintId, trackedPlayer);
          } else {
            SystemRecoveryPuzzleEvents.hintUsed(puzzle, hintId, trackedPlayer);
          }
        });
    SystemRecoveryQuestLogUtil.addHintEntry(step.riddleKey(), accepted);
    int stage = SystemRecoveryHintCatalog.stage(step, accepted);
    int stages = SystemRecoveryHintCatalog.hints(step).length;
    String key;
    if (accepted.solution()) {
      key = "hint-solution-delivery";
    } else if (SystemRecovery.FORCE_HINTS
        && stage == stages - 1
        && SystemRecoveryLevel.currentLevel()
            .filter(level -> level.timedHintsActive(step))
            .isPresent()) {
      // The solution follows automatically after the next idle interval.
      key = "hint-solution-announcement";
    } else {
      key = "hint-delivery";
    }
    String script =
        SystemRecoveryText.echoCall(
            key, stage, stages, accepted.text(), SystemRecovery.HINT_DELAY_MINUTES);
    recipients.forEach(player -> DialogFactory.showDialogDialog(script, () -> {}, player.id()));
  }

  /**
   * Immutable snapshot of the hint offer shown before the confirmation dialog.
   *
   * @param step active learning step for which the hint was requested
   * @param placeEntityId ECS place entity whose shared hint sequence was offered
   * @param hint shared hint offered by the hint system
   */
  private record HintOffer(SystemRecoveryLearningStep step, int placeEntityId, Hint hint) {}
}
