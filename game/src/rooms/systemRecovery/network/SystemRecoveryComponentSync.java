package rooms.systemRecovery.network;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.draw.animation.Animation;
import engine.utils.components.path.SimpleIPath;
import feature.hud.AutoSaveIndicator;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.modules.display.DisplayTextComponent;
import rooms.systemRecovery.modules.display.DoorLabelComponent;
import rooms.systemRecovery.modules.interpreter.TerminalInterpreter;
import rooms.systemRecovery.time.SystemRecoveryTimeHud;
import rooms.systemRecovery.time.SystemRecoveryTimeLimit;

/**
 * Carries the generic System Recovery state: display texts, door labels, active module sockets, the
 * terminal interpreter's state, the revision of the room's last autosave and the countdown's last
 * warning threshold.
 */
public final class SystemRecoveryComponentSync implements EntityStateSync {

  private static final Attributes.Key<String> DISPLAY_TEXT =
      Attributes.Key.of("systemRecovery.display.text", String.class);
  private static final Attributes.Key<Boolean> DOOR_LABEL_COMPLETED =
      Attributes.Key.of("systemRecovery.doorLabel.completed", Boolean.class);
  private static final Attributes.Key<Boolean> MODULE_SOCKET_ACTIVE =
      Attributes.Key.of("systemRecovery.moduleSocket.active", Boolean.class);
  private static final Attributes.Key<Integer> TERMINAL_STATE =
      Attributes.Key.of("systemRecovery.terminal.state", Integer.class);
  private static final Attributes.Key<Integer> SAVE_REVISION =
      Attributes.Key.of("systemRecovery.save.revision", Integer.class);
  private static final Attributes.Key<Integer> TIME_WARNING =
      Attributes.Key.of("systemRecovery.time.warning", Integer.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(DisplayTextComponent.class)
        .ifPresent(display -> state.put(DISPLAY_TEXT, display.text()));
    entity
        .fetch(DoorLabelComponent.class)
        .ifPresent(label -> state.put(DOOR_LABEL_COMPLETED, label.completed().getAsBoolean()));
    entity
        .fetch(SystemRecoveryTimeLimit.class)
        .ifPresent(timeLimit -> state.put(TIME_WARNING, timeLimit.warningMinutes()));
    String name = entity.name();
    if (name == null) return;
    if (name.equals("module_socket_active") || name.startsWith("module_socket_occupied_")) {
      state.put(MODULE_SOCKET_ACTIVE, true);
    }
    if (name.endsWith("terminal")) {
      state.put(TERMINAL_STATE, TerminalInterpreter.instance().currentState());
    }
    if (name.equals("terminal")) {
      state.put(SAVE_REVISION, SystemRecoveryLevel.saveRevision());
    }
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    state
        .find(DISPLAY_TEXT)
        .ifPresent(text ->
            entity
                .fetch(DisplayTextComponent.class)
                .ifPresentOrElse(
                    display -> display.text(text),
                    () -> entity.add(new DisplayTextComponent(text))));
    state
        .find(DOOR_LABEL_COMPLETED)
        .ifPresent(completed -> DoorLabelComponent.updateAppearance(entity, completed));
    // The server swaps the socket's draw component, which snapshots do not carry.
    if (state.find(MODULE_SOCKET_ACTIVE).orElse(false)) {
      entity.add(
          new DrawComponent(new Animation(new SimpleIPath("objects/tech/Screen_info_1.png"))));
    }
    state.find(TERMINAL_STATE).ifPresent(TerminalInterpreter.instance()::synchronizeState);
    state.find(SAVE_REVISION).ifPresent(AutoSaveIndicator::acceptRevision);
    state
        .find(TIME_WARNING)
        .ifPresent(minutes -> Game.system(SystemRecoveryTimeHud.class, hud -> hud.warn(minutes)));
  }
}
