package feature.leveleditor.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import feature.leveleditor.standalone.EditorProjects;
import feature.leveleditor.standalone.GameExporter;
import feature.leveleditor.standalone.StandaloneEditor;
import feature.prefabs.types.GameInfoPrefab;
import feature.systems.LevelEditorSystem;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Bar of the standalone level editor with the edited project: it opens the list of projects and the
 * resources of the project, plays the level from its start and exports it as a game.
 */
public final class ProjectBar extends Table {

  private static final float WIDTH = 380f;
  private static final float DELETE_CONFIRM_SECONDS = 3f;

  private final TextButton projectButton = EditorTheme.button("", EditorTheme.Variant.DEFAULT, 14);
  private String shownProject;

  /** Creates the bar. */
  public ProjectBar() {
    setTouchable(Touchable.enabled);
    setBackground(EditorTheme.panel());
    pad(4f);
    defaults().height(EditorTheme.CONTROL_HEIGHT).padRight(4f);
    EditorTheme.tooltip(projectButton, "Projects");
    EditorTheme.onChange(projectButton, ProjectBar::showProjects);
    TextButton resources = EditorTheme.button("Resources", EditorTheme.Variant.DEFAULT, 14);
    EditorTheme.tooltip(resources, "Images and sounds of this project");
    EditorTheme.onChange(resources, ResourceBrowser::manage);
    TextButton play = EditorTheme.button("Play", EditorTheme.Variant.DEFAULT, 14);
    EditorTheme.tooltip(play, "Play the level from its start (F4 opens the editor again)");
    EditorTheme.onChange(
        play,
        () -> {
          EditorTheme.hideTooltips();
          StandaloneEditor.playFromStart();
        });
    TextButton export = EditorTheme.button("Export", EditorTheme.Variant.PRIMARY, 14);
    EditorTheme.onChange(export, ProjectBar::showExport);
    add(projectButton).minWidth(140f);
    add(resources);
    add(play);
    add(export).padRight(0f);
  }

  @Override
  public void act(float delta) {
    String project = StandaloneEditor.project();
    if (!project.equals(shownProject)) {
      shownProject = project;
      projectButton.setText(project);
      pack();
    }
    super.act(delta);
  }

  private static void showProjects() {
    LevelEditorSystem.ui().ifPresent(ui -> ui.showModal(projectsPanel(), null));
  }

  private static Table projectsPanel() {
    EditorProjects projects = StandaloneEditor.projects();
    Table panel = modalPanel("Projects");

    TextField name = EditorTheme.textField(StandaloneEditor.project(), 14);
    name.setTextFieldListener((field, character) -> {
      if (character != '\r' && character != '\n') return;
      try {
        StandaloneEditor.renamed(projects.rename(StandaloneEditor.project(), field.getText()));
        showProjects();
      } catch (IOException | RuntimeException e) {
        LevelEditorSystem.showFeedback("Can not rename: " + e.getMessage(), Color.YELLOW);
      }
    });
    EditorTheme.tooltip(name, "Name of this project, Enter renames it");
    panel.add(name).width(WIDTH).height(EditorTheme.CONTROL_HEIGHT).padBottom(8f).row();

    Table list = new Table();
    list.top().left();
    for (String project : projects.names()) {
      if (project.equals(StandaloneEditor.project())) continue;
      list.add(projectRow(projects, project)).growX().height(30f).row();
    }
    if (!list.hasChildren()) {
      list.add(EditorTheme.label("No other projects", 13, EditorTheme.TEXT_DISABLED)).left();
    }
    panel.add(EditorTheme.scrollPane(list)).width(WIDTH).maxHeight(320f).padBottom(8f).row();

    TextButton create = EditorTheme.button("New Project", EditorTheme.Variant.PRIMARY, 14);
    EditorTheme.onChange(
        create,
        () -> {
          close();
          StandaloneEditor.open(projects.create("New Level"));
        });
    panel.add(create).left().height(EditorTheme.CONTROL_HEIGHT).padBottom(8f).row();
    panel
        .add(
            EditorTheme.label(
                "Drop .level files onto the window to import them as projects.",
                12,
                EditorTheme.TEXT_MUTED))
        .width(WIDTH)
        .getActor()
        .setWrap(true);
    return panel;
  }

