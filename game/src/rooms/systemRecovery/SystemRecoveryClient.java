package rooms.systemRecovery;

import engine.Game;
import engine.game.PreRunConfiguration;
import engine.network.ConnectionListener;
import feature.components.Debugger;
import feature.hud.AutoSaveIndicator;
import feature.input.systems.ControlsDialogSystem;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import feature.timer.WorldTimerSystem;
import rooms.systemRecovery.time.SystemRecoveryTimeHud;
import rooms.systemRecovery.util.SystemRecoveryMusic;
import rooms.systemRecovery.util.SystemRecoveryText;

/** Client-side setup for System Recovery. */
public final class SystemRecoveryClient {

  private SystemRecoveryClient() {}

  /** Registers client-side handlers and systems for System Recovery. */
  public static void clientSetup() {
    AutoSaveIndicator.reset();
    Game.remove(AttributeBarSystem.class);
    if (!Game.isHeadless()) {
      Game.add(new WorldTimerSystem());
      Game.add(new SystemRecoveryTimeHud());
    }
    Game.add(new ControlsDialogSystem(SystemRecoveryText::controls));
    SystemRecoveryMusic.setup();

    if (SystemRecovery.debugMode()) {
      Game.add(new Debugger());
      Game.add(new DebugDrawSystem());
      Game.add(new LevelEditorSystem());
    }

    Game.network()
        .addConnectionListener(
            new ConnectionListener() {
              @Override
              public void onConnected() {
                Game.windowTitle("System Recovery Client - " + PreRunConfiguration.username());
              }

              @Override
              public void onDisconnected(String reason) {
                SystemRecoveryMusic.resetClientAudio();
              }
            });
  }
}
