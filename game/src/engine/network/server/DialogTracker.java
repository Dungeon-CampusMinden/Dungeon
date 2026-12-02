package engine.network.server;

import com.badlogic.gdx.Gdx;
import engine.Game;
import engine.game.PreRunConfiguration;
import engine.network.NetworkUtils;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.messages.s2c.DialogCloseMessage;
import engine.network.messages.s2c.DialogShowMessage;
import engine.network.messages.s2c.DialogStateMessage;
import engine.utils.logging.DungeonLogger;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogStateReceiver;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Server-side tracker for active networked dialogs.
 *
 * <p>Maintains a registry of dialogs sent to clients, storing their callbacks and tracking which
 * clients are authorized to respond. Provides validation and first-responder logic for dialogs
 * shown to several players.
 *
 * <p>Key responsibilities:
 *
 * <ul>
 *   <li>Register dialogs with their callbacks and target clients
 *   <li>Validate that responding clients were authorized
 *   <li>Ensure only the first responder's callback executes (for dialogs shown to several players)
 *   <li>Support dialog resync on client reconnect
 *   <li>Allow server-initiated dialog closure
 *   <li>Tell who has a puzzle with shared state open, send them the state and take their edits
 * </ul>
 *
 * @see DialogShowMessage
 * @see engine.network.messages.c2s.DialogResponseMessage
 * @see feature.hud.dialogs.DialogCallbackResolver
 */
public final class DialogTracker {
  private static final DialogTracker INSTANCE = new DialogTracker();
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(DialogTracker.class);

  /** Client ID of the local player's viewer in singleplayer. */
  public static final short LOCAL_CLIENT = 0;

  /**
   * A player's view of a puzzle with shared state: the dialog that shows it on that player's
   * client.
   *
   * @param clientId the client, {@link #LOCAL_CLIENT} in singleplayer
   * @param dialogId the dialog the client shows the puzzle in
   */
  public record Viewer(short clientId, String dialogId) {}

  /** Applies a viewer's edit to the shared state of a puzzle, see {@link #registerEdit}. */
  @FunctionalInterface
  public interface StateEdit {

    /**
     * Applies an edit.
     *
     * @param dialog the dialog the edit came from; it names the puzzle
     * @param editor the viewer who edited
     * @param payload what the client sent
     */
    void apply(UIComponent dialog, Viewer editor, DialogResponseMessage.Payload payload);
  }

  /** Applies what a viewer leaving a puzzle leaves behind in its shared state. */
  @FunctionalInterface
  public interface StateLeave {

    /**
     * Applies the leave.
     *
     * @param dialog the dialog the viewer had open; it names the puzzle
     * @param viewer the viewer who closed the dialog or lost the connection
     */
    void left(UIComponent dialog, Viewer viewer);
  }

  /**
   * Internal data structure for tracking a dialog.
   *
   * @param uiComponent the UIComponent representing the dialog
   * @param claimedByClientId the client ID that claimed this dialog (null if unclaimed)
   * @param authorizedClientIds the client IDs that have the dialog open and may respond
   * @param stateKey names the puzzle whose shared state the dialog shows
   */
  private record DialogInfo(
      UIComponent uiComponent,
      Short claimedByClientId,
      Set<Short> authorizedClientIds,
      String stateKey) {}

  private final Map<String, DialogInfo> dialogs = new ConcurrentHashMap<>();
  private final Map<Short, Set<String>> clientDialogs = new ConcurrentHashMap<>();
  private final Map<String, StateEdit> edits = new ConcurrentHashMap<>();
  private final List<StateLeave> leaves = new CopyOnWriteArrayList<>();

  private DialogTracker() {}

  /**
   * Returns the singleton instance of the DialogTracker.
   *
   * @return the DialogTracker instance
   */
  public static DialogTracker instance() {
    return INSTANCE;
  }

