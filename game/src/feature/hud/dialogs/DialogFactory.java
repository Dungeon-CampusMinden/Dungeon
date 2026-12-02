package feature.hud.dialogs;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import engine.Entity;
import engine.Game;
import engine.game.PreRunConfiguration;
import engine.language.Localization;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.IVoidFunction;
import engine.utils.logging.DungeonLogger;
import feature.achievements.AchievementPopup;
import feature.canvas.CanvasDefinition;
import feature.canvas.CanvasDialog;
import feature.canvas.CanvasSharing;
import feature.canvas.CanvasSync;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.interaction.cables.CablesUI;
import feature.interaction.cardreader.CardReaderUI;
import feature.interaction.combinationlock.CombinationLockUI;
import feature.interaction.keypad.KeypadUI;
import feature.interaction.phone.PhoneUI;
import feature.interaction.sorting.SortingUI;
import feature.inventory.ui.InventoryGUI;
import feature.presentation.ShowImageUI;
import feature.puzzle.PuzzleDialog;
import feature.trash.TrashMinigameUI;
import feature.utils.Translator;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Central factory for creating and displaying dialogs in a unified manner.
 *
 * <p>All dialog creation should go through this factory to ensure consistent behavior and to enable
 * future extensions via the registry system. Dialog classes are package-private to enforce the use
 * of this factory.
 *
 * <p>Usage:
 *
 * <pre>{@code
 * // Show an OK dialog
 * DialogFactory.showOkDialog("Hello World", "Greeting", () -> System.out.println("OK pressed"));
 *
 * // Show a Yes/No dialog
 * DialogFactory.showYesNoDialog("Continue?", "Confirm", () -> continueAction(), () -> cancelAction());
 * }</pre>
 *
 * @see DialogContext
 * @see DialogDesign
 */
public class DialogFactory {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(DialogFactory.class);
  private static final Map<DialogType, Function<DialogContext, Group>> registry = new HashMap<>();

  static {
    register(DialogType.DefaultTypes.OK, OkDialog::build);
    register(DialogType.DefaultTypes.YES_NO, YesNoDialog::build);
    register(DialogType.DefaultTypes.TEXT, TextDialog::build);
    register(DialogType.DefaultTypes.IMAGE, ShowImageUI::build);
    register(DialogType.DefaultTypes.FREE_INPUT, FreeInputDialog::build);
    register(DialogType.DefaultTypes.INVENTORY, InventoryGUI::buildSimple);
    register(DialogType.DefaultTypes.DUAL_INVENTORY, InventoryGUI::buildDual);
    register(DialogType.DefaultTypes.KEYPAD, c -> KeypadUI.build(c, KeypadUI.Layout.NUMERIC));
    register(DialogType.DefaultTypes.TEXT_KEYPAD, c -> KeypadUI.build(c, KeypadUI.Layout.TEXT));
    register(DialogType.DefaultTypes.PHONE, PhoneUI::build);
    register(DialogType.DefaultTypes.PAUSE_MENU, PauseDialog::build);
    register(DialogType.DefaultTypes.ACHIEVEMENT_POPUP, AchievementPopup::build);
    register(DialogType.DefaultTypes.MULTIPLE_CHOICE, MultipleChoiceDialog::build);
    register(DialogType.DefaultTypes.DIALOG_DIALOG, DialogDialog::build);
    register(DialogType.DefaultTypes.CONTROLS, DialogDialog::build);
    register(DialogType.DefaultTypes.PUZZLE, PuzzleDialog::build);
    register(DialogType.DefaultTypes.CANVAS, CanvasDialog::build);
    register(DialogType.DefaultTypes.CLIENT_CONNECTION, ClientConnectionDialog::build);
    register(DialogType.DefaultTypes.COMBINATION_LOCK, CombinationLockUI::build);
    register(DialogType.DefaultTypes.CARD_READER, CardReaderUI::build);
    register(DialogType.DefaultTypes.SORTING, SortingUI::build);
    CanvasSync.share(DialogType.DefaultTypes.SORTING, CanvasSharing.PROPS);
    register(DialogType.DefaultTypes.CABLES, CablesUI::build);
    CanvasSync.share(DialogType.DefaultTypes.CABLES, CanvasSharing.PROPS);
    register(DialogType.DefaultTypes.TEXT_CUTSCENE, BlackFadeCutscene::build);
    register(DialogType.DefaultTypes.TRASHCAN, TrashMinigameUI::build);
    LOGGER.debug("Registered built-in dialog types");
  }

