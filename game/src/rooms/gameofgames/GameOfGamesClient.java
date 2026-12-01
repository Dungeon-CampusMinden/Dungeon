package rooms.gameofgames;

import engine.Game;
import engine.game.PreRunConfiguration;
import engine.network.ConnectionListener;
import feature.components.Debugger;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;

/** Client-side setup for Game of Games. */
public final class GameOfGamesClient {

  private GameOfGamesClient() {}

  /** Registers client-side handlers and systems for Game of Games. */
  public static void clientSetup() {
    Game.remove(AttributeBarSystem.class);

    if (GameOfGames.DEBUG_MODE) {
      Game.add(new Debugger());
      Game.add(new DebugDrawSystem());
      Game.add(new LevelEditorSystem());
    }

    Game.network()
        .addConnectionListener(
            new ConnectionListener() {
              @Override
              public void onConnected() {
                Game.windowTitle("Game of Games Client - " + PreRunConfiguration.username());
              }

              @Override
              public void onDisconnected(String reason) {}
            });
  }
}