  private static Table projectRow(EditorProjects projects, String project) {
    Table row = new Table();
    row.setTouchable(Touchable.enabled);
    TextButton open = EditorTheme.button(project, EditorTheme.Variant.GHOST, 14);
    open.getLabel().setAlignment(Align.left);
    EditorTheme.onChange(
        open,
        () -> {
          close();
          StandaloneEditor.open(project);
        });
    ImageButton delete =
        EditorTheme.iconButton(EditorTheme.icon("trash"), EditorTheme.Variant.GHOST, "Delete");
    boolean[] armed = {false};
    EditorTheme.onChange(
        delete,
        () -> {
          // The first click asks, a second one within a few seconds deletes.
          if (!armed[0]) {
            armed[0] = true;
            delete.getImage().setColor(EditorTheme.ERROR);
            LevelEditorSystem.showFeedback("Click again to delete " + project, EditorTheme.ERROR);
            delete.addAction(
                Actions.delay(
                    DELETE_CONFIRM_SECONDS,
                    Actions.run(() -> {
                      armed[0] = false;
                      delete.getImage().setColor(Color.WHITE);
                    })));
            return;
          }
          try {
            projects.delete(project);
          } catch (IOException e) {
            LevelEditorSystem.showFeedback("Can not delete: " + e.getMessage(), Color.YELLOW);
          }
          showProjects();
        });
    row.add(open).growX().fillX();
    row.add(delete).size(28f);
    return row;
  }

  private static void showExport() {
    LevelEditorSystem.ui().ifPresent(ui -> ui.showModal(exportPanel(), null));
  }

  private static Table exportPanel() {
    Table panel = modalPanel("Export Game");
    Optional<GameExporter.Kit> kit = GameExporter.kit();
    String gameName = gameName();
    panel.add(EditorTheme.boldLabel(gameName, 16, EditorTheme.TEXT)).left().padBottom(2f).row();
    panel
        .add(
            EditorTheme.label(
                "Change the name with the Game Info prefab.", 12, EditorTheme.TEXT_MUTED))
        .left()
        .padBottom(10f)
        .row();

    List<CheckBox> boxes = new ArrayList<>();
    Table systems = new Table();
    for (GameExporter.Target target : GameExporter.Target.values()) {
      CheckBox box = EditorTheme.checkBox();
      boolean available = kit.flatMap(k -> k.image(target)).isPresent();
      box.setChecked(available);
      box.setDisabled(!available);
      box.setUserObject(target);
      boxes.add(box);
      systems.add(box).padRight(4f);
      systems
          .add(
              EditorTheme.label(
                  target.displayName(),
                  14,
                  available ? EditorTheme.TEXT : EditorTheme.TEXT_DISABLED))
          .padRight(16f);
    }
    panel.add(systems).left().padBottom(10f).row();

    TextField destination = EditorTheme.textField(defaultDestination().toString(), 13);
    EditorTheme.tooltip(destination, "Folder the game is exported to");
    panel.add(destination).width(WIDTH).height(EditorTheme.CONTROL_HEIGHT).padBottom(10f).row();

    Label status =
        EditorTheme.label(
            kit.isEmpty() ? "Export only works in the downloaded editor." : "",
            13,
            EditorTheme.TEXT_MUTED);
    status.setWrap(true);
    TextButton export = EditorTheme.button("Export", EditorTheme.Variant.PRIMARY, 14);
    export.setDisabled(kit.isEmpty());
    TextButton showFolder = EditorTheme.button("Show Folder", EditorTheme.Variant.DEFAULT, 14);
    showFolder.setVisible(false);
    EditorTheme.onChange(
        showFolder, () -> folder(destination.getText()).ifPresent(ProjectBar::openFolder));
    EditorTheme.onChange(
        export,
        () -> {
          if (export.isDisabled() || kit.isEmpty()) return;
          List<GameExporter.Target> targets =
              boxes.stream()
                  .filter(CheckBox::isChecked)
                  .map(box -> (GameExporter.Target) box.getUserObject())
                  .toList();
          if (targets.isEmpty()) return;
          showFolder.setVisible(false);
          Optional<Path> chosen = folder(destination.getText());
          if (chosen.isEmpty()) {
            status.setText("Not a valid folder: " + destination.getText());
            status.setColor(EditorTheme.ERROR);
            return;
          }
          Path folder = chosen.get();
          export.setDisabled(true);
          String project = StandaloneEditor.project();
          // Copying the runtimes takes a while, the editor keeps running meanwhile.
          Thread thread =
              new Thread(
                  () -> {
                    String result;
                    boolean done = false;
                    try {
                      List<Path> archives =
                          GameExporter.export(
                              kit.get(),
                              StandaloneEditor.projects(),
                              project,
                              gameName,
                              targets,
                              folder,
                              step -> Gdx.app.postRunnable(() -> status.setText(step + " ...")));
                      result =
                          "Exported "
                              + String.join(
                                  ", ",
                                  archives.stream().map(a -> a.getFileName().toString()).toList());
                      done = true;
                    } catch (IOException | RuntimeException e) {
                      result = "Export failed: " + e.getMessage();
                    }
                    String message = result;
                    boolean succeeded = done;
                    Gdx.app.postRunnable(() -> {
                      status.setText(message);
                      status.setColor(succeeded ? EditorTheme.SUCCESS : EditorTheme.ERROR);
                      export.setDisabled(false);
                      showFolder.setVisible(succeeded);
                    });
                  },
                  "game-export");
          thread.setDaemon(true);
          status.setColor(EditorTheme.TEXT_MUTED);
          thread.start();
        });
    Table buttons = new Table();
    buttons.add(export).height(EditorTheme.CONTROL_HEIGHT).padRight(6f);
    buttons.add(showFolder).height(EditorTheme.CONTROL_HEIGHT);
    panel.add(buttons).left().padBottom(8f).row();
    panel.add(status).width(WIDTH).left();
    return panel;
  }