  /**
   * Registers a custom dialog type with the factory.
   *
   * <p>This allows extending the dialog system with new dialog types without modifying existing
   * code. The creator function receives a {@link DialogContext} and must return a fully configured
   * {@link Dialog}.
   *
   * @param type The unique type of the dialog
   * @param creator Function that creates a dialog from a context
   */
  public static void register(DialogType type, Function<DialogContext, Group> creator) {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(creator, "creator");
    registry.put(type, creator);
  }

  /**
   * Returns an unmodifiable view of all currently registered {@link DialogType}s.
   *
   * @return a {@link Set} containing every registered dialog type
   */
  public static Set<DialogType> registeredTypes() {
    return Collections.unmodifiableSet(registry.keySet());
  }

  /**
   * Creates a dialog of the specified type without displaying it.
   *
   * <p>This method only creates the dialog instance based on the provided context. It does not add
   * it to any UI or manage its lifecycle.
   *
   * @param ctx The context containing all necessary data for dialog creation
   * @return The created dialog instance
   * @throws DialogCreationException if the dialog type is not registered or creation fails
   */
  public static Group create(DialogContext ctx) {
    Objects.requireNonNull(ctx, "context");
    Function<DialogContext, Group> creator = registry.get(ctx.dialogType());
    if (creator == null) {
      throw new DialogCreationException("Unknown dialog type: " + ctx);
    }
    Group dialog = creator.apply(ctx);
    if (ctx.center()) {
      UIUtils.center(dialog);
    }
    return dialog;
  }

  /**
   * Creates and displays a dialog of the specified type.
   *
   * <p>This method creates the dialog, centers it on screen, wraps it in a UI entity, and adds it
   * to the game. The entity lifecycle is automatically managed. This overload provides fine-grained
   * control over pause behavior and target entities that should be notified of the dialog's
   * closure.
   *
   * @param context The context containing all necessary data for dialog creation
   * @param willPause whether the dialog will pause the game when displayed
   * @param canBeClosed whether the dialog can be closed by the user
   * @param targetEntityIds array of entity IDs to notify when the dialog is closed
   * @return The UIComponent containing the dialog (use to register callbacks)
   * @throws DialogCreationException if the dialog type is not registered or the entity cannot be
   *     found after creation
   */
  public static UIComponent show(
      DialogContext context, boolean willPause, boolean canBeClosed, int... targetEntityIds) {
    return show(context, willPause, canBeClosed, true, targetEntityIds);
  }

  /**
   * Creates and displays a dialog of the specified type.
   *
   * @param context The context containing all necessary data for dialog creation
   * @param willPause whether the dialog will pause the game when displayed
   * @param canBeClosed whether the dialog can be closed by the user
   * @param suppressible whether temporary HUD suppression may hide the dialog
   * @param targetEntityIds array of entity IDs to notify when the dialog is closed
   * @return The UIComponent containing the dialog (use to register callbacks)
   */
  public static UIComponent show(
      DialogContext context,
      boolean willPause,
      boolean canBeClosed,
      boolean suppressible,
      int... targetEntityIds) {
    Objects.requireNonNull(context, "context");

    // Determine the owner entity (who holds the UIComponent)
    Entity ownerEntity =
        context
            .find(DialogContextKeys.OWNER_ENTITY, Integer.class)
            .flatMap(Game::findEntityById)
            .orElseGet(() -> {
              // Create a new temp dialog entity
              Entity newEntity;
              if (PreRunConfiguration.isNetworkServer()) {
                newEntity = new Entity("dialog-" + context.dialogType());
              } else {
                newEntity = Entity.createLocalEntity("dialog-" + context.dialogType());
              }
              Game.add(newEntity);
              return Game.findEntityById(newEntity.id())
                  .orElseThrow(
                      () -> new DialogCreationException("Cannot find newly created dialog entity"));
            });

    // Store owner entity ID in context for network sync
    context.owner(ownerEntity.id());

    DialogContext translatedContext =
        Game.isMultiplayerClient() || Game.isSingleplayer() ? localized(context) : context;

    UIComponent ui =
        new UIComponent(translatedContext, willPause, canBeClosed, suppressible, targetEntityIds);
    ownerEntity.add(ui);

    return ui;
  }

