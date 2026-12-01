package rooms.christmaskita.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import engine.Game;
import engine.utils.Scene2dElementFactory;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import feature.canvas.CanvasGraphics;
import feature.interaction.InteractionDialogColors;
import java.util.Map;
import java.util.Random;

/**
 * Drawing helpers of the Christmas Kita minigames, in the look of the light interaction dialogs
 * (paper panels, drop shadows, dark ink) with a Christmas palette and small pixel sprites.
 *
 * <p>Everything is drawn from code, so the minigames need no extra assets. Only call the drawing
 * methods while rendering on a client.
 */
final class KitaArt {

  static final Color PANEL = InteractionDialogColors.PANEL;
  static final Color CARD = InteractionDialogColors.CARD;
  static final Color INK = InteractionDialogColors.INK;
  static final Color MUTED = InteractionDialogColors.MUTED;
  static final Color GO = InteractionDialogColors.GO;
  static final Color STOP = InteractionDialogColors.STOP;
  static final Color RED = Color.valueOf("c0392bff");
  static final Color RED_DARK = Color.valueOf("7b1f1aff");
  static final Color GREEN = Color.valueOf("2e7d4fff");
  static final Color GREEN_DARK = Color.valueOf("1c4f32ff");
  static final Color GOLD = Color.valueOf("f0b43cff");
  static final Color GOLD_DARK = Color.valueOf("a8761cff");
  static final Color NIGHT = Color.valueOf("1b2a4aff");
  static final Color NIGHT_LIGHT = Color.valueOf("2f4577ff");
  static final Color SNOW = Color.valueOf("f5f9ffff");
  static final Color SNOW_SHADE = Color.valueOf("c9d8ecff");
  static final Color WOOD = Color.valueOf("9a6a3fff");
  static final Color WOOD_DARK = Color.valueOf("5f3d22ff");
  static final Color FELT = Color.valueOf("2d6a4fff");
  static final Color FELT_DARK = Color.valueOf("1f4d39ff");
  static final Color SKIN = Color.valueOf("f1c9a5ff");

  private static final Color SHADOW = new Color(0f, 0f, 0f, 0.28f);
  private static TextureRegion circle;

  // Pixel sprites: every character is one pixel, '.' is transparent.
  private static final Map<Character, Color> PALETTE =
      Map.of(
          'r', RED,
          'R', RED_DARK,
          'g', GREEN,
          'y', GOLD,
          'Y', GOLD_DARK,
          's', SKIN,
          'w', SNOW,
          'k', INK,
          'b', WOOD_DARK);

  /** Fridolin, a gnome with a pointed hat and a beard. */
  static final String[] WICHTEL = {
    "......rr....",
    ".....rrr....",
    "....rrrrr...",
    "....rrrrr...",
    "...rrrrrrr..",
    "..yyyyyyyyy.",
    "...sssssss..",
    "...sksssks..",
    "...sssrsss..",
    "..wwsssssww.",
    "..wwwwwwwww.",
    "...wwwwwww..",
    "..ggwwwwwgg.",
    "..gggwwwggg.",
    "..ggggggggg.",
    "...bb...bb..",
  };

  /** A bow for gifts. */
  static final String[] BOW = {
    ".yy.....yy.",
    "yYYy...yYYy",
    "yYyYy.yYyYy",
    ".yyYYyYYyy.",
    "...yYYYy...",
    ".yyYYyYYyy.",
    "yYyYy.yYyYy",
    "yYYy...yYYy",
    ".yy.....yy.",
  };

  /** A five-pointed star. */
  static final String[] STAR = {
    "....y....",
    "....y....",
    "...yyy...",
    "yyyyyyyyy",
    ".yyyyyyy.",
    "..yyyyy..",
    "..yy.yy..",
    ".yy...yy.",
  };

  private KitaArt() {}

  /** Fills a rectangle. */
  static void fill(Batch batch, Color color, float alpha, float x, float y, float w, float h) {
    CanvasGraphics.fill(batch, color, alpha, x, y, w, h);
  }

  /** Draws a rectangle outline. */
  static void outline(
      Batch batch, Color color, float alpha, float x, float y, float w, float h, float t) {
    CanvasGraphics.outline(batch, color, alpha, x, y, w, h, t);
  }

  /** Draws the drop shadow the interaction dialogs give lifted parts. */
  static void shadow(Batch batch, float alpha, float x, float y, float w, float h, float lift) {
    fill(batch, SHADOW, alpha, x + lift, y - lift, w, h);
  }

