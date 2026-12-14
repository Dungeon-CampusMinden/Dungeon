package engine.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import engine.sound.CoreSounds;
import engine.sound.Sounds;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import engine.utils.logging.DungeonLogger;
import feature.hud.UIUtils;
import feature.hud.elements.CustomSelectBox;
import feature.hud.elements.FixedProgressBar;
import java.util.function.Consumer;
import java.util.function.Function;

/** Factory for creating common Scene2d UI elements with consistent styling and behavior. */
public class Scene2dElementFactory {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(Scene2dElementFactory.class);
  private static final Skin DEFAULT_SKIN = UIUtils.defaultSkin();

  /** The path to the default font used for UI elements. */
  public static String FONT_PATH = "fonts/Lexend-Regular.ttf";

  /** The path to the bold font used for UI elements. */
  public static String FONT_PATH_BOLD = "fonts/Lexend-Bold.ttf";

  /** The default font specification for UI elements. */
  public static final FontSpec FONT_SPEC = FontSpec.of(FONT_PATH, 24, Color.WHITE);

  /** The default bold font specification for UI elements. */
  public static final FontSpec FONT_SPEC_BOLD = FontSpec.of(FONT_PATH_BOLD, 24, Color.WHITE);

  /**
   * Creates a Label with the specified text and font specification.
   *
   * @param text the text to display in the label
   * @param fontSpec the font specification to use for the label's text
   * @return a new Label instance with the specified text and font specification
   */
  public static Label createLabel(String text, FontSpec fontSpec) {
    Label.LabelStyle style = new Label.LabelStyle();
    style.font = FontHelper.getFont(fontSpec);
    return new Label(text, style);
  }

  /**
   * Creates a Label with the specified text, font size, and color.
   *
   * @param text the text to display in the label
   * @param fontSize the size of the font
   * @param fontColor the color of the font
   * @return a new Label instance
   */
  public static Label createLabel(String text, int fontSize, Color fontColor) {
    return createLabel(text, FontSpec.of(FONT_PATH, fontSize, fontColor));
  }

  /**
   * Creates a Label in the bold font with the specified text, font size, and color.
   *
   * @param text the text to display in the label
   * @param fontSize the size of the font
   * @param fontColor the color of the font
   * @return a new Label instance
   */
  public static Label createBoldLabel(String text, int fontSize, Color fontColor) {
    return createLabel(text, FontSpec.of(FONT_PATH_BOLD, fontSize, fontColor));
  }

  /**
   * Creates a Label with the specified text and font size, using the default white color.
   *
   * @param text the text to display in the label
   * @param fontSize the size of the font
   * @return a new Label instance
   */
  public static Label createLabel(String text, int fontSize) {
    return createLabel(text, fontSize, Color.WHITE);
  }

  /**
   * Creates a specialized Button for exiting, pre-configured with the "exit" style and cursor.
   *
   * @return a new exit Button instance
   */
  public static Button createExitButton() {
    Button element = new Button(DEFAULT_SKIN, "exit");
    Texture tex = ((TextureRegionDrawable) element.getStyle().up).getRegion().getTexture();
    tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    element.setUserObject(Cursors.INTERACT);
    return element;
  }