  /**
   * Creates and displays a dialog of the specified type.
   *
   * <p>This method creates the dialog, centers it on screen, wraps it in a UI entity, and adds it
   * to the game. The entity lifecycle is automatically managed.
   *
   * @param context The context containing all necessary data for dialog creation
   * @param canBeClosed whether the dialog can be closed by the user
   * @return The UIComponent containing the dialog (use to register callbacks)
   * @throws DialogCreationException if the dialog type is not registered or the entity cannot be
   *     found after creation
   */
  public static UIComponent show(final DialogContext context, boolean canBeClosed) {
    return show(context, true, canBeClosed);
  }

  /**
   * Creates and displays a dialog of the specified type that can be closed by the user.
   *
   * @param context The context containing all necessary data for dialog creation
   * @return The UIComponent containing the dialog (use to register callbacks)
   * @throws DialogCreationException if the dialog type is not registered or the entity cannot be
   *     found after creation
   */
  public static UIComponent show(final DialogContext context) {
    return show(context, true);
  }

  /**
   * Creates and displays a dialog of the specified type for specific target entities.
   *
   * @param context The context containing all necessary data for dialog creation
   * @param targetEntityIds array of entity IDs to notify when the dialog is closed
   * @return The UIComponent containing the dialog (use to register callbacks)
   * @throws DialogCreationException if the dialog type is not registered or the entity cannot be
   *     found after creation
   */
  public static UIComponent show(final DialogContext context, int... targetEntityIds) {
    return show(context, true, true, targetEntityIds);
  }

