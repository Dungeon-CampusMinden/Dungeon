package rooms.christmaskita.level;

import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import engine.utils.Point;
import engine.utils.Tuple;
import feature.entities.deco.Deco;
import java.util.List;
import java.util.Map;

/**
 * Client-side level of the Christmas Kita room. All puzzles are prefabs in the level file, so the
 * level itself needs no code.
 */
public class ChristmasKitaClientLevel extends DungeonLevel {

  private static final String LEVEL_NAME = "christmas-kita-1";

  /**
   * Creates the level.
   *
   * @param layout the tile layout
   * @param designLabel the visual design for the tiles
   * @param namedPoints named points of the level
   * @param decorations static decorations of the level
   */
  public ChristmasKitaClientLevel(
      LevelElement[][] layout,
      DesignLabel designLabel,
      Map<String, Point> namedPoints,
      List<Tuple<Deco, Point>> decorations) {
    super(layout, designLabel, namedPoints, decorations, LEVEL_NAME);
  }

  /**
   * Creates the level.
   *
   * @param layout the tile layout
   * @param designLabel the visual design for the tiles
   * @param namedPoints named points of the level
   */
  public ChristmasKitaClientLevel(
      LevelElement[][] layout, DesignLabel designLabel, Map<String, Point> namedPoints) {
    super(layout, designLabel, namedPoints, LEVEL_NAME);
  }
}
