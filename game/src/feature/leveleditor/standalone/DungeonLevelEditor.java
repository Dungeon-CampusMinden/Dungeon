package feature.leveleditor.standalone;

import engine.Game;
import engine.game.ClientStarter;
import engine.game.ECSManagement;
import engine.game.GameStarter;
import engine.game.MainMenu;
import engine.game.ServerStarter;
import engine.language.Language;
import engine.language.Localization;
import engine.level.DungeonLevel;
import engine.level.loader.DungeonLoader;
import engine.utils.Tuple;
import engine.utils.logging.DungeonLoggerConfig;
import feature.emote.EmoteSystem;
import feature.entities.HeroController;
import feature.prefabs.types.GameInfoPrefab;
import feature.save.GameSaves;
import feature.systems.AttributeBarSystem;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.logging.Level;
import java.util.stream.Stream;

/**
 * Entry point of the standalone level editor, which also runs the games exported from it.
 *
 * <p>Without game content it opens the level editor on the project used last, see {@link
 * StandaloneEditor}. An exported game has its content on the classpath, see {@link GameExporter}:
 * the level {@link #CONTENT_LEVEL} and its custom assets. It then runs as that game, with the main
 * menu described by the {@link GameInfoPrefab} of the level.
 */
public final class DungeonLevelEditor {

  /** Classpath resource of the level of an exported game. */
  public static final String CONTENT_LEVEL = "custom-game/" + EditorProjects.LEVEL_FILE;

  /** Name of the level of the projects and exported games. */
  static final String LEVEL = "custom";

  private DungeonLevelEditor() {}

  /**
   * Starts the level editor, or the exported game.
   *
   * @param args command-line arguments; {@code --server} starts a dedicated server of the game
   */
  public static void main(String[] args) {
    DungeonLoggerConfig.builder()
        .consoleLevel(Level.WARNING)
        .enableConsole(true)
        .enableFile(false)
        .build();
    Optional<String> content = contentLevel();
    if (content.isPresent()) {
      playGame(args, content.get());
    } else {
      StandaloneEditor.start(args);
    }
  }

  private static Optional<String> contentLevel() {
    try (InputStream level = DungeonLevelEditor.class.getResourceAsStream("/" + CONTENT_LEVEL)) {
      if (level == null) return Optional.empty();
      return Optional.of(new String(level.readAllBytes(), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new IllegalStateException("Can not read the level of the game", e);
    }
  }

  private static void playGame(String[] args, String level) {
    GameInfoPrefab.Info info = GameInfoPrefab.info(level);
    DungeonLoader.levelFile(LEVEL, "jar:/" + CONTENT_LEVEL);
    GameSaves.directory(EditorProjects.userDataDirectory(info.name()));
    StandaloneEditor.Starters starters = starters();
    GameStarter game =
        GameStarter.builder(info.name(), DungeonLevelEditor.class)
            .accentColor(info.accentColor())
            .language(info.language())
            .backgroundImage(info.menuBackground().orElse(null))
            .menuMusic(info.menuMusic().orElse(null))
            .saveGame(EditorProjects.fileName(info.name()).replace(' ', '-').toLowerCase())
            .build();
    MainMenu.run(args, game, starters.client(), starters.server());
  }

  /**
   * Creates the multiplayer starters of the level, the same for editing and playing.
   *
   * @return the server and client starters
   */
  static StandaloneEditor.Starters starters() {
    ServerStarter server =
        ServerStarter.builder(DungeonLevelEditor::serverSetup)
            .levels(Tuple.of(LEVEL, DungeonLevel.class))
            .onConfigure(DungeonLevelEditor::initLocalization)
            .onFrame(HeroController::drainAndApplyInputs)
            .build();
    ClientStarter client =
        ClientStarter.builder(server, () -> Game.remove(AttributeBarSystem.class))
            .levels(Tuple.of(LEVEL, DungeonLevel.class))
            .initLocalization(DungeonLevelEditor::initLocalization)
            .build();
    return new StandaloneEditor.Starters(server, client);
  }

  /**
   * Appends an argument to the command-line arguments if it is missing.
   *
   * @param args command-line arguments
   * @param argument argument to add
   * @return the arguments with the argument
   */
  static String[] withArgument(String[] args, String argument) {
    if (Arrays.asList(args).contains(argument)) return args;
    return Stream.concat(Arrays.stream(args), Stream.of(argument)).toArray(String[]::new);
  }

  private static void initLocalization() {
    Localization localization = Game.localization();
    localization.registerTranslationFile(Language.DE, "language/escapeRoom/de.json");
    localization.registerTranslationFile(Language.EN, "language/escapeRoom/en.json");
  }

  private static void serverSetup() {
    ECSManagement.remove(AttributeBarSystem.class);
    ECSManagement.add(new EmoteSystem());
  }
}
