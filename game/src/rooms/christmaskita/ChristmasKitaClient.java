package rooms.christmaskita;

import engine.Game;
import feature.components.Debugger;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;

/** Client-side setup for the Christmas Kita room. */
public final class ChristmasKitaClient {

  private ChristmasKitaClient() {}

  /** Registers client-side systems. */
  public static void clientSetup() {
    Game.remove(AttributeBarSystem.class);
    if (ChristmasKita.DEBUG_MODE) {
      Game.add(new Debugger());
      Game.add(new DebugDrawSystem());
      Game.add(new LevelEditorSystem());
    }
  }
}
