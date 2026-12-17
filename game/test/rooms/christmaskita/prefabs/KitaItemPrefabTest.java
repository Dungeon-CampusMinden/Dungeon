package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.components.InventoryComponent;
import feature.prefabs.PrefabLink;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabRuntime;
import feature.prefabs.PrefabSaveStates;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** Tests handing a Kita item over instead of laying it into the world. */
class KitaItemPrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    Game.removeAllEntities();
  }

  @Test
  void linkedItemIsHandedOverOnlyOnce() {
    KitaPrefabs.register();
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    level
        .prefabs()
        .add(
            PrefabRegistry.require(KitaItemPrefab.TYPE)
                .newInstance("goldschluessel")
                .withLink("give", new PrefabLink("station-konstruktion", "triggered")));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    assertTrue(
        PrefabSpawner.liveEntities(level, PrefabSide.SERVER, "goldschluessel", KitaItemPrefab.TYPE)
            .isEmpty(),
        "no item lies in the world");

    Entity player = new Entity("hero");
    InventoryComponent inventory = new InventoryComponent(4);
    player.add(inventory);
    PrefabRuntime.runAction(level, "goldschluessel", "give", Optional.of(player));
    PrefabRuntime.runAction(level, "goldschluessel", "give", Optional.of(player));
    assertEquals(1, inventory.count());

    // After loading a save the item is still handed over.
    Map<String, JsonNode> saved = PrefabSaveStates.capture(level);
    PrefabSpawner.clear(PrefabSide.SERVER);
    PrefabSaveStates.restore(level, saved);
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    PrefabSaveStates.finishRestore(level);
    PrefabRuntime.runAction(level, "goldschluessel", "give", Optional.of(player));

    assertEquals(1, inventory.count());
  }
}
