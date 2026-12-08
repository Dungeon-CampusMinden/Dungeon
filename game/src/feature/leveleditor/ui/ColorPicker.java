package feature.leveleditor.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import engine.utils.Cursors;
import java.util.function.Consumer;

/**
 * Popup to pick a color: saturation and brightness in a square, hue and alpha in bars below, and
 * the RGBA hex code. A drag previews the color in the popup and applies it when released; the popup
 * closes on a click outside of it or Escape in the hex field.
 */
final class ColorPicker extends Table {

  private static final float WIDTH = 220f;
  private static final float SQUARE_HEIGHT = 150f;
  private static final float BAR_HEIGHT = 14f;
  private static final int SQUARE_RESOLUTION = 64;

  // Shared by all pickers, never disposed: the editor needs them as long as it runs.
  private static Texture hueTexture;
  private static Texture alphaTexture;

  private final Consumer<Color> apply;
  private final float[] hsv = new float[3];
  private final Color color = new Color();
  private final Image swatch = new Image(EditorTheme.rounded(Color.WHITE, EditorTheme.LINE, 4));
  private final TextField hex = EditorTheme.textField("", 14);
  private final Pixmap squarePixmap =
      new Pixmap(SQUARE_RESOLUTION, SQUARE_RESOLUTION, Pixmap.Format.RGBA8888);
  private final Texture squareTexture = new Texture(squarePixmap);
  private float squareHue = -1f;
  private InputListener outsideClick;

  private ColorPicker(Color initial, Consumer<Color> apply) {
    this.apply = apply;
    color.set(initial);
    color.toHsv(hsv);
    squareTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    setTouchable(Touchable.enabled);
    setBackground(
        EditorTheme.rounded(
            new Color(0.115f, 0.125f, 0.15f, 0.99f), new Color(1f, 1f, 1f, 0.12f), 6));
    pad(10f);
    defaults().width(WIDTH);

    add(new Area(SQUARE_HEIGHT, false) {
          @Override
          Texture texture() {
            updateSquare();
            return squareTexture;
          }

          @Override
          float markerX() {
            return hsv[1];
          }

          @Override
          float markerY() {
            return hsv[2];
          }

          @Override
          void pick(float x, float y) {
            hsv[1] = x;
            hsv[2] = y;
            fromHsv();
          }
        })
        .height(SQUARE_HEIGHT)
        .row();
    add(new Area(BAR_HEIGHT, true) {
          @Override
          Texture texture() {
            return hueTexture();
          }

          @Override
          float markerX() {
            return hsv[0] / 360f;
          }

          @Override
          void pick(float x, float y) {
            hsv[0] = x * 360f;
            fromHsv();
          }
        })
        .height(BAR_HEIGHT)
        .padTop(8f)
        .row();
    add(new Area(BAR_HEIGHT, true) {
          @Override
          Texture texture() {
            return alphaTexture();
          }

          @Override
          Color tint() {
            return new Color(color.r, color.g, color.b, 1f);
          }

          @Override
          float markerX() {
            return color.a;
          }

          @Override
          void pick(float x, float y) {
            color.a = x;
            showColor();
          }
        })
        .height(BAR_HEIGHT)
        .padTop(8f)
        .row();

    Table bottom = new Table();
    bottom.add(swatch).size(30f, EditorTheme.CONTROL_HEIGHT);
    hex.setMaxLength(9);
    hex.setTextFieldListener((field, character) -> {
      if (character != '\r' && character != '\n') return;
      ColorSetting.parse(field.getText())
          .ifPresent(parsed -> {
            color.set(parsed);
            color.toHsv(hsv);
            showColor();
            apply.accept(color.cpy());
          });
    });
    hex.addListener(
        new InputListener() {
          @Override
          public boolean keyDown(InputEvent event, int keycode) {
            if (keycode != Input.Keys.ESCAPE) return false;
            close();
            return true;
          }
        });
    bottom.add(hex).growX().height(EditorTheme.CONTROL_HEIGHT).padLeft(6f);
    add(bottom).padTop(8f);
    showColor();
  }

