package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.prefabs.GameFlags;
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
    level
        .prefabs()
        .add(
            PrefabRegistry.require(KitaTaskPrefab.TYPE)
                .newInstance("task")
                .withProperty("tab", StringNode.valueOf("Liste"))
                .withProperty("text", StringNode.valueOf("Baum"))
                .withProperty("visible-flag", StringNode.valueOf("a"))
                .withProperty("done-flag", StringNode.valueOf("b"))
                .withProperty("open-icon", StringNode.valueOf("open.png"))
                .withProperty("done-icon", StringNode.valueOf("done.png")));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    assertTrue(entries().isEmpty());

    GameFlags.set("a", Optional.empty());
    QuestLogEntry open = entries().getFirst();
    assertEquals("[img=open.png] Baum", open.text());
    GameFlags.set("b", Optional.empty());
    assertEquals("[img=done.png] Baum", entries().getFirst().text());
    assertEquals(open.timestamp(), entries().getFirst().timestamp());

    GameFlags.restore(List.of());
    assertTrue(entries().isEmpty());
    GameFlags.restore(List.of("b"));
    assertEquals("[img=done.png] Baum", entries().getFirst().text());
  }

  private static List<QuestLogEntry> entries() {
    return QuestLogUtil.getQuestLogComponent().orElseThrow().get("Liste");
  }
}
