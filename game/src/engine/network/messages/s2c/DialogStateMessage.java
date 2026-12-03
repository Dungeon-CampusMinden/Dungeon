package engine.network.messages.s2c;

import engine.network.codec.Attributes;
import engine.network.messages.NetworkMessage;
import java.util.Objects;

/**
 * Shared state of the puzzle a dialog shows, sent to every player who has the puzzle open; see
 * {@link feature.hud.dialogs.DialogState}.
 *
 * <p>Players can show the same puzzle in dialogs of their own, so the message names the receiving
 * player's dialog. The feature that owns the puzzle defines the keys of the values.
 *
 * @param dialogId the receiving player's dialog
 * @param values the new and changed values, or all values if {@code full}
 * @param full whether the values are the complete state, as sent when the dialog opens or the
 *     client reconnects
 */
public record DialogStateMessage(String dialogId, Attributes values, boolean full)
    implements NetworkMessage {

  /** Creates a validated dialog state message. */
  public DialogStateMessage {
    Objects.requireNonNull(dialogId, "dialogId");
    Objects.requireNonNull(values, "values");
  }
}
