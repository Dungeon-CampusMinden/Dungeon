package rooms.christmaskita.level;

import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import engine.utils.Point;
import engine.utils.Tuple;
import feature.components.InventoryComponent;
import feature.entities.deco.Deco;
import java.util.List;
import java.util.Map;
import rooms.christmaskita.meta.KitaProgress;
import rooms.christmaskita.prefabs.ItemNotice;

/**
 * Server-side level of the Christmas Kita room. All puzzles are prefabs in the level file; the
 * level only enlarges the inventories, announces items picked up from the floor and follows the
 * progress for tracking, achievements and the closing text.
 */
public class ChristmasKitaLevel extends DungeonLevel {

  private static final String LEVEL_NAME = "christmas-kita-1";
  // Photos, puzzle pieces and four toys are more than the six slots of a character class.
  private static final int INVENTORY_SIZE = 12;

  /**
   * Creates the level.
   *
   * @param layout the tile layout
   * @param designLabel the visual design for the tiles
   * @param namedPoints named points of the level
   * @param decorations static decorations of the level
   */
  public ChristmasKitaLevel(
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
  public ChristmasKitaLevel(
      LevelElement[][] layout, DesignLabel designLabel, Map<String, Point> namedPoints) {
    super(layout, designLabel, namedPoints, LEVEL_NAME);
  }

  @Override
  protected void onFirstTick() {
    KitaProgress.follow(this);
  }

  @Override
  protected void onTick() {
    Game.allPlayers().forEach(ItemNotice::watchPickups);
    Game.allPlayers()
        .flatMap(player -> player.fetch(InventoryComponent.class).stream())
        .filter(inventory -> inventory.items().length < INVENTORY_SIZE)
        .forEach(inventory ->
            inventory.reconfigureForCharacterClass(INVENTORY_SIZE, List.of(), List.of()));
  }
}
