package feature.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import engine.game.PreRunConfiguration;
import engine.input.GameInput;
import engine.input.InputDevice;
import engine.network.NetworkUtils;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.server.CharacterSelection;
import engine.network.server.ClientState;
import engine.network.server.DialogTracker;
import engine.network.server.DialogTracker.Viewer;
import engine.utils.CursorUtil;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import engine.utils.logging.DungeonLogger;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogType;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.lwjgl.glfw.GLFW;

/**
 * Shows the players at a shared canvas each other's mouse cursors, in the colour of each player.
 *
 * <p>A canvas whose dialog asks for it, see {@link #shown(DialogContext)}, sends where the player
 * points, in world coordinates, and which cursor the player sees, at the sharing tick and with
 * every edit of the nodes, see {@link CanvasArea#act}, and only when that changed. The server names
 * the player and passes the cursor on to the others who have the puzzle open; it keeps the last
 * cursor of each of them only to tell a player who opens the puzzle where the others point, and to
 * hide the cursor of a player who leaves it. A cursor disappears when its pointer leaves the canvas
 * or the window, and when its player closes the dialog or loses the connection.
 *
 * <p>A cursor that moves glides there like the nodes, see {@link Glide}, so a hand moves with the
 * node it drags; which cursor the player sees changes at once.
 */
public final class CanvasCursors {

