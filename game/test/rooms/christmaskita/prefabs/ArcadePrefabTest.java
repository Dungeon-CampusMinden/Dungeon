package rooms.christmaskita.prefabs;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import engine.Entity;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import feature.achievements.AchievementManager;
import feature.prefabs.PrefabRuntime;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import rooms.christmaskita.canvas.HopperNode;
import rooms.christmaskita.meta.KitaAchievements;
import rooms.christmaskita.meta.KitaProgress;

/** Tests that the arcade reports a beaten record to the achievement, and only a possible one. */
class ArcadePrefabTest {

  @Test
  void onlyAPossibleScoreAboveTheRecordUnlocksTheHighscore() {
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    Entity player = new Entity("player");
    AchievementManager manager = mock(AchievementManager.class);
    try (MockedStatic<AchievementManager> access = mockStatic(AchievementManager.class)) {
      access.when(AchievementManager::instance).thenReturn(manager);
      KitaProgress.follow(level);
      int record = HopperNode.TANNBERG + 1;

      ArcadePrefab.scored(
          new ArcadePrefab.Scores(),
          new AtomicBoolean(),
          new AtomicBoolean(),
          record * 100,
          1000,
          event -> PrefabRuntime.fire(level, "arcade-automat", event, player));
      verify(manager, never()).popFor(any(), anyString());

      ArcadePrefab.scored(
          new ArcadePrefab.Scores(),
          new AtomicBoolean(),
          new AtomicBoolean(),
          record,
          record * 1000L,
          event -> PrefabRuntime.fire(level, "arcade-automat", event, player));
      verify(manager).popFor(player, KitaAchievements.HIGHSCORE.id());
    }
  }
}