  /**
   * Creates a TextField with default styling and a typing sound effect.
   *
   * @param text the initial text for the field
   * @param fontSize the size of the font for the text field
   * @return a new TextField instance
   */
  public static TextField createTextField(String text, int fontSize) {
    TextField element = new TextField(text, DEFAULT_SKIN);

    TextField.TextFieldStyle style = new TextField.TextFieldStyle(element.getStyle());
    BitmapFont font = FontHelper.getFont(FONT_PATH, fontSize, Color.WHITE, 0, Color.BLACK);
    style.font = font;
    style.messageFont = font;

    element.setStyle(style);
    element.setUserObject(Cursors.TEXT);
    element.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            if (actor instanceof TextField) {
              float pitch = 0.85f + (float) Math.random() * 0.3f;
              Sounds.playUi(CoreSounds.INTERFACE_TEXTFIELD_TYPED, pitch);
            }
          }
        });
    return element;
  }

  /**
   * Creates a TextField with default styling and a typing sound effect.
   *
   * @param text the initial text for the field
   * @return a new TextField instance
   */
  public static TextField createTextField(String text) {
    return createTextField(text, 24);
  }

  /**
   * Adds a ChangeListener to a TextField that executes a Consumer whenever the text changes.
   *
   * @param textField the TextField to listen to
   * @param consumer the action to perform with the new text string
   */
  public static void addTextFieldChangeListener(TextField textField, Consumer<String> consumer) {
    textField.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            if (actor instanceof TextField textField) {
              consumer.accept(textField.getText());
            } else {
              LOGGER.warn("Actor is not a TextField: {}", actor);
            }
          }
        });
  }

  /**
   * Creates a TextButton with a specific style, font size, and hover sounds.
   *
   * @param text the text to display on the button
   * @param styleName the name of the style in the skin
   * @param fontSize the size of the button font
   * @return a new TextButton instance
   */
  public static TextButton createButton(String text, String styleName, int fontSize) {
    // A copy keeps the font size on this button instead of changing the shared skin style.
    TextButton.TextButtonStyle style =
        new TextButton.TextButtonStyle(
            DEFAULT_SKIN.get(styleName, TextButton.TextButtonStyle.class));
    style.font = FontHelper.getFont(FONT_PATH_BOLD, fontSize, Color.WHITE, 0, Color.BLACK);
    TextButton element = new TextButton(text, style);
    element.setUserObject(Cursors.INTERACT);
    if (element.getStyle().up != null) {
      var up = element.getStyle().up;
      element.pad(up.getTopHeight(), up.getLeftWidth(), up.getBottomHeight(), up.getRightWidth());
    }
    addHoverSound(element);
    return element;
  }

  /**
   * Creates a TextButton with a specific style and the default font size.
   *
   * @param text the text to display on the button
   * @param styleName the name of the style in the skin
   * @return a new TextButton instance
   */
  public static TextButton createButton(String text, String styleName) {
    return createButton(text, styleName, 24);
  }

  /**
   * Creates an ImageButton with an image from a texture and a button background style.
   *
   * @param texture the texture to display on the button
   * @param styleName the name of the button background style in the skin
   * @return a new ImageButton instance
   */
  public static ImageButton createImageButton(Texture texture, String styleName) {
    return createImageButton(new TextureRegion(texture), styleName);
  }

  /**
   * Creates an ImageButton with an image from a texture region and a button background style.
   *
   * @param textureRegion the texture region to display on the button
   * @param styleName the name of the button background style in the skin
   * @return a new ImageButton instance
   */
  public static ImageButton createImageButton(TextureRegion textureRegion, String styleName) {
    TextButton.TextButtonStyle baseStyle =
        DEFAULT_SKIN.get(styleName, TextButton.TextButtonStyle.class);
    ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
    style.up = baseStyle.up;
    style.down = baseStyle.down;
    style.over = baseStyle.over;
    style.imageUp = new TextureRegionDrawable(textureRegion);
    return new ImageButton(style);
  }

  /**
   * Creates an ImageButton with an image loaded from an asset path and a button background style.
   *
   * @param assetPath the path to the image asset
   * @param styleName the name of the button background style in the skin
   * @return a new ImageButton instance
   */
  public static ImageButton createImageButton(String assetPath, String styleName) {
    return createImageButton(
        TextureMap.instance().textureAt(new SimpleIPath(assetPath)), styleName);
  }

  /**
   * Creates an ImageButton with an image loaded from an asset path, fitting the image to the
   * button.
   *
   * @param assetPath the path to the image asset
   * @param styleName the name of the button background style in the skin
   * @return a new ImageButton instance
   */
  public static ImageButton createIconButton(String assetPath, String styleName) {
    ImageButton button = createImageButton(assetPath, styleName);
    button.getImageCell().grow();
    button.getImage().setScaling(Scaling.fit);
    return button;
  }

  /**
   * Creates an Image element styled as a horizontal divider.
   *
   * @return a horizontal divider Image
   */
  public static Image createHorizontalDivider() {
    return new Image(DEFAULT_SKIN, "divider");
  }

  /**
   * Creates an Image element styled as a vertical divider.
   *
   * @return a vertical divider Image
   */
  public static Image createVerticalDivider() {
    return new Image(DEFAULT_SKIN, "divider_vertical");
  }

  /**
   * Creates a ScrollPane for the given actor with automatic scroll focus handling.
   *
   * @param actor the content actor to be placed inside the scroll pane
   * @param scrollX whether horizontal scrolling is enabled
   * @param scrollY whether vertical scrolling is enabled
   * @return a new ScrollPane instance
   */
  public static ScrollPane createScrollPane(Actor actor, boolean scrollX, boolean scrollY) {
    ScrollPane scrollPane = new ScrollPane(actor, DEFAULT_SKIN);
    scrollPane.setScrollingDisabled(!scrollX, !scrollY);
    scrollPane.setFadeScrollBars(true);
    scrollPane.setScrollbarsVisible(true);
    scrollPane.setScrollbarsOnTop(true);
    scrollWhileHovered(scrollPane);
    return scrollPane;
  }

  /**
   * Gives a scroll pane the scroll focus while the cursor is above it, so the mouse wheel scrolls
   * it without a click first.
   *
   * @param scrollPane the scroll pane
   */
  public static void scrollWhileHovered(ScrollPane scrollPane) {
    scrollPane.addListener(
        new InputListener() {
          @Override
          public boolean mouseMoved(InputEvent event, float x, float y) {
            event.getStage().setScrollFocus(scrollPane);
            return false;
          }

          @Override
          public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
            if (toActor != null && toActor.isDescendantOf(scrollPane)) return;
            if (event.getStage().getScrollFocus() != scrollPane) return;

            event.getStage().setScrollFocus(null);
          }

          @Override
          public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
            if (event.getStage() == null) return;
            event.getStage().setScrollFocus(scrollPane);
          }
        });
  }

  /**
   * Forces a ScrollPane to scroll to a specific coordinate immediately, then re-enables smooth
   * scrolling.
   *
   * @param scrollPane the ScrollPane to manipulate
   * @param x the target x scroll position
   * @param y the target y scroll position
   */
  public static void scrollPaneScrollTo(ScrollPane scrollPane, float x, float y) {
    scrollPane.invalidate();
    scrollPane.layout();
    scrollPane.setSmoothScrolling(false);
    scrollPane.setScrollX(x);
    scrollPane.setScrollY(y);

    if (Gdx.app == null) return;
    Gdx.app.postRunnable(() -> {
      scrollPane.setSmoothScrolling(true);
    });
  }

  /**
   * Creates a SelectBox with custom font sizing and a value formatter.
   *
   * @param <T> the type of items in the SelectBox
   * @param valueFormatter a function to convert items to display strings
   * @param small whether to use the small style and font size
   * @return a new SelectBox instance
   */
  public static <T> SelectBox<T> createSelectBox(
      Function<T, String> valueFormatter, boolean small) {
    FontSpec spec = Scene2dElementFactory.FONT_SPEC;
    if (!small) {
      spec = spec.withSize(32);
    }
    BitmapFont font = FontHelper.getFont(spec);
    CustomSelectBox<T> selectBox =
        new CustomSelectBox<>(UIUtils.defaultSkin(), small ? "small" : "default");
    selectBox.getStyle().font = font;
    selectBox.getList().getStyle().font = font;
    selectBox.setValueFormatter(valueFormatter);
    return selectBox;
  }

  /**
   * Creates a small SelectBox with a custom value formatter.
   *
   * @param <T> the type of items in the SelectBox
   * @param valueFormatter a function to convert items to display strings
   * @return a new SelectBox instance
   */
  public static <T> SelectBox<T> createSelectBox(Function<T, String> valueFormatter) {
    return createSelectBox(valueFormatter, true);
  }

  /**
   * Creates a small SelectBox with default formatting.
   *
   * @param <T> the type of items in the SelectBox
   * @return a new SelectBox instance
   */
  public static <T> SelectBox<T> createSelectBox() {
    return createSelectBox(null);
  }

  /**
   * Creates a FixedProgressBar.
   *
   * @param min the minimum value
   * @param max the maximum value
   * @param stepSize the step size
   * @param vertical whether the bar is vertical
   * @return a FixedProgressBar instance
   */
  public static ProgressBar createProgressBar(
      float min, float max, float stepSize, boolean vertical) {
    ProgressBar progressBar = new FixedProgressBar(min, max, stepSize, vertical, DEFAULT_SKIN);
    progressBar.setAnimateDuration(0.25f);
    return progressBar;
  }

  private static void addHoverSound(Actor actor) {
    actor.addListener(
        new InputListener() {
          @Override
          public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
            // Only play sound if the mouse newly entered this button (not when moving onto a child
            // actor)
            if ((fromActor != null && fromActor.isDescendantOf(actor))
                || pointer != -1
                || (actor instanceof Disableable disableable && disableable.isDisabled())) return;
            Sounds.playUi(CoreSounds.INTERFACE_ITEM_HOVERED);
            super.enter(event, x, y, pointer, fromActor);
          }
        });
  }
}
