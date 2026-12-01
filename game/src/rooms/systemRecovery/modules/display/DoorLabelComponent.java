package rooms.systemRecovery.modules.display;

import engine.Component;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import java.util.function.BooleanSupplier;

/**
 * Links a door label to the authoritative completion condition of its prerequisite riddle.
 *
 * @param completed supplier for the current authoritative completion state
 */
public record DoorLabelComponent(BooleanSupplier completed) implements Component {
  /** Recolors the display lettering without tinting the housing or adding an outline. */
  public static void updateAppearance(Entity entity, boolean completed) {
    if (Game.isHeadless()) return;
    entity
        .fetch(DrawComponent.class)
        .ifPresent(draw -> {
          draw.tintColor(-1);
          if (draw.shaders().get("doorLabelStatus") instanceof DisplayTextStatusShader shader) {
            shader.completed(completed);
          } else {
            draw.shaders().remove("doorLabelStatus");
            draw.shaders().add("doorLabelStatus", new DisplayTextStatusShader(completed));
          }
        });
  }
}
