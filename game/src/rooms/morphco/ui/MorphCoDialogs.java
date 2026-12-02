package rooms.morphco.ui;

import com.badlogic.gdx.scenes.scene2d.Group;
import engine.input.CoreActions;
import engine.input.UiActions;
import engine.network.codec.Attributes;
import feature.canvas.CanvasSharing;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogInput;
import feature.hud.dialogs.DialogType;
import feature.interaction.cardreader.CardSwipe;
import feature.interaction.phone.Dialer;
import java.util.List;
import java.util.function.Function;

/**
 * Custom dialogs of the Morph & Co. room.
 *
 * <p>Every dialog is registered on the server and on each client. The server opens it with {@link
 * DialogFactory#show(DialogContext, int...)}, the client renders it and sends the players' answers
 * back through the callback {@link #SUBMIT}. The fuse box is the engine's cable dialog in the look
 * of the room.
 */
public enum MorphCoDialogs implements DialogType {
  /** Word classes for the crates next to the inflection machine. */
  WORD_CLASSES("morphCoWordClasses", WordClassUI::build, CanvasSharing.PROPS),
  /** Digging through the waste paper basket in F-04 for the defect report. */
  TRASH("morphCoTrash", TrashUI::build, CanvasSharing.PROPS),
  /** Digging through the pile of odds and ends in A-12 for the circumfix parts. */
  PILE("morphCoPile", PileUI::build, CanvasSharing.PROPS),
  /** Close-up of the affix sorter A-12 with display, hatch lock, hatch and lever. */
  AFFIX_SORTER("morphCoAffixSorter", AffixSorterUI::build),
  /** Cutting words and sorting their affixes in A-12. */
  AFFIXES("morphCoAffixes", AffixUI::build, CanvasSharing.PROPS),
  /** Pushing the freed affixes into the input shafts of A-12. */
  SHAFTS("morphCoShafts", ShaftUI::build, CanvasSharing.PROPS),
  /** The circumfix assembly station. */
  STATION("morphCoStation", StationUI::build, CanvasSharing.PROPS),
  /** Close-up of the console in the control room; the payload is the name of a button. */
  CONSOLE("morphCoConsole", AlarmConsoleUI::build),
  /** The production control system in the control room. */
  COMPUTER("morphCoComputer", ComputerUI::build),
  /** The book of hamster jokes on the shelf of A-12. */
  HAMSTER_BOOK("morphCoHamsterBook", HamsterBookUI::build),
  /** Handbook and morpheme classification. */
  DOCUMENT("morphCoDocument", DocumentUI::build);

  /** Callback key for an answer; the payload is a string value. */
  public static final String SUBMIT = "morphCoSubmit";

  /**
   * Callback key for pulling the A-12 lever all the way down; the payload is the pull's duration in
   * ms.
   */
  public static final String LEVER_PULL = "morphCoLeverPull";

  /**
   * Callback key for an A-12 lever pull let go before the bottom; the payload is the pull's
   * duration in ms.
   */
  public static final String LEVER_INCOMPLETE = "morphCoLeverIncomplete";

  /** Context key: name of the document, see {@link DocumentUI}. */
  public static final String DOCUMENT_ID = "morphCoDocumentId";

  /** Document: handbook of the inflection machine FL3-10-9001. */
  public static final String HANDBOOK = "handbook";

  /** Document: "Morphemtypen und wo sie zu finden sind", part 1 (free morphemes). */
  public static final String MORPH_1 = "morph1";

  /** Document: "Morphemtypen und wo sie zu finden sind", part 2 (bound morphemes). */
  public static final String MORPH_2 = "morph2";

  /**
   * Document: the complete edition of "Morphemtypen", bound from both parts once a player has taken
   * the second one.
   */
  public static final String HANDOUT = "handout";

  /** Document: the manual and both parts of "Morphemtypen" bound into one book. */
  public static final String COLLECTED = "collected";

  /** Context key: number of the joke the hamster book falls open at. */
  public static final String JOKE = "morphCoJoke";

  /** Number of jokes in the hamster book. */
  public static final int HAMSTER_JOKES = 100;

  /** Context key: whether the defect report in the waste paper basket of F-04 has been found. */
  public static final String COMPLAINT_FOUND = "morphCoComplaintFound";

  /** Context key: the number of the mailbox while it holds the unheard message. */
  public static final String MESSAGE_WAITING = "morphCoMessageWaiting";

