package feature.hud.dialogs;

import feature.canvas.CanvasSharing;

/**
 * Interface representing a dialog type identifier used by {@link DialogFactory}.
 *
 * <p>Dialog types are used to register and look up dialog creator functions in the factory. Custom
 * dialog types can be created by implementing this interface.
 *
 * @see DialogFactory#register(DialogType, java.util.function.Function)
 * @see DialogContext
 */
public interface DialogType {

  /**
   * Returns the unique string identifier for this dialog type.
   *
   * @return The type identifier string
   */
  String type();

  /**
   * Returns what a canvas in a dialog of this type shares between the players who have it open. The
   * server and the clients read it alike: the server takes edits only for a dialog whose canvas
   * shares. A canvas dialog of the engine says it in its layout instead, see {@link
   * feature.canvas.CanvasOptions#sharing(CanvasSharing)}.
   *
   * @return what the canvas shares; {@link CanvasSharing#NONE} unless the type declares otherwise
   */
  default CanvasSharing canvasSharing() {
    return CanvasSharing.NONE;
  }

  /**
   * Returns whether the players at a canvas in a dialog of this type see each other's mouse
   * cursors. It takes effect only if the canvas shares, see {@link #canvasSharing()}. A canvas
   * dialog of the engine says it in its layout instead, see {@link
   * feature.canvas.CanvasOptions#cursors(boolean)}.
   *
   * @return true if the cursors are shown; false unless the type declares otherwise
   */
  default boolean canvasCursors() {
    return false;
  }

  /**
   * Enumeration of built-in dialog types provided by the framework.
   *
   * <p>These types are automatically registered with {@link DialogFactory} at startup.
   */
  enum DefaultTypes implements DialogType {
    /** Simple dialog with a message and single OK button. */
    OK("OK"),

    /** Confirmation dialog with Yes and No buttons. */
    YES_NO("YES_NO"),

    /** Customizable text dialog with configurable buttons. */
    TEXT("TEXT"),

    /** Dialog for displaying images. */
    IMAGE("IMAGE"),

    /** Dialog with a free-form text input field. */
    FREE_INPUT("FREE_INPUT"),

    /** Single inventory display dialog. */
    INVENTORY("INVENTORY"),

    /** Dual inventory display for item transfers. */
    DUAL_INVENTORY("DUAL_INVENTORY"),

    /** Numeric keypad input dialog. */
    KEYPAD("KEYPAD"),

    /** Text keypad input dialog. */
    TEXT_KEYPAD("TEXT_KEYPAD"),

    /** Phone with a dial pad. */
    PHONE("PHONE"),

    /** Pause menu dialog. */
    PAUSE_MENU("PAUSE_MENU"),

    /** Non-blocking achievement unlock popup. */
    ACHIEVEMENT_POPUP("ACHIEVEMENT_POPUP"),

    /** Multiple choice selection dialog. */
    MULTIPLE_CHOICE("MULTIPLE_CHOICE"),

    /** Sequenced speaker dialogue (NPC talks). */
    DIALOG_DIALOG("DIALOG_DIALOG"),

    /** The room's controls as a sequenced dialogue; the controls action closes them as well. */
    CONTROLS("CONTROLS"),

    /** Jigsaw-style puzzle dialog. */
    PUZZLE("PUZZLE"),

    /** Reusable node canvas with pan, zoom and arbitrary nodes. */
    CANVAS("CANVAS"),

    /** Local multiplayer client connection dialog. */
    CLIENT_CONNECTION("CLIENT_CONNECTION"),

    /** Combination lock with digit wheels. */
    COMBINATION_LOCK("COMBINATION_LOCK"),

    /** Card reader through which a card is swiped at the right pace. */
    CARD_READER("CARD_READER"),

    /** Board on which terms are sorted into labelled bins. */
    SORTING("SORTING") {
      @Override
      public CanvasSharing canvasSharing() {
        return CanvasSharing.PROPS;
      }
    },

    /** Cable puzzle: loose cables are plugged into their sockets. */
    CABLES("CABLES") {
      @Override
      public CanvasSharing canvasSharing() {
        return CanvasSharing.PROPS;
      }
    },

    /** Text pages on a black screen that fade in and out, e.g. an intro. */
    TEXT_CUTSCENE("TEXT_CUTSCENE"),

    /** Minigame searching a trash can for a hidden item. */
    TRASHCAN("TRASHCAN");

    private final String type;

    DefaultTypes(String type) {
      this.type = type;
    }

    @Override
    public String type() {
      return type;
    }
  }
}