  /**
   * Shows a simple OK dialog with a message and a single confirmation button.
   *
   * @param text The message to display in the dialog body
   * @param title The dialog window title. Leave blank or null for no title.
   * @param onConfirm Callback executed when the OK button is pressed
   * @param targetIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showOkDialog(
      String text, String title, IVoidFunction onConfirm, int... targetIds) {
    DialogContext ctx =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.OK)
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.MESSAGE, text)
            .build();

    UIComponent ui = show(ctx, targetIds);

    // Register callback
    ui.registerCallback(
        DialogContextKeys.ON_CONFIRM,
        data -> {
          onConfirm.execute();
          UIUtils.closeDialog(ui);
        });

    ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onConfirm.execute());

    return ui;
  }

  /**
   * Shows a Yes/No confirmation dialog with separate callbacks for each option.
   *
   * @param text The message to display in the dialog body
   * @param title The dialog window title
   * @param onYes Callback executed when the Yes button is pressed
   * @param onNo Callback executed when the No button is pressed
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showYesNoDialog(
      String text, String title, IVoidFunction onYes, IVoidFunction onNo, int... targetEntityIds) {
    DialogContext ctx =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.YES_NO)
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.MESSAGE, text)
            .build();

    UIComponent ui = show(ctx, targetEntityIds);

    // Register callbacks
    ui.registerCallback(
        DialogContextKeys.ON_YES,
        data -> {
          onYes.execute();
          UIUtils.closeDialog(ui);
        });
    ui.registerCallback(
        DialogContextKeys.ON_NO,
        data -> {
          onNo.execute();
          UIUtils.closeDialog(ui);
        });
    ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onNo.execute());

    return ui;
  }

  /**
   * Shows a dialog for a text message. Similar to an OK dialog, but designed for bigger texts that
   * need scrolling.
   *
   * @param text The message to display in the dialog body
   * @param title The dialog window title
   * @param onConfirm Callback executed when the confirm button is pressed
   * @param confirmLabel Label for the confirm button (uses default if null)
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showTextDialog(
      String text,
      String title,
      IVoidFunction onConfirm,
      String confirmLabel,
      int... targetEntityIds) {
    DialogContext.Builder builder =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.TEXT)
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.MESSAGE, text);
    if (confirmLabel != null) builder.put(DialogContextKeys.CONFIRM_LABEL, confirmLabel);

    UIComponent ui = show(builder.build(), targetEntityIds);

    ui.registerCallback(
        DialogContextKeys.ON_CONFIRM,
        data -> {
          onConfirm.execute();
          UIUtils.closeDialog(ui);
        });
    ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onConfirm.execute());

    return ui;
  }

  /**
   * Shows a dialog for a text message. Similar to an OK dialog, but designed for bigger texts that
   * need scrolling.
   *
   * @param text The message to display in the dialog body
   * @param title The dialog window title
   * @param inputPrefill The pre-filled text in the input field
   * @param inputPlaceholder The placeholder text for the input field
   * @param onConfirm Callback executed when the confirm button is pressed
   * @param confirmLabel Label for the confirm button (uses default if null)
   * @param cancelLabel Label for the cancel button (uses default if null)
   * @param onCancel Callback executed when the cancel button is pressed
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showInputDialog(
      String text,
      String title,
      String inputPrefill,
      String inputPlaceholder,
      String confirmLabel,
      String cancelLabel,
      Consumer<DialogResponseMessage.Payload> onConfirm,
      IVoidFunction onCancel,
      int... targetEntityIds) {
    return showInputDialog(
        text,
        title,
        inputPrefill,
        inputPlaceholder,
        confirmLabel,
        cancelLabel,
        true,
        onConfirm,
        onCancel,
        targetEntityIds);
  }

  /**
   * Shows a dialog for text input with control over temporary HUD suppression.
   *
   * @param text The message to display in the dialog body
   * @param title The dialog window title
   * @param inputPrefill The pre-filled text in the input field
   * @param inputPlaceholder The placeholder text for the input field
   * @param confirmLabel Label for the confirm button
   * @param cancelLabel Label for the cancel button
   * @param suppressible whether temporary HUD suppression may hide the dialog
   * @param onConfirm Callback executed when the confirm button is pressed
   * @param onCancel Callback executed when the cancel button is pressed
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showInputDialog(
      String text,
      String title,
      String inputPrefill,
      String inputPlaceholder,
      String confirmLabel,
      String cancelLabel,
      boolean suppressible,
      Consumer<DialogResponseMessage.Payload> onConfirm,
      IVoidFunction onCancel,
      int... targetEntityIds) {
    Objects.requireNonNull(onConfirm, "onConfirm callback cannot be null");
    Objects.requireNonNull(onCancel, "onCancel callback cannot be null");
    DialogContext.Builder builder =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.FREE_INPUT)
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.MESSAGE, text)
            .put(DialogContextKeys.QUESTION, text)
            .put(DialogContextKeys.INPUT_PREFILL, inputPrefill)
            .put(DialogContextKeys.INPUT_PLACEHOLDER, inputPlaceholder)
            .put(DialogContextKeys.CONFIRM_LABEL, confirmLabel)
            .put(DialogContextKeys.CANCEL_LABEL, cancelLabel);

    UIComponent ui = show(builder.build(), true, true, suppressible, targetEntityIds);

    // Register callbacks
    ui.registerCallback(
        DialogContextKeys.ON_CONFIRM,
        data -> {
          onConfirm.accept(data);
          UIUtils.closeDialog(ui);
        });
    ui.registerCallback(
        DialogContextKeys.ON_CANCEL,
        data -> {
          onCancel.execute();
          UIUtils.closeDialog(ui);
        });

    return ui;
  }

  /**
   * Sets whether multiple choice dialogs in this process show each option with its letter, starting
   * at A, so an audience can vote for options by letter.
   *
   * @param lettered whether options carry letters
   */
  public static void letterChoiceOptions(boolean lettered) {
    MultipleChoiceDialog.letterOptions = lettered;
  }

  /**
   * Returns the letter of a choice option, as {@link #letterChoiceOptions} shows it.
   *
   * @param index position of the option, starting at zero; the letters cover 26 options
   * @return {@code A} for the first option, {@code B} for the second, and so on
   */
  public static String choiceLetter(int index) {
    return String.valueOf((char) ('A' + index));
  }

