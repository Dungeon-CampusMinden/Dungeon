package engine.network.messages.s2c;

import engine.network.codec.Attributes;
import engine.network.messages.NetworkMessage;
import java.util.Objects;

/**
 * Reply of the server to one player in a dialog that player has open.
 *
 * <p>The message goes only to the client of that player, see {@link
 * feature.hud.dialogs.DialogFeedbackRouter#send}, and must not be broadcast as shared game state.
 * The feature that owns the dialog defines the keys of the attributes, e.g. a text key that the
 * client resolves in its own language, or a token that tells which request the reply answers.
 *
 * @param dialogId dialog receiving the reply
 * @param attributes what the feature tells its dialog
 */
public record DialogFeedbackMessage(String dialogId, Attributes attributes)
    implements NetworkMessage {

  /** Creates a validated dialog feedback message. */
  public DialogFeedbackMessage {
    Objects.requireNonNull(dialogId, "dialogId");
    Objects.requireNonNull(attributes, "attributes");
  }
}
