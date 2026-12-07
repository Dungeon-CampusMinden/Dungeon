package feature.interaction.cables;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import engine.Game;
import engine.input.ActionId;
import engine.input.GameInput;
import engine.input.InputDevice;
import engine.input.UiActions;
import engine.language.Translation;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.sound.CoreSounds;
import engine.sound.Sounds;
import engine.utils.Cursors;
import feature.canvas.CanvasDragContext;
import feature.canvas.CanvasGraphics;
import feature.canvas.CanvasNode;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogInput;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/**
 * The plugging in an opened cable dialog, shared by the {@link CablesUI} and the dialogs a room
 * registers in its own look for {@link feature.hud.dialogs.DialogType.DefaultTypes#CABLES}.
 *
 * <p>Every cable has a {@link Plug} and every socket a {@link Socket} on the dialog's canvas; the
 * dialog subclasses both to draw them. The player drags a plug onto a socket, or clicks the plug
 * and then the socket. The plug goes in at once and to the server, which alone knows where the
 * cables belong, see {@link Cables}. The dialog hands the server's answer to {@link
 * #applyFeedback}: the right socket keeps the cable, any other one sends it back.
 *
 * <p>With {@link #listenTo}, the keyboard plugs as well: a frame marks the plug or socket the next
 * key acts on.
 */
public final class CablePlugging {

  /** What the player did with a plug. */
  public enum Result {
    /** The server sent the plug back: the socket belongs to another cable. */
    WRONG,
    /** The server kept the cable in its socket, others still hang loose. */
    PLUGGED,
    /** The server kept the last cable in its socket. */
    CONNECTED,
    /** The player picked up a loose plug or chose it for a click on a socket. */
    PICKED
  }

  /** Default texts of the cable dialog. */
  static final Translation TEXTS = new Translation("dialog.cables_dialog");

  private static final int CABLE_PIECES = 16;

  private final CablePuzzle.View puzzle;
  private final Consumer<Result> onPlug;
  private final Plug[] plugs;
  private final Socket[] sockets;
  // The socket each cable sits in on the server, CablePuzzle.LOOSE while it hangs loose.
  private final int[] wiring;
  // The socket each cable went into and the server has not answered for yet, otherwise LOOSE.
  private final int[] asked;
  private int selected = -1;
  // The row of the plug, or once a plug is chosen of the socket, the keyboard frames.
  private int cursor;
  private boolean keys;

  /**
   * Creates the plugging for a dialog opened by {@link Cables#show}. The plugs and sockets join it
   * when they are created.
   *
   * @param context dialog context with the puzzle
   * @param onPlug shows what the player did with a plug, e.g. as feedback text
   */
  public CablePlugging(DialogContext context, Consumer<Result> onPlug) {
    puzzle = CablePuzzle.View.from(context);
    this.onPlug = onPlug;
    int count = puzzle.labels().size();
    plugs = new Plug[count];
    sockets = new Socket[count];
    wiring = puzzle.wiring().stream().mapToInt(Integer::intValue).toArray();
    asked = new int[count];
    Arrays.fill(asked, CablePuzzle.LOOSE);
  }

  /**
   * Returns the title of a cable dialog.
   *
   * @param context dialog context of {@link Cables#show}
   * @return the translated title, or the default title if the context has none
   */
  public static String title(DialogContext context) {
    return text(context, DialogContextKeys.TITLE, "title");
  }

  /**
   * Returns the help of a cable dialog that tells how to plug the cables.
   *
   * @param context dialog context of {@link Cables#show}
   * @return the translated help, or the default help if the context has none
   */
  public static String help(DialogContext context) {
    return text(context, DialogContextKeys.DESCRIPTION, "help");
  }

  private static String text(DialogContext context, String key, String fallback) {
    String text = context.find(key, String.class).orElse("");
    return text.isBlank() ? TEXTS.text(fallback) : localize(text);
  }

  /**
   * Returns how many cables the puzzle has; it has as many sockets.
   *
   * @return number of cables
   */
  public int count() {
    return plugs.length;
  }