  /**
   * Registers a new dialog and sends it to its world-ready recipients.
   *
   * <p>Recipients still loading the world receive it through initial-world synchronization, if the
   * dialog is still open at that point.
   *
   * @param uiComponent the UIComponent representing the dialog
   * @throws IllegalArgumentException if dialogId is null or already registered
   */
  public void registerDialog(UIComponent uiComponent) {
    if (dialogs.containsKey(uiComponent.dialogContext().dialogId())) {
      throw new IllegalArgumentException(
          "Dialog with id '" + uiComponent.dialogContext().dialogId() + "' is already registered");
    }

    Set<Short> clientIds =
        PreRunConfiguration.multiplayerEnabled() && uiComponent.targetEntityIds().length == 0
            ? NetworkUtils.getAllConnectedClientIds()
            : NetworkUtils.entityIdsToClientIds(uiComponent.targetEntityIds());
    Set<Short> authorized = ConcurrentHashMap.newKeySet();
    authorized.addAll(clientIds);
    DialogInfo info =
        new DialogInfo(
            uiComponent, null, authorized, DialogState.keyOf(uiComponent.dialogContext()));
    dialogs.put(uiComponent.dialogContext().dialogId(), info);

    // Track dialogs per client for resync
    for (short clientId : info.authorizedClientIds()) {
      clientDialogs
          .computeIfAbsent(clientId, k -> ConcurrentHashMap.newKeySet())
          .add(uiComponent.dialogContext().dialogId());
    }

    LOGGER.debug(
        "Registered dialog '{}' for {} clients (entityId={})",
        uiComponent.dialogContext().dialogId(),
        info.authorizedClientIds().size(),
        uiComponent.dialogContext().ownerEntity());

    if (PreRunConfiguration.multiplayerEnabled() && PreRunConfiguration.isNetworkServer()) {
      Set<Short> readyClients = NetworkUtils.readyClientIds();
      info.authorizedClientIds().stream()
          .filter(readyClients::contains)
          .forEach(clientId -> sendDialogToClient(info, clientId));
    } else if (!PreRunConfiguration.multiplayerEnabled()) {
      // The dialog is on the stage already: it shows the state from its first frame on.
      DialogState.find(info.stateKey())
          .ifPresent(
              state -> DialogStateReceiver.apply(uiComponent.dialog(), state.values(), true));
    }
  }

  /**
   * Registers how the server applies an edit that viewers send under a callback key to the shared
   * state of the puzzle they have open. Every viewer may edit; such a response neither claims the
   * dialog nor needs a callback on it.
   *
   * @param callbackKey the callback key of the edit
   * @param edit applies the edit to the state
   */
  public void registerEdit(String callbackKey, StateEdit edit) {
    edits.put(Objects.requireNonNull(callbackKey), Objects.requireNonNull(edit));
  }

  /**
   * Registers what a viewer leaves behind in the shared state of a puzzle when it closes the dialog
   * or loses the connection.
   *
   * @param leave applies the leave to the state
   */
  public void registerLeave(StateLeave leave) {
    leaves.add(Objects.requireNonNull(leave));
  }

  /**
   * The client lost the connection: it leaves every puzzle it had open, see {@link #registerLeave}.
   *
   * @param clientId the client
   */
  public void clientLeft(short clientId) {
    Set<String> dialogIds = clientDialogs.get(clientId);
    if (dialogIds == null) return;
    for (String dialogId : dialogIds) {
      DialogInfo info = dialogs.get(dialogId);
      if (info != null) left(info, new Viewer(clientId, dialogId));
    }
  }

  private void left(DialogInfo info, Viewer viewer) {
    if (DialogState.find(info.stateKey()).isEmpty()) return;
    leaves.forEach(leave -> leave.left(info.uiComponent(), viewer));
  }

  /**
   * Applies a client's response if it is an edit of shared state, see {@link #registerEdit}.
   *
   * @param clientId the responding client, which has the dialog open, see {@link #canRespond}
   * @param dialogId the dialog the client edited in
   * @param callbackKey the callback key of the response
   * @param payload what the client sent
   * @return whether the response was an edit
   */
  public boolean edit(
      short clientId, String dialogId, String callbackKey, DialogResponseMessage.Payload payload) {
    StateEdit edit = callbackKey == null ? null : edits.get(callbackKey);
    DialogInfo info = dialogs.get(dialogId);
    if (edit == null || info == null) return false;
    edit.apply(info.uiComponent(), new Viewer(clientId, dialogId), payload);
    return true;
  }

  /**
   * Returns everyone who has a puzzle with shared state open.
   *
   * @param stateKey key of the puzzle, see {@link DialogState#keyOf}
   * @return one viewer per client and dialog
   */
  public List<Viewer> viewers(String stateKey) {
    List<Viewer> viewers = new ArrayList<>();
    dialogs.forEach((dialogId, info) -> {
      if (!info.stateKey().equals(stateKey)) return;
      if (!PreRunConfiguration.multiplayerEnabled()) {
        viewers.add(new Viewer(LOCAL_CLIENT, dialogId));
        return;
      }
      info.authorizedClientIds().forEach(clientId -> viewers.add(new Viewer(clientId, dialogId)));
    });
    return viewers;
  }

