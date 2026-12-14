package engine.utils;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Assets that are not part of the game, e.g. the images and sounds of a level made with the
 * standalone level editor.
 *
 * <p>They use the internal paths of the game assets ({@code images/...}, {@code sounds/...}), so
 * every consumer finds them through {@code Gdx.files.internal}. They come either from a directory,
 * which {@link #install()} lays over the internal files, or from the classpath (an exported game
 * ships them in a jar), where internal files are looked up anyway. The classpath resource {@link
 * #ASSET_LIST} lists them there, because a classpath can not be listed.
 */
public final class CustomAssets {

  /** Classpath resource listing the internal paths of the custom assets on the classpath. */
  public static final String ASSET_LIST = "custom-game/assets.txt";

  private static Path directory;

  private CustomAssets() {}

  /**
   * Sets the directory the custom assets are read from, laid over the internal files.
   *
   * @param directory the directory, or {@code null} to use only the assets on the classpath
   */
  public static void directory(Path directory) {
    CustomAssets.directory = directory == null ? null : directory.toAbsolutePath().normalize();
  }

  /**
   * Returns the directory the custom assets are read from.
   *
   * @return the directory, empty if only the assets on the classpath are used
   */
  public static Optional<Path> directory() {
    return Optional.ofNullable(directory);
  }

  /**
   * Lays the custom asset directory over the internal files of libGDX. Called once when the
   * application is created; the directory may change afterwards.
   */
  public static void install() {
    if (Gdx.files != null && !(Gdx.files instanceof OverlayFiles)) {
      Gdx.files = new OverlayFiles(Gdx.files);
    }
  }

  /**
   * Lists the internal paths of all custom assets.
   *
   * @return internal paths with forward slashes, e.g. {@code sounds/door.wav}
   */
  public static List<String> paths() {
    List<String> paths = new ArrayList<>();
    if (directory != null) {
      try (Stream<Path> files = java.nio.file.Files.walk(directory)) {
        files
            .filter(java.nio.file.Files::isRegularFile)
            .map(file -> directory.relativize(file).toString().replace('\\', '/'))
            .sorted()
            .forEach(paths::add);
      } catch (IOException e) {
        // A missing directory has no assets.
      }
      return paths;
    }
    try (InputStream list = CustomAssets.class.getResourceAsStream("/" + ASSET_LIST)) {
      if (list == null) return paths;
      new String(list.readAllBytes(), StandardCharsets.UTF_8)
          .lines()
          .map(String::strip)
          .filter(line -> !line.isEmpty())
          .forEach(paths::add);
    } catch (IOException e) {
      // An unreadable list has no assets.
    }
    return paths;
  }

  // Internal files are taken from the custom asset directory first.
  private static final class OverlayFiles implements Files {
    private final Files files;

    private OverlayFiles(Files files) {
      this.files = files;
    }

    @Override
    public FileHandle getFileHandle(String path, FileType type) {
      return type == FileType.Internal ? internal(path) : files.getFileHandle(path, type);
    }

    @Override
    public FileHandle classpath(String path) {
      return files.classpath(path);
    }

    @Override
    public FileHandle internal(String path) {
      Path root = directory;
      if (root != null && !path.isEmpty()) {
        try {
          Path file = root.resolve(path).normalize();
          if (file.startsWith(root) && new File(file.toString()).isFile()) {
            return files.absolute(file.toString());
          }
        } catch (InvalidPathException e) {
          // Not a file name on this system, so not a custom asset either.
        }
      }
      return files.internal(path);
    }

    @Override
    public FileHandle external(String path) {
      return files.external(path);
    }

    @Override
    public FileHandle absolute(String path) {
      return files.absolute(path);
    }

    @Override
    public FileHandle local(String path) {
      return files.local(path);
    }

    @Override
    public String getExternalStoragePath() {
      return files.getExternalStoragePath();
    }

    @Override
    public boolean isExternalStorageAvailable() {
      return files.isExternalStorageAvailable();
    }

    @Override
    public String getLocalStoragePath() {
      return files.getLocalStoragePath();
    }

    @Override
    public boolean isLocalStorageAvailable() {
      return files.isLocalStorageAvailable();
    }
  }
}