  /**
   * Returns whether every cable sits in its socket.
   *
   * @return true once the puzzle is solved
   */
  public boolean allPlugged() {
    return Arrays.stream(wiring).allMatch(socket -> socket != CablePuzzle.LOOSE);
  }

  /**
   * Applies the server's answer to a plug; the dialog passes it on from {@link
   * feature.hud.dialogs.DialogFeedbackReceiver#applyFeedback}. The cables sit as the server says:
   * the plug stays in its socket, or springs back from another cable's socket.
   *
   * @param feedback the feedback the server sent to the dialog
   */
  public void applyFeedback(Attributes feedback) {
    int cable = feedback.require(Cables.PLUGGED_CABLE);
    int socket = feedback.require(Cables.PLUGGED_SOCKET);
    asked[cable] = CablePuzzle.LOOSE;
    take(feedback.require(Cables.WIRING), cable);
    // The server keeps the cable in this socket, or another player has already plugged it in.
    if (plugged(cable)) {
      plugs[cable].settle();
      onPlug.accept(allPlugged() ? Result.CONNECTED : Result.PLUGGED);
      return;
    }
    plugs[cable].bounce(sockets[socket]);
    Sounds.playUi(CoreSounds.INTERFACE_BUTTON_BACKWARD);
    onPlug.accept(Result.WRONG);
  }

  /**
   * Applies the wiring all players of the puzzle share; the dialog passes it on from {@link
   * feature.hud.dialogs.DialogStateReceiver#applyState}. The cables another player plugged in sit
   * in their sockets. A dialog that shows the connected puzzle keeps showing it.
   *
   * @param values the shared state the server sent to the dialog
   */
  public void applyState(Attributes values) {
    Optional<List<Integer>> shared = values.find(Cables.WIRING);
    if (shared.isEmpty() || allPlugged()) return;
    take(shared.get(), -1);
    if (allPlugged()) onPlug.accept(Result.CONNECTED);
  }

  // The cables sit as the server says; the caller places the cable the player just plugged.
  private void take(List<Integer> accepted, int own) {
    for (int index = 0; index < wiring.length; index++) {
      boolean moved = wiring[index] != accepted.get(index);
      wiring[index] = accepted.get(index);
      if (moved && index != own) plugs[index].settle();
    }
    if (selected >= 0 && plugged(selected)) selected = -1;
  }

  /**
   * Draws a cable that sags between two points, as short straight pieces with a dark edge. Draw the
   * cables before the plugs and sockets, so they never cover a label.
   *
   * @param batch the batch to draw with
   * @param color color of the cable
   * @param edge color of its edge
   * @param alpha the inherited alpha
   * @param x1 x where the cable starts
   * @param y1 y where the cable starts
   * @param x2 x of the plug
   * @param y2 y of the plug
   */
  public static void drawCable(
      Batch batch, Color color, Color edge, float alpha, float x1, float y1, float x2, float y2) {
    float sag = Math.min(60, Vector2.dst(x1, y1, x2, y2) / 4);
    float middleX = (x1 + x2) / 2;
    float middleY = Math.min(y1, y2) - sag;
    for (int pass = 0; pass < 2; pass++) {
      Color tint = pass == 0 ? edge : color;
      float thickness = pass == 0 ? 12 : 8;
      float fromX = x1;
      float fromY = y1;
      for (int piece = 1; piece <= CABLE_PIECES; piece++) {
        float t = (float) piece / CABLE_PIECES;
        float u = 1 - t;
        float toX = u * u * x1 + 2 * u * t * middleX + t * t * x2;
        float toY = u * u * y1 + 2 * u * t * middleY + t * t * y2;
        line(batch, tint, alpha, fromX, fromY, toX, toY, thickness);
        fromX = toX;
        fromY = toY;
      }
    }
  }

