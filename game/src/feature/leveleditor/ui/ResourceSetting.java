package feature.leveleditor.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import engine.Game;
import engine.utils.Cursors;
import feature.leveleditor.Resource;
import feature.leveleditor.ResourceKind;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Setting choosing a file, e.g. an image: a button showing the chosen file, with the name of the
 * setting and of the file next to it. Clicking either opens the {@link ResourceBrowser}.
 */
public final class ResourceSetting extends EditorSetting {

  private static final float BUTTON_SIZE = 48f;
  private static final float THUMBNAIL_SIZE = 40f;

  private final ResourceKind kind;
  private final Supplier<String> getter;
  private final ResourceThumbnail thumbnail = new ResourceThumbnail(null, THUMBNAIL_SIZE);
  private final Label name = EditorTheme.label("", 15, EditorTheme.TEXT);
  // The name of the setting, with the info icon of its description.
  private final Table title = new Table();
  private String shown;
  private int shownChanges;

  /**
   * Creates a setting choosing a file.
   *
   * @param label setting name
   * @param kind kind of the file
   * @param optional whether no file can be chosen, which is an empty value
   * @param getter supplies the current value, see {@link ResourceKind#value(String)}
   * @param setter applies a chosen value
   */
  public ResourceSetting(
      String label,
      ResourceKind kind,
      boolean optional,
      Supplier<String> getter,
      Consumer<String> setter) {
    super(label);
    this.kind = Objects.requireNonNull(kind, "kind");
    this.getter = Objects.requireNonNull(getter, "getter");
    Objects.requireNonNull(setter, "setter");
    // The label of the setting is placed next to the button, not above it.
    clearChildren();
    Runnable open =
        () ->
            ResourceBrowser.pick(
                kind,
                optional,
                getter.get(),
                value -> {
                  setter.accept(value);
                  refresh();
                });

    Table names = new Table();
    names.setTouchable(Touchable.enabled);
    names.setUserObject(Cursors.INTERACT);
    title.add(EditorTheme.label(label, 14, EditorTheme.TEXT_MUTED)).left();
    names.add(title).left().row();
    name.setEllipsis(true);
    names.add(name).left().growX().minWidth(0f).padTop(1f);

    ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
    EditorTheme.tileStyle(style, null);
    Button button = new Button(style);
    button.setUserObject(Cursors.INTERACT);
    button.add(thumbnail).size(THUMBNAIL_SIZE);
    for (var clickable : new Table[] {names, button}) {
      clickable.addListener(
          new ClickListener(Input.Buttons.LEFT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
              open.run();
            }
          });
    }
    add(names).growX().minWidth(0f);
    add(button).size(BUTTON_SIZE).padLeft(8f);
    refresh();
  }

  @Override
  public EditorSetting describe(String description) {
    title.add(EditorTheme.infoButton(description)).padLeft(5f);
    return this;
  }

  @Override
  public void act(float delta) {
    // The value can change elsewhere, e.g. when the file is renamed.
    refresh();
    super.act(delta);
  }

  /** Shows the current file, if it changed. */
  public void refresh() {
    String value = getter.get();
    // A file can also be added or deleted while its value stays.
    if (value.equals(shown) && shownChanges == ResourceThumbnail.changes()) return;
    shown = value;
    shownChanges = ResourceThumbnail.changes();
    if (value.isEmpty()) {
      thumbnail.resource(null);
      name.setText("None");
      name.setColor(EditorTheme.TEXT_MUTED);
      return;
    }
    Optional<Resource> found = Resource.find(kind, value);
    Resource resource = found.orElseGet(() -> new Resource(kind, localized(value), false));
    thumbnail.resource(resource);
    name.setText(resource.fileName());
    boolean exists = found.isPresent() || Gdx.files.internal(resource.path()).exists();
    name.setColor(exists ? EditorTheme.TEXT : EditorTheme.ERROR);
  }

  // Images can exist only in variants for the languages, e.g. map_en.png for map.png.
  private String localized(String value) {
    return kind == ResourceKind.IMAGE ? Game.localization().asset(value) : value;
  }
}
