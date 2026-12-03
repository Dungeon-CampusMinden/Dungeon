package feature.interaction.cables;

import engine.Entity;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogFeedbackRouter;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogType;
import java.util.List;
import java.util.function.Consumer;

/**
 * Opens the dialog of a cable puzzle and checks the players' plugs on the server.
 *
 * <p>The puzzle belongs to an entity with a {@link CablesComponent}. The dialog is of the type
 * {@link DialogType.DefaultTypes#CABLES}: by default a {@link CablesUI}, a room may register its
 * own look for it. Every dialog plugs with a {@link CablePlugging}: it sends each plug as {@link
 * #PLUG} to the server, which keeps the cable in its socket or sends it back, and answers with the
 * wiring.
 *
 * <p>The answer goes only to the player who plugged. The wiring the server keeps is the shared
 * state of the entity's puzzle, see {@link DialogState}: every dialog of the entity shows the
 * cables the other players plugged in as they go in.
 */
public final class Cables {

  /**
   * Callback key of a cable put into a socket. The payload is a {@link
   * DialogResponseMessage.IntList} with the index of the cable and the index of the socket.
   */
  public static final String PLUG = "cablesPlug";

  // What the server answers to a plug: the cable and the socket of the plug, and the socket every
  // cable sits in after it. That wiring is also the shared state of the puzzle.
  static final Attributes.Key<Integer> PLUGGED_CABLE =
      Attributes.Key.of("cablesPluggedCable", Integer.class);
  static final Attributes.Key<Integer> PLUGGED_SOCKET =
      Attributes.Key.of("cablesPluggedSocket", Integer.class);
  static final Attributes.Key<List<Integer>> WIRING = Attributes.Key.ints("cablesWiring");

  private Cables() {}

  /**
   * Shows the cable puzzle of an entity to a player.
   *
   * <p>Once a player's plug connects the puzzle, the component calls its reaction and the dialogs
   * other players have open for the same entity close. The player's own dialog stays open and shows
   * all cables plugged in.
   *
   * @param entity entity with a {@link CablesComponent}
   * @param player the player plugging the cables
   * @param title title of the dialog, may be a translation key; empty for the default title
   * @param help how to plug the cables, may be a translation key; empty for the default help
   */
  public static void show(Entity entity, Entity player, String title, String help) {
    show(entity, player, title, help, context -> {});
  }

  /**
   * Shows the cable puzzle of an entity to a player in a room's own look of the dialog.
   *
   * @param entity entity with a {@link CablesComponent}
   * @param player the player plugging the cables
   * @param title title of the dialog, may be a translation key; empty for the default title
   * @param help how to plug the cables, may be a translation key; empty for the default help
   * @param look adds the attributes of the look to the dialog context, e.g. a hint it draws on the
   *     sockets
   */
  public static void show(
      Entity entity,
      Entity player,
      String title,
      String help,
      Consumer<DialogContext.Builder> look) {
    CablesComponent cables = entity.fetch(CablesComponent.class).orElseThrow();
    DialogContext.Builder context =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.CABLES)
            .put(DialogContextKeys.ENTITY, entity.id())
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.DESCRIPTION, help);
    cables.puzzle().put(context, cables.wiring());
    look.accept(context);
    UIComponent ui = DialogFactory.show(context.build(), player.id());
    ui.registerCallback(
        PLUG,
        payload -> {
          if (payload instanceof DialogResponseMessage.IntList(int[] plug) && plug.length == 2) {
            plug(entity, cables, plug[0], plug[1], player, ui);
          }
        });
  }

  private static void plug(
      Entity entity, CablesComponent cables, int cable, int socket, Entity player, UIComponent ui) {
    List<Integer> before = cables.wiring();
    List<Integer> wiring = cables.plug(cable, socket, player);
    DialogFeedbackRouter.send(
        player,
        ui.dialogContext().dialogId(),
        Attributes.builder()
            .put(PLUGGED_CABLE, cable)
            .put(PLUGGED_SOCKET, socket)
            .put(WIRING, wiring)
            .build());
    DialogState shared = DialogState.of(ui);
    if (wiring.contains(CablePuzzle.LOOSE)) {
      // Everyone at the entity sees the cable go in.
      if (!wiring.equals(before)) shared.put(WIRING, wiring);
      return;
    }
    // This dialog shows the connected puzzle; a plug of it that is still on its way must not go
    // into the next round of a puzzle that does not stay solved.
    ui.registerCallback(PLUG, late -> {});
    // The round is over for the other players' dialogs of the entity as well.
    UIUtils.closeDialogs(
        DialogType.DefaultTypes.CABLES,
        other ->
            other != ui.dialogContext()
                && other
                    .find(DialogContextKeys.ENTITY, Integer.class)
                    .filter(id -> id == entity.id())
                    .isPresent());
    // A dialog that opens from now on starts with what the entity shows: the connected cables,
    // or loose ones for the next round.
    shared.put(WIRING, cables.wiring());
  }
}