  // A straight piece that reaches half its thickness past both ends, so the pieces close up.
  private static void line(
      Batch batch,
      Color color,
      float alpha,
      float x1,
      float y1,
      float x2,
      float y2,
      float thickness) {
    float half = thickness / 2;
    float angle = MathUtils.atan2(y2 - y1, x2 - x1) * MathUtils.radiansToDegrees;
    Color previous = batch.getColor().cpy();
    batch.setColor(color.r, color.g, color.b, color.a * alpha);
    batch.draw(
        CanvasGraphics.white(),
        x1 - half,
        y1 - half,
        half,
        half,
        Vector2.dst(x1, y1, x2, y2) + thickness,
        thickness,
        1,
        1,
        angle);
    batch.setColor(previous);
  }

  // Labels and texts may be translation keys of the room.
  private static String localize(String text) {
    return Game.localization().getCurrentTranslator().translate(text);
  }

  /**
   * Takes the keys of a plain dialog that reach it, see {@link feature.hud.UIUtils#onUiAction}: up
   * and down move the frame over the loose plugs, or over the free sockets once a plug is chosen;
   * {@link UiActions#PRESS} chooses the framed plug or plugs the chosen one into the framed socket;
   * left puts the chosen plug back. The pad keeps its cursor, which the D-pad moves.
   *
   * @param dialog the dialog's outermost actor
   */
  public void listenTo(Actor dialog) {
    dialog.addListener(event ->
        event instanceof DialogInput.UiActionEvent action
            && GameInput.device() != InputDevice.PAD
            && key(action.action()));
  }

  private boolean key(ActionId action) {
    if (action.equals(UiActions.NAV_UP) || action.equals(UiActions.NAV_DOWN)) {
      cursor = frame(cursor, keys ? (action.equals(UiActions.NAV_UP) ? -1 : 1) : 0);
    } else if (action.equals(UiActions.NAV_LEFT)) {
      selected = -1;
      cursor = frame(cursor, 0);
    } else if (action.equals(UiActions.PRESS)) {
      if (!keys || !framable(cursor)) {
        cursor = frame(cursor, 0);
      } else if (selected < 0) {
        selected = cursor;
        onPlug.accept(Result.PICKED);
        cursor = frame(cursor, 0);
      } else {
        plug(selected, sockets[cursor]);
        cursor = frame(cursor, 0);
      }
    } else {
      return false;
    }
    keys = true;
    return true;
  }

  // The nearest row from the given one in a direction that the frame can mark; a step of 0 starts
  // with the row itself and looks downwards.
  private int frame(int row, int step) {
    for (int offset = step == 0 ? 0 : 1; offset <= count(); offset++) {
      int index = Math.floorMod(row + (step == 0 ? offset : step * offset), count());
      if (framable(index)) return index;
    }
    return row;
  }

  // A loose plug, or once a plug is chosen, a socket without a cable.
  private boolean framable(int row) {
    if (selected < 0) return !seated(row);
    for (int cable = 0; cable < count(); cable++) {
      if (wiring[cable] == row || asked[cable] == row) return false;
    }
    return true;
  }

  private boolean plugged(int cable) {
    return wiring[cable] != CablePuzzle.LOOSE;
  }

  // Whether the cable sits in a socket, kept by the server or still waiting for its answer.
  private boolean seated(int cable) {
    return plugged(cable) || asked[cable] != CablePuzzle.LOOSE;
  }

  // Puts a cable into a socket and asks the server whether it belongs there.
  private void plug(int cable, Socket socket) {
    selected = -1;
    asked[cable] = socket.index;
    plugs[cable].settle();
    Sounds.playUi(CoreSounds.SETTINGS_TOGGLE_CLICK);
    socket
        .canvas()
        .fireServerEvent(
            Cables.PLUG, new DialogResponseMessage.IntList(new int[] {cable, socket.index}));
  }

  /**
   * A loose cable end. The dialog draws it and, behind all plugs and sockets, its cable from {@link
   * #anchorX()}, {@link #anchorY()} to wherever the plug is; see {@link #drawCable}.
   */
  public abstract static class Plug extends CanvasNode {
    private final CablePlugging plugging;
    private final int cable;
    private boolean dragging;
    private float anchorX;
    private float anchorY;
    private float restX;
    private float restY;