  /** Draws a lifted panel: shadow, fill and a thin ink border. */
  static void panel(Batch batch, Color color, float alpha, float x, float y, float w, float h) {
    shadow(batch, alpha, x, y, w, h, 5f);
    fill(batch, color, alpha, x, y, w, h);
    outline(batch, INK, alpha, x, y, w, h, 2f);
  }

  /** Draws a filled circle. */
  static void disc(Batch batch, Color color, float alpha, float cx, float cy, float radius) {
    TextureRegion region = circle();
    if (region == null) return;
    Color previous = batch.getColor().cpy();
    batch.setColor(color.r, color.g, color.b, color.a * alpha);
    batch.draw(region, cx - radius, cy - radius, 2f * radius, 2f * radius);
    batch.setColor(previous);
  }

  /** Scatters snowflakes over an area; the same seed always gives the same flakes. */
  static void snow(Batch batch, float alpha, float x, float y, float w, float h, long seed, int n) {
    Random random = new Random(seed);
    for (int i = 0; i < n; i++) {
      float radius = 1.5f + random.nextFloat() * 2.5f;
      disc(
          batch,
          SNOW,
          alpha * (0.5f + random.nextFloat() * 0.5f),
          x + random.nextFloat() * w,
          y + random.nextFloat() * h,
          radius);
    }
  }

  /** Draws a holly sprig: two leaves and three berries. */
  static void holly(Batch batch, float alpha, float cx, float cy) {
    disc(batch, GREEN_DARK, alpha, cx - 13, cy + 2, 11);
    disc(batch, GREEN, alpha, cx - 11, cy + 4, 9);
    disc(batch, GREEN_DARK, alpha, cx + 13, cy + 2, 11);
    disc(batch, GREEN, alpha, cx + 11, cy + 4, 9);
    disc(batch, RED_DARK, alpha, cx - 5, cy - 5, 6);
    disc(batch, RED, alpha, cx + 5, cy - 5, 6);
    disc(batch, RED, alpha, cx, cy + 3, 6);
  }

  /** Draws a pixel sprite with its bottom-left corner at x, y. */
  static void sprite(Batch batch, String[] rows, float alpha, float x, float y, float pixel) {
    for (int row = 0; row < rows.length; row++) {
      String line = rows[row];
      float rowY = y + (rows.length - 1 - row) * pixel;
      for (int column = 0; column < line.length(); column++) {
        Color color = PALETTE.get(line.charAt(column));
        if (color != null) fill(batch, color, alpha, x + column * pixel, rowY, pixel, pixel);
      }
    }
  }

  /** Returns the width of a pixel sprite. */
  static float spriteWidth(String[] rows, float pixel) {
    return rows[0].length() * pixel;
  }

  /** Draws a texture fitted into a box, keeping its aspect ratio; missing textures draw nothing. */
  static void image(
      Batch batch, String path, float alpha, float x, float y, float width, float height) {
    Texture texture = texture(path);
    if (texture == null) return;
    float scale = Math.min(width / texture.getWidth(), height / texture.getHeight());
    float w = texture.getWidth() * scale;
    float h = texture.getHeight() * scale;
    Color previous = batch.getColor().cpy();
    batch.setColor(1f, 1f, 1f, alpha);
    batch.draw(texture, x + (width - w) / 2f, y + (height - h) / 2f, w, h);
    batch.setColor(previous);
  }

  /** Creates a label in the ink of the interaction dialogs that lets clicks pass through. */
  static Label label(String text, int size, Color color, boolean bold) {
    Label label =
        bold
            ? Scene2dElementFactory.createBoldLabel(text, size, color)
            : Scene2dElementFactory.createLabel(text, size, color);
    label.setTouchable(Touchable.disabled);
    return label;
  }

  /** Eases a value in 0..1 so motion starts fast and settles softly. */
  static float ease(float t) {
    float clamped = Math.max(0f, Math.min(1f, t));
    return 1f - (1f - clamped) * (1f - clamped);
  }

  private static Texture texture(String path) {
    if (path == null || path.isBlank() || Game.isHeadless()) return null;
    return TextureMap.instance().textureAt(new SimpleIPath(path));
  }

  private static TextureRegion circle() {
    if (circle != null || Game.isHeadless()) return circle;
    Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
    pixmap.setColor(Color.WHITE);
    pixmap.fillCircle(32, 32, 31);
    Texture texture = new Texture(pixmap);
    texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    pixmap.dispose();
    circle = new TextureRegion(texture);
    return circle;
  }
}