  /**
   * Opens a picker below an actor, right-aligned to it, inside a group of the editor.
   *
   * @param parent group to show the picker in
   * @param anchor actor the picker opens at
   * @param initial color to start from
   * @param apply applies a picked color
   */
  static void show(Group parent, Actor anchor, Color initial, Consumer<Color> apply) {
    Stage stage = parent.getStage();
    if (stage == null) return;
    Vector2 corner = anchor.localToStageCoordinates(new Vector2(anchor.getWidth(), 0f));
    EditorTheme.hideTooltips();
    ColorPicker picker = new ColorPicker(initial, apply);
    parent.addActor(picker);
    picker.pack();
    picker.setPosition(
        MathUtils.clamp(corner.x - picker.getWidth(), 0f, stage.getWidth() - picker.getWidth()),
        MathUtils.clamp(
            corner.y - 4f - picker.getHeight(), 0f, stage.getHeight() - picker.getHeight()));
    picker.toFront();
    picker.outsideClick =
        new InputListener() {
          @Override
          public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            Actor target = event.getTarget();
            if (target == null || !target.isDescendantOf(picker)) picker.close();
            return false;
          }
        };
    stage.addCaptureListener(picker.outsideClick);
  }

  private void close() {
    Stage stage = getStage();
    if (stage != null) {
      stage.removeCaptureListener(outsideClick);
      if (stage.getKeyboardFocus() == hex) stage.setKeyboardFocus(null);
    }
    remove();
    squareTexture.dispose();
    squarePixmap.dispose();
  }

  private void fromHsv() {
    float alpha = color.a;
    color.fromHsv(hsv[0], hsv[1], hsv[2]);
    color.a = alpha;
    showColor();
  }

  private void showColor() {
    swatch.setColor(color);
    hex.setText(ColorSetting.format(color));
  }

  // Saturation to the right, brightness upwards, for the current hue.
  private void updateSquare() {
    if (squareHue == hsv[0]) return;
    squareHue = hsv[0];
    Color pixel = new Color();
    int last = SQUARE_RESOLUTION - 1;
    for (int x = 0; x < SQUARE_RESOLUTION; x++) {
      for (int y = 0; y < SQUARE_RESOLUTION; y++) {
        pixel.fromHsv(squareHue, x / (float) last, 1f - y / (float) last);
        pixel.a = 1f;
        squarePixmap.drawPixel(x, y, Color.rgba8888(pixel));
      }
    }
    squareTexture.draw(squarePixmap, 0, 0);
  }

  private static Texture hueTexture() {
    if (hueTexture == null) {
      Pixmap pixmap = new Pixmap(360, 1, Pixmap.Format.RGBA8888);
      Color pixel = new Color();
      for (int x = 0; x < 360; x++) {
        pixel.fromHsv(x, 1f, 1f);
        pixel.a = 1f;
        pixmap.drawPixel(x, 0, Color.rgba8888(pixel));
      }
      hueTexture = texture(pixmap);
    }
    return hueTexture;
  }

  // White fading in from the left, tinted with the color when drawn.
  private static Texture alphaTexture() {
    if (alphaTexture == null) {
      Pixmap pixmap = new Pixmap(64, 1, Pixmap.Format.RGBA8888);
      for (int x = 0; x < 64; x++) {
        pixmap.drawPixel(x, 0, Color.rgba8888(1f, 1f, 1f, x / 63f));
      }
      alphaTexture = texture(pixmap);
    }
    return alphaTexture;
  }

  private static Texture texture(Pixmap pixmap) {
    Texture texture = new Texture(pixmap);
    texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    pixmap.dispose();
    return texture;
  }

  // A gradient with a marker; pressing or dragging picks the value under the cursor.
  private abstract class Area extends Widget {
    private static final Drawable BACKGROUND = EditorTheme.flat(new Color(0.4f, 0.4f, 0.42f, 1f));
    private static final Drawable RING = EditorTheme.rounded(Color.CLEAR, Color.WHITE, 6);
    private static final Drawable WHITE = EditorTheme.flat(Color.WHITE);
    private static final Drawable BLACK = EditorTheme.flat(Color.BLACK);

    private final float height;
    private final boolean bar;

    Area(float height, boolean bar) {
      this.height = height;
      this.bar = bar;
      setTouchable(Touchable.enabled);
      setUserObject(Cursors.INTERACT);
      addListener(
          new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
              pickAt(x, y);
              return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
              pickAt(x, y);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
              apply.accept(color.cpy());
            }
          });
    }

    abstract Texture texture();

    Color tint() {
      return Color.WHITE;
    }

    abstract float markerX();

    float markerY() {
      return 0.5f;
    }

    abstract void pick(float x, float y);

    private void pickAt(float x, float y) {
      pick(MathUtils.clamp(x / getWidth(), 0f, 1f), MathUtils.clamp(y / getHeight(), 0f, 1f));
    }

    @Override
    public float getPrefWidth() {
      return WIDTH;
    }

    @Override
    public float getPrefHeight() {
      return height;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
      validate();
      float x = getX();
      float y = getY();
      float width = getWidth();
      float areaHeight = getHeight();
      Color previous = batch.getColor().cpy();
      if (bar) BACKGROUND.draw(batch, x, y, width, areaHeight);
      Color tint = tint();
      batch.setColor(tint.r, tint.g, tint.b, tint.a * parentAlpha);
      batch.draw(texture(), x, y, width, areaHeight);
      batch.setColor(1f, 1f, 1f, parentAlpha);
      float markerX = x + markerX() * width;
      if (bar) {
        BLACK.draw(batch, markerX - 2.5f, y - 2f, 5f, areaHeight + 4f);
        WHITE.draw(batch, markerX - 1.5f, y - 1f, 3f, areaHeight + 2f);
      } else {
        float markerY = y + markerY() * areaHeight;
        RING.draw(batch, markerX - 6f, markerY - 6f, 12f, 12f);
      }
      batch.setColor(previous);
    }
  }
}
