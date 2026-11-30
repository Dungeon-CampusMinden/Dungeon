package feature.hud.dialogs;

import engine.network.codec.Attributes;

/** A dialog that takes replies of the server while it is open. */
public interface DialogFeedbackReceiver {

  /**
   * Applies a reply of the server to the visible dialog.
   *
   * @param feedback what the server sent with {@link DialogFeedbackRouter#send}, under the keys of
   *     the feature that owns the dialog
   */
  void applyFeedback(Attributes feedback);
}
