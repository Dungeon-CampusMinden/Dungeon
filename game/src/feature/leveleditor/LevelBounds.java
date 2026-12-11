package feature.leveleditor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import engine.Game;
import engine.components.PositionComponent;
import engine.input.CursorUtils;
import engine.input.GameInput;
import engine.level.DungeonLevel;
import engine.level.Tile;
import engine.level.utils.LevelElement;
import engine.systems.CameraSystem;
import engine.utils.CursorUtil;
import engine.utils.Cursors;
import engine.utils.Point;
import engine.utils.Tuple;
import feature.leveleditor.ui.EditorTheme;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabRegistry;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import feature.systems.PositionSync;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The size of the level: resizes and shifts it, and lets the level editor drag its boundary in
 * every mode. Dragging the left or bottom edge also shifts the level, so its content stays where it
 * is. The boundary never cuts through tiles; they have to be removed first.
 */
public final class LevelBounds {

  /** Smallest width and height of a level. */
  public static final int MIN_SIZE = 1;

  /** Largest width and height of a level. */
  public static final int MAX_SIZE = 1000;

  private static final float GRAB_DISTANCE_PX = 7f;
  private static final Color OUTLINE = new Color(0f, 1f, 0f, 0.3f);
  private static final Color ACTIVE = new Color(0f, 1f, 0f, 0.9f);

  private final Runnable levelChanged;
  private final EditorOverlay overlay = new EditorOverlay();
  // Edges under the cursor or dragged: -1 left or bottom, 1 right or top, 0 none.
  private int edgeX;
  private int edgeY;
  private boolean dragging;
  private boolean cursorSet;
  // Dragged boundary in tiles of the current layout.
  private int left;
  private int bottom;
  private int right;
  private int top;

  /**
   * Creates the boundary handling of the level editor.
   *
   * @param levelChanged invoked after the level was resized
   */
  public LevelBounds(Runnable levelChanged) {
    this.levelChanged = levelChanged;
  }

  /**
   * Shows a resize cursor on the boundary and drags it. A drag that a mode started elsewhere is
   * left alone.
   *
   * @param level the edited level
   * @return true while the boundary owns the cursor, so the mode must not act on it
   */
  public boolean execute(DungeonLevel level) {
    if (dragging) {
      drag(level);
      if (!GameInput.pressed(EditorActions.PLACE)) {
        dragging = false;
        apply(level);
      }
      return true;
    }
    if (GameInput.pressed(EditorActions.PLACE) && !GameInput.justPressed(EditorActions.PLACE)) {
      cancel();
      return false;
    }
    hover(level);
    if (edgeX == 0 && edgeY == 0) {
      cancel();
      return false;
    }
    showCursor();
    if (GameInput.justPressed(EditorActions.PLACE)) {
      Tile[][] layout = level.layout();
      left = 0;
      bottom = 0;
      right = layout[0].length;
      top = layout.length;
      dragging = true;
    }
    return true;
  }

  /**
   * Checks whether the boundary is dragged. The drag keeps the cursor until it ends, also over the
   * UI.
   *
   * @return true while dragged
   */
  public boolean dragging() {
    return dragging;
  }

  /** Ends hovering, e.g. when the cursor enters the UI. A drag goes on until it is released. */
  public void cancel() {
    if (dragging) return;
    edgeX = 0;
    edgeY = 0;
    if (cursorSet) CursorUtil.clearWorldCursor();
    cursorSet = false;
  }

