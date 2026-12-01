package rooms.systemRecovery.modules.computer;

import engine.Game;
import engine.network.codec.Attributes;
import feature.hud.dialogs.DialogFeedbackFingerprint;
import feature.hud.dialogs.DialogFeedbackRouter;

/**
 * What the server answers to a submission in the System Recovery computer: a program write, an
 * eject or a terminal input.
 *
 * @param tabKey stable key of the tab that shows the answer
 * @param sourceFingerprint fingerprint of the submitted source, so a tab ignores the answer to an
 *     earlier submission
 * @param messageKey System Recovery translation key of the result
 * @param successful whether the server accepted the submission
 */
public record ComputerFeedback(
    String tabKey, String sourceFingerprint, String messageKey, boolean successful) {

  private static final Attributes.Key<String> TAB = Attributes.Key.of("computerTab", String.class);
  private static final Attributes.Key<String> FINGERPRINT =
      Attributes.Key.of("computerSourceFingerprint", String.class);
  private static final Attributes.Key<String> MESSAGE =
      Attributes.Key.of("computerMessage", String.class);
  private static final Attributes.Key<Boolean> SUCCESSFUL =
      Attributes.Key.of("computerSuccessful", Boolean.class);

  /**
   * Reads the answer the computer dialog received.
   *
   * @param feedback attributes sent by {@link #send}
   * @return the answer
   */
  public static ComputerFeedback from(Attributes feedback) {
    return new ComputerFeedback(
        feedback.require(TAB),
        feedback.require(FINGERPRINT),
        feedback.require(MESSAGE),
        feedback.require(SUCCESSFUL));
  }

  /**
   * Sends an answer to the computer dialog of the player who submitted, and to no other player.
   *
   * @param dialogId open computer dialog of that player; without one nothing is sent
   * @param tabKey stable key of the tab that shows the answer
   * @param source submitted source the answer belongs to
   * @param playerId player who submitted
   * @param messageKey System Recovery translation key of the result
   * @param successful whether the server accepted the submission
   */
  public static void send(
      String dialogId,
      String tabKey,
      String source,
      int playerId,
      String messageKey,
      boolean successful) {
    if (dialogId == null || dialogId.isBlank()) return;
    Attributes feedback =
        Attributes.builder()
            .put(TAB, tabKey)
            .put(FINGERPRINT, DialogFeedbackFingerprint.of(source))
            .put(MESSAGE, messageKey)
            .put(SUCCESSFUL, successful)
            .build();
    Game.findEntityById(playerId)
        .ifPresent(player -> DialogFeedbackRouter.send(player, dialogId, feedback));
  }
}