  /**
   * Name of the shared state with the status of the plant, see {@link
   * feature.hud.dialogs.DialogContextKeys#STATE}. The computer and the close-up of A-12 show it;
   * the server keeps it current while one of them is open.
   */
  public static final String PLANT = "morphCoPlant";

  /** Plant status: whether F-04 has been repaired. */
  public static final Attributes.Key<Boolean> F04_OK = flag("morphCoF04Ok");

  /** Plant status: whether the fuse box powers the door to the corridor. */
  public static final Attributes.Key<Boolean> POWER_OK = flag("morphCoPowerOk");

  /** Plant status: whether the hatch lock of A-12 is open. */
  public static final Attributes.Key<Boolean> HATCH_OK = flag("morphCoHatchOk");

  /** Plant status: whether the affixes of A-12 have been cut and sorted. */
  public static final Attributes.Key<Boolean> AFFIXES_OK = flag("morphCoAffixesOk");

  /** Plant status: whether the affixes lie in the input shafts of A-12. */
  public static final Attributes.Key<Boolean> SHAFTS_OK = flag("morphCoShaftsOk");

  /**
   * Plant status: whether the affixes lie in the shafts of A-12 but its circumfixes are missing;
   * also true while the magazine waits, so {@link #A12_MAGAZINE} is checked first.
   */
  public static final Attributes.Key<Boolean> A12_EMPTY = flag("morphCoA12Empty");

  /**
   * Plant status: whether the shafts of A-12 are filled and the circumfixes assembled, but the
   * magazine is not in A-12 yet.
   */
  public static final Attributes.Key<Boolean> A12_MAGAZINE = flag("morphCoA12Magazine");

  /** Plant status: whether A-12 has been repaired. */
  public static final Attributes.Key<Boolean> A12_OK = flag("morphCoA12Ok");

  /**
   * Plant status: whether a player has answered the security question and the production restarts;
   * every open computer shows the restart until the server starts the ending.
   */
  public static final Attributes.Key<Boolean> RESTARTING = flag("morphCoRestarting");

  /** Context key: part of A-12 that was used in the world; the close-up highlights it. */
  public static final String A12_PART = "morphCoA12Part";

  /** Part of A-12: the keypad of the hatch lock, see {@link A12Answer}. */
  public static final String A12_LOCK = "lock";

  /** Part of A-12: the maintenance hatch, see {@link A12Answer}. */
  public static final String A12_HATCH = "hatch";

  /** Part of A-12: the lever, see {@link #LEVER_PULL}. */
  public static final String A12_LEVER = "lever";

  /** The computer shows the restart this long before the server starts the ending. */
  public static final long RESTART_MILLIS = 6500;

  /** Shared state of the station: names of the fragments that the connected players carry. */
  public static final Attributes.Key<List<String>> FRAGMENTS =
      Attributes.Key.strings("morphCoFragments");

  /** Shared state of the station: names of the circumfixes assembled so far. */
  public static final Attributes.Key<List<String>> ASSEMBLED =
      Attributes.Key.strings("morphCoAssembled");

  /**
   * Context key: the color of the jack of every socket in the fuse box, from top to bottom. The
   * jacks show which cable belongs where.
   */
  public static final String FUSE_BOX_JACKS = "morphCoFuseBoxJacks";

  /**
   * Context key: seed of the random places and turns the pieces of a heap start with, the same for
   * every player at the heap.
   */
  public static final String HEAP_SEED = "morphCoHeapSeed";

  /** Feedback key: the text a close-up shows as the server's answer, as a text key. */
  public static final Attributes.Key<String> FEEDBACK_TEXT =
      Attributes.Key.of("morphCoFeedbackText", String.class);

  /**
   * Feedback key: whether the answer is good news. For the console the alarm is off, for the pile
   * the part went into the inventory.
   */
  public static final Attributes.Key<Boolean> FEEDBACK_GOOD =
      Attributes.Key.of("morphCoFeedbackGood", Boolean.class);

  /**
   * Shared state of the pile in A-12: the places that show a circumfix part, bit {@code i} for the
   * part {@code i} of {@link rooms.morphco.puzzles.CircumfixPuzzle#PILE}.
   */
  public static final Attributes.Key<Integer> PILE_SLOTS =
      Attributes.Key.of("morphCoPileSlots", Integer.class);

