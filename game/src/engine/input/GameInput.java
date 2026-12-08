package engine.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import engine.game.WindowEventManager;
import engine.utils.CursorUtil;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry point of the input system.
 *
 * <p>{@link #install()} puts the resolver in front of the UI before the first screen appears. It
 * then runs for the whole process; screens only change the UI it forwards to. Game code reads
 * actions here and registers {@link InputContext}s.
 */
public final class GameInput {
  private static final Path BINDING_FILE = Path.of("input_bindings.json");

  private static BindingTable bindings;
  private static InputResolver resolver;
  private static InputContext textContext;
  private static Stage stage;
  private static boolean windowFocused;

  static {
    reset();
  }

  private GameInput() {}

  /** Starts over with default bindings and an empty stack, for a new process or a test. */
  public static void reset() {
    bindings = new BindingTable();
    for (ContextSpec spec :
        List.of(
            CoreActions.GAMEPLAY,
            CoreActions.SYSTEM,
            CoreActions.SERVER_LOCK,
            CoreActions.TEXT,
            UiActions.DIALOG,
            UiActions.CONFIRM_DIALOG,
            UiActions.PAUSE,
            UiActions.INVENTORY,
            UiActions.QUESTLOG)) {
      bindings.register(spec);
    }
    resolver = new InputResolver(bindings);
    resolver.repeating(UiActions.NAV_UP);
    resolver.repeating(UiActions.NAV_DOWN);
    resolver.repeating(UiActions.NAV_LEFT);
    resolver.repeating(UiActions.NAV_RIGHT);
    resolver.activate(new InputContext(CoreActions.SYSTEM));
    textContext =
        new InputContext(CoreActions.TEXT)
            .onPress(UiActions.FOCUS_NEXT, () -> leaveTextField(1))
            .onPress(UiActions.FOCUS_PREVIOUS, () -> leaveTextField(-1));
    stage = null;
    windowFocused = true;
    PadInput.reset();
    PadCursor.reset();
  }

  /** Connects the input system to the window. Call once, before the first screen appears. */
  public static void install() {
    bindings.load(BINDING_FILE);
    resolver.pointer(0, Gdx.input.getX(), Gdx.input.getY());
    Gdx.input.setInputProcessor(new WindowInput());
    WindowEventManager.registerFocusChangeListener(GameInput::windowFocused);
  }

  /** Cancels held input because the application pauses. */
  public static void applicationPaused() {
    resolver.cancelAll();
    PadCursor.cancelKept();
    if (stage != null) stage.cancelTouchFocus();
  }

  private static void windowFocused(boolean focused) {
    windowFocused = focused;
    if (!focused) applicationPaused();
  }

  /**
   * Sets the UI of the current screen.
   *
   * @param newStage the stage that receives events
   */
  public static void stage(Stage newStage) {
    stage = newStage;
    resolver.stage(newStage == null ? null : new StageInput(newStage));
    // A capture belongs to the UI that started it and must not outlive its screen.
    resolver.capture(null);
  }

  /**
   * Starts the next frame. Runs once per rendered frame, on every screen.
   *
   * @param delta seconds since the last frame
   */
  public static void update(float delta) {
    syncTextContext();
    if (windowFocused) PadInput.poll(resolver, delta);
    resolver.advance(delta);
    PadCursor.update(resolver, stage);
    if (stage != null) CursorUtil.update(stage);
  }

  /**
   * Scrolls the pane under the cursor, or else the pane with the scroll focus, so that navigation
   * actions also serve views without a selection. The scroll focus stays where it was.
   *
   * @param amount wheel notches, positive scrolls down
   */
  public static void scroll(int amount) {
    if (stage == null) return;
    Vector2 at = stage.screenToStageCoordinates(new Vector2(pointer().x(), pointer().y()));
    Actor hit = stage.hit(at.x, at.y, true);
    ScrollPane pane = hit == null ? null : hit.firstAscendant(ScrollPane.class);
    Actor focus = stage.getScrollFocus();
    if (pane == null && focus instanceof ScrollPane focused) pane = focused;
    if (pane == null) return;
    stage.setScrollFocus(pane);
    stage.scrolled(0, amount);
    stage.setScrollFocus(focus);
  }

  private static void syncTextContext() {
    boolean textFocused = stage != null && stage.getKeyboardFocus() instanceof TextField;
    active(textContext, textFocused);
  }

  private static void leaveTextField(int step) {
    if (stage != null && stage.getKeyboardFocus() instanceof TextField field) {
      KeyboardFocus.leave(field, step);
    }
  }

  // Clears the text focus when a press lands outside the focused field.
  static void clearTextFocusOutside(int screenX, int screenY) {
    if (stage == null || !(stage.getKeyboardFocus() instanceof TextField field)) return;
    Vector2 position = stage.screenToStageCoordinates(new Vector2(screenX, screenY));
    Actor hit = stage.hit(position.x, position.y, true);
    if (hit == null || !hit.isDescendantOf(field)) stage.setKeyboardFocus(null);
  }

  /**
   * Draws what the input system shows itself, after the UI.
   *
   * @param targetStage the stage of the current screen
   */
  public static void draw(Stage targetStage) {
    PadCursor.draw(targetStage.getBatch(), targetStage);
  }

  /**
   * Gets the resolver, for code that drives or inspects it directly.
   *
   * @return the resolver of this process
   */
  public static InputResolver resolver() {
    return resolver;
  }

  /**
   * Activates a context.
   *
   * @param context the context
   * @see InputResolver#activate(InputContext)
   */
  public static void activate(InputContext context) {
    resolver.activate(context);
  }

  /**
   * Deactivates a context.
   *
   * @param context the context
   * @see InputResolver#deactivate(InputContext)
   */
  public static void deactivate(InputContext context) {
    resolver.deactivate(context);
  }

  /**
   * Activates or deactivates a context.
   *
   * @param context the context
   * @param active true if the context should be active
   */
  public static void active(InputContext context, boolean active) {
    if (active) activate(context);
    else deactivate(context);
  }

  /**
   * Checks whether an action is held.
   *
   * @param action the action
   * @return true while it is held
   */
  public static boolean pressed(ActionId action) {
    return resolver.pressed(action);
  }

  /**
   * Checks whether a press of an action reached this frame.
   *
   * @param action the action
   * @return true in the frame of the press
   */
  public static boolean justPressed(ActionId action) {
    return resolver.justPressed(action);
  }

  /**
   * Checks whether the last press of an action came from a mouse button.
   *
   * @param action the action
   * @return true if a mouse button pressed it
   */
  public static boolean pressedByMouse(ActionId action) {
    return resolver.pressedByMouse(action);
  }

  /**
   * Checks whether a release of an action reached this frame.
   *
   * @param action the action
   * @return true in the frame of the release
   */
  public static boolean justReleased(ActionId action) {
    return resolver.justReleased(action);
  }

  /**
   * Reads a one-dimensional axis action.
   *
   * @param action the action
   * @return the movement collected for this frame
   */
  public static float axis(ActionId action) {
    return resolver.axis(action);
  }

  /**
   * Reads a vector action.
   *
   * @param action the action
   * @return the current vector, of length at most 1
   */
  public static engine.utils.Vector2 vector(ActionId action) {
    return resolver.vector(action);
  }

  /**
   * Gets the primary pointer: the mouse or the pad cursor.
   *
   * @return its position in screen coordinates
   */
  public static engine.utils.Vector2 pointer() {
    return resolver.pointer(0);
  }

  /**
   * Checks whether Control is held on either side, for widgets with modifier clicks.
   *
   * @return true if it is held; on macOS, Command counts as Control
   */
  public static boolean ctrl() {
    return resolver.modifierHeld(Input.Keys.CONTROL_LEFT);
  }

  /**
   * Checks whether Shift is held on either side, for widgets with modifier clicks.
   *
   * @return true if it is held
   */
  public static boolean shift() {
    return resolver.modifierHeld(Input.Keys.SHIFT_LEFT);
  }

  /**
   * Checks whether the primary pointer is down, whatever the context stack does with it.
   *
   * @return true while a mouse button or the pad's click is held
   */
  public static boolean pointerDown() {
    return resolver.anyButtonHeld() || pressed(UiActions.CLICK);
  }

  /**
   * Checks whether a blocking context lies above a context.
   *
   * @param context the context
   * @return true if input cannot reach the context
   */
  public static boolean covered(InputContext context) {
    return resolver.covered(context);
  }

  /**
   * Marks the current press as the start of a drag. Widgets call this from {@code touchDown} on
   * something draggable. The stage then gets a drag event right after the press, so the drag shows
   * at once instead of with the first movement. The pad's click also stays down after the button
   * comes up and drops on its next press, so the player need not hold the button.
   */
  public static void startDrag() {
    PadCursor.startDrag();
  }

  /**
   * Checks whether a dialog or another modal UI takes the input.
   *
   * @return true while a context of the UI layer is active
   */
  public static boolean uiOpen() {
    return resolver.contexts().stream().anyMatch(c -> c.spec().layer() == ContextLayer.UI);
  }

  /**
   * Describes the input state for the debug HUD.
   *
   * @return the context stack from top to bottom with its blocking flags, the owners of held input
   *     and the held actions
   */
  public static List<String> describe() {
    List<String> lines = new ArrayList<>();
    lines.add("Input contexts:");
    List<InputContext> contexts = new ArrayList<>(resolver.contexts());
    Collections.reverse(contexts);
    for (InputContext context : contexts) {
      lines.add(" " + context + (context.spec().blocksBelow() ? " (blocks)" : ""));
    }
    lines.add("Held input:");
    resolver.describePresses().forEach(line -> lines.add(" " + line));
    lines.add("Active actions:");
    resolver.heldActions().forEach(action -> lines.add(" " + action));
    return lines;
  }

  /**
   * Gets the device the player used last.
   *
   * @return the last device
   */
  public static InputDevice device() {
    return resolver.device();
  }

  /**
   * Gets the name of the connected controller.
   *
   * @return the name the controller reports, or an empty string without one
   */
  public static String padName() {
    return PadInput.name();
  }

  /**
   * Gets the current bindings of an action on all devices.
   *
   * @param action the action
   * @return the player's override if present, otherwise the defaults
   */
  public static List<Binding> bindings(ActionId action) {
    return bindings.bindings(action);
  }

  /**
   * Counts the changes of the player's bindings, so that views of bindings know when to refresh.
   *
   * @return a number that grows with every change
   */
  public static int bindingsVersion() {
    return bindings.version();
  }

  /**
   * Gets the bindings shown for an action on the device the player used last.
   *
   * @param action the action
   * @return the bindings of that device, or else all bindings of the action
   */
  public static List<Binding> displayBindings(ActionId action) {
    List<Binding> all = bindings.bindings(action);
    boolean pad = device() == InputDevice.PAD;
    List<Binding> ofDevice = all.stream().filter(binding -> binding.isPad() == pad).toList();
    return ofDevice.isEmpty() ? all : ofDevice;
  }

  /**
   * Names the current binding of an action for the player.
   *
   * @param action the action
   * @return the label of its first binding on the active device, or a dash if it is unbound
   */
  public static String label(ActionId action) {
    return displayBindings(action).stream().findFirst().map(KeyNames::label).orElse("-");
  }

  /**
   * The UI as the resolver sees it. A modal {@link Window} with the keyboard focus claims every
   * key. Dialogs with an input context take their keys there, so such a claim is no reaction of a
   * widget and the action must still happen. Windows outside the context stack, as in the main
   * menu, keep their claim. A text field that traverses with Tab leaves Tab to the actions, which
   * move the focus beyond the text fields as well, see {@link KeyboardFocus#leave}.
   */
  private static final class StageInput extends InputMultiplexer {
    private final Stage target;

    private StageInput(Stage target) {
      super(target);
      this.target = target;
    }

    @Override
    public boolean keyDown(int keycode) {
      if (keycode == Input.Keys.TAB && tabLeavesField()) return false;
      boolean handled = super.keyDown(keycode);
      boolean claimedByWindow =
          target.getKeyboardFocus() instanceof Window window && window.isModal();
      return handled && !(claimedByWindow && uiOpen());
    }

    @Override
    public boolean keyTyped(char character) {
      return !(character == '\t' && tabLeavesField()) && super.keyTyped(character);
    }

    private boolean tabLeavesField() {
      return target.getKeyboardFocus() instanceof TextField field && field.getFocusTraversal();
    }
  }

  /** Forwards window events, keeping the text context up to date before each press is routed. */
  private static final class WindowInput extends InputMultiplexer {
    private WindowInput() {
      super(resolver);
    }

    @Override
    public boolean keyDown(int keycode) {
      syncTextContext();
      boolean editing = resolver.contexts().contains(textContext);
      boolean handled = resolver.keyDown(keycode);
      // The widget keeps Escape; without own handling it cancels the input by losing the focus.
      if (editing && keycode == Input.Keys.ESCAPE && stage != null) {
        stage.setKeyboardFocus(null);
      }
      return handled;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
      clearTextFocusOutside(screenX, screenY);
      syncTextContext();
      PadCursor.beginPress();
      boolean handled = resolver.touchDown(screenX, screenY, pointer, button);
      PadCursor.liftDrag(stage, screenX, screenY, pointer);
      return handled;
    }
  }
}
