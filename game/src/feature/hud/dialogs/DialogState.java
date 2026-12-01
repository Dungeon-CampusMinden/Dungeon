package feature.hud.dialogs;

import engine.network.codec.Attributes;
import engine.network.server.DialogTracker;
import engine.network.server.DialogTracker.Viewer;
import feature.components.UIComponent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The server's state of one puzzle that several players can have open at once.
 *
 * <p>Every player shows the puzzle in a dialog of their own and closes it on their own. The dialogs
 * name the puzzle by {@link #keyOf}; the state stays until the level ends, also while no dialog is
 * open. A value put into the state goes to everyone who has the puzzle open, and a dialog gets all
 * values when it opens or its client reconnects. On the client the dialog takes them as a {@link
 * DialogStateReceiver}.
 *
 * <p>The state belongs to the server and to singleplayer; replies meant for one player go through
 * {@link DialogFeedbackRouter}.
 */
public final class DialogState {

  private static final Map<String, DialogState> STATES = new LinkedHashMap<>();

  private final String key;
  // One value per name, each ready to send.
  private final Map<String, Attributes> values = new LinkedHashMap<>();

  private DialogState(String key) {
    this.key = key;
  }

  /**
   * Names the puzzle a dialog shows: {@link DialogContextKeys#STATE} if the dialog has it,
   * otherwise its type and its {@link DialogContextKeys#ENTITY}.
   *
   * @param context context of the dialog
   * @return key of the puzzle's state
   */
  public static String keyOf(DialogContext context) {
    return context
        .find(DialogContextKeys.STATE, String.class)
        .orElseGet(() ->
            context.dialogType().type()
                + context
                    .find(DialogContextKeys.ENTITY, Integer.class)
                    .map(entity -> "#" + entity)
                    .orElse(""));
  }

  /**
   * Returns the state of the puzzle a dialog shows, creating it with the first call.
   *
   * @param dialog a dialog of the puzzle
   * @return the state all dialogs of the puzzle share
   */
  public static DialogState of(UIComponent dialog) {
    String key = keyOf(dialog.dialogContext());
    DialogState state = STATES.get(key);
    if (state == null) {
      state = new DialogState(key);
      STATES.put(key, state);
      DialogTracker.instance().stateCreated(key);
    }
    return state;
  }

  /**
   * Returns the state of a puzzle if it has one.
   *
   * @param key key of the puzzle, see {@link #keyOf}
   * @return the state, or empty if nothing was put into it yet
   */
  public static Optional<DialogState> find(String key) {
    return Optional.ofNullable(STATES.get(key));
  }

  /** Drops the states of all puzzles; the level that owned them has ended. */
  public static void clear() {
    STATES.clear();
  }

  /**
   * Sets a value and sends it to everyone who has the puzzle open.
   *
   * @param key key of the value
   * @param value the value
   * @param <T> type of the value
   */
  public <T> void put(Attributes.Key<T> key, T value) {
    put(key, value, null);
  }

  /**
   * Sets a value and sends it to everyone who has the puzzle open, except the viewer it came from.
   *
   * @param key key of the value
   * @param value the value
   * @param except the viewer who already shows the value, or null
   * @param <T> type of the value
   */
  public <T> void put(Attributes.Key<T> key, T value, Viewer except) {
    Attributes change = Attributes.builder().put(key, value).build();
    values.put(key.name(), change);
    send(change, except);
  }

  /**
   * Sends values to everyone who has the puzzle open without keeping them, e.g. that something was
   * removed for good.
   *
   * @param change the values to send
   * @param except the viewer who already shows them, or null
   */
  public void send(Attributes change, Viewer except) {
    DialogTracker tracker = DialogTracker.instance();
    for (Viewer viewer : tracker.viewers(key)) {
      if (!viewer.equals(except)) tracker.sendState(viewer, change, false);
    }
  }

  /**
   * Removes a value; a dialog that opens later no longer gets it.
   *
   * @param key key of the value
   */
  public void forget(Attributes.Key<?> key) {
    values.remove(key.name());
  }

  /**
   * Returns a value.
   *
   * @param key key of the value
   * @param <T> type of the value
   * @return the value, or empty if there is none
   */
  public <T> Optional<T> find(Attributes.Key<T> key) {
    return Optional.ofNullable(values.get(key.name())).flatMap(value -> value.find(key));
  }

  /**
   * Returns all values, as a dialog gets them when it opens.
   *
   * @return the complete state
   */
  public Attributes values() {
    Attributes.Builder all = Attributes.builder();
    values.values().forEach(all::putAll);
    return all.build();
  }
}
