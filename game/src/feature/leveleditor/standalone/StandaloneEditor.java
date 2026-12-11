package feature.leveleditor.standalone;

import com.badlogic.gdx.graphics.Color;
import engine.Game;
import engine.game.ClientStarter;
import engine.game.GameStarter;
import engine.game.MainMenu;
import engine.game.ServerStarter;
import engine.game.WindowEventManager;
import engine.level.DungeonLevel;
import engine.level.loader.DungeonLoader;
import engine.utils.CustomAssets;
import engine.utils.components.draw.TextureMap;
import feature.leveleditor.LevelProblems;
import feature.leveleditor.Resource;
import feature.leveleditor.ResourceKind;
import feature.leveleditor.ui.LevelEditorUI;
import feature.leveleditor.ui.ResourceBrowser;
import feature.leveleditor.ui.ResourceThumbnail;
import feature.prefabs.GameFlags;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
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
   * Starts the editor on the project used last, or on a new one if its level can not be read.
   *
   * @param args command-line arguments
   */
  static void start(String[] args) {
    projects = new EditorProjects(EditorProjects.userDataDirectory(TITLE));
    use(
        projects
            .last()
            .filter(projects::readable)
            .orElseGet(() -> projects.create("My First Level")));
    // Remembered once loaded, a level that breaks the loading is not opened on every start.
    projects.forgetLast();
    Game.userOnLevelLoad(firstLoad -> projects.last(project));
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
   * Opens a project in the running editor, unless its level can not be read.
   *
   * @param name project name
   */
  public static void open(String name) {
    LevelEditorSystem.ui().ifPresent(LevelEditorUI::closeModal);
    if (!projects.readable(name)) {
      LevelEditorSystem.showFeedback("Can not read the level of " + name, Color.YELLOW);
      return;
    }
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
   * Copies images and sounds into the edited project, e.g. files dropped onto the window, and
   * imports level files as projects. The last imported level is opened first, so images and sounds
   * dropped with it are copied into its project.
   *
   * @param paths paths of the files
   */
  public static void importFiles(String[] paths) {
    if (!LevelEditorSystem.active()) return;
    List<Path> files = new ArrayList<>();
    List<String> imported = new ArrayList<>();
    List<Resource> added = new ArrayList<>();
    List<String> problems = new ArrayList<>();
    for (String path : paths) {
      try {
        Path file = Path.of(path);
        if (path.toLowerCase().endsWith(".level")) {
          imported.add(projects.importLevel(file));
        } else {
          files.add(file);
        }
      } catch (IOException | IllegalArgumentException e) {
        problems.add(e.getMessage());
      }
    }
    if (!imported.isEmpty()) open(imported.getLast());
    for (Path file : files) {
      if (!Files.isRegularFile(file)) continue;
      try {
        String asset = projects.importAsset(project, file);
        ResourceKind.of(asset).ifPresent(kind -> added.add(new Resource(kind, asset, true)));
      } catch (IOException | IllegalArgumentException e) {
        problems.add(e.getMessage());
      }
    }
    // Prefabs that missed one of the files have it now.
    added.forEach(StandaloneEditor::forget);
    if (!added.isEmpty()) LevelProblems.levelChanged();
    List<String> report = new ArrayList<>(problems);
    if (!added.isEmpty()) {
      report.addFirst(
          "Added " + String.join(", ", added.stream().map(Resource::fileName).toList()));
    }
    if (!imported.isEmpty()) {
      report.addFirst(
          (imported.size() == 1 ? "Imported level as project " : "Imported levels as projects ")
              + String.join(", ", imported));
    }
    if (report.isEmpty()) return;
    String message = String.join(". ", report);
    LevelEditorSystem.showFeedback(message, problems.isEmpty() ? Color.WHITE : Color.YELLOW);
    ResourceBrowser.added(added, message, problems.isEmpty());
  }

  /**
   * Renames an image or sound of the edited project, also in the properties of the level that use
   * it.
   *
   * @param resource the file
   * @param wanted new name, without extension
   * @return the renamed file
   * @throws IOException if the file can not be renamed
   * @throws IllegalArgumentException if the name is taken
   */
  public static Resource renameResource(Resource resource, String wanted) throws IOException {
    String path = projects.renameAsset(project, resource.path(), wanted);
    if (path.equals(resource.path())) return resource;
    Resource renamed = new Resource(resource.kind(), path, true);
    forget(resource);
    Optional<DungeonLevel> level =
        Game.currentLevel().filter(DungeonLevel.class::isInstance).map(DungeonLevel.class::cast);
    if (level.isPresent()) {
      List<String> changed = resource.renameIn(level.get(), renamed.value());
      if (!changed.isEmpty()) {
        level.get().prefabRuntimeState().discard(changed);
        PrefabSpawner.batch(() -> {
          for (PrefabSide side : PrefabSide.localSides()) PrefabSpawner.sync(level.get(), side);
        });
      }
    }
    LevelEditorSystem.levelChanged();
    return renamed;
  }

  /**
   * Deletes an image or sound of the edited project. Prefabs using it miss it afterwards.
   *
   * @param resource the file
   * @throws IOException if the file can not be deleted
   */
  public static void deleteResource(Resource resource) throws IOException {
    projects.deleteAsset(project, resource.path());
    forget(resource);
    LevelProblems.levelChanged();
  }

  // Drops what was loaded from a file, or found missing, so it is read again.
  private static void forget(Resource resource) {
    TextureMap.instance().remove(resource.path());
    ResourceThumbnail.forget(resource.path());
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
