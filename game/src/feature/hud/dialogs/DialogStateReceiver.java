package feature.hud.dialogs;

import com.badlogic.gdx.scenes.scene2d.Group;
import engine.Game;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.DialogStateMessage;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import java.util.stream.Stream;

/**
 * A dialog, or a part of it, that shows shared state of its puzzle, see {@link DialogState}.
 *
 * <p>Every receiver in a dialog gets all values and takes those under its own keys.
 */
public interface DialogStateReceiver {

  /**
   * Applies shared state of the puzzle to the visible dialog.
   *
   * @param values the new and changed values, or all values if {@code full}
   * @param full whether the values are the complete state: the dialog has just opened or the client
   *     has reconnected, and no answer to an earlier request is on its way any more
   */
  void applyState(Attributes values, boolean full);

  /**
   * Delivers shared state to the receivers of the open dialog with the message's ID.
   *
   * @param state state received by this process
   */
  static void deliver(DialogStateMessage state) {
    Game.levelEntities()
        .flatMap(entity -> entity.fetch(UIComponent.class).stream())
        .filter(ui -> ui.dialogContext().dialogId().equals(state.dialogId()))
        .findFirst()
        .map(UIComponent::dialog)
        .stream()
        .flatMap(DialogStateReceiver::receivers)
        .toList()
        .forEach(receiver -> receiver.applyState(state.values(), state.full()));
  }

  private static Stream<DialogStateReceiver> receivers(Group dialog) {
    Stream<DialogStateReceiver> nested =
        UIUtils.findAllTypesInGroup(dialog, DialogStateReceiver.class);
    return dialog instanceof DialogStateReceiver receiver
        ? Stream.concat(Stream.of(receiver), nested)
        : nested;
  }
}