  /**
   * Sends shared state to one viewer, in order with everything else the server sends about the
   * dialog. In singleplayer it is delivered a frame later, like over the network.
   *
   * @param viewer the viewer
   * @param values the values to send
   * @param full whether the values are the complete state
   */
  public void sendState(Viewer viewer, Attributes values, boolean full) {
    DialogStateMessage message = new DialogStateMessage(viewer.dialogId(), values, full);
    if (!PreRunConfiguration.multiplayerEnabled()) {
      Gdx.app.postRunnable(() -> DialogStateReceiver.deliver(message));
    } else if (PreRunConfiguration.isNetworkServer()) {
      Game.network().send(viewer.clientId(), message, true);
    }
  }

  /**
   * A puzzle got shared state: its dialogs that target all players now also show to the players who
   * joined after they opened.
   *
   * @param stateKey key of the puzzle
   */
  public void stateCreated(String stateKey) {
    if (!PreRunConfiguration.multiplayerEnabled() || !PreRunConfiguration.isNetworkServer()) return;
    for (short clientId : NetworkUtils.readyClientIds()) {
      admitToSharedDialogs(clientId, info -> info.stateKey().equals(stateKey))
          .forEach(info -> sendDialogToClient(info, clientId));
    }
  }

  // A dialog for all players that shows shared state also takes the players who joined later: it
  // names its puzzle, or the puzzle has state already. Admits the client to those of the dialogs.
  private List<DialogInfo> admitToSharedDialogs(short clientId, Predicate<DialogInfo> dialogs) {
    List<DialogInfo> admitted = new ArrayList<>();
    this.dialogs.forEach((dialogId, info) -> {
      if (!dialogs.test(info)) return;
      boolean shared =
          info.uiComponent().dialogContext().find(DialogContextKeys.STATE, String.class).isPresent()
              || DialogState.find(info.stateKey()).isPresent();
      if (info.uiComponent().targetEntityIds().length != 0
          || !shared
          || !info.authorizedClientIds().add(clientId)) {
        return;
      }
      clientDialogs.computeIfAbsent(clientId, k -> ConcurrentHashMap.newKeySet()).add(dialogId);
      admitted.add(info);
    });
    return admitted;
  }

  /**
   * Checks if a client is authorized to respond to a dialog.
   *
   * @param clientId the client attempting to respond
   * @param dialogId the dialog being responded to
   * @return true if the client is a registered recipient, or the dialog is local-only without
   *     network recipients
   */
  public boolean canRespond(short clientId, String dialogId) {
    DialogInfo info = dialogs.get(dialogId);
    if (info == null) {
      return false;
    }
    return info.authorizedClientIds().contains(clientId)
        || (!PreRunConfiguration.multiplayerEnabled() && info.authorizedClientIds().isEmpty());
  }

  /**
   * Attempts to claim a dialog for response (first-responder wins).
   *
   * <p>For dialogs shared between multiple clients, only the first client to call this method will
   * succeed. Subsequent calls return false.
   *
   * @param dialogId the dialog to claim
   * @param clientId the client attempting to claim
   * @return true if this client is the first responder, false otherwise
   */
  public boolean tryClaimDialog(String dialogId, short clientId) {
    DialogInfo info = dialogs.get(dialogId);
    if (info == null) {
      return false;
    }

    // Use synchronized on the dialogs map to ensure atomic claim
    synchronized (dialogs) {
      // Re-check after acquiring lock
      DialogInfo currentInfo = dialogs.get(dialogId);
      if (currentInfo == null) {
        return false;
      }
      Short claimedId = currentInfo.claimedByClientId(); // can be null
      if (currentInfo.claimedByClientId() != null && !claimedId.equals(clientId)) {
        return false; // Already claimed by another client
      }

      // Create new info with claim
      DialogInfo claimedInfo =
          new DialogInfo(
              currentInfo.uiComponent(),
              clientId,
              currentInfo.authorizedClientIds(),
              currentInfo.stateKey());
      dialogs.put(dialogId, claimedInfo);
      return true;
    }
  }

  /**
   * Clears all tracked dialogs, closing them without notifying clients.
   *
   * <p>Primarily used during level resets.
   */
  public void clear() {
    for (String dialogId : dialogs.keySet()) {
      closeDialog(dialogId, false);
    }
    dialogs.clear();
    clientDialogs.clear();
  }

