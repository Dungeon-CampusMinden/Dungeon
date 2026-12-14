package feature.leveleditor.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.sound.Sounds;
import engine.utils.Cursors;
import engine.utils.CustomAssets;
import engine.utils.Scene2dElementFactory;
import feature.leveleditor.Resource;
import feature.leveleditor.ResourceKind;
import feature.leveleditor.standalone.StandaloneEditor;
import feature.systems.LevelEditorSystem;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Window of the files a level can use, shown above the level editor: the images and sounds added to
 * the project of the standalone editor ("Custom") and the game's own ("Dungeon"), in tabs and
 * searchable by name. The game's files are shown by folder, or all files below a folder at once.
 *
 * <p>It either picks a file of one kind for a property ({@link #pick}) and closes on the click on a
 * file, or manages the files of the project ({@link #manage}): adds, renames and deletes them.
 */
public final class ResourceBrowser {

  private static final int COLUMNS = 7;
  private static final float TILE_WIDTH = 80f;
  private static final float THUMBNAIL_SIZE = 60f;
  private static final float TILE_PAD = 2f;
  private static final float MAX_GRID_HEIGHT = 520f;
  // Height of the window around the grid, with the details of the selected file.
  private static final float CHROME_HEIGHT = 380f;
  // Room for the scroll bar next to the grid.
  private static final float SCROLL_BAR_SPACE = 14f;
  private static final float WIDTH = COLUMNS * (TILE_WIDTH + 2 * TILE_PAD) + SCROLL_BAR_SPACE;
  private static final float DETAIL_SIZE = 72f;
  private static final float ACTIONS_WIDTH = 150f;

  // The window while it is shown.
  private static ResourceBrowser shown;
  // Whether the system's file dialog is open.
  private static boolean choosingFiles;

  // The kind of file picked, null while managing all files.
  private final ResourceKind kind;
  private final boolean optional;
  private final Consumer<String> onPick;
  private final String pickedValue;

  private final boolean customAvailable = CustomAssets.directory().isPresent();
  private final Table panel = new Table();
  private final Table tabs = new Table();
  private final TextField search = EditorTheme.textField("", 14);
  private final Table grid = new Table();
  private final ScrollPane pane = EditorTheme.scrollPane(grid);
  // The open folder above the grid, and the grid.
  private final Table browse = new Table();
  private final Table location = new Table();
  private final CheckBox subfolders = EditorTheme.checkBox();
  private final Label info = EditorTheme.label("", 13, EditorTheme.TEXT_MUTED);
  private final Table details = new Table();
  private final Label message = EditorTheme.label("", 13, EditorTheme.TEXT_MUTED);
  private boolean customTab;
  // The open folder of the game's files, empty for the top.
  private String folder = "";
  // The selected file while managing them.
  private Resource selected;
  // The tile to scroll into view after the next layout.
  private Actor reveal;
  // Tiles in the current row of the grid.
  private int column;
  private long previewSound = -1;

  private ResourceBrowser(
      ResourceKind kind, boolean optional, String pickedValue, Consumer<String> onPick) {
    this.kind = kind;
    this.optional = optional;
    this.pickedValue = pickedValue;
    this.onPick = onPick;
  }

  /**
   * Shows the window to pick a file for a property.
   *
   * @param kind kind of the file
   * @param optional whether no file can be picked, which is passed as an empty value
   * @param value current value of the property, highlighted and scrolled into view
   * @param onPick called with the value naming the picked file, after the window closed
   */
  public static void pick(
      ResourceKind kind, boolean optional, String value, Consumer<String> onPick) {
    ResourceBrowser browser =
        new ResourceBrowser(
            Objects.requireNonNull(kind, "kind"),
            optional,
            Objects.requireNonNull(value, "value"),
            Objects.requireNonNull(onPick, "onPick"));
    boolean custom =
        browser.customAvailable
            && Resource.customFiles().stream().anyMatch(resource -> resource.kind() == kind);
    browser.show(custom);
  }

  /** Shows the window to manage the files added to the project of the standalone editor. */
  public static void manage() {
    ResourceBrowser browser = new ResourceBrowser(null, false, "", null);
    browser.show(browser.customAvailable);
  }

  /**
   * Shows files that were just added to the project, if the window is open.
   *
   * @param added the added files
   * @param report what was added and what could not be added
   * @param complete whether every file could be added
   */
  public static void added(List<Resource> added, String report, boolean complete) {
    if (shown == null || !shown.customAvailable) return;
    shown.tell(report, complete ? EditorTheme.SUCCESS : EditorTheme.WARNING);
    if (added.isEmpty()) return;
    shown.customTab = true;
    shown.updateTabs();
    shown.search.setText("");
    if (shown.managing()) shown.selected = added.getLast();
    shown.rebuild(added.getLast());
    shown.showDetails();
  }

  /** Closes the window, if it is shown. */
  public static void close() {
    if (shown == null) return;
    shown = null;
    LevelEditorSystem.ui().ifPresent(LevelEditorUI::closeModal);
  }

  private boolean managing() {
    return onPick == null;
  }

  private void show(boolean custom) {
    LevelEditorUI ui = LevelEditorSystem.ui().orElse(null);
    Stage stage = ui == null ? null : ui.getStage();
    if (stage == null) return;
    customTab = custom;

    panel.setTouchable(Touchable.enabled);
    panel.setBackground(EditorTheme.panel());
    panel.pad(12f);
    panel.top().left();

    Table header = new Table();
    String title = managing() ? "Resources" : "Choose " + kind.displayName();
    header.add(EditorTheme.boldLabel(title, 17, EditorTheme.TEXT)).left();
    info.setEllipsis(true);
    header.add(info).left().padLeft(10f).padTop(2f).growX().minWidth(0f);
    ImageButton closeButton =
        EditorTheme.iconButton(EditorTheme.icon("close"), EditorTheme.Variant.GHOST, "Close (Esc)");
    EditorTheme.onChange(closeButton, ResourceBrowser::close);
    header.add(closeButton).size(28f);
    panel.add(header).width(WIDTH).padBottom(8f).row();

    if (customAvailable) panel.add(tabs).width(WIDTH).padBottom(8f).row();

    Table toolbar = new Table();
    search.setMessageText("Search by name");
    EditorTheme.onChange(search, () -> rebuild(null));
    toolbar.add(EditorTheme.searchField(search)).growX().height(EditorTheme.CONTROL_HEIGHT);
    if (StandaloneEditor.active()) {
      TextButton add = EditorTheme.button("Add Files", EditorTheme.Variant.DEFAULT, 14);
      EditorTheme.tooltip(add, "Copy images (.png, .jpg) and sounds (.wav) into the project");
      EditorTheme.onChange(add, ResourceBrowser::chooseFiles);
      toolbar.add(add).height(EditorTheme.CONTROL_HEIGHT).padLeft(6f);
    }
    panel.add(toolbar).width(WIDTH).padBottom(8f).row();

    subfolders.setText("Flatten subfolders");
    subfolders.getLabelCell().padLeft(6f);
    EditorTheme.tooltip(subfolders, "Show the files of all folders inside this one too");
    EditorTheme.onChange(subfolders, () -> rebuild(null));
    float gridHeight = Math.max(160f, Math.min(MAX_GRID_HEIGHT, stage.getHeight() - CHROME_HEIGHT));
    grid.top().left();
    panel.add(browse).width(WIDTH).height(gridHeight + EditorTheme.CONTROL_HEIGHT + 6f).row();
    updateTabs();

    if (managing()) {
      panel.add(EditorTheme.divider()).width(WIDTH).height(1f).padTop(8f).padBottom(8f).row();
      details.top().left();
      panel.add(details).width(WIDTH).height(DETAIL_SIZE).row();
    }
    message.setWrap(true);
    panel.add(message).width(WIDTH).padTop(6f).left().row();
    if (StandaloneEditor.active()) {
      panel
          .add(
              EditorTheme.label(
                  "Hint: Add resources by dropping them onto the window",
                  12,
                  EditorTheme.TEXT_DISABLED))
          .left()
          .padTop(4f);
    }

    Resource current = current();
    if (current != null && !current.custom()) folder = current.folder();
    shown = this;
    ui.showModal(panel, this::closed);
    rebuild(current);
    showDetails();
    describe(null);
    stage.setScrollFocus(pane);
    EditorTheme.focusLater(search);
  }

  private void closed() {
    stopSound();
    if (shown == this) shown = null;
  }

  // Shows the tabs, and the open folder above the grid for the game's files.
  private void updateTabs() {
    if (customAvailable) {
      tabs.clearChildren();
      tab("Custom", true);
      tab("Dungeon", false);
    }
    browse.clearChildren();
    if (!customTab)
      browse.add(location).growX().height(EditorTheme.CONTROL_HEIGHT).padBottom(6f).row();
    browse.add(pane).grow();
  }

  private void tab(String name, boolean custom) {
    boolean active = customTab == custom;
    Button button = new Button(EditorTheme.tabStyle(active));
    button.setUserObject(Cursors.INTERACT);
    button.pad(0f, 12f, 0f, 12f);
    button.add(EditorTheme.boldLabel(name, 14, active ? EditorTheme.SELECTION : EditorTheme.TEXT));
    EditorTheme.onChange(
        button,
        () -> {
          if (customTab == custom) return;
          customTab = custom;
          updateTabs();
          rebuild(current());
        });
    tabs.add(button).height(EditorTheme.CONTROL_HEIGHT).growX().uniformX().pad(0f, 1f, 0f, 1f);
  }

  // The file to show when the view changes: the selected or the picked one.
  private Resource current() {
    return managing() ? selected : Resource.find(kind, pickedValue).orElse(null);
  }

  private void open(String opened) {
    folder = opened;
    rebuild(null);
  }

  // The path to the open folder, each part opens its folder.
  private void showLocation() {
    location.clearChildren();
    Table path = new Table();
    crumb(path, "Dungeon", "");
    if (!folder.isEmpty()) {
      String[] names = folder.split("/");
      for (int index = 0; index < names.length; index++) {
        path.add(EditorTheme.label("/", 14, EditorTheme.TEXT_DISABLED)).padLeft(2f).padRight(2f);
        crumb(path, names[index], String.join("/", Arrays.copyOf(names, index + 1)));
      }
    }
    location.add(path).left().expandX();
    location.add(subfolders).right().padRight(4f);
  }

  private void crumb(Table path, String name, String target) {
    if (target.equals(folder)) {
      path.add(EditorTheme.boldLabel(name, 14, EditorTheme.TEXT)).padLeft(8f).padRight(8f);
      return;
    }
    TextButton button = EditorTheme.button(name, EditorTheme.Variant.GHOST, 14);
    EditorTheme.onChange(button, () -> open(target));
    path.add(button).height(EditorTheme.CONTROL_HEIGHT);
  }

  // Whether a folder is the open one or inside it.
  private boolean inOpenFolder(String path) {
    return folder.isEmpty() || path.equals(folder) || path.startsWith(folder + "/");
  }

  // The folder in the open one that holds a folder inside it.
  private String subfolder(String path) {
    int slash = path.indexOf('/', folder.isEmpty() ? 0 : folder.length() + 1);
    return slash < 0 ? path : path.substring(0, slash);
  }

  // Lists the files of the open tab that match the search, by section. The game's files are shown
  // by folder, unless they are searched or the files of the subfolders are shown too.
  private void rebuild(Resource revealed) {
    grid.clearChildren();
    reveal = null;
    column = 0;
    if (!customTab) showLocation();
    String query = search.getText().strip().toLowerCase(Locale.ROOT);
    boolean byFolder = !customTab && !subfolders.isChecked() && query.isEmpty();
    Map<String, Integer> folders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    Map<String, List<Resource>> sections = new LinkedHashMap<>();
    for (Resource resource : customTab ? Resource.customFiles() : Resource.gameFiles()) {
      if (kind != null && resource.kind() != kind) continue;
      if (!customTab && !inOpenFolder(resource.folder())) continue;
      String text = (customTab ? resource.fileName() : resource.path()).toLowerCase(Locale.ROOT);
      if (!query.isEmpty() && !PrefabLibrary.matchesAll(text, query)) continue;
      if (byFolder && !resource.folder().equals(folder)) {
        folders.merge(subfolder(resource.folder()), 1, Integer::sum);
        continue;
      }
      String section =
          customTab
              ? (kind != null ? "" : resource.kind().displayName() + "s")
              : (byFolder ? "" : resource.folder());
      sections.computeIfAbsent(section, ignored -> new ArrayList<>()).add(resource);
    }
    if (optional && query.isEmpty()) place(tile(null));
    folders.forEach((path, files) -> place(folderTile(path, files)));
    for (Map.Entry<String, List<Resource>> section : sections.entrySet()) {
      if (!section.getKey().isEmpty()) {
        endRow();
        grid.add(EditorTheme.caption(section.getKey()))
            .colspan(COLUMNS)
            .left()
            .padTop(grid.getChildren().isEmpty() ? 2f : 10f)
            .padBottom(2f)
            .padLeft(TILE_PAD + 2f)
            .row();
      }
      for (Resource resource : section.getValue()) {
        Actor tile = tile(resource);
        if (resource.equals(revealed)) reveal = tile;
        place(tile);
      }
    }
    if (sections.isEmpty() && folders.isEmpty()) {
      endRow();
      String text =
          !query.isEmpty()
              ? "No file matches."
              : customTab
                  ? "No "
                      + (kind == null ? "files" : kind.displayName().toLowerCase(Locale.ROOT) + "s")
                      + " added yet."
                  : "No files.";
      grid.add(EditorTheme.label(text, 14, EditorTheme.TEXT_MUTED)).colspan(COLUMNS).left().pad(8f);
    }
    pane.setScrollY(0f);
    // The tile to reveal has its position once the grid is laid out.
    Gdx.app.postRunnable(this::scrollToReveal);
  }

  // Adds a tile to the grid, in rows of COLUMNS tiles.
  private void place(Actor tile) {
    grid.add(tile).width(TILE_WIDTH).pad(TILE_PAD).top();
    if (++column == COLUMNS) endRow();
  }

  private void endRow() {
    if (column != 0) grid.row();
    column = 0;
  }

  private void scrollToReveal() {
    if (reveal == null || reveal.getParent() != grid) return;
    pane.layout();
    Vector2 position = reveal.localToAscendantCoordinates(grid, new Vector2());
    float top = grid.getHeight() - position.y - reveal.getHeight();
    float scrollY = top - (pane.getHeight() - reveal.getHeight()) / 2f;
    Scene2dElementFactory.scrollPaneScrollTo(
        pane, 0, Math.max(0f, Math.min(scrollY, pane.getMaxY())));
  }

  private Actor tile(Resource resource) {
    Table tile =
        tile(
            new ResourceThumbnail(resource, THUMBNAIL_SIZE),
            resource == null ? "None" : resource.name(),
            isCurrent(resource));
    EditorTheme.onHover(
        tile,
        over -> {
          tile.setBackground(background(isCurrent(resource), over));
          describe(over ? resource : null);
        });
    onClick(tile, () -> clickedTile(resource, tile));
    return tile;
  }

  private Actor folderTile(String path, int files) {
    Container<Image> icon =
        new Container<>(EditorTheme.iconImage("folder", EditorTheme.FOLDER))
            .size(THUMBNAIL_SIZE * 0.7f);
    String name = path.substring(path.lastIndexOf('/') + 1);
    Table tile = tile(icon, name, false);
    EditorTheme.onHover(
        tile,
        over -> {
          tile.setBackground(background(false, over));
          if (over) info.setText(name + "  " + files + (files == 1 ? " file" : " files"));
          else describe(null);
        });
    onClick(tile, () -> open(path));
    return tile;
  }

  private static Table tile(Actor picture, String name, boolean current) {
    Table tile = new Table();
    tile.setTouchable(Touchable.enabled);
    tile.setUserObject(Cursors.INTERACT);
    tile.setBackground(background(current, false));
    tile.add(picture).size(THUMBNAIL_SIZE).padTop(6f).row();
    Label label = EditorTheme.label(name, 11, EditorTheme.TEXT);
    label.setEllipsis(true);
    label.setAlignment(Align.center);
    tile.add(label).width(TILE_WIDTH - 8f).padTop(4f).padBottom(5f);
    return tile;
  }

  private static void onClick(Actor actor, Runnable action) {
    actor.addListener(
        new ClickListener(Input.Buttons.LEFT) {
          @Override
          public void clicked(InputEvent event, float x, float y) {
            action.run();
          }
        });
  }

  private static Drawable background(boolean current, boolean over) {
    return EditorTheme.rounded(
        over ? EditorTheme.BUTTON_OVER : EditorTheme.FIELD,
        current ? EditorTheme.SELECTION : null,
        5);
  }

  // The picked value, or the selected file while managing.
  private boolean isCurrent(Resource resource) {
    if (managing()) return resource != null && resource.equals(selected);
    if (resource == null) return pickedValue.isEmpty();
    return resource.kind() == kind && resource.value().equals(pickedValue);
  }

  private void clickedTile(Resource resource, Table tile) {
    if (!managing()) {
      close();
      onPick.accept(resource == null ? "" : resource.value());
      return;
    }
    if (resource.equals(selected)) return;
    selected = resource;
    for (Actor other : grid.getChildren()) {
      if (other instanceof Table table
          && other != tile
          && table.getUserObject() == Cursors.INTERACT) {
        table.setBackground(background(false, false));
      }
    }
    tile.setBackground(background(true, true));
    message.setText("");
    stopSound();
    showDetails();
  }

  // Names the file under the cursor in the header, or the picked one.
  private void describe(Resource hovered) {
    if (managing()) {
      info.setText(hovered == null ? "" : summary(hovered));
      return;
    }
    Resource resource = hovered;
    if (resource == null && !pickedValue.isEmpty()) {
      resource = Resource.find(kind, pickedValue).orElse(null);
    }
    info.setText(
        resource == null ? (pickedValue.isEmpty() ? "None" : pickedValue) : summary(resource));
  }

  // Name and size of a file.
  private static String summary(Resource resource) {
    return join(resource.fileName(), size(resource));
  }

  // The size of an image, e.g. "32 × 32 px"; empty for other files.
  private static String size(Resource resource) {
    if (resource.kind() != ResourceKind.IMAGE) return "";
    return ResourceThumbnail.imageSize(resource.path())
        .map(size -> size[0] + " × " + size[1] + " px")
        .orElse("");
  }

  private static String join(String... parts) {
    return Stream.of(parts).filter(part -> !part.isEmpty()).collect(Collectors.joining("  "));
  }

  // The selected file with its actions, while managing the files.
  private void showDetails() {
    if (!managing()) return;
    details.clearChildren();
    if (selected == null) {
      details
          .add(
              EditorTheme.label(
                  customTab
                      ? "Select a file to see where it is used, rename or delete it."
                      : "These files are part of the game. Select one to see where it is used.",
                  13,
                  EditorTheme.TEXT_MUTED))
          .left()
          .top()
          .expand();
      return;
    }
    Table preview = new Table();
    preview.setBackground(EditorTheme.rounded(EditorTheme.FIELD, null, 5));
    preview.add(new ResourceThumbnail(selected, DETAIL_SIZE - 10f)).size(DETAIL_SIZE - 10f);
    details.add(preview).size(DETAIL_SIZE).top().padRight(10f);

    Table text = new Table();
    text.top().left();
    text.defaults().left();
    if (selected.custom()) {
      TextField name = EditorTheme.textField(selected.name(), 14);
      name.setTextFieldListener((field, character) -> {
        if (character == '\r' || character == '\n') rename(field.getText());
      });
      EditorTheme.tooltip(name, "Name of the file, Enter renames it");
      Table nameRow = new Table();
      nameRow.add(name).width(240f).height(EditorTheme.CONTROL_HEIGHT);
      nameRow
          .add(
              EditorTheme.label(
                  "." + ResourceKind.extension(selected.path()), 14, EditorTheme.TEXT_MUTED))
          .padLeft(4f);
      text.add(nameRow).row();
    } else {
      text.add(EditorTheme.boldLabel(selected.fileName(), 15, EditorTheme.TEXT)).row();
    }
    String facts = join(size(selected), selected.custom() ? "" : selected.folder());
    if (!facts.isEmpty()) {
      text.add(EditorTheme.label(facts, 13, EditorTheme.TEXT_MUTED)).padTop(4f).row();
    }
    List<String> users = users(selected);
    Label usage =
        EditorTheme.label(
            users.isEmpty() ? "Not used in this level" : "Used by " + String.join(", ", users),
            13,
            users.isEmpty() ? EditorTheme.TEXT_DISABLED : EditorTheme.TEXT);
    usage.setEllipsis(true);
    text.add(usage).width(WIDTH - DETAIL_SIZE - 10f - ACTIONS_WIDTH).padTop(2f);
    details.add(text).growX().top().minWidth(0f);

    Table actions = new Table();
    actions.top().right();
    if (selected.kind() == ResourceKind.SOUND) {
      TextButton play = EditorTheme.button("Play", EditorTheme.Variant.DEFAULT, 14);
      Resource sound = selected;
      EditorTheme.onChange(play, () -> playSound(sound));
      actions.add(play).height(EditorTheme.CONTROL_HEIGHT).padLeft(6f);
    }
    if (selected.custom()) {
      TextButton delete = EditorTheme.button("Delete", EditorTheme.Variant.DEFAULT, 14);
      boolean[] armed = {false};
      EditorTheme.onChange(
          delete,
          () -> {
            // The first click asks, the second deletes.
            if (!armed[0]) {
              armed[0] = true;
              delete.getLabel().setColor(EditorTheme.ERROR);
              tell(
                  (users.isEmpty() ? "" : "Prefabs using it will miss the file. ")
                      + "Click again to delete "
                      + selected.fileName()
                      + ".",
                  EditorTheme.ERROR);
              return;
            }
            delete();
          });
      actions.add(delete).height(EditorTheme.CONTROL_HEIGHT).padLeft(6f);
    }
    details.add(actions).width(ACTIONS_WIDTH).top().right();
  }

  private static List<String> users(Resource resource) {
    return Game.currentLevel().map(resource::users).orElse(List.of());
  }

  private void rename(String wanted) {
    if (wanted.isBlank()) {
      tell("Enter a name.", EditorTheme.WARNING);
      return;
    }
    try {
      Resource renamed = StandaloneEditor.renameResource(selected, wanted.strip());
      int users = users(renamed).size();
      selected = renamed;
      tell(
          "Renamed to "
              + renamed.fileName()
              + (users == 0
                  ? "."
                  : ", " + users + (users == 1 ? " prefab" : " prefabs") + " updated."),
          EditorTheme.SUCCESS);
      rebuild(renamed);
      showDetails();
    } catch (IOException | RuntimeException e) {
      tell("Can not rename: " + e.getMessage(), EditorTheme.WARNING);
    }
  }

  private void delete() {
    try {
      StandaloneEditor.deleteResource(selected);
      tell("Deleted " + selected.fileName() + ".", EditorTheme.TEXT_MUTED);
      selected = null;
      stopSound();
      rebuild(null);
      showDetails();
    } catch (IOException | RuntimeException e) {
      tell("Can not delete: " + e.getMessage(), EditorTheme.WARNING);
    }
  }

  private void tell(String text, Color color) {
    message.setText(text);
    message.setColor(color);
  }

  private void playSound(Resource sound) {
    stopSound();
    previewSound = Game.audio().newLocalInstanceId();
    Game.soundPlayer()
        .playWithInstance(
            previewSound, sound.value(), Sounds.effectsVolumeFactor(), false, 1f, 0f, null);
  }

  private void stopSound() {
    if (previewSound < 0) return;
    Game.soundPlayer().stopByInstance(previewSound);
    previewSound = -1;
  }

  // Opens the system's file dialog, next to the editor, and adds the chosen files to the project.
  private static void chooseFiles() {
    if (choosingFiles) return;
    choosingFiles = true;
    EditorTheme.hideTooltips();
    Thread thread =
        new Thread(
            () -> {
              String[] paths = new String[0];
              try {
                FileDialog dialog =
                    new FileDialog((Frame) null, "Add Images and Sounds", FileDialog.LOAD);
                dialog.setMultipleMode(true);
                dialog.setFilenameFilter((directory, name) -> ResourceKind.of(name).isPresent());
                if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                  // Windows ignores the name filter, but takes a pattern as file name.
                  dialog.setFile("*.png;*.jpg;*.jpeg;*.wav");
                }
                dialog.setVisible(true);
                paths = Arrays.stream(dialog.getFiles()).map(File::getPath).toArray(String[]::new);
                dialog.dispose();
              } catch (RuntimeException e) {
                String problem = e.getMessage();
                Gdx.app.postRunnable(() ->
                    LevelEditorSystem.showFeedback(
                        "Can not open the file dialog: " + problem, Color.YELLOW));
              }
              String[] chosen = paths;
              Gdx.app.postRunnable(() -> {
                choosingFiles = false;
                if (chosen.length > 0) StandaloneEditor.importFiles(chosen);
              });
            },
            "choose-files");
    thread.setDaemon(true);
    thread.start();
  }
}
