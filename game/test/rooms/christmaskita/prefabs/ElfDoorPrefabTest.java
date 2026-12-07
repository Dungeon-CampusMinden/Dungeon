package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.Game;
import engine.components.PositionComponent;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.entities.HeroController;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.prefabs.GameFlags;
import feature.prefabs.PrefabLink;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabRuntime;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.IntNode;
import tools.jackson.databind.node.StringNode;

/** Tests the keyhole of the elf door that opens only once every condition is met. */
class ElfDoorPrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    Game.removeAllEntities();
    GameFlags.clear();
  }

  @Test
  void keyComesBackUntilEveryFlagIsSet() {
    DungeonLevel level = level();
    Entity player = playerWith(level, "schluessel");
    Entity door = show(level, player);
    InventoryComponent inventory = player.fetch(InventoryComponent.class).orElseThrow();

    assertTrue(HeroController.moveItem(player, player.id(), 0, door.id(), 0));
    assertEquals(1, inventory.count(), "the garden is still quiet");

    GameFlags.set("garten-offen", Optional.empty());
    assertTrue(HeroController.moveItem(player, player.id(), 0, door.id(), 0));

    assertEquals(0, inventory.count(), "the door keeps the key");
    assertTrue(door.fetch(InventoryComponent.class).orElseThrow().isEmpty());
  }

  @Test
  void otherItemComesBack() {
    DungeonLevel level = level();
    GameFlags.set("garten-offen", Optional.empty());
    Entity player = playerWith(level, "keks");
    Entity door = show(level, player);

    assertTrue(HeroController.moveItem(player, player.id(), 0, door.id(), 0));

    assertEquals(1, player.fetch(InventoryComponent.class).orElseThrow().count());
  }

  private static DungeonLevel level() {
    KitaPrefabs.register();
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    for (String item : new String[] {"schluessel", "keks"}) {
      level
          .prefabs()
          .add(
              PrefabRegistry.require(KitaItemPrefab.TYPE)
                  .newInstance(item)
                  .withProperty("name", StringNode.valueOf(item))
                  .withLink("give", new PrefabLink("spiel", "triggered")));
    }
    level
        .prefabs()
        .add(
            PrefabRegistry.require(ElfDoorPrefab.TYPE)
                .newInstance("tuer")
                .withProperty("condition-count", IntNode.valueOf(1))
                .withProperty("flag-1", StringNode.valueOf("garten-offen"))
                .withLink("key", new PrefabLink("schluessel", "item")));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    return level;
  }

  private static Entity playerWith(DungeonLevel level, String item) {
    Entity player = new Entity("hero");
    player.add(new InventoryComponent(4));
    player.add(new PositionComponent(0, 0));
    Game.add(player);
    PrefabRuntime.runAction(level, item, "give", Optional.of(player));
    return player;
  }

  private static Entity show(DungeonLevel level, Entity player) {
    Entity door =
        PrefabSpawner.liveEntities(level, PrefabSide.SERVER, "tuer", ElfDoorPrefab.TYPE).getFirst();
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, door.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
    return door;
  }
}