  /**
   * Shows a multiple choice dialog with a script-driven question (see {@link DialogScript} for the
   * supported {@code [speaker]} / {@code [speaker clear]} / {@code [p]} markup) and a list of
   * selectable options.
   *
   * <p>The {@code dialog} string is parsed exactly like for {@link #showDialogDialog}: it can
   * contain multiple speaker pages separated by {@code [p]} and {@code [speaker ...]} tags. The
   * selectable options appear once the script has finished playing and the last page's typewriter
   * has fully revealed its text.
   *
   * @param dialog The dialog script (non-blank). May contain {@code [speaker]}/{@code [p]} markup.
   * @param title The dialog window title (may be blank for no title)
   * @param options The list of {@link ChoiceOption}s to choose from
   * @param multipleSelection Whether options toggle and a confirm row submits all checked values
   * @param canCancel Whether to append a cancel option
   * @param onSelected Callback receiving the selected option value as a {@link
   *     DialogResponseMessage.StringValue}, or all checked values as a {@link
   *     DialogResponseMessage.StringList} with multiple selection
   * @param onCancel Callback executed when cancel is pressed (only relevant if canCancel is true)
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showMultipleChoiceDialog(
      String dialog,
      String title,
      List<ChoiceOption> options,
      boolean multipleSelection,
      boolean canCancel,
      Consumer<DialogResponseMessage.Payload> onSelected,
      IVoidFunction onCancel,
      int... targetEntityIds) {
    Objects.requireNonNull(dialog, "dialog string cannot be null");
    if (dialog.isBlank()) {
      throw new IllegalArgumentException("dialog string cannot be blank");
    }
    Objects.requireNonNull(options, "options list cannot be null");
    Objects.requireNonNull(onSelected, "onSelected callback cannot be null");

    DialogContext.Builder builder =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.MULTIPLE_CHOICE)
            .put(DialogContextKeys.TITLE, title)
            .put(DialogContextKeys.DIALOG, dialog)
            .put(DialogContextKeys.OPTIONS, new ChoiceOptions(options))
            .put(DialogContextKeys.MULTIPLE_SELECTION, multipleSelection)
            .put(DialogContextKeys.CAN_CANCEL, canCancel);

    UIComponent ui = show(builder.build(), targetEntityIds);

    ui.registerCallback(
        DialogContextKeys.ON_OPTION_SELECTED,
        data -> {
          onSelected.accept(data);
          UIUtils.closeDialog(ui);
        });

    if (canCancel && onCancel != null) {
      ui.registerCallback(
          DialogContextKeys.ON_CANCEL,
          data -> {
            onCancel.execute();
            UIUtils.closeDialog(ui);
          });
      ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onCancel.execute());
    }
    return ui;
  }

  /**
   * Shows a sequenced speaker dialogue (NPC dialog) from a single script string.
   *
   * <p>The {@code dialog} string is split into pages by the {@code [p]} tag. Each page may begin
   * with an optional {@code [speaker img=<path> name="<displayName>"]} tag that sets the speaker
   * portrait and display name for that page. If a page omits the tag, it inherits the speaker from
   * the previous page (the very first page without a tag has no speaker, in which case its
   * portrait/name column is omitted entirely). If a page includes a speaker tag, unspecified
   * speaker parameters on that tag fall back to a default placeholder image and no name. The
   * special form {@code [speaker clear]} resets the speaker to "no speaker" for this and subsequent
   * pages until another {@code [speaker]} tag is seen. Pages are shown one after another. The user
   * advances by clicking anywhere on the dialog or pressing the configured interact key. While a
   * typewriter reveal is still running, the advance instead skips to the end of the current text.
   * After the last page has been confirmed, {@code onFinished} is invoked and the dialog is closed.
   *
   * @param dialog The non-empty dialog script.
   * @param onFinished Callback executed after the last page has been confirmed.
   * @param targetEntityIds The target entity IDs for which the dialog is displayed.
   * @return The {@link UIComponent} containing the dialog.
   */
  public static UIComponent showDialogDialog(
      String dialog, IVoidFunction onFinished, int... targetEntityIds) {
    return showDialogDialog(dialogDialogContext(dialog).build(), onFinished, targetEntityIds);
  }

