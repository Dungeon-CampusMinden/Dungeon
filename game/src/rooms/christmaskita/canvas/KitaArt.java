package rooms.christmaskita.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.TimeUtils;
import engine.Game;
import engine.utils.Scene2dElementFactory;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import feature.canvas.CanvasGraphics;
import feature.interaction.InteractionDialogColors;
import java.util.Random;

/**
 * Drawing helpers of the Christmas Kita minigames, in the look of the light interaction dialogs
 * (paper panels, drop shadows, dark ink) with a Christmas palette and small pixel-art sprites.
 *
 * <p>Panels and decorations are drawn from code, the small sprites are pictures of the room. Only
 * call the drawing methods while rendering on a client.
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
  static final Color WATER = Color.valueOf("4f8fc0ff");
  static final Color MEADOW = Color.valueOf("8fbf6fff");
  static final Color CARTON = Color.valueOf("dcb27aff");
  static final Color CARTON_STURDY = Color.valueOf("a8682fff");
  static final Color PAPER = Color.valueOf("fffaf0ff");
  static final Color PAGE = Color.valueOf("f6eedcff");

  private static final Color SHADOW = new Color(0f, 0f, 0f, 0.28f);
  private static final long FRAME_MILLIS = 120;
  private static TextureRegion circle;

  /**
   * A small picture with its size in sprite pixels, in the aspect ratio of one frame.
   *
   * @param path asset path
   * @param width width in sprite pixels
   * @param height height in sprite pixels
   * @param frames number of equally wide frames side by side in the picture, played in a loop
   */
  record Sprite(String path, float width, float height, int frames) {

    /**
     * A still picture.
     *
     * @param path asset path
     * @param width width in sprite pixels
     * @param height height in sprite pixels
     */
    Sprite(String path, float width, float height) {
      this(path, width, height, 1);
    }
  }

  /** Fridolin, a giggling gnome with a pointed hat and a beard; six frames of 26x32 pixels. */
  static final Sprite WICHTEL =
      new Sprite("rooms/christmasKita/items/wichtel.png", 16f * 26 / 32, 16, 6);

  /** A bow for gifts; the picture is 26x22 pixels. */
  static final Sprite BOW = new Sprite("rooms/christmasKita/items/bow.png", 11, 11f * 22 / 26);

  /** A sled seen from the side, the load of the cardboard bridge; the picture is 42x20 pixels. */
  static final Sprite SLED = new Sprite("rooms/christmasKita/items/sled.png", 21, 10);

  /** A five-pointed star; the picture is square. */
  static final Sprite STAR = new Sprite("rooms/christmasKita/items/star.png", 8, 8);

  private KitaArt() {}

  /**
   * Fills a rectangle.
   *
   * @param batch batch to draw with
   * @param color fill color
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param w width in pixels
   * @param h height in pixels
   */
  static void fill(Batch batch, Color color, float alpha, float x, float y, float w, float h) {
    CanvasGraphics.fill(batch, color, alpha, x, y, w, h);
  }

  /**
   * Draws a rectangle outline.
   *
   * @param batch batch to draw with
   * @param color outline color
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param w width in pixels
   * @param h height in pixels
   * @param t line thickness in pixels
   */
  static void outline(
      Batch batch, Color color, float alpha, float x, float y, float w, float h, float t) {
    CanvasGraphics.outline(batch, color, alpha, x, y, w, h, t);
  }

  /**
   * Draws the drop shadow the interaction dialogs give lifted parts.
   *
   * @param batch batch to draw with
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param w width in pixels
   * @param h height in pixels
   * @param lift offset of the shadow in pixels
   */
  static void shadow(Batch batch, float alpha, float x, float y, float w, float h, float lift) {
    fill(batch, SHADOW, alpha, x + lift, y - lift, w, h);
  }

  /**
   * Draws a lifted panel: shadow, fill and a thin ink border.
   *
   * @param batch batch to draw with
   * @param color fill color
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param w width in pixels
   * @param h height in pixels
   */
  static void panel(Batch batch, Color color, float alpha, float x, float y, float w, float h) {
    shadow(batch, alpha, x, y, w, h, 5f);
    fill(batch, color, alpha, x, y, w, h);
    outline(batch, INK, alpha, x, y, w, h, 2f);
  }

  /**
   * Draws a filled circle.
   *
   * @param batch batch to draw with
   * @param color fill color
   * @param alpha opacity factor, 0 to 1
   * @param cx center x in pixels
   * @param cy center y in pixels
   * @param radius radius in pixels
   */
  static void disc(Batch batch, Color color, float alpha, float cx, float cy, float radius) {
    TextureRegion region = circle();
    if (region == null) return;
    Color previous = batch.getColor().cpy();
    batch.setColor(color.r, color.g, color.b, color.a * alpha);
    batch.draw(region, cx - radius, cy - radius, 2f * radius, 2f * radius);
    batch.setColor(previous);
  }

  /**
   * Scatters snowflakes over an area; the same seed always gives the same flakes.
   *
   * @param batch batch to draw with
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param w width in pixels
   * @param h height in pixels
   * @param seed random seed
   * @param n number of flakes
   */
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

  /**
   * Draws a holly sprig: two leaves and three berries.
   *
   * @param batch batch to draw with
   * @param alpha opacity factor, 0 to 1
   * @param cx center x in pixels
   * @param cy center y in pixels
   */
  static void holly(Batch batch, float alpha, float cx, float cy) {
    disc(batch, GREEN_DARK, alpha, cx - 13, cy + 2, 11);
    disc(batch, GREEN, alpha, cx - 11, cy + 4, 9);
    disc(batch, GREEN_DARK, alpha, cx + 13, cy + 2, 11);
    disc(batch, GREEN, alpha, cx + 11, cy + 4, 9);
    disc(batch, RED_DARK, alpha, cx - 5, cy - 5, 6);
    disc(batch, RED, alpha, cx + 5, cy - 5, 6);
    disc(batch, RED, alpha, cx, cy + 3, 6);
  }

  /**
   * Draws a sprite with its bottom-left corner at x, y, sized in sprite pixels; an animated sprite
   * shows the frame of the current time.
   *
   * @param batch batch to draw with
   * @param sprite sprite to draw
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param pixel size of one sprite pixel on screen
   */
  static void sprite(Batch batch, Sprite sprite, float alpha, float x, float y, float pixel) {
    if (sprite.frames() == 1) {
      image(batch, sprite.path(), alpha, x, y, sprite.width() * pixel, sprite.height() * pixel);
      return;
    }
    Texture texture = texture(sprite.path());
    if (texture == null) return;
    int frameWidth = texture.getWidth() / sprite.frames();
    int frame = (int) (TimeUtils.millis() / FRAME_MILLIS % sprite.frames());
    Color previous = batch.getColor().cpy();
    batch.setColor(1f, 1f, 1f, alpha);
    batch.draw(
        new TextureRegion(texture, frame * frameWidth, 0, frameWidth, texture.getHeight()),
        x,
        y,
        sprite.width() * pixel,
        sprite.height() * pixel);
    batch.setColor(previous);
  }

  /**
   * Returns the width of a sprite.
   *
   * @param sprite sprite to measure
   * @param pixel size of one sprite pixel on screen
   * @return width in pixels
   */
  static float spriteWidth(Sprite sprite, float pixel) {
    return sprite.width() * pixel;
  }

  /**
   * Draws a texture fitted into a box, keeping its aspect ratio; missing textures draw nothing.
   *
   * @param batch batch to draw with
   * @param path texture path
   * @param alpha opacity factor, 0 to 1
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param width box width in pixels
   * @param height box height in pixels
   */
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

  /**
   * Draws a square part of a texture into a square, turned around its center; missing textures draw
   * nothing.
   *
   * @param batch batch to draw with
   * @param path texture path
   * @param alpha opacity factor, 0 to 1
   * @param srcX left edge of the part in texture pixels
   * @param srcY top edge of the part in texture pixels
   * @param srcSize side of the part in texture pixels
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param size side in pixels
   * @param degrees counterclockwise turn in degrees
   */
  static void region(
      Batch batch,
      String path,
      float alpha,
      int srcX,
      int srcY,
      int srcSize,
      float x,
      float y,
      float size,
      float degrees) {
    Texture texture = texture(path);
    if (texture == null) return;
    Color previous = batch.getColor().cpy();
    batch.setColor(1f, 1f, 1f, alpha);
    TextureRegion part = new TextureRegion(texture, srcX, srcY, srcSize, srcSize);
    float half = size / 2f;
    batch.draw(part, x, y, half, half, size, size, 1f, 1f, degrees);
    batch.setColor(previous);
  }

  /**
   * Creates a label in the ink of the interaction dialogs that lets clicks pass through.
   *
   * @param text label text, may contain translation keys
   * @param size font size
   * @param color font color
   * @param bold whether to use the bold font
   * @return the label
   */
  static Label label(String text, int size, Color color, boolean bold) {
    String shown = KitaCanvasNodes.local(text);
    Label label =
        bold
            ? Scene2dElementFactory.createBoldLabel(shown, size, color)
            : Scene2dElementFactory.createLabel(shown, size, color);
    label.setTouchable(Touchable.disabled);
    return label;
  }

  /**
   * Eases a value in 0..1 so motion starts fast and settles softly.
   *
   * @param t progress; clamped to 0..1
   * @return eased progress, 0 to 1
   */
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
