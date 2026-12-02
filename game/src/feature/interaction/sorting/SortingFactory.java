package feature.interaction.sorting;

import engine.Entity;
import engine.Game;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.sound.SoundSpec;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogType;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.systems.EventScheduler;
import feature.tasks.TaskComponent;
import java.util.Arrays;
import java.util.Map;

/**
 * Factory for sorting boards, and the server side of their dialog.
 *
 * <p>Interacting with a sorting board shows the dialog {@link DialogType.DefaultTypes#SORTING} with
 * the terms and bins of its {@link Sorting}; where the terms belong stays on the server. The dialog
 * sends a placement as {@link DialogResponseMessage.IntList} to the server, which checks it with
 * the board's {@link TaskComponent} and tells everyone at the board the number of wrong terms;
 * register reactions with {@link TaskComponent#onCorrect} and {@link TaskComponent#onWrong}. Once
 * the task is solved, the dialogs of all players close, and from then on the dialog gets the
 * solution to show. A room that saves its progress restores this with {@link
 * TaskComponent#setSolved}.
 */
public final class SortingFactory {

  private static final float INTERACTION_RADIUS = 1.5f;
  // The player who solved the task sees the success for a moment before the dialogs close.
  private static final long CLOSE_DELAY_MS = 1200;

  private SortingFactory() {}

  /**
   * Configures a supplied entity, e.g. a decoration, as a sorting board.
   *
   * @param entity entity to configure
   * @param sorting the task
   * @return the supplied entity, with a {@link TaskComponent} that checks the placements
   */
  public static Entity createSorting(Entity entity, Sorting sorting) {
    TaskComponent<Map<String, String>> task = new TaskComponent<>(sorting.task());
    entity.add(task);
    entity.add(
        new InteractionComponent(
            new Interaction(
                (board, player) -> show(board, sorting, task, player), INTERACTION_RADIUS)));
    return entity;
  }

  private static void show(
      Entity board, Sorting sorting, TaskComponent<Map<String, String>> task, Entity player) {
    DialogContext.Builder dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.SORTING)
            .put(DialogContextKeys.ENTITY, board.id())
            .put(DialogContextKeys.BLOCKS_GAMEPLAY_INPUT, true);
    sorting.put(dialog, task.isSolved());
    // Without pausing, the scheduler keeps running and closes the dialog after a solve.
    UIComponent ui = DialogFactory.show(dialog.build(), false, true, player.id());
    ui.registerCallback(
        DialogContextKeys.ON_CONFIRM,
        payload -> {
          if (payload instanceof DialogResponseMessage.IntList(int[] placement)) {
            submit(board, sorting, task, placement, player, ui);
          }
        });
  }

  /**
   * Checks a placement on the server and tells everyone at the board how many terms are wrong. A
   * right placement solves the task and closes the dialogs of the board shortly after.
   *
   * @param board the sorting board
   * @param sorting its task
   * @param task the component that checks the placement and runs the callbacks
   * @param placement bin of every term or {@link Sorting#NONE}
   * @param player the player who sent the placement
   * @param ui the dialog of that player
   */
  private static void submit(
      Entity board,
      Sorting sorting,
      TaskComponent<Map<String, String>> task,
      int[] placement,
      Entity player,
      UIComponent ui) {
    // Another player may have solved the task a moment earlier.
    if (task.isSolved()) return;
    // Everyone at the board sees the count while the terms still lie as they were checked.
    DialogState.of(ui)
        .put(
            Attributes.builder()
                .put(Sorting.CHECKED, Arrays.stream(placement).boxed().toList())
                .put(Sorting.WRONG, sorting.wrongCount(placement))
                .build(),
            null);
    if (!task.submit(sorting.answer(placement), player)) {
      Game.audio().playGlobal(SoundSpec.builder("retro_event_wrong").targets(player.id()));
      return;
    }
    Game.audio().playGlobal(SoundSpec.builder("retro_event_correct"));
    EventScheduler.scheduleAction(
        () -> UIUtils.closeDialogs(DialogType.DefaultTypes.SORTING, board), CLOSE_DELAY_MS);
  }
}