  /**
   * Shows a sequenced speaker dialogue, optionally treating the script as a translation key.
   *
   * <p>If {@code isTranslationKey} is true, {@code dialog} is resolved through {@link
   * Localization#text(String)} on the displaying client, so every client shows the script in its
   * own language. Otherwise this behaves like {@link #showDialogDialog(String, IVoidFunction,
   * int...)}.
   *
   * @param dialog The non-empty dialog script, or the translation key of the script.
   * @param isTranslationKey Whether {@code dialog} is a translation key.
   * @param onFinished Callback executed after the last page has been confirmed.
   * @param targetEntityIds The target entity IDs for which the dialog is displayed.
   * @return The {@link UIComponent} containing the dialog.
   */
  public static UIComponent showDialogDialog(
      String dialog, boolean isTranslationKey, IVoidFunction onFinished, int... targetEntityIds) {
    DialogContext.Builder context = dialogDialogContext(dialog);
    if (isTranslationKey) context.put(DialogContextKeys.DIALOG_IS_TRANSLATION_KEY, true);
    return showDialogDialog(context.build(), onFinished, targetEntityIds);
  }

  /**
   * Shows a sequenced speaker dialogue whose {@code {name}} placeholders are replaced with values.
   *
   * <p>Placeholders are replaced on the displaying client after a translation key was resolved, so
   * translated scripts can contain them as well.
   *
   * @param dialog The non-empty dialog script, or the translation key of the script.
   * @param isTranslationKey Whether {@code dialog} is a translation key.
   * @param placeholders Values by placeholder name.
   * @param onFinished Callback executed after the last page has been confirmed.
   * @param targetEntityIds The target entity IDs for which the dialog is displayed.
   * @return The {@link UIComponent} containing the dialog.
   */
  public static UIComponent showDialogDialog(
      String dialog,
      boolean isTranslationKey,
      Map<String, String> placeholders,
      IVoidFunction onFinished,
      int... targetEntityIds) {
    DialogContext.Builder context = dialogDialogContext(dialog);
    if (isTranslationKey) context.put(DialogContextKeys.DIALOG_IS_TRANSLATION_KEY, true);
    context.placeholders(placeholders);
    return showDialogDialog(context.build(), onFinished, targetEntityIds);
  }

  /**
   * Shows a sequenced speaker dialogue with a dynamic speaker image.
   *
   * <p>The image path replaces {@code {path}} in the dialog script after client-side translation.
   * This keeps localized scripts client-specific while allowing the server to provide dynamic
   * speaker portraits.
   *
   * @param dialog The non-empty dialog script.
   * @param speakerImagePath The image path to substitute for {@code {path}} in the translated
   *     script.
   * @param onFinished Callback executed after the last page has been confirmed.
   * @param targetEntityIds The target entity IDs for which the dialog is displayed.
   * @return The {@link UIComponent} containing the dialog.
   */
  public static UIComponent showDialogDialog(
      String dialog, String speakerImagePath, IVoidFunction onFinished, int... targetEntityIds) {
    Objects.requireNonNull(speakerImagePath, "speaker image path cannot be null");
    if (speakerImagePath.isBlank()) {
      throw new IllegalArgumentException("speaker image path cannot be blank");
    }

    return showDialogDialog(
        dialogDialogContext(dialog).put(DialogContextKeys.SPEAKER_IMAGE, speakerImagePath).build(),
        onFinished,
        targetEntityIds);
  }

  /**
   * Creates the context of a sequenced speaker dialogue, so callers can add keys before showing it.
   *
   * @param dialog dialogue script
   * @return context builder for {@link #showDialogDialog(DialogContext, IVoidFunction, int...)}
   */
  public static DialogContext.Builder dialogDialogContext(String dialog) {
    Objects.requireNonNull(dialog, "dialog string cannot be null");
    if (dialog.isBlank()) {
      throw new IllegalArgumentException("dialog string cannot be blank");
    }

    return DialogContext.builder()
        .type(DialogType.DefaultTypes.DIALOG_DIALOG)
        .put(DialogContextKeys.DIALOG, dialog);
  }

