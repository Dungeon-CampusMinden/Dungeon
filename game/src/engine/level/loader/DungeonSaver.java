package engine.level.loader;

import com.badlogic.gdx.Gdx;
import engine.Game;
import engine.level.DungeonLevel;
import engine.level.elements.ILevel;
import engine.utils.ClipboardUtil;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * This class is responsible for saving the current state of the dungeon in the game.
 *
 * @see DungeonLoader
 */
public class DungeonSaver {

  /**
   * Saves the current dungeon and copies its serialized representation to the system clipboard.
   *
   * @param filePath the path of the file where the level is stored
   */
  public static void saveCurrentDungeon(String filePath) {
    saveCurrentDungeon(filePath, true);
  }

  /**
   * Saves the current dungeon and optionally copies its serialized representation to the clipboard.
   *
   * @param filePath the path of the file where the level is stored
   * @param copyToClipboard whether to copy the serialized level to the clipboard
   */
  public static void saveCurrentDungeon(String filePath, boolean copyToClipboard) {
    ILevel currentLevel = Game.currentLevel().orElse(null);
    if (currentLevel == null) {
      System.out.println("No level to save.");
      return;
    }
    if (!(currentLevel instanceof DungeonLevel dunLevel)) {
      System.out.println("Current level is not a DungeonLevel. Cannot save.");
      return;
    }
    String output = LevelParser.serializeLevel(dunLevel);
    if (copyToClipboard) ClipboardUtil.copyToClipboard(output);
    if (filePath != null && !filePath.isEmpty()) {
      Path file = levelFile(filePath);
      try {
        write(file, output);
        System.out.println("Level successfully saved: " + file);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * Resolves the file a level is saved to: an absolute path as it is, a relative one in the local
   * storage of the game.
   *
   * @param filePath the user-provided file path, see {@link #normalizeLevelFilePath(String)}
   * @return the level file
   */
  public static Path levelFile(String filePath) {
    String normalized = normalizeLevelFilePath(filePath);
    Path path = Path.of(normalized);
    return path.isAbsolute() ? path : Gdx.files.local(normalized).file().toPath();
  }

  // Writes a temporary file first, so a crash while saving can not leave a broken level behind.
  private static void write(Path file, String content) throws IOException {
    Path directory = file.toAbsolutePath().getParent();
    if (directory != null) Files.createDirectories(directory);
    Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
    Files.writeString(temporary, content, StandardCharsets.UTF_8);
    try {
      Files.move(
          temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }
  }

  /**
   * Converts a user-provided path into the level file path used by the saver.
   *
   * <p>The existing filename extension is replaced with {@code .level}. If the filename does not
   * already contain an underscore suffix, {@code _1} is added before the extension.
   *
   * @param filePath the user-provided file path
   * @return the normalized level file path
   */
  public static String normalizeLevelFilePath(String filePath) {
    int lastSeparator = Math.max(filePath.lastIndexOf('/'), filePath.lastIndexOf('\\'));
    int extensionStart = filePath.lastIndexOf('.');
    String pathWithoutExtension =
        extensionStart > lastSeparator ? filePath.substring(0, extensionStart) : filePath;
    int lastUnderscore = pathWithoutExtension.lastIndexOf('_');
    if (lastUnderscore <= lastSeparator) {
      pathWithoutExtension += "_1";
    }
    return pathWithoutExtension + ".level";
  }
}