  private static String gameName() {
    try {
      Path level = StandaloneEditor.projects().levelFile(StandaloneEditor.project());
      return GameInfoPrefab.info(Files.readString(level, StandardCharsets.UTF_8)).name();
    } catch (IOException e) {
      return StandaloneEditor.project();
    }
  }

  // Windows copies paths with quotes ("Copy as path").
  private static Optional<Path> folder(String text) {
    String path = text.strip().replaceAll("^\"(.*)\"$", "$1").strip();
    if (path.isEmpty()) return Optional.empty();
    try {
      return Optional.of(Path.of(path));
    } catch (InvalidPathException e) {
      return Optional.empty();
    }
  }

  private static Path defaultDestination() {
    Path home = Path.of(System.getProperty("user.home"));
    Path documents = home.resolve("Documents");
    return (Files.isDirectory(documents) ? documents : home)
        .resolve(StandaloneEditor.TITLE + " Exports");
  }

  private static void openFolder(Path folder) {
    // AWT must not run on the render thread of the game.
    Thread thread =
        new Thread(
            () -> {
              try {
                if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                  Desktop.getDesktop().open(folder.toFile());
                  return;
                }
                boolean windows =
                    System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
                new ProcessBuilder(windows ? "explorer" : "xdg-open", folder.toString()).start();
              } catch (IOException | RuntimeException e) {
                Gdx.app.postRunnable(() ->
                    LevelEditorSystem.showFeedback(
                        "Can not open the folder " + folder, Color.YELLOW));
              }
            },
            "open-folder");
    thread.setDaemon(true);
    thread.start();
  }

  private static Table modalPanel(String title) {
    Table panel = new Table();
    panel.setTouchable(Touchable.enabled);
    panel.setBackground(EditorTheme.panel());
    panel.pad(12f);
    panel.top().left();
    Table header = new Table();
    header.add(EditorTheme.boldLabel(title, 17, EditorTheme.TEXT)).left();
    header.add().growX();
    ImageButton closeButton =
        EditorTheme.iconButton(EditorTheme.icon("close"), EditorTheme.Variant.GHOST, "Close (Esc)");
    EditorTheme.onChange(closeButton, ProjectBar::close);
    header.add(closeButton).size(28f);
    panel.add(header).width(WIDTH).padBottom(8f).row();
    return panel;
  }

  private static void close() {
    LevelEditorSystem.ui().ifPresent(LevelEditorUI::closeModal);
  }
}