    /**
     * Creates the plug of a cable and adds it to the plugging.
     *
     * @param plugging the plugging of the dialog
     * @param cable index of the cable
     * @param width width of the plug
     * @param height height of the plug
     */
    protected Plug(CablePlugging plugging, int cable, float width, float height) {
      super("plug-" + cable, width, height);
      this.plugging = plugging;
      this.cable = cable;
      plugging.plugs[cable] = this;
      z(2);
      selectable(false);
      deletable(false);
      setUserObject(Cursors.GRAB);
    }

    /**
     * Places the plug: it hangs at its rest position unless it sits in its socket.
     *
     * <p>A plug the server already keeps in a socket goes straight into it, so all sockets must
     * exist before the first plug hangs.
     *
     * @param anchorX x where its cable comes out of the duct
     * @param anchorY y where its cable comes out of the duct
     * @param restX x of the corner of the loose plug
     * @param restY y of the corner of the loose plug
     */
    public void hang(float anchorX, float anchorY, float restX, float restY) {
      this.anchorX = anchorX;
      this.anchorY = anchorY;
      this.restX = restX;
      this.restY = restY;
      settle();
    }

    /**
     * Returns where the cable comes out of the duct.
     *
     * @return x of the cable's other end
     */
    public float anchorX() {
      return anchorX;
    }

    /**
     * Returns where the cable comes out of the duct.
     *
     * @return y of the cable's other end
     */
    public float anchorY() {
      return anchorY;
    }

    /**
     * Returns the label of the cable, translated.
     *
     * @return text for the plug
     */
    protected String label() {
      return localize(plugging.puzzle.labels().get(cable));
    }

    /**
     * Returns the color of the cable.
     *
     * @return color of cable and plug
     */
    public Color cableColor() {
      return plugging.puzzle.colors().get(cable);
    }

    /**
     * Returns whether the player drags the plug.
     *
     * @return true while dragged
     */
    protected boolean dragging() {
      return dragging;
    }

    /**
     * Returns whether the player clicked the plug and the next click on a socket plugs it in.
     *
     * @return true while chosen
     */
    protected boolean chosen() {
      return plugging.selected == cable;
    }

    /**
     * Returns whether the keyboard frames the plug, so the next press chooses it.
     *
     * @return true while framed
     */
    protected boolean framed() {
      return plugging.keys
          && plugging.selected < 0
          && plugging.cursor == cable
          && plugging.framable(cable);
    }

    // Puts the plug into the socket it sits in or back to where it hangs.
    private void settle() {
      clearActions();
      dragging = false;
      // A plug in a socket stays where it is, so the pad cursor passes it by.
      movable(!plugging.seated(cable));
      if (plugging.seated(cable)) {
        int index = plugging.plugged(cable) ? plugging.wiring[cable] : plugging.asked[cable];
        Socket socket = plugging.sockets[index];
        position(socket.plugX(), socket.plugY());
      } else {
        position(restX, restY);
      }
    }

    // The server sent the plug back: it springs from the socket to where it hangs.
    private void bounce(Socket socket) {
      clearActions();
      dragging = false;
      movable(true);
      position(socket.plugX(), socket.plugY());
      addAction(Actions.moveTo(restX, restY, 0.3f, Interpolation.pow2Out));
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (plugging.seated(cable)) setUserObject(Cursors.DEFAULT);
      else setUserObject(dragging ? Cursors.GRABBING : Cursors.GRAB);
    }

    @Override
    public void onMove(float dx, float dy) {
      if (plugging.seated(cable)) return;
      if (!dragging) {
        clearActions();
        dragging = true;
        plugging.selected = -1;
        plugging.onPlug.accept(Result.PICKED);
      }
      super.onMove(dx, dy);
    }

    // Another player holds the plug: it goes back to where it is for everyone.
    @Override
    public void onDragCancel() {
      settle();
    }

