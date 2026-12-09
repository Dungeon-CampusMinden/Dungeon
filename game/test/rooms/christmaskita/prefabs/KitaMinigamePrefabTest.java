package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabSaveStates;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/** Tests that a finished Kita minigame stays finished in a save. */
class KitaMinigamePrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    Game.removeAllEntities();
  }

  @Test
  void finishedMinigameStaysFinishedAfterLoading() {
    KitaPrefabs.register();
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    level.prefabs().add(PrefabRegistry.require(KitaMinigamePrefab.TYPE).newInstance("spiel"));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    assertFalse(PrefabSaveStates.capture(level).containsKey("spiel"), "an open game keeps nothing");

    PrefabSpawner.clear(PrefabSide.SERVER);
    PrefabSaveStates.restore(
        level, Map.of("spiel", JsonNodeFactory.instance.objectNode().put("done", true)));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    PrefabSaveStates.finishRestore(level);

    JsonNode saved = PrefabSaveStates.capture(level).get("spiel");
    assertTrue(saved != null && saved.path("done").asBoolean(), "the next save keeps it done");
  }
}
