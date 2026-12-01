package rooms.systemRecovery.network;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.draw.shader.OutlineShader;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.util.SystemRecoveryMusic;

/** Reconstructs the system-core alarm and per-area completion visuals on clients. */
public final class SystemCoreVisualSync implements EntityStateSync {

  /** Whether the system-core alarm sounds. */
  static final Attributes.Key<Boolean> ALARM =
      Attributes.Key.of("systemRecovery.systemCoreAlarm", Boolean.class);

  /** How many parts of the system core are complete. */
  static final Attributes.Key<Integer> STAGE =
      Attributes.Key.of("systemRecovery.systemCoreStage", Integer.class);

  /** Writes the alarm on the system-core label and the stage on the core's parts. */
  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if ("label_systemcore".equals(entity.name())) {
      state.put(ALARM, SystemRecoveryLevel.systemCoreAlarmActive());
    }
    if (entity.name() != null && entity.name().startsWith("system_core_")) {
      state.put(STAGE, SystemRecoveryLevel.systemCoreStage());
    }
  }

  /** Applies the alarm and projects the stage into the local completion shader. */
  @Override
  public void apply(Entity entity, Attributes state) {
    state.find(ALARM).ifPresent(SystemRecoveryMusic::syncAlarmLayer);
    state.find(STAGE).ifPresent(stage -> applyStage(entity, stage));
  }

  static void applyStage(Entity entity, int stage) {
    if (entity.name() == null) return;
    int requiredStage = requiredStage(entity.name());
    if (requiredStage < 0) return;
    boolean completed = stage >= requiredStage;
    entity
        .fetch(DrawComponent.class)
        .ifPresent(draw -> {
          if (completed) {
            draw.tintColor(0x66FF66FF);
            if (draw.shaders().get("systemCoreComplete") == null) {
              draw.shaders()
                  .add("systemCoreComplete", new OutlineShader(2, Color.GREEN, 1.8f, 0.25f));
            }
          } else {
            draw.shaders().remove("systemCoreComplete");
          }
        });
  }

  private static int requiredStage(String entityName) {
    if (entityName.startsWith("system_core_sort_")) return 1;
    if (entityName.startsWith("system_core_module_")) return 2;
    if (entityName.startsWith("system_core_map_")) return 3;
    return -1;
  }
}
