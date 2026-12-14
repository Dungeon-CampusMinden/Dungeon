package feature.leveleditor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import engine.input.ActionId;
import engine.level.loader.DungeonSaver;
import feature.hud.elements.RichLabel;
import feature.leveleditor.ui.ActionSetting;
import feature.leveleditor.ui.BooleanSetting;
import feature.leveleditor.ui.EditorTheme;
import feature.leveleditor.ui.IntegerSetting;
import feature.leveleditor.ui.StringSetting;
import feature.systems.LevelEditorSystem;
import java.io.File;
import java.util.Map;

/** The settings mode for resizing, shifting, and saving the level. */
public class SettingsMode extends LevelEditorMode {

  private static final String EXISTING_FILE_WARNING = "File already exists, will be overwritten";

  private IntegerSetting heightSetting;
  private IntegerSetting widthSetting;
  private StringSetting savePathSetting;
  private RichLabel savePathStatusLabel;
  private BooleanSetting autoSaveSetting;
  private Table detailsContent;

  /**
   * Constructs a new settings mode.
   *
   * @param levelChangedCallback invoked after the level is changed.
   */
  public SettingsMode(Runnable levelChangedCallback) {
    super("Settings", levelChangedCallback);
  }

  @Override
  public void buildDetailsUI(Table content) {
    content.clearChildren();
    detailsContent = content;
    heightSetting =
        new IntegerSetting(
            "Level Height",
            LevelBounds.MIN_SIZE,
            LevelBounds.MAX_SIZE,
            () -> getLevel().layout().length,
            height -> resizeLevel(getLevel().layout()[0].length, height));
    widthSetting =
        new IntegerSetting(
            "Level Width",
            LevelBounds.MIN_SIZE,
            LevelBounds.MAX_SIZE,
            () -> getLevel().layout()[0].length,
            width -> resizeLevel(width, getLevel().layout().length));
    savePathSetting =
        new StringSetting(
            "Save Level To", LevelEditorSystem::pathToLevels, LevelEditorSystem::pathToLevels);
    savePathStatusLabel = new RichLabel("", 12, EditorTheme.WARNING, false);
    savePathStatusLabel.setWrap(false);
    savePathStatusLabel.setVisible(false);
    autoSaveSetting =
        new BooleanSetting(
            "Auto-Save",
            LevelEditorSystem::autoSave,
            value -> {
              LevelEditorSystem.autoSave(value);
              buildDetailsUI(detailsContent);
            });

    content.add(heightSetting).growX().row();
    content.add(widthSetting).growX().padTop(4f).row();
    content
        .add(EditorTheme.label("Shift Level", 14, EditorTheme.TEXT_MUTED))
        .growX()
        .left()
        .padTop(8f)
        .row();

    Table shiftGrid = new Table();
    shiftGrid.top();
    shiftGrid.defaults().growX().uniformX().height(EditorTheme.CONTROL_HEIGHT).pad(2f);
    shiftGrid.add();
    shiftGrid.add(new ActionSetting("Up", () -> shiftLevel(0, 1), false));
    shiftGrid.add().row();
    shiftGrid.add(new ActionSetting("Left", () -> shiftLevel(-1, 0), false));
    shiftGrid.add();
    shiftGrid.add(new ActionSetting("Right", () -> shiftLevel(1, 0), false)).row();
    shiftGrid.add();
    shiftGrid.add(new ActionSetting("Down", () -> shiftLevel(0, -1), false));
    shiftGrid.add();
    content.add(shiftGrid).growX().row();

    // A project of the standalone editor saves itself.
    if (LevelEditorSystem.levelFile().isPresent()) return;
    content.add(EditorTheme.divider()).growX().height(1f).padTop(10f).padBottom(8f).row();
    content.add(savePathSetting).growX().row();
    content.add(savePathStatusLabel).growX().left().padTop(2f).row();
    content.add(autoSaveSetting).growX().padTop(8f).row();
    if (!LevelEditorSystem.autoSave()) {
      content
          .add(new ActionSetting("Save Level", LevelEditorSystem::saveLevel))
          .growX()
          .padTop(8f)
          .row();
    }
    updateSavePathStatus();
  }

  @Override
  public void updateDetailsUI() {
    if (heightSetting != null) heightSetting.refresh();
    if (widthSetting != null) widthSetting.refresh();
    if (savePathSetting != null) savePathSetting.refresh();
    updateSavePathStatus();
    if (autoSaveSetting != null) autoSaveSetting.refresh();
  }

  @Override
  public void execute() {}

  @Override
  public void onEnter() {}

  @Override
  public void onExit() {}

  @Override
  public String additionalInformation() {
    return "Level Editor v3";
  }

  @Override
  public Map<ActionId, String> controls() {
    return Map.of();
  }

  private void resizeLevel(int width, int height) {
    LevelBounds.resize(getLevel(), width, height);
    levelChanged();
  }

  private void shiftLevel(int x, int y) {
    String directionName = x == 1 ? "RIGHT" : x == -1 ? "LEFT" : y == 1 ? "UP" : "DOWN";
    if (!LevelBounds.shift(getLevel(), x, y)) {
      LevelEditorSystem.showFeedback(
          "Cannot shift level " + directionName + ": overwriting non-SKIP tiles!", Color.RED);
      return;
    }
    LevelEditorSystem.showFeedback("Shifted level " + directionName, Color.WHITE);
    levelChanged();
  }

  private void updateSavePathStatus() {
    if (savePathStatusLabel == null) return;

    String savePath = LevelEditorSystem.pathToLevels();
    File saveFile =
        savePath == null || savePath.isBlank() ? null : DungeonSaver.levelFile(savePath).toFile();
    boolean fileExists = saveFile != null && saveFile.isFile();
    savePathStatusLabel.setVisible(fileExists);
    savePathStatusLabel.setText(fileExists ? EXISTING_FILE_WARNING : "");
  }
}
