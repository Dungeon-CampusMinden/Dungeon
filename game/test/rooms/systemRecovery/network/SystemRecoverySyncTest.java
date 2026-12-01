package rooms.systemRecovery.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import engine.network.codec.Attributes;
import engine.systems.LevelSystem;
import engine.utils.Point;
import engine.utils.components.draw.shader.EnergyFillShader;
import engine.utils.components.draw.shader.OutlineShader;
import java.util.List;
import org.junit.jupiter.api.Test;
import rooms.systemRecovery.entities.EnergyEntityFactory;
import rooms.systemRecovery.entities.ModuleEntityFactory;
import rooms.systemRecovery.entities.ScannerEntityFactory;
import rooms.systemRecovery.entities.SystemCoreEntityFactory;
import rooms.systemRecovery.entities.TransportEntityFactory;

/** Tests synchronization of System Recovery questlog and entity render state. */
public class SystemRecoverySyncTest {

  /** The final-riddle completion shader is projected from a compact synchronized stage value. */
  @Test
  void systemCoreStageAppliesCompletionOutlineAtTheRequiredStage() {
    Entity module = SystemCoreEntityFactory.moduleEntry(new Point(0, 0), 0, "CPU");

    SystemCoreVisualSync.applyStage(module, 1);
    assertNull(module.fetch(DrawComponent.class).orElseThrow().shaders().get("systemCoreComplete"));

    SystemCoreVisualSync.applyStage(module, 2);
    assertNotNull(
        module.fetch(DrawComponent.class).orElseThrow().shaders().get("systemCoreComplete"));
    assertTrue(
        module.fetch(DrawComponent.class).orElseThrow().shaders().get("systemCoreComplete")
            instanceof OutlineShader);
    assertEquals(0x66FF66FF, module.fetch(DrawComponent.class).orElseThrow().tintColor());
  }

  /**
   * A late join after sorting still restores package value fills when idle, also when the machine
   * spawns before its packages and the next snapshot repeats its state.
   */
  @Test
  void conveyorSnapshotUsesWeightScaledFillShaderForPackageCrates() {
    Game.removeAllEntities();
    try {
      Entity packageEntity = TransportEntityFactory.packageEntity(new Point(0, 0), 15);
      ConveyorSortVisualSync sync = new ConveyorSortVisualSync();
      sync.apply(packageEntity, beltState(packageEntity.id(), 15));
      Game.add(packageEntity);
      sync.apply(packageEntity, beltState(packageEntity.id(), 15));

      EnergyFillShader initial =
          (EnergyFillShader)
              packageEntity
                  .fetch(DrawComponent.class)
                  .orElseThrow()
                  .shaders()
                  .get("beltPackageFill");
      assertNotNull(initial, "the no-comparison snapshot must still render package values");
      assertEquals(0.15f, initial.fillPercentage());
      assertEquals(EnergyEntityFactory.ENERGY_CRATE_FILL_TEXTURE, initial.texturePath());
      assertEquals(1f, initial.color().r);
      assertTrue(initial.color().r > initial.color().g);

      sync.apply(packageEntity, beltState(packageEntity.id(), 40));

      EnergyFillShader refreshed =
          (EnergyFillShader)
              packageEntity
                  .fetch(DrawComponent.class)
                  .orElseThrow()
                  .shaders()
                  .get("beltPackageFill");
      assertEquals(0.4f, refreshed.fillPercentage());
    } finally {
      Game.removeAllEntities();
    }
  }

  /** A new scanner with an unchanged fault value still reconstructs its local GPU outline. */
  @Test
  void restartedModuleScanReappliesFaultOutlineToTheNewGpu() {
    Game.removeAllEntities();
    try {
      ModuleScannerVisualSync sync = new ModuleScannerVisualSync();
      Entity firstScanner = ScannerEntityFactory.moduleScanner(new Point(0, 0), 1f);
      Entity firstGpu = ModuleEntityFactory.moduleChip(new Point(1, 0), "GPU");
      Game.add(firstScanner);
      Game.add(firstGpu);
      Attributes faultMetadata =
          Attributes.builder()
              .put(ModuleScannerVisualSync.SCAN_RUNNING, false)
              .put(ModuleScannerVisualSync.SCAN_FAULT, true)
              .build();

      sync.apply(firstScanner, faultMetadata);
      assertTrue(hasFaultOutline(firstGpu));

      Game.remove(firstScanner);
      Game.remove(firstGpu);
      Entity restartedScanner = ScannerEntityFactory.moduleScanner(new Point(0, 0), 1f);
      Entity restartedGpu = ModuleEntityFactory.moduleChip(new Point(1, 0), "GPU");
      Game.add(restartedScanner);
      Game.add(restartedGpu);

      sync.apply(restartedScanner, faultMetadata);

      assertTrue(hasFaultOutline(restartedGpu));
    } finally {
      Game.removeAllEntities();
    }
  }

  /** A late-join cell gets the tint the server gave its floor tile. */
  @Test
  void storageCellCarriesTheServerTileTint() {
    Game.removeAllEntities();
    Game.removeAllSystems();
    Game.add(new LevelSystem());
    Game.currentLevel(
        new DungeonLevel(
            new LevelElement[][] {
              {LevelElement.FLOOR, LevelElement.FLOOR},
              {LevelElement.FLOOR, LevelElement.FLOOR}
            },
            DesignLabel.DEFAULT));
    try {
      Entity cell = new Entity("storage_matrix_cell_1_1_filled");
      cell.add(new PositionComponent(new Point(1, 1)));
      Game.tileAt(new Point(1, 1)).orElseThrow().tintColor(0xFFB000FF);
      StorageVisualSync sync = new StorageVisualSync();
      Attributes.Builder state = Attributes.builder();
      sync.write(cell, state);
      Game.tileAt(new Point(1, 1)).orElseThrow().tintColor(-1);

      sync.apply(cell, state.build());

      assertEquals(0xFFB000FF, Game.tileAt(new Point(1, 1)).orElseThrow().tintColor());
    } finally {
      Game.currentLevel(null);
      Game.removeAllSystems();
      Game.removeAllEntities();
    }
  }

  // Conveyor state without a compared pair and with one package of the given weight.
  private static Attributes beltState(int packageId, int weight) {
    return Attributes.builder()
        .put(ConveyorSortVisualSync.LEFT_PACKAGE, -1)
        .put(ConveyorSortVisualSync.RIGHT_PACKAGE, -1)
        .put(ConveyorSortVisualSync.SCANNER, -1)
        .put(ConveyorSortVisualSync.PACKAGE_IDS, List.of(packageId))
        .put(ConveyorSortVisualSync.PACKAGE_WEIGHTS, List.of(weight))
        .build();
  }

  private static boolean hasFaultOutline(Entity entity) {
    return entity.fetch(DrawComponent.class).orElseThrow().shaders().get("moduleScannerFault")
        instanceof OutlineShader;
  }
}
