package rooms.systemRecovery.network;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.draw.shader.OutlineShader;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.modules.scanner.ModuleScannerVisualState;

/** Reconstructs the module scanner animation state and persistent GPU fault highlight. */
public final class ModuleScannerVisualSync implements EntityStateSync {

  static final Attributes.Key<Boolean> SCAN_RUNNING =
      Attributes.Key.of("systemRecovery.module.scanRunning", Boolean.class);
  static final Attributes.Key<Boolean> SCAN_FAULT =
      Attributes.Key.of("systemRecovery.module.scanFault", Boolean.class);

  private boolean lastScanFault;
  private int lastScannerEntityId = -1;

  /** Writes whether the module scanner runs and whether it found the fault. */
  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (!"module_scanner".equals(entity.name())) return;
    state
        .put(SCAN_RUNNING, SystemRecoveryLevel.scannerRunning())
        .put(SCAN_FAULT, SystemRecoveryLevel.scannerFaultDetected());
  }

  /** Applies the scanner state to the scanner entity and the defective GPU. */
  @Override
  public void apply(Entity entity, Attributes state) {
    if (!"module_scanner".equals(entity.name())) return;

    Boolean scanRunning = state.find(SCAN_RUNNING).orElse(null);
    Boolean scanFaultValue = state.find(SCAN_FAULT).orElse(null);
    if (scanRunning != null) {
      ModuleScannerVisualState visualState =
          entity
              .fetch(ModuleScannerVisualState.class)
              .orElseGet(() -> {
                ModuleScannerVisualState created = new ModuleScannerVisualState();
                entity.add(created);
                return created;
              });
      visualState.scanning(scanRunning);
    }

    if (scanFaultValue == null) return;
    boolean scanFault = scanFaultValue;
    if (entity.id() == lastScannerEntityId && scanFault == lastScanFault) return;

    clearFaultHighlight();
    if (scanFault) addFaultHighlight();
    lastScanFault = scanFault;
    lastScannerEntityId = entity.id();
  }

  private void clearFaultHighlight() {
    Game.levelEntities()
        .forEach(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw -> draw.shaders().remove("moduleScannerFault")));
  }

  private void addFaultHighlight() {
    Game.levelEntities()
        .filter(entity -> "module_gpu".equals(entity.name()))
        .findFirst()
        .flatMap(entity -> entity.fetch(DrawComponent.class))
        .ifPresent(
            draw -> draw.shaders().add("moduleScannerFault", new OutlineShader(2, Color.RED)));
  }
}
