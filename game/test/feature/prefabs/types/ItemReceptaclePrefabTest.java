package feature.prefabs.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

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
import feature.inventory.Item;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests putting items into an {@link ItemReceptaclePrefab}. */
class ItemReceptaclePrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    Game.removeAllEntities();
  }

  @Test
  void otherItemGoesBackToThePlayer() {
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    level.prefabs().add(PrefabRegistry.require("item-receptacle").newInstance("kiste"));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    Entity chest =
        PrefabSpawner.liveEntities(level, PrefabSide.SERVER, "kiste", "item-receptacle").getFirst();
    Entity player = new Entity("hero");
    InventoryComponent own = new InventoryComponent(2);
    player.add(own);
    player.add(new PositionComponent(0, 0));
    Game.add(player);
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, chest.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
    Item item = mock(Item.class);
    own.set(1, item);

    assertTrue(HeroController.moveItem(player, player.id(), 1, chest.id(), 0));

    InventoryComponent inside = chest.fetch(InventoryComponent.class).orElseThrow();
    assertEquals(1, inside.items().length, "the receptacle has a single slot");
    assertTrue(inside.isEmpty());
    assertEquals(Optional.of(item), own.get(0));
  }
}
