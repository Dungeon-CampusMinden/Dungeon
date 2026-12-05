package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.prefabs.GameFlags;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import feature.questlog.QuestLogEntry;
import feature.questlog.QuestLogUtil;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.StringNode;

/** Tests that a Kita task follows its flags, also after loading. */
class KitaTaskPrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    GameFlags.clear();
    Game.removeAllEntities();
  }

  @Test
  void entryAppearsTicksAndFollowsRestoredFlags() {
    KitaPrefabs.register();
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    level.prefabs().add(task("task", "Baum", "b"));
    level.prefabs().add(task("second", "Sofa", "c"));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    assertTrue(entries().isEmpty());

    GameFlags.set("a", Optional.empty());
    assertEquals("[img=open.png] Baum", entries().getFirst().text());
    // A ticked task keeps its place in front of a task that appeared in the same tick.
    GameFlags.set("b", Optional.empty());
    assertEquals(
        List.of("[img=done.png] Baum", "[img=open.png] Sofa"),
        entries().stream().map(QuestLogEntry::text).toList());

    GameFlags.restore(List.of());
    assertTrue(entries().isEmpty());
    GameFlags.restore(List.of("b"));
    assertEquals("[img=done.png] Baum", entries().getFirst().text());
  }

  private static PrefabInstance task(String name, String text, String doneFlag) {
    return PrefabRegistry.require(KitaTaskPrefab.TYPE)
        .newInstance(name)
        .withProperty("tab", StringNode.valueOf("Liste"))
        .withProperty("text", StringNode.valueOf(text))
        .withProperty("visible-flag", StringNode.valueOf("a"))
        .withProperty("done-flag", StringNode.valueOf(doneFlag))
        .withProperty("open-icon", StringNode.valueOf("open.png"))
        .withProperty("done-icon", StringNode.valueOf("done.png"));
  }

  private static List<QuestLogEntry> entries() {
    return QuestLogUtil.getQuestLogComponent().orElseThrow().get("Liste");
  }
}
