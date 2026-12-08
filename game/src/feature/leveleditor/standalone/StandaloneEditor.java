package feature.leveleditor.standalone;

import com.badlogic.gdx.graphics.Color;
import engine.Game;
import engine.game.ClientStarter;
import engine.game.GameStarter;
import engine.game.MainMenu;
import engine.game.ServerStarter;
import engine.game.WindowEventManager;
import engine.level.loader.DungeonLoader;
import engine.utils.ClipboardUtil;
import engine.utils.CustomAssets;
import feature.prefabs.GameFlags;
import feature.systems.LevelEditorSystem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The level editor as an application of its own: it edits the projects kept in its user data
 * directory ({@link EditorProjects}) instead of the levels of a game, and exports them as games
 * ({@link GameExporter}).
 *
 * <p>It opens the project used last, or a new one on the first start. Every change is saved to the
 * project right away.
 */
public final class StandaloneEditor {

  /** Name of the application. */
  public static final String TITLE = "Dungeon Level Editor";

  private static EditorProjects projects;
  private static String project;

  private StandaloneEditor() {}

  /**
   * Starts the editor on the project used last.
   *
   * @param args command-line arguments
   */
  static void start(String[] args) {
    projects = new EditorProjects(EditorProjects.userDataDirectory(TITLE));
    use(projects.last().orElseGet(() -> projects.create("My First Level")));
    Starters starters = DungeonLevelEditor.starters();
    GameStarter game =
        GameStarter.builder(windowTitle(), DungeonLevelEditor.class)
            .levelEditor(projects.levelFile(project).toString())
            .beforeLevelEditorStart(() ->
                WindowEventManager.registerFilesDroppedListener(StandaloneEditor::importFiles))
            .build();
    MainMenu.run(
        DungeonLevelEditor.withArgument(args, "--leveleditor"),
        game,
        starters.client(),
        starters.server());
  }

  /**
   * Returns whether the level editor runs as an application of its own.
   *
   * @return true in the standalone level editor
   */
  public static boolean active() {
    return projects != null;
  }

  /**
   * Returns the projects of the editor.
   *
   * @return the projects
   * @throws IllegalStateException if the standalone editor does not run
   */
  public static EditorProjects projects() {
    if (projects == null) throw new IllegalStateException("The standalone editor does not run");
    return projects;
  }

  /**
   * Returns the name of the edited project.
   *
   * @return the project name
   */
  public static String project() {
    return project;
  }

  // Points the level, the editor and the custom assets at a project.
  private static void use(String name) {
    project = name;
    projects.last(name);
    Path levelFile = projects.levelFile(name);
    DungeonLoader.levelFile(DungeonLevelEditor.LEVEL, levelFile.toString());
    LevelEditorSystem.levelFile(levelFile);
    CustomAssets.directory(projects.assets(name));
    Game.windowTitle(windowTitle());
  }

  private static String windowTitle() {
    return TITLE + " - " + project;
  }

  /**
   * Opens a project in the running editor.
   *
   * @param name project name
   */
  public static void open(String name) {
    use(name);
    restart();
    LevelEditorSystem.activateOnStart();
  }

  /**
   * Follows the rename of the edited project.
   *
   * @param name new name of the edited project
   */
  public static void renamed(String name) {
    use(name);
  }

  /**
   * Plays the level from its start, as players would: the editor closes, the level is loaded again
   * and every player starts at a start tile.
   */
  public static void playFromStart() {
    restart();
  }

  private static void restart() {
    LevelEditorSystem.active(false);
    GameFlags.clear();
    DungeonLoader.loadLevel(DungeonLevelEditor.LEVEL);
  }

  /**
   * Copies images and sounds into the edited project, e.g. files dropped onto the window. Their
   * paths are shown and the last one is copied to the clipboard, to be pasted into a property.
   *
   * @param paths paths of the files
   */
  public static void importFiles(String[] paths) {
    if (!LevelEditorSystem.active()) return;
    List<String> imported = new ArrayList<>();
    for (String path : paths) {
      Path file = Path.of(path);
      try {
        if (path.toLowerCase().endsWith(".level")) {
          open(projects.importLevel(file));
          LevelEditorSystem.showFeedback("Imported level as project " + project, Color.WHITE);
          return;
        }
        if (Files.isRegularFile(file)) imported.add(projects.importAsset(project, file));
      } catch (IOException | IllegalArgumentException e) {
        LevelEditorSystem.showFeedback(e.getMessage(), Color.YELLOW);
        return;
      }
    }
    if (imported.isEmpty()) return;
    ClipboardUtil.copyToClipboard(imported.getLast());
    LevelEditorSystem.showFeedback(
        "Imported " + String.join(", ", imported) + " (copied to the clipboard)", Color.WHITE);
  }

  /**
   * Returns the problem preventing an export of the edited project.
   *
   * @return the problem, empty if it can be exported
   */
  public static Optional<String> exportProblem() {
    return GameExporter.kit().isEmpty()
        ? Optional.of("Export only works in the downloaded editor, not when run from Gradle")
        : Optional.empty();
  }

  /**
   * Server and client configuration of the levels.
   *
   * @param server server configuration
   * @param client client configuration
   */
  record Starters(ServerStarter server, ClientStarter client) {}
}