  // Callback key under which a canvas sends its cursor to the server.
  static final String KEY = "canvasCursor";

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasCursors.class);
  // Names the values of shared state that are cursors.
  static final String PREFIX = "canvasCursor:";
  // Marks a message with the cursors of all other players: the cursors shown before are gone.
  private static final String ALL_NAME = PREFIX + "all";
  private static final Attributes.Key<Boolean> ALL = Attributes.Key.of(ALL_NAME, Boolean.class);

  // The colours of the players, picked by their number.
  private static final Color[] COLOURS = {
    Color.valueOf("E6194B"),
    Color.valueOf("3CB44B"),
    Color.valueOf("4363D8"),
    Color.valueOf("F58231"),
    Color.valueOf("911EB4"),
    Color.valueOf("42D4F4"),
    Color.valueOf("F032E6"),
    Color.valueOf("FFE119"),
  };

  // Server: per puzzle the last cursor of every viewer who sent one.
  private static final Map<String, Map<Viewer, CanvasCursor>> CURSORS = new HashMap<>();

  private final CanvasArea area;
  private final Consumer<CanvasCursor> send;
  // The cursors of the other players, by viewer.
  private final Map<String, Other> others = new LinkedHashMap<>();
  // The cursor the server has of this player; null when the next look must send it in any case.
  private CanvasCursor sent;

  /**
   * Creates the cursors of a shared canvas.
   *
   * @param area the canvas
   * @param send sends the player's cursor to the server
   */
  CanvasCursors(CanvasArea area, Consumer<CanvasCursor> send) {
    this.area = area;
    this.send = send;
  }

  /** Registers how the server passes the cursors on; called by the starter. */
  public static void register() {
    DialogTracker.instance().registerEdit(KEY, CanvasCursors::relay);
    DialogTracker.instance().registerLeave(CanvasCursors::leave);
  }

  /**
   * Returns whether the players at the canvas of a dialog see each other's cursors: in multiplayer,
   * if the canvas shares and its layout, or otherwise its dialog type, asks for it, see {@link
   * DialogType#canvasCursors()}.
   *
   * @param context the context of the dialog
   * @return true if the canvas shows the cursors
   */
  static boolean shown(DialogContext context) {
    return PreRunConfiguration.multiplayerEnabled()
        && CanvasSync.sharing(context) != CanvasSharing.NONE
        && context
            .find(CanvasDialog.KEY_LAYOUT, CanvasLayout.class)
            .map(layout -> layout.options().cursors())
            .orElseGet(() -> context.dialogType().canvasCursors());
  }

  // Server: the cursor goes to the others at the puzzle. A viewer who sends its first cursor has
  // just opened the dialog or got it again after a reconnect, and gets the cursors of the others.
  private static void relay(
      UIComponent dialog, Viewer viewer, DialogResponseMessage.Payload payload) {
    if (!(payload instanceof CanvasCursor cursor)) return;
    if (!shown(dialog.dialogContext())) {
      LOGGER.debug("Dropped a canvas cursor of client {}", viewer.clientId());
      return;
    }
    String puzzle = DialogState.keyOf(dialog.dialogContext());
    Map<Viewer, CanvasCursor> cursors = CURSORS.computeIfAbsent(puzzle, key -> new HashMap<>());
    CanvasCursor named =
        cursor.shown()
            ? new CanvasCursor(number(viewer), true, cursor.x(), cursor.y(), cursor.cursor())
            : CanvasCursor.HIDDEN;
    CanvasCursor before = cursors.put(viewer, named);
    if (before == null) {
      Attributes.Builder all = Attributes.builder().put(ALL, true);
      cursors.forEach((other, shown) -> {
        if (!other.equals(viewer) && shown.shown()) all.put(key(other), shown);
      });
      DialogTracker.instance().sendState(viewer, all.build(), false);
    }
    if (!named.equals(before == null ? CanvasCursor.HIDDEN : before)) pass(puzzle, viewer, named);
  }

  // Server: the cursor of a player who leaves the puzzle disappears.
  private static void leave(UIComponent dialog, Viewer viewer) {
    String puzzle = DialogState.keyOf(dialog.dialogContext());
    Map<Viewer, CanvasCursor> cursors = CURSORS.get(puzzle);
    if (cursors == null) return;
    CanvasCursor last = cursors.remove(viewer);
    if (cursors.isEmpty()) CURSORS.remove(puzzle);
    if (last != null && last.shown()) pass(puzzle, viewer, CanvasCursor.HIDDEN);
  }

  private static void pass(String puzzle, Viewer from, CanvasCursor cursor) {
    Attributes change = Attributes.builder().put(key(from), cursor).build();
    DialogTracker tracker = DialogTracker.instance();
    for (Viewer viewer : tracker.viewers(puzzle)) {
      if (!viewer.equals(from)) tracker.sendState(viewer, change, false);
    }
  }

  // The number of the player at a client, see CharacterSelection#number.
  private static int number(Viewer viewer) {
    return NetworkUtils.clientState(viewer.clientId())
        .map(ClientState::username)
        .flatMap(CharacterSelection::number)
        .orElse(0);
  }

  static Attributes.Key<CanvasCursor> key(Viewer viewer) {
    return Attributes.Key.of(
        PREFIX + viewer.clientId() + "/" + viewer.dialogId(), CanvasCursor.class);
  }

  /** Sends the player's cursor if it changed; called by the canvas at the sharing interval. */
  void send() {
    CanvasCursor now = current();
    if (now.equals(sent)) return;
    sent = now;
    send.accept(now);
  }

  // Where the player points, if the pointer is over the canvas and nothing covers it there.
  private CanvasCursor current() {
    Stage stage = area.getStage();
    if (stage == null) return CanvasCursor.HIDDEN;
    boolean mouse = GameInput.device() == InputDevice.KEYBOARD_MOUSE;
    if (!window(mouse ? GLFW.GLFW_HOVERED : GLFW.GLFW_FOCUSED)) return CanvasCursor.HIDDEN;
    Vector2 point =
        stage.screenToStageCoordinates(
            new Vector2(GameInput.pointer().x(), GameInput.pointer().y()));
    Actor hit = stage.hit(point.x, point.y, true);
    if (hit == null || !hit.isDescendantOf(area)) return CanvasCursor.HIDDEN;
    area.stageToLocalCoordinates(point);
    // A node the canvas clips still takes the pointer outside the canvas.
    if (point.x < 0 || point.y < 0 || point.x > area.getWidth() || point.y > area.getHeight()) {
      return CanvasCursor.HIDDEN;
    }
    Vector2 world = area.areaToWorld(point.x, point.y);
    // Resolved afresh: an edit takes the cursor along before the frame updates it, as a drop.
    return new CanvasCursor(0, true, world.x, world.y, CursorUtil.cursorFor(hit));
  }

  // Whether the game window has an attribute: the mouse must be over it with no other window in
  // front, a pad needs the focus. Otherwise the last pointer position stays, and the cursor would
  // rest on the canvas.
  private static boolean window(int attribute) {
    long window = GLFW.glfwGetCurrentContext();
    return window != 0 && GLFW.glfwGetWindowAttrib(window, attribute) == GLFW.GLFW_TRUE;
  }

  /**
   * Takes the cursors of the other players from shared state.
   *
   * @param values the state values
   * @param full whether this is the full state, as after a reconnect: the server gets the player's
   *     cursor again then
   */
  void receive(Attributes values, boolean full) {
    if (full) sent = null;
    if (values.find(ALL).isPresent()) others.clear();
    for (String name : values.names()) {
      if (!name.startsWith(PREFIX) || name.equals(ALL_NAME)) continue;
      CanvasCursor cursor = values.require(Attributes.Key.of(name, CanvasCursor.class));
      if (!cursor.shown()) {
        others.remove(name);
        continue;
      }
      Other before = others.get(name);
      // A cursor that appears shows where it is.
      Glide glide = before == null ? new Glide() : before.glide();
      if (before != null) {
        glide.by(before.cursor().x() - cursor.x(), before.cursor().y() - cursor.y());
      }
      others.put(name, new Other(cursor, glide));
    }
  }

  /**
   * Lets the cursors of the other players glide on; called by the canvas every frame.
   *
   * @param delta the seconds since the last frame
   */
  void act(float delta) {
    others.values().forEach(other -> other.glide().act(delta));
  }

  /**
   * Draws the cursors of the other players, each as the cursor that player sees, in the colour of
   * the player. Called by the canvas inside its clipping.
   *
   * @param batch the batch to draw with
   * @param parentAlpha the inherited alpha
   */
  void draw(Batch batch, float parentAlpha) {
    Color previous = batch.getColor().cpy();
    for (Other other : others.values()) {
      CanvasCursor cursor = other.cursor();
      Texture texture = TextureMap.instance().textureAt(new SimpleIPath(cursor.cursor().path()));
      if (texture == null) continue;
      Color colour = COLOURS[Math.floorMod(cursor.player(), COLOURS.length)];
      Vector2 at = area.worldToArea(cursor.x() + other.glide().x(), cursor.y() + other.glide().y());
      batch.setColor(colour.r, colour.g, colour.b, parentAlpha);
      batch.draw(
          texture,
          area.getX() + at.x - cursor.cursor().hotspotX(),
          area.getY() + at.y - texture.getHeight() + cursor.cursor().hotspotY());
    }
    batch.setColor(previous);
  }

  // The cursor of another player and where it is drawn.
  private record Other(CanvasCursor cursor, Glide glide) {}
}
