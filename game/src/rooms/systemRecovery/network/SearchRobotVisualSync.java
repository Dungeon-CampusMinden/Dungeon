package rooms.systemRecovery.network;

import engine.Entity;
import engine.Game;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.Point;
import java.util.HashMap;
import java.util.Map;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.riddles.SearchRobotRiddle;

/** Applies the server-authoritative tint for each search robot's active matrix cell. */
public final class SearchRobotVisualSync implements EntityStateSync {
  private static final Attributes.Key<Float> CELL_X =
      Attributes.Key.of("systemRecovery.searchRobot.cellX", Float.class);
  private static final Attributes.Key<Float> CELL_Y =
      Attributes.Key.of("systemRecovery.searchRobot.cellY", Float.class);

  private final Map<Integer, Point> highlightedCells = new HashMap<>();
  private final Map<Integer, Integer> highlightedCellOriginalTints = new HashMap<>();

  /** Writes the matrix cell a search robot examines, nothing while it examines none. */
  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (!"search_robot".equals(entity.name())) return;
    SystemRecoveryLevel.currentSearchRobotCell(entity)
        .ifPresent(cell -> state.put(CELL_X, cell.x()).put(CELL_Y, cell.y()));
  }

  /** Updates the client-side matrix highlight from the robot state. */
  @Override
  public void apply(Entity entity, Attributes state) {
    if (!"search_robot".equals(entity.name())) return;

    Point nextCell = state.find(CELL_X).map(x -> new Point(x, state.require(CELL_Y))).orElse(null);
    if (nextCell == null) {
      clearHighlight(entity.id());
      return;
    }
    if (nextCell.equals(highlightedCells.get(entity.id()))) return;

    clearHighlight(entity.id());
    Game.tileAt(nextCell)
        .ifPresent(tile -> {
          highlightedCells.put(entity.id(), nextCell);
          highlightedCellOriginalTints.put(entity.id(), tile.tintColor());
          tile.tintColor(SearchRobotRiddle.SCAN_TINT);
        });
  }

  private void clearHighlight(int robotId) {
    Point cell = highlightedCells.remove(robotId);
    Integer originalTint = highlightedCellOriginalTints.remove(robotId);
    if (cell == null || originalTint == null) return;
    Game.tileAt(cell).ifPresent(tile -> tile.tintColor(originalTint));
  }
}