  /**
   * Shared state of the waste paper basket in F-04: whether a player unfolded the defect report.
   */
  public static final Attributes.Key<Boolean> REPORT_UNFOLDED =
      Attributes.Key.of("morphCoReportUnfolded", Boolean.class);

  /**
   * Shared state of a puzzle the players solve together: the answer the server checked last and
   * found wrong, as it came in with {@link #SUBMIT}.
   */
  public static final Attributes.Key<String> CHECKED =
      Attributes.Key.of("morphCoChecked", String.class);

  /** Shared state of the console: whether the alarm is off. */
  public static final Attributes.Key<Boolean> ALARM_OFF = flag("morphCoAlarmOff");

  private final String type;
  private final Function<DialogContext, Group> builder;
  // What the canvas of the dialog shares; the dialogs place their nodes themselves.
  private final CanvasSharing sharing;

  private static Attributes.Key<Boolean> flag(String name) {
    return Attributes.Key.of(name, Boolean.class);
  }

  MorphCoDialogs(String type, Function<DialogContext, Group> builder) {
    this(type, builder, CanvasSharing.NONE);
  }

  MorphCoDialogs(String type, Function<DialogContext, Group> builder, CanvasSharing sharing) {
    this.type = type;
    this.builder = builder;
    this.sharing = sharing;
  }

  @Override
  public String type() {
    return type;
  }

  @Override
  public CanvasSharing canvasSharing() {
    return sharing;
  }

  // The players see each other's cursors at every canvas of the room that shares.
  @Override
  public boolean canvasCursors() {
    return true;
  }

  /**
   * Registers all dialogs, the page turning of the books, the help key of the close-ups, closing
   * shown images with the interact action and the room's look of the engine's card reader at the
   * entrance, of the cable dialog and of the phone in the control room; safe to call several times.
   */
  public static void register() {
    for (MorphCoDialogs dialog : values()) {
      DialogFactory.register(dialog, dialog.builder);
    }
    DialogInput.register(HAMSTER_BOOK, BookUI.INPUT);
    DialogInput.register(DOCUMENT, BookUI.INPUT);
    DialogInput.register(CONSOLE, AlarmConsoleUI.INPUT.takes(MorphCoConsoleUI.HELP));
    DialogInput.register(TRASH, HeapUI.INPUT.takes(MorphCoConsoleUI.HELP));
    DialogInput.register(PILE, HeapUI.INPUT.takes(MorphCoConsoleUI.HELP));
    DialogInput.register(DialogType.DefaultTypes.PHONE, Dialer.INPUT.takes(MorphCoConsoleUI.HELP));
    DialogInput.register(
        DialogType.DefaultTypes.IMAGE, UiActions.IMAGE.closedBy(CoreActions.INTERACT));
    for (DialogType type :
        List.of(WORD_CLASSES, AFFIXES, SHAFTS, STATION, DialogType.DefaultTypes.CABLES))
      DialogInput.register(type, UiActions.DIALOG.takes(MorphCoConsoleUI.HELP));
    DialogInput.register(
        DialogType.DefaultTypes.CARD_READER, CardSwipe.INPUT.takes(MorphCoConsoleUI.HELP));
    DialogFactory.register(DialogType.DefaultTypes.CARD_READER, CardReaderUI::build);
    DialogFactory.register(DialogType.DefaultTypes.CABLES, FuseBoxUI::build);
    DialogFactory.register(DialogType.DefaultTypes.PHONE, PhoneUI::build);
  }

  /**
   * An answer of the A-12 close-up: the part that was used and what was done with it.
   *
   * @param part {@link MorphCoDialogs#A12_LOCK} or {@link MorphCoDialogs#A12_HATCH}
   * @param value the typed digits or empty for the hatch
   */
  public record A12Answer(String part, String value) {

    /**
     * Encodes an answer for {@link MorphCoDialogs#SUBMIT}.
     *
     * @param part part of A-12
     * @param value what was done with it
     * @return the encoded answer
     */
    public static String encode(String part, String value) {
      return part + ":" + value;
    }

    /**
     * Splits an encoded answer.
     *
     * @param answer answer from {@link #encode(String, String)}
     * @return part and value; without a value the value is empty
     */
    public static A12Answer parse(String answer) {
      String[] parts = answer.split(":", 2);
      return new A12Answer(parts[0], parts.length == 2 ? parts[1] : "");
    }
  }
}