    // Let go anywhere but on a socket, the plug drops back to where it hangs.
    @Override
    public void onDrop(float worldX, float worldY) {
      if (plugging.seated(cable)) return;
      dragging = false;
      addAction(Actions.moveTo(restX, restY, 0.3f, Interpolation.pow2Out));
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (button != 0 || plugging.seated(cable)) return;
      plugging.selected = chosen() ? -1 : cable;
      if (chosen()) plugging.onPlug.accept(Result.PICKED);
    }
  }

  /** A socket; it takes a loose plug, dropped onto it or chosen before a click. */
  public abstract static class Socket extends CanvasNode {
    private final CablePlugging plugging;
    private final int index;
    private boolean over;

    /**
     * Creates a socket and adds it to the plugging.
     *
     * @param plugging the plugging of the dialog
     * @param index index of the socket
     * @param width width of the socket
     * @param height height of the socket
     */
    protected Socket(CablePlugging plugging, int index, float width, float height) {
      super("socket-" + index, width, height);
      this.plugging = plugging;
      this.index = index;
      plugging.sockets[index] = this;
      z(1);
      movable(false);
      selectable(false);
      deletable(false);
      // Sockets handle their clicks themselves: the canvas would raise them above the plugs.
      addListener(
          new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
              if (plugging.selected >= 0) plugging.plug(plugging.selected, Socket.this);
            }
          });
    }

    /**
     * Returns where a plug sits whose tip is in this socket.
     *
     * @return x of the corner of the plug
     */
    protected abstract float plugX();

    /**
     * Returns where a plug sits whose tip is in this socket.
     *
     * @return y of the corner of the plug
     */
    protected abstract float plugY();

    /**
     * Returns the label of the socket, translated.
     *
     * @return text for the socket
     */
    protected String label() {
      return localize(plugging.puzzle.sockets().get(index));
    }

    /**
     * Returns the color of the cable the socket holds.
     *
     * @return color of its cable; empty while the socket is not {@link #lit()}
     */
    protected Optional<Color> cableColor() {
      return IntStream.range(0, plugging.wiring.length)
          .filter(cable -> plugging.wiring[cable] == index)
          .mapToObj(plugging.puzzle.colors()::get)
          .findFirst();
    }

    /**
     * Returns whether the socket holds its cable.
     *
     * @return true once the server kept its cable in it
     */
    protected boolean lit() {
      return cableColor().isPresent();
    }

    /**
     * Returns whether a loose plug is dragged over the socket.
     *
     * @return true while a loose plug hovers over it
     */
    protected boolean over() {
      return over;
    }

    /**
     * Returns whether the player chose a plug, so a click on the socket plugs it in.
     *
     * @return true while a plug is chosen
     */
    protected boolean waiting() {
      return plugging.selected >= 0;
    }

    /**
     * Returns whether the keyboard frames the socket, so the next press plugs the chosen plug in.
     *
     * @return true while framed
     */
    protected boolean framed() {
      return plugging.keys
          && plugging.selected >= 0
          && plugging.cursor == index
          && plugging.framable(index);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      setUserObject(waiting() ? Cursors.INTERACT : Cursors.DEFAULT);
    }

    @Override
    public void onDragEnter(CanvasDragContext context) {
      onDragOver(context);
    }

    @Override
    public void onDragOver(CanvasDragContext context) {
      over = accepts(context);
    }

    @Override
    public void onDragExit(CanvasDragContext context) {
      over = false;
    }

    private boolean accepts(CanvasDragContext context) {
      return context.draggedNode() instanceof Plug plug
          && !plugging.seated(plug.cable)
          && context.localX() >= 0
          && context.localX() < width()
          && context.localY() >= 0
          && context.localY() < height();
    }

    @Override
    public boolean onNodeDropped(CanvasDragContext context) {
      over = false;
      if (!accepts(context)) return false;
      plugging.plug(((Plug) context.draggedNode()).cable, this);
      return true;
    }
  }
}