  /**
   * Shows a sequenced speaker dialogue from a prepared context.
   *
   * @param context context from {@link #dialogDialogContext(String)}
   * @param onFinished callback when the dialogue is confirmed or closed
   * @param targetEntityIds player entities that see the dialogue
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showDialogDialog(
      DialogContext context, IVoidFunction onFinished, int... targetEntityIds) {
    Objects.requireNonNull(onFinished, "onFinished callback cannot be null");

    UIComponent ui = show(context, targetEntityIds);

    ui.registerCallback(
        DialogContextKeys.ON_CONFIRM,
        data -> {
          onFinished.execute();
          UIUtils.closeDialog(ui);
        });
    ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onFinished.execute());

    return ui;
  }

  /**
   * Shows the local multiplayer client connection dialog.
   *
   * <p>The dialog is not closable by user input. It closes itself after the client connection
   * listener reports a successful connection.
   *
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showClientConnectionDialog() {
    DialogContext ctx =
        DialogContext.builder().type(DialogType.DefaultTypes.CLIENT_CONNECTION).build();
    return show(ctx, false, false);
  }

  /**
   * Shows a node canvas dialog.
   *
   * <p>Convenience shortcut that delegates to {@link CanvasDefinition#open(int, int...)}.
   *
   * @param definition The canvas to show
   * @param heroId The entity id of the hero that opened the canvas
   * @param targetEntityIds The target entity IDs for which the dialog is displayed
   * @return The {@link UIComponent} containing the dialog
   */
  public static UIComponent showCanvas(
      CanvasDefinition definition, int heroId, int... targetEntityIds) {
    return definition.open(heroId, targetEntityIds);
  }

  /**
   * Translates the texts of a dialog context into the current language: the message, the dialog
   * script, the image, the option labels, the confirm label, and the title.
   *
   * @param context dialog context with texts or translation keys
   * @return the context with translated texts
   */
  public static DialogContext localized(DialogContext context) {
    DialogContext translated = resolveDialogTranslationKey(context);
    translated = translateText(DialogContextKeys.MESSAGE, translated);
    translated = translateText(DialogContextKeys.DIALOG, translated);
    translated = translateText(DialogContextKeys.IMAGE, translated);
    translated = translateText(DialogContextKeys.OPTIONS, translated);
    translated = translateText(DialogContextKeys.CONFIRM_LABEL, translated);
    return translateText(DialogContextKeys.TITLE, translated);
  }

  /* Replaces a dialog script translation key by the script in the current language. */
  private static DialogContext resolveDialogTranslationKey(DialogContext context) {
    boolean isTranslationKey =
        context.find(DialogContextKeys.DIALOG_IS_TRANSLATION_KEY, Boolean.class).orElse(false);
    if (!isTranslationKey) return context;
    String key = context.require(DialogContextKeys.DIALOG, String.class);
    return new DialogContext.Builder(context)
        .put(DialogContextKeys.DIALOG, Localization.getInstance().text(key.trim()))
        .put(DialogContextKeys.DIALOG_IS_TRANSLATION_KEY, null)
        .build();
  }

  private static DialogContext translateText(String type, DialogContext context) {
    Object value = context.attributes().get(type);
    if (value instanceof String text && Translator.hasKey(text)) {
      return new DialogContext.Builder(context)
          .put(type, Localization.getInstance().getCurrentTranslator().translate(text))
          .build();
    }
    if (value instanceof String[] texts) {
      String[] translatedTexts =
          Arrays.stream(texts)
              .map(text ->
                  Translator.hasKey(text)
                      ? Localization.getInstance().getCurrentTranslator().translate(text)
                      : text)
              .toArray(String[]::new);
      return new DialogContext.Builder(context).put(type, translatedTexts).build();
    }
    if (value instanceof ChoiceOptions options) {
      ChoiceOptions translatedOptions =
          new ChoiceOptions(
              options.values().stream()
                  .map(option ->
                      Translator.hasKey(option.label())
                          ? ChoiceOption.of(
                              Localization.getInstance()
                                  .getCurrentTranslator()
                                  .translate(option.label()),
                              option.value())
                          : option)
                  .toList());
      return new DialogContext.Builder(context).put(type, translatedOptions).build();
    }
    return context;
  }
}
