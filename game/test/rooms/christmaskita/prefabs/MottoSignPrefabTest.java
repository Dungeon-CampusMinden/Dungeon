package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import tools.jackson.databind.node.StringNode;

/** Tests putting the words of a motto into the places of its sign. */
class MottoSignPrefabTest {

  @AfterEach
  void cleanup() {
    PrefabSpawner.clear(PrefabSide.SERVER);
    Game.removeAllEntities();
  }

  @Test
  void wrongPlaceGivesTheWordBack() {
    DungeonLevel level = level();
    Entity player = playerWithWord(level);
    Entity sign = show(level, player);
    InventoryComponent places = sign.fetch(InventoryComponent.class).orElseThrow();

    assertTrue(HeroController.moveItem(player, player.id(), 0, sign.id(), 0));

    assertTrue(places.isEmpty(), "the word does not belong to the first place");
    assertEquals(1, player.fetch(InventoryComponent.class).orElseThrow().count());
  }

  @Test
  void placedWordStaysLockedAfterLoading() {
    DungeonLevel level = level();
    Entity player = playerWithWord(level);
    Entity sign = show(level, player);

    assertTrue(HeroController.moveItem(player, player.id(), 0, sign.id(), 1));
    assertTrue(sign.fetch(InventoryComponent.class).orElseThrow().get(1).isPresent());
    assertFalse(HeroController.moveItem(player, sign.id(), 1, player.id(), 0), "word stays");

    Map<String, JsonNode> saved = PrefabSaveStates.capture(level);
    PrefabSpawner.clear(PrefabSide.SERVER);
    PrefabSaveStates.restore(level, saved);
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    PrefabSaveStates.finishRestore(level);

    InventoryComponent loaded = show(level, player).fetch(InventoryComponent.class).orElseThrow();
    assertTrue(loaded.isLocked(1));
    assertFalse(loaded.isLocked(0));
  }

  private static DungeonLevel level() {
    KitaPrefabs.register();
    DungeonLevel level =
        new DungeonLevel(new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT);
    for (String word : new String[] {"wort-1", "wort-2"}) {
      level
          .prefabs()
          .add(
              PrefabRegistry.require(KitaItemPrefab.TYPE)
                  .newInstance(word)
                  .withProperty("name", StringNode.valueOf(word))
                  .withLink("give", new PrefabLink("tafel", "finished")));
    }
    level
        .prefabs()
        .add(
            PrefabRegistry.require(MottoSignPrefab.TYPE)
                .newInstance("schild")
                .withLink("word-1", new PrefabLink("wort-1", "item"))
                .withLink("word-2", new PrefabLink("wort-2", "item")));
    PrefabSpawner.spawn(level, PrefabSide.SERVER);
    return level;
  }

  // The player holds the word of the second place in slot 0.
  private static Entity playerWithWord(DungeonLevel level) {
    Entity player = new Entity("hero");
    player.add(new InventoryComponent(4));
    player.add(new PositionComponent(0, 0));
    Game.add(player);
    PrefabRuntime.runAction(level, "wort-2", "give", Optional.of(player));
    return player;
  }

  private static Entity show(DungeonLevel level, Entity player) {
    Entity sign =
        PrefabSpawner.liveEntities(level, PrefabSide.SERVER, "schild", MottoSignPrefab.TYPE)
            .getFirst();
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, sign.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
    return sign;
  }
}
