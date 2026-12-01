package feature.hud.dialogs;

/**
 * A utility class that defines a set of constant keys used for dialog context management.
 *
 * <p>These keys are used to store and retrieve values in a context map for dialog-related
 * operations.
 *
 * @see DialogContext
 */
public class DialogContextKeys {

  /** The key for the dialog title content. */
  public static final String TITLE = "title";

  /** The key for the secondary title content. */
  public static final String SECONDARY_TITLE = "secondaryTitle";

  /** The key for the dialog message content. */
  public static final String MESSAGE = "message";

  /** The key for the owner entity ID (the entity holding the UIComponent). */
  public static final String OWNER_ENTITY = "ownerEntity";

  /** Blocks the targeted players' gameplay input while keeping the world simulation running. */
  public static final String BLOCKS_GAMEPLAY_INPUT = "blocksGameplayInput";

  /** Marks an explicit pause screen for active play time, independently of simulation freezing. */
  public static final String PAUSES_PLAY_CLOCK = "pausesPlayClock";

  /**
   * Names the puzzle whose shared state the dialog shows, see {@link DialogState}. Without it the
   * dialog type and {@link #ENTITY} name the puzzle.
   */
  public static final String STATE = "state";

  /** The key for the associated entity in the dialog context. */
  public static final String ENTITY = "entity";

  /** The key for a secondary entity in the dialog context. */
  public static final String SECONDARY_ENTITY = "secondaryEntity";

  /** The key for the dialog question content. */
  public static final String QUESTION = "question";

  /** The key for the label of the confirm button. */
  public static final String CONFIRM_LABEL = "confirmLabel";

  /** The key for the label of the cancel button. */
  public static final String CANCEL_LABEL = "cancelLabel";

  /** The key for the callback function to execute on confirmation. */
  public static final String ON_CONFIRM = "onConfirm";

  /** The key for the callback function to execute on a "Yes" response. */
  public static final String ON_YES = "onYes";

  /** The key for the callback function to execute on a "No" response. */
  public static final String ON_NO = "onNo";

  /** The key for the callback function to execute on cancellation. */
  public static final String ON_CANCEL = "onCancel";

  /** The key for the callback function to execute on closure of the dialog. */
  public static final String ON_CLOSE = "onClose";

  /** The key for the callback function to execute on a "Resume" response. */
  public static final String ON_RESUME = "onResume";

  /** The key for the callback function to execute on a "Quit" response. */
  public static final String ON_QUIT = "onQuit";

  /** The key for the placeholder text in an input field. */
  public static final String INPUT_PLACEHOLDER = "inputPlaceholder";

  /** The key for the pre-filled text in an input field. */
  public static final String INPUT_PREFILL = "inputPrefill";

  /**
   * The key for specifying additional buttons in the dialog.
   *
   * <p>Use this key to provide an array of strings representing additional button labels to be
   * included in the dialog interface.
   *
   * <p>For callbacks, register functions with "on" as a prefix followed by the button label. For
   * example, for a button labeled "Retry", register a callback with the key "onRetry
   */
  public static final String ADDITIONAL_BUTTONS = "additionalButtons";

  /** The key for the image content in the dialog. */
  public static final String IMAGE = "image";

  /** The key for the image transition speed in the dialog. */
  public static final String IMAGE_TRANSITION_SPEED = "imageTransitionSpeed";

  /** The key for the description text shown below the main message. */
  public static final String DESCRIPTION = "description";

  /**
   * The key for the list of selectable options ({@link ChoiceOptions}) in a multiple choice dialog.
   */
  public static final String OPTIONS = "options";

  /** The key for whether a cancel option should be appended (Boolean). */
  public static final String CAN_CANCEL = "canCancel";

  /** The key for whether a multiple choice dialog lets players toggle several options (Boolean). */
  public static final String MULTIPLE_SELECTION = "multipleSelection";

  /** The key for the callback function to execute when an option is selected. */
  public static final String ON_OPTION_SELECTED = "onOptionSelected";

  /** The key for the dialog script (String) used by {@link DialogDialog}. */
  public static final String DIALOG = "dialog";

  /**
   * Values substituted for {@code {name}} placeholders in a (translated) dialog script, as a {@code
   * String[]} of alternating names and values.
   */
  public static final String PLACEHOLDERS = "placeholders";

  /** The image path substituted for {@code {path}} in a translated dialog script. */
  public static final String SPEAKER_IMAGE = "speakerImage";

  /**
   * The key for whether the {@link #DIALOG} script is a translation key (Boolean).
   *
   * <p>If true, the displaying client resolves the script through {@link
   * engine.language.Localization#text(String)} in its current language.
   */
  public static final String DIALOG_IS_TRANSLATION_KEY = "dialogIsTranslationKey";

  /** The key for the puzzle complete callback */
  public static final String ON_COMPLETE = "onComplete";

  private DialogContextKeys() {}
}