  /**
   * Retrieves a callback by key for execution.
   *
   * <p>If the callbackKey is {@link DialogContextKeys#ON_CLOSE}, wraps the original callback to
   * also close the dialog after execution.
   *
   * @param dialogId the dialog containing the callback
   * @param callbackKey the key identifying the callback
   * @return an Optional containing the callback, or empty if not found
   */
  public Optional<Consumer<DialogResponseMessage.Payload>> getCallback(
      String dialogId, String callbackKey) {
    DialogInfo info = dialogs.get(dialogId);
    if (info == null) {
      return Optional.empty();
    }
    StateEdit edit = callbackKey == null ? null : edits.get(callbackKey);
    if (edit != null) {
      // Looked up for the player of this process: singleplayer.
      Viewer local = new Viewer(LOCAL_CLIENT, dialogId);
      return Optional.of(payload -> edit.apply(info.uiComponent(), local, payload));
    }
    if (Objects.equals(callbackKey, DialogContextKeys.ON_CLOSE)) {
      return Optional.of(data -> {
        try {
          Optional.ofNullable(info.uiComponent().callbacks().get(DialogContextKeys.ON_CLOSE))
              .ifPresent(cb -> cb.accept(data));
        } finally {
          UIUtils.closeDialog(info.uiComponent());
        }
      });
    }
    return Optional.ofNullable(info.uiComponent().callbacks().get(callbackKey));
  }

  /**
   * Gets the entity ID associated with a dialog.
   *
   * @param dialogId the dialog ID
   * @return the entity ID, or -1 if dialog not found
   */
  public int getEntityId(String dialogId) {
    DialogInfo info = dialogs.get(dialogId);
    return info != null ? info.uiComponent().dialogContext().ownerEntity().id() : -1;
  }

  /**
   * Closes a dialog from the server side.
   *
   * <p>Sends {@link DialogCloseMessage} to all target clients and removes the dialog from tracking.
   * Use this when programmatically closing dialogs (e.g., NPC dies while dialog is open).
   *
   * @param dialogId the dialog to close
   * @param notifyClients whether to send close messages to clients
   */
  public void closeDialog(String dialogId, boolean notifyClients) {
    DialogInfo info = dialogs.remove(dialogId);
    if (info == null) {
      LOGGER.debug("Attempted to close non-existent dialog: {}", dialogId);
      return;
    }
    if (!PreRunConfiguration.multiplayerEnabled()) left(info, new Viewer(LOCAL_CLIENT, dialogId));
    else info.authorizedClientIds().forEach(clientId -> left(info, new Viewer(clientId, dialogId)));

    if (notifyClients && PreRunConfiguration.isNetworkServer()) {
      // Send close message to all target clients
      DialogCloseMessage closeMsg = new DialogCloseMessage(dialogId);
      for (Short clientId : info.authorizedClientIds()) {
        Game.network().send(clientId, closeMsg, true);
      }
    }

    // Remove from client tracking
    for (Short clientId : info.authorizedClientIds()) {
      Set<String> clientDialogSet = clientDialogs.get(clientId);
      if (clientDialogSet != null) {
        clientDialogSet.remove(dialogId);
      }
    }

    LOGGER.debug(
        "Closed dialog '{}' on {} clients", dialogId, info.uiComponent.targetEntityIds().length);
  }

  /**
   * Synchronizes active dialogs after a client's initial world is ready.
   *
   * <p>This also restores active dialogs after reconnecting. Repeated delivery preserves an already
   * open client dialog, which then shows the current shared state of its puzzle again. A client
   * that joined late also gets the dialogs for all players that show shared state.
   *
   * @param clientId the world-ready client's ID
   */
  public void resyncDialogsToClient(short clientId) {
    admitToSharedDialogs(clientId, info -> true);
    Set<String> dialogIds = clientDialogs.get(clientId);
    if (dialogIds == null || dialogIds.isEmpty()) {
      return;
    }

    LOGGER.debug("Resyncing {} dialogs to client {}", dialogIds.size(), clientId);

    for (String dialogId : Set.copyOf(dialogIds)) {
      DialogInfo info = dialogs.get(dialogId);
      if (info == null) {
        // Dialog was removed, clean up
        dialogIds.remove(dialogId);
        continue;
      }

      sendDialogToClient(info, clientId);
    }
  }

  private void sendDialogToClient(DialogInfo info, short clientId) {
    DialogShowMessage msg =
        new DialogShowMessage(info.uiComponent().dialogContext(), info.uiComponent().canBeClosed());
    Game.network().send(clientId, msg, true);
    sendFullState(info, clientId);
  }

  // A dialog starts with the current state of its puzzle and gets changes after that.
  private void sendFullState(DialogInfo info, short clientId) {
    DialogState.find(info.stateKey())
        .ifPresent(state ->
            sendState(
                new Viewer(clientId, info.uiComponent().dialogContext().dialogId()),
                state.values(),
                true));
  }
}
