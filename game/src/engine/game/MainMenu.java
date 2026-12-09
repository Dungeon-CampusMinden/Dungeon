package engine.game;

import engine.Game;
import engine.level.loader.DungeonLoader;
import engine.utils.logging.DungeonLogger;
import feature.components.Debugger;
import feature.entities.HeroBuilder;
import feature.save.GameSaves;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Reusable entry point that boots an explicit project behind a {@link MainMenuScreen main menu}.
 *
 * <p>An explicit project's {@code main} method only needs to set up logging, create a {@link
 * GameStarter} (menu/hosting integration), a {@link ClientStarter} and a {@link ServerStarter}, and
 * hand them together with the program arguments to {@link #run(String[], GameStarter,
 * ClientStarter, ServerStarter)}. {@code MainMenu} then decides whether this process is a dedicated
 * server or a client, applies the appropriate configuration, and starts the application.
 *
 * <p>The normal client runs behind the menu, and the "Host Game" option launches a dedicated server
 * in a separate process. If the {@link GameStarter} configures a {@link
 * GameStarter.Builder#levelEditor(String) level-editor path}, the hidden level-editor menu entry
 * and the {@code --leveleditor} launch flag run the server and client role in a single process.
 *
 * <p>Example:
 *
 * <pre>{@code
 * public static void main(String[] args) {
 *   setupLogging();
 *   GameStarter game = GameStarter.builder("My Game", MyGame.class).build();
 *   ServerStarter server = ServerStarter.builder(MyGame::serverSetup).build();
 *   ClientStarter client = ClientStarter.builder(server, MyGame::clientSetup).build();
 *   MainMenu.run(args, game, client, server);
 * }
 * }</pre>
 */
public final class MainMenu {

  /** Resource that, when present and containing {@link #SERVER_PROPERTY}, forces server mode. */
  private static final String APPLICATION_PROPERTIES = "/application.properties";

  /** Property key in {@link #APPLICATION_PROPERTIES} that marks a server distribution. */
  private static final String SERVER_PROPERTY = "server";

  private static final String LEVEL_EDITOR_ARGUMENT = "--leveleditor";

  // Set on a restarted client that lost the connection to its server, so its menu explains why.
  private static final String DISCONNECTED_PROPERTY = "dungeon.menu.disconnected";

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(MainMenu.class);

  private static boolean shown;
  private static boolean reopenRequested;
  private static boolean disconnected;

  private MainMenu() {}

  /**
   * Boots the project: runs as a dedicated server if {@link #shouldRunMpServer(String[])}, starts
   * the level editor in a single process for {@code --leveleditor}, otherwise configures the client
   * and shows the main menu.
   *
   * <p>The {@link GameStarter#language() configured language} is applied first, so the menu and the
   * launched game are already shown in the desired language. A dedicated server always installs
   * {@link ServerLifecycle}, so a stopped server still finishes its tracking session.
   *
   * @param args the program arguments (checked for server and level-editor mode flags)
   * @param game the menu/hosting integration
   * @param client the multiplayer client configuration
   * @param server the dedicated server configuration
   */
  public static void run(
      String[] args, GameStarter game, ClientStarter client, ServerStarter server) {
    if (shouldRunMpServer(args)) {
      Game.localization().currentLanguage(game.language());
      Game.windowTitle(game.title());
      game.saveGameId().ifPresent(id -> GameSaves.startServer(id, args));
      server.apply();
      ServerLifecycle.install(game.title() + " server stopped");
      Game.run();
      return;
    }

    if (containsArgument(args, LEVEL_EDITOR_ARGUMENT)) {
      String pathToLevels =
          game.levelEditorLevelPath()
              .orElseThrow(() ->
                  new IllegalStateException(
                      "Level editor launch requested, but no level-editor path is configured."));
      Game.localization().currentLanguage(game.language());
      Game.windowTitle(game.title());
      client.apply();
      game.beforeLevelEditorStart();
      applyLevelEditor(client, server, pathToLevels);
      Game.run();
      return;
    }

    run(game, client, server, args);
  }

  /**
   * Configures the client and shows the menu for an application that handles server mode itself.
   *
   * <p>{@link #reopen()} starts the {@link GameStarter#serverMainClass() main class} again without
   * arguments.
   *
   * @param game the menu/hosting integration
   * @param client the multiplayer client configuration
   */
  public static void run(GameStarter game, ClientStarter client) {
    run(game, client, null, new String[0]);
  }

  /**
   * Returns whether this process started behind the main menu, so {@link #reopen()} leads back to
   * it.
   *
   * @return true if the main menu was shown at startup
   */
  public static boolean canReopen() {
    return shown;
  }

  /**
   * Returns to the main menu by closing the game and starting it again with the same arguments.
   * Hosting ends as on quitting: the hosted server saves and stops before the new process starts.
   */
  public static void reopen() {
    reopenRequested = true;
    Game.exit("Back to the main menu");
  }

  /**
   * Returns to the main menu after the connection to the server was lost. The restarted menu tells
   * the player why the game closed.
   *
   * @param reason the logged reason of the disconnect
   */
  static void reopenDisconnected(String reason) {
    disconnected = true;
    reopenRequested = true;
    Game.exit(reason);
  }

  /**
   * Says once whether this process was restarted because the connection to the server was lost.
   *
   * @return true on the first call in such a process
   */
  static boolean takeDisconnectedNotice() {
    return Boolean.parseBoolean(System.clearProperty(DISCONNECTED_PROPERTY));
  }

  private static void run(
      GameStarter game, ClientStarter client, ServerStarter server, String[] args) {
    Game.localization().currentLanguage(game.language());
    Game.windowTitle(game.title());
    // A title can depend on the language chosen in the menu or the in-game settings.
    Game.localization().registerLanguageChangeListener(language -> Game.windowTitle(game.title()));
    game.saveGameId().ifPresent(GameSaves::prefillPlayerName);
    client.apply();
    Runnable levelEditorLauncher =
        server == null
            ? null
            : game.levelEditorLevelPath()
                .<Runnable>map(path -> {
                  return () -> {
                    game.beforeLevelEditorStart();
                    applyLevelEditor(client, server, path);
                  };
                })
                .orElse(null);
    GameLoop.initialScreen(() -> new MainMenuScreen(game, levelEditorLauncher));
    shown = true;
    Game.run();
    if (reopenRequested) relaunch(game.serverMainClass(), args);
  }

  // Starts this program again in a new JVM. Debugger and other agents stay with the old process.
  // The output goes nowhere: a launcher like Gradle closes the inherited pipe once this process
  // ended, and a JVM that writes into it while starting dies of SIGPIPE.
  private static void relaunch(Class<?> mainClass, String[] args) {
    List<String> command = new ArrayList<>();
    command.add(ServerProcess.javaExecutable());
    ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
        .filter(argument -> !argument.startsWith("-agent") && !argument.startsWith("-javaagent"))
        .filter(argument -> !argument.startsWith("-D" + DISCONNECTED_PROPERTY + "="))
        .forEach(command::add);
    if (disconnected) command.add("-D" + DISCONNECTED_PROPERTY + "=true");
    command.add("-cp");
    command.add(System.getProperty("java.class.path"));
    command.add(mainClass.getName());
    if (args != null) Collections.addAll(command, args);
    try {
      new ProcessBuilder(command)
          .redirectOutput(Redirect.DISCARD)
          .redirectError(Redirect.DISCARD)
          .start();
    } catch (IOException e) {
      LOGGER.error("Can not restart the game for the main menu", e);
    }
  }

  /**
   * Runs the server and the client role in a single process and enables the level editor.
   *
   * <p>Everything is taken from the two multiplayer starters: the authoritative configuration
   * (levels, registrations, per-frame callback, character class) from the {@link ServerStarter} and
   * the client systems from the already applied {@link ClientStarter}. Only the level output path
   * is specific to the level editor.
   *
   * @param client the client configuration, already applied
   * @param server the server configuration
   * @param pathToLevels the default folder used to construct the initial level save file path
   */
  private static void applyLevelEditor(
      ClientStarter client, ServerStarter server, String pathToLevels) {
    GameLoop.skipStandaloneCharacterSelection();
    PreRunConfiguration.multiplayerEnabled(false);
    PreRunConfiguration.isNetworkServer(true);
    PreRunConfiguration.networkPort(server.port);
    PreRunConfiguration.multiplayerCharacterClass(server.primaryCharacterClass());

    // The menu has already registered client-side handlers. Replace them with authoritative ones.
    DungeonLoader.clearLevelOrder();
    server.applyShared();
    Game.reconfigureNetworkHandler();
    Game.userOnFrame(server.onFrame());
    Game.userOnSetup(() -> {
      server.onSetup().execute();
      client.onSetup().execute();
      Game.add(
          HeroBuilder.builder()
              .characterClass(server.primaryCharacterClass())
              .isLocalPlayer(true)
              .username(PreRunConfiguration.username())
              .build());
      Game.add(new Debugger());
      Game.add(new DebugDrawSystem());
      Game.add(new LevelEditorSystem(pathToLevels));
      LevelEditorSystem.activateOnStart();
    });
  }

  /**
   * Decides whether this process should run as a dedicated multiplayer server.
   *
   * <p>This is the case when the program arguments contain {@link ServerProcess#SERVER_ARGUMENT}
   * (used by the dev server task and by the hosting child process) or when a packaged server
   * distribution bundles an {@code application.properties} resource that contains the {@code
   * server} key.
   *
   * @param args the program arguments
   * @return {@code true} if the process should run as a server
   */
  private static boolean shouldRunMpServer(String[] args) {
    if (args != null) {
      for (String arg : args) {
        if (ServerProcess.SERVER_ARGUMENT.equals(arg)) {
          return true;
        }
      }
    }
    return serverPropertyPresent();
  }

  private static boolean containsArgument(String[] args, String expected) {
    if (args == null) {
      return false;
    }
    for (String arg : args) {
      if (expected.equals(arg)) {
        return true;
      }
    }
    return false;
  }

  private static boolean serverPropertyPresent() {
    try (InputStream propertiesStream =
        MainMenu.class.getResourceAsStream(APPLICATION_PROPERTIES)) {
      if (propertiesStream == null) {
        return false;
      }
      Properties properties = new Properties();
      properties.load(propertiesStream);
      return properties.containsKey(SERVER_PROPERTY);
    } catch (IOException e) {
      return false;
    }
  }
}