  /**
   * Draws the boundary, highlighted while hovered, and the new size while dragged.
   *
   * @param level the edited level
   */
  public void render(DungeonLevel level) {
    Tile[][] layout = level.layout();
    boolean active = edgeX != 0 || edgeY != 0;
    if (!dragging) {
      DebugDrawSystem.drawRectangleOutline(
          0, 0, layout[0].length, layout.length, active ? ACTIVE : OUTLINE);
      return;
    }
    DebugDrawSystem.drawRectangleOutline(0, 0, layout[0].length, layout.length, OUTLINE);
    DebugDrawSystem.drawRectangleOutline(left, bottom, right - left, top - bottom, ACTIVE);
    overlay.pinnedText(
        (right - left) + " × " + (top - bottom),
        EditorOverlay.toScreen(CursorUtils.positionInWorld()),
        EditorOverlay.Anchor.RIGHT,
        16f,
        EditorTheme.FONT_SIZE,
        EditorTheme.LABEL_SELECTED);
    overlay.flush();
  }

  /**
   * Changes the size of the level at its top and right edge. New tiles are empty.
   *
   * @param level the level
   * @param width new width in tiles
   * @param height new height in tiles
   */
  public static void resize(DungeonLevel level, int width, int height) {
    Tile[][] layout = level.layout();
    int oldHeight = layout.length;
    int oldWidth = layout[0].length;
    if (oldWidth == width && oldHeight == height) return;

    List<Point> startPositions = level.startTiles().stream().map(Tile::position).toList();
    LevelElement[][] newLayout = new LevelElement[height][width];
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        newLayout[y][x] =
            y < oldHeight && x < oldWidth ? layout[y][x].levelElement() : LevelElement.SKIP;
      }
    }
    replaceLayout(level, newLayout, startPositions);
  }

  /**
   * Moves the content of the level, the tiles and everything placed on them, within its size.
   *
   * @param level the level
   * @param x columns to move to the right, negative to the left
   * @param y rows to move up, negative down
   * @return false, without changing the level, if tiles would be moved out of it
   */
  public static boolean shift(DungeonLevel level, int x, int y) {
    Tile[][] layout = level.layout();
    int rows = layout.length;
    int columns = layout[0].length;
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        int newRow = row + y;
        int newColumn = column + x;
        boolean inside = newRow >= 0 && newRow < rows && newColumn >= 0 && newColumn < columns;
        if (!inside && layout[row][column].levelElement() != LevelElement.SKIP) return false;
      }
    }

    List<PrefabInstance> translatedPrefabs =
        level.prefabs().stream()
            .map(instance ->
                PrefabRegistry.require(instance.type())
                    .translate(instance, engine.utils.Vector2.of(x, y)))
            .toList();
    List<Point> startPositions =
        level.startTiles().stream().map(tile -> tile.position().translate(x, y)).toList();
    LevelElement[][] newLayout = new LevelElement[rows][columns];
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        int oldRow = row - y;
        int oldColumn = column - x;
        newLayout[row][column] =
            oldRow >= 0 && oldRow < rows && oldColumn >= 0 && oldColumn < columns
                ? layout[oldRow][oldColumn].levelElement()
                : LevelElement.SKIP;
      }
    }
    replaceLayout(level, newLayout, startPositions);

    level.namedPoints().replaceAll((name, point) -> point.translate(x, y));
    level
        .decorations()
        .replaceAll(decoration -> new Tuple<>(decoration.a(), decoration.b().translate(x, y)));
    level.prefabs().clear();
    level.prefabs().addAll(translatedPrefabs);
    Game.levelEntities(Set.of(PositionComponent.class))
        .forEach(entity -> {
          PositionComponent position = entity.fetch(PositionComponent.class).orElseThrow();
          position.position(position.position().translate(x, y));
          PositionSync.syncPosition(entity);
        });
    LevelEditorSystem.refreshPrefabs(level);
    return true;
  }

  private static void replaceLayout(
      DungeonLevel level, LevelElement[][] layout, List<Point> startPositions) {
    level.startTiles().clear();
    level.setLayout(layout);
    startPositions.stream()
        .map(level::tileAt)
        .flatMap(Optional::stream)
        .forEach(level.startTiles()::add);
  }

  private void hover(DungeonLevel level) {
    Tile[][] layout = level.layout();
    Vector2 bottomLeft = EditorOverlay.toScreen(new Point(0f, 0f));
    Vector2 topRight = EditorOverlay.toScreen(new Point(layout[0].length, layout.length));
    Vector2 cursor = EditorOverlay.toScreen(CursorUtils.positionInWorld());
    boolean alongX =
        cursor.x >= bottomLeft.x - GRAB_DISTANCE_PX && cursor.x <= topRight.x + GRAB_DISTANCE_PX;
    boolean alongY =
        cursor.y >= bottomLeft.y - GRAB_DISTANCE_PX && cursor.y <= topRight.y + GRAB_DISTANCE_PX;
    edgeX = alongY ? edge(cursor.x, bottomLeft.x, topRight.x) : 0;
    edgeY = alongX ? edge(cursor.y, bottomLeft.y, topRight.y) : 0;
  }

  private static int edge(float cursor, float low, float high) {
    float toLow = Math.abs(cursor - low);
    float toHigh = Math.abs(cursor - high);
    if (Math.min(toLow, toHigh) > GRAB_DISTANCE_PX) return 0;
    return toLow < toHigh ? -1 : 1;
  }

  private void showCursor() {
    Cursors cursor;
    if (edgeX == 0) cursor = Cursors.RESIZE_VERTICAL;
    else if (edgeY == 0) cursor = Cursors.RESIZE_HORIZONTAL;
    else cursor = edgeX == edgeY ? Cursors.RESIZE_DIAGONAL_REVERSE : Cursors.RESIZE_DIAGONAL;
    CursorUtil.setWorldCursor(cursor);
    cursorSet = true;
  }

  // Follows the cursor, but keeps all tiles inside the boundary.
  private void drag(DungeonLevel level) {
    showCursor();
    Point cursor = CursorUtils.positionInWorld();
    int x = Math.round(cursor.x());
    int y = Math.round(cursor.y());
    int[] content = contentBounds(level.layout());
    if (edgeX < 0) left = Math.max(right - MAX_SIZE, Math.min(x, Math.min(content[0], right - 1)));
    if (edgeX > 0) right = Math.min(left + MAX_SIZE, Math.max(x, Math.max(content[2], left + 1)));
    if (edgeY < 0) {
      bottom = Math.max(top - MAX_SIZE, Math.min(y, Math.min(content[1], top - 1)));
    }
    if (edgeY > 0) top = Math.min(bottom + MAX_SIZE, Math.max(y, Math.max(content[3], bottom + 1)));
  }

  // Left, bottom, right and top edge of all tiles that are not empty; the level itself if none.
  private static int[] contentBounds(Tile[][] layout) {
    int rows = layout.length;
    int columns = layout[0].length;
    int[] bounds = {columns, rows, 0, 0};
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        if (layout[row][column].levelElement() == LevelElement.SKIP) continue;
        bounds[0] = Math.min(bounds[0], column);
        bounds[1] = Math.min(bounds[1], row);
        bounds[2] = Math.max(bounds[2], column + 1);
        bounds[3] = Math.max(bounds[3], row + 1);
      }
    }
    return bounds;
  }

  private void apply(DungeonLevel level) {
    Tile[][] layout = level.layout();
    int width = layout[0].length;
    int height = layout.length;
    if (left == 0 && bottom == 0 && right == width && top == height) return;
    // Grows first, so the shift has room, and shrinks last, once the shift emptied the edges.
    resize(
        level,
        Math.max(width, right) - Math.min(left, 0),
        Math.max(height, top) - Math.min(bottom, 0));
    shift(level, -left, -bottom);
    resize(level, right - left, top - bottom);
    // The camera follows, so the content stays where it is on the screen.
    if (left != 0 || bottom != 0) {
      LevelEditorSystem.focusCamera(
          new Point(
              CameraSystem.camera().position.x - left, CameraSystem.camera().position.y - bottom));
    }
    levelChanged.run();
  }
}
