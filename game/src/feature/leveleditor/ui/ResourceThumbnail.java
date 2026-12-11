package feature.leveleditor.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import feature.leveleditor.Resource;
import feature.leveleditor.ResourceKind;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Small picture of a {@link Resource}: a preview of an image, a symbol for a sound, a cross for
 * none.
 *
 * <p>Previews are loaded when they are first drawn, which a scroll pane does only for the visible
 * ones, and only as many per frame as fit into a few milliseconds. They are shrunk to at most
 * {@link #MAX_SIZE} pixels; the previews drawn last are kept for the next time.
 */
public final class ResourceThumbnail extends Widget {

  private static final int MAX_SIZE = 128;
  private static final int KEPT = 300;
  private static final long LOAD_NANOS_PER_FRAME = 6_000_000L;
  private static final float SYMBOL_SCALE = 0.55f;

  // Previews by path, the least recently drawn first.
  private static final LinkedHashMap<String, Preview> PREVIEWS =
      new LinkedHashMap<>(64, 0.75f, true);
  // Counts the files that changed, see forget.
  private static int changes;
  private static long loadFrame = -1;
  private static long loadNanos;

  private Resource resource;
  private final float size;

  // A shrunk image and the size of the original; no texture if the file can not be read.
  private record Preview(Texture texture, int width, int height) {}

  /**
   * Creates a thumbnail.
   *
   * @param resource shown file, {@code null} for none
   * @param size width and height
   */
  public ResourceThumbnail(Resource resource, float size) {
    this.resource = resource;
    this.size = size;
  }

  /**
   * Shows another file.
   *
   * @param resource shown file, {@code null} for none
   */
  public void resource(Resource resource) {
    this.resource = resource;
  }

  @Override
  public float getPrefWidth() {
    return size;
  }

  @Override
  public float getPrefHeight() {
    return size;
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    validate();
    Color color = getColor();
    batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
    if (resource == null) {
      symbol(batch, EditorTheme.icon("close", EditorTheme.TEXT_DISABLED), 0.4f);
    } else if (resource.kind() == ResourceKind.SOUND) {
      symbol(batch, EditorTheme.icon("sound", EditorTheme.TEXT_MUTED), SYMBOL_SCALE);
    } else {
      Preview preview = preview(resource.path(), true);
      if (preview != null && preview.texture() == null) {
        symbol(batch, EditorTheme.icon("warning", EditorTheme.WARNING), 0.4f);
      } else if (preview != null) {
        float scale =
            Math.min(
                getWidth() / preview.texture().getWidth(),
                getHeight() / preview.texture().getHeight());
        float width = preview.texture().getWidth() * scale;
        float height = preview.texture().getHeight() * scale;
        batch.draw(
            preview.texture(),
            getX() + (getWidth() - width) / 2f,
            getY() + (getHeight() - height) / 2f,
            width,
            height);
      }
    }
    batch.setColor(Color.WHITE);
  }

  private void symbol(Batch batch, Drawable symbol, float scale) {
    float side = Math.min(getWidth(), getHeight()) * scale;
    symbol.draw(
        batch, getX() + (getWidth() - side) / 2f, getY() + (getHeight() - side) / 2f, side, side);
  }

  /**
   * Returns the size of an image in pixels.
   *
   * @param path internal path of the image
   * @return width and height, empty if it can not be read
   */
  public static Optional<int[]> imageSize(String path) {
    Preview preview = preview(path, false);
    return preview == null || preview.texture() == null
        ? Optional.empty()
        : Optional.of(new int[] {preview.width(), preview.height()});
  }

  /**
   * Drops the preview of a file, e.g. after it was added, renamed or deleted.
   *
   * @param path internal path of the file
   */
  public static void forget(String path) {
    changes++;
    Preview preview = PREVIEWS.remove(path);
    if (preview != null && preview.texture() != null) preview.texture().dispose();
  }

  /**
   * Counts the files that changed, so their names can be shown again, see {@link #forget}.
   *
   * @return the number of changes so far
   */
  static int changes() {
    return changes;
  }

  // The preview of an image, loaded now unless the frame's time for loading is used up.
  private static Preview preview(String path, boolean budgeted) {
    Preview preview = PREVIEWS.get(path);
    if (preview != null) return preview;
    long frame = Gdx.graphics.getFrameId();
    if (frame != loadFrame) {
      loadFrame = frame;
      loadNanos = 0;
    }
    if (budgeted && loadNanos >= LOAD_NANOS_PER_FRAME) return null;
    long start = System.nanoTime();
    preview = load(path);
    loadNanos += System.nanoTime() - start;
    PREVIEWS.put(path, preview);
    Iterator<Map.Entry<String, Preview>> oldest = PREVIEWS.entrySet().iterator();
    while (PREVIEWS.size() > KEPT) {
      Preview dropped = oldest.next().getValue();
      oldest.remove();
      if (dropped.texture() != null) dropped.texture().dispose();
    }
    return preview;
  }

  private static Preview load(String path) {
    FileHandle file = Gdx.files.internal(path);
    if (!file.exists()) return new Preview(null, 0, 0);
    Pixmap image;
    try {
      image = new Pixmap(file);
    } catch (RuntimeException e) {
      return new Preview(null, 0, 0);
    }
    int width = image.getWidth();
    int height = image.getHeight();
    float scale = Math.min(1f, (float) MAX_SIZE / Math.max(width, height));
    if (scale >= 1f) {
      // Small images keep their sharp pixels when they are shown larger.
      Texture texture = new Texture(image);
      image.dispose();
      return new Preview(texture, width, height);
    }
    Pixmap small =
        shrink(
            image, Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)));
    Texture texture = new Texture(small);
    texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    small.dispose();
    return new Preview(texture, width, height);
  }

  // Halves an image until it is close to the size, so every pixel is part of the result. Disposes
  // the image.
  private static Pixmap shrink(Pixmap image, int width, int height) {
    Pixmap current = image;
    while (true) {
      boolean last = current.getWidth() / 2 < width || current.getHeight() / 2 < height;
      int nextWidth = last ? width : current.getWidth() / 2;
      int nextHeight = last ? height : current.getHeight() / 2;
      Pixmap next = new Pixmap(nextWidth, nextHeight, Pixmap.Format.RGBA8888);
      next.setBlending(Pixmap.Blending.None);
      next.setFilter(Pixmap.Filter.BiLinear);
      next.drawPixmap(
          current, 0, 0, current.getWidth(), current.getHeight(), 0, 0, nextWidth, nextHeight);
      current.dispose();
      current = next;
      if (last) return current;
    }
  }
}
