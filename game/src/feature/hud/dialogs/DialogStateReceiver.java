package feature.hud.dialogs;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import engine.Game;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.DialogStateMessage;
import feature.components.UIComponent;
import java.util.Arrays;
import java.util.List;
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
   * Prepares the receiver for shared state: called on every receiver of the dialog before any of
   * them applies the state, see {@link #applyState}.
   *
   * @param values the values that follow, see {@link #applyState}
   * @param full whether the values are the complete state
   */
  default void beforeState(Attributes values, boolean full) {}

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
        .ifPresent(dialog -> apply(dialog, state.values(), state.full()));
  }

  /**
   * Applies shared state to the receivers in a dialog.
   *
   * @param dialog the dialog
   * @param values the values, see {@link #applyState}
   * @param full whether the values are the complete state
   */
  static void apply(Actor dialog, Attributes values, boolean full) {
    List<DialogStateReceiver> receivers = receivers(dialog).toList();
    receivers.forEach(receiver -> receiver.beforeState(values, full));
    receivers.forEach(receiver -> receiver.applyState(values, full));
  }

  /**
   * Returns the receivers in a dialog: the actor itself and everything in it, a receiver before the
   * receivers it contains.
   *
   * @param actor the dialog or a part of it
   * @return its receivers
   */
  static Stream<DialogStateReceiver> receivers(Actor actor) {
    Stream<DialogStateReceiver> nested =
        actor instanceof Group group
            ? Arrays.stream(group.getChildren().toArray()).flatMap(DialogStateReceiver::receivers)
            : Stream.empty();
    return actor instanceof DialogStateReceiver receiver
        ? Stream.concat(Stream.of(receiver), nested)
        : nested;
  }
}
