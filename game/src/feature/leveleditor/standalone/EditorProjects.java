package feature.leveleditor.standalone;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import engine.level.loader.LevelParser;
import feature.leveleditor.ResourceKind;
import feature.prefabs.types.GameInfoPrefab;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * The projects of the standalone level editor, kept in its user data directory.
 *
 * <p>A project is a directory named like the project, holding the level file {@link #LEVEL_FILE}
 * and the custom assets of the level below {@code assets/}, with the internal paths of the game
 * assets: {@code assets/images/...} and {@code assets/sounds/<name>.wav}.
 */
public final class EditorProjects {

  /** File name of the level of a project. */
  public static final String LEVEL_FILE = "level_1.level";

  private static final String PROJECTS = "projects";
  private static final String LAST_PROJECT = "last-project.txt";

  private static final ObjectMapper MAPPER = JsonMapper.builder().build();

  private final Path root;

  /**
   * Creates the projects kept in a directory.
   *
   * @param root data directory of the editor
   */
  public EditorProjects(Path root) {
    this.root = root;
  }

  /**
   * Returns the user data directory of an application, created on demand.
   *
   * @param name name of the application, made safe for a file name
   * @return {@code %APPDATA%/<name>}, {@code ~/Library/Application Support/<name>} or {@code
   *     $XDG_DATA_HOME/<name>} (default {@code ~/.local/share/<name>})
   */
  public static Path userDataDirectory(String name) {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    Path home = Path.of(System.getProperty("user.home"));
    Path base;
    if (os.contains("win")) {
      String appData = System.getenv("APPDATA");
      base = appData != null ? Path.of(appData) : home.resolve("AppData/Roaming");
    } else if (os.contains("mac")) {
      base = home.resolve("Library/Application Support");
    } else {
      String dataHome = System.getenv("XDG_DATA_HOME");
      base =
          dataHome != null && !dataHome.isBlank()
              ? Path.of(dataHome)
              : home.resolve(".local/share");
    }
    return base.resolve(fileName(name));
  }

  /**
   * Makes a name usable as a file name on every system.
   *
   * @param name any name
   * @return the name without characters that are not allowed in file names, never blank, with an
   *     {@code _} after names Windows reserves for devices, such as {@code CON}
   */
  public static String fileName(String name) {
    String safe =
        name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "")
            .replaceAll("\\s+", " ")
            .strip()
            .replaceAll("^\\.+|\\.+$", "")
            .replaceFirst("(?i)^(CON|PRN|AUX|NUL|COM\\d|LPT\\d)(?=\\.|$)", "$1_");
    return safe.isEmpty() ? "Untitled" : safe;
  }

  /**
   * Lists the projects, the last opened first, the others by name.
   *
   * @return project names
   */
  public List<String> names() {
    Path projects = root.resolve(PROJECTS);
    if (!Files.isDirectory(projects)) return List.of();
    Optional<String> last = last();
    try (Stream<Path> entries = Files.list(projects)) {
      return entries
          .filter(entry -> Files.isRegularFile(entry.resolve(LEVEL_FILE)))
          .map(entry -> entry.getFileName().toString())
          .sorted(
              Comparator.comparing((String name) -> !last.map(name::equals).orElse(false))
                  .thenComparing(String.CASE_INSENSITIVE_ORDER))
          .toList();
    } catch (IOException e) {
      return List.of();
    }
  }

  /**
   * Returns the directory of a project.
   *
   * @param name project name
   * @return its directory, which might not exist
   */
  public Path directory(String name) {
    return root.resolve(PROJECTS).resolve(name);
  }

  /**
   * Returns the level file of a project.
   *
   * @param name project name
   * @return its level file
   */
  public Path levelFile(String name) {
    return directory(name).resolve(LEVEL_FILE);
  }

  /**
   * Returns the directory of the custom assets of a project.
   *
   * @param name project name
   * @return its asset directory, which might not exist
   */
  public Path assets(String name) {
    return directory(name).resolve("assets");
  }

  /**
   * Returns the project opened last, if it still exists.
   *
   * @return its name
   */
  public Optional<String> last() {
    try {
      String name = Files.readString(root.resolve(LAST_PROJECT), StandardCharsets.UTF_8).strip();
      return Files.isRegularFile(levelFile(name)) ? Optional.of(name) : Optional.empty();
    } catch (IOException | RuntimeException e) {
      return Optional.empty();
    }
  }

  /**
   * Remembers the project opened last.
   *
   * @param name project name
   */
  public void last(String name) {
    try {
      Files.createDirectories(root);
      Files.writeString(root.resolve(LAST_PROJECT), name, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Can not remember the project " + name, e);
    }
  }

  /** Forgets the project opened last. */
  public void forgetLast() {
    try {
      Files.deleteIfExists(root.resolve(LAST_PROJECT));
    } catch (IOException e) {
      throw new IllegalStateException("Can not forget the last project", e);
    }
  }

  /**
   * Returns a project name that is not used yet.
   *
   * @param wanted wanted name
   * @return the wanted name made safe, with a number appended if it is taken
   */
  public String freeName(String wanted) {
    String base = fileName(wanted);
    String name = base;
    for (int number = 2; Files.exists(directory(name)) || taken(name); number++) {
      name = base + " " + number;
    }
    return name;
  }

  // File systems that ignore case would mix up "Room" and "room".
  private boolean taken(String name) {
    return names().stream().anyMatch(name::equalsIgnoreCase);
  }

  /**
   * Creates a project with a small empty room.
   *
   * @param wanted wanted project name, also the name of the game
   * @return the name of the project
   */
  public String create(String wanted) {
    String name = freeName(wanted);
    write(name, newLevel(name));
    return name;
  }

  /**
   * Creates a project from a level file.
   *
   * @param levelFile level file to copy
   * @return the name of the project, taken from the file name
   * @throws IOException if the file can not be read
   * @throws IllegalArgumentException if the game can not read the level
   */
  public String importLevel(Path levelFile) throws IOException {
    String fileName = levelFile.getFileName().toString();
    String level = Files.readString(levelFile, StandardCharsets.UTF_8);
    check(level, fileName);
    String name = freeName(fileName.replaceAll("(_\\d+)?\\.[^.]*$", ""));
    write(name, level);
    return name;
  }

  /**
   * Returns whether the game can read the level of a project.
   *
   * @param name project name
   * @return true if its level file can be read and parsed
   */
  public boolean readable(String name) {
    try {
      check(Files.readString(levelFile(name), StandardCharsets.UTF_8), name);
      return true;
    } catch (IOException | IllegalArgumentException e) {
      return false;
    }
  }

  private static void check(String level, String source) {
    try {
      LevelParser.parseLevel(level, DungeonLevelEditor.LEVEL);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException(source + " is not a readable level: " + e.getMessage(), e);
    }
  }

  // A walled room with the start in its middle, and the game info named like the project.
  private static String newLevel(String name) {
    int width = 15;
    int height = 11;
    ObjectNode level = MAPPER.createObjectNode();
    level.put("version", 5);
    level.put("design", "DEFAULT");
    ArrayNode layout = level.putArray("layout");
    for (int y = 0; y < height; y++) {
      StringBuilder row = new StringBuilder();
      for (int x = 0; x < width; x++) {
        boolean wall = x == 0 || y == 0 || x == width - 1 || y == height - 1;
        row.append(wall ? 'W' : 'F');
      }
      layout.add(row.toString());
    }
    ObjectNode start = level.putArray("startTiles").addObject();
    start.put("x", (float) (width / 2));
    start.put("y", (float) (height / 2));
    level.putObject("namedPoints");
    level.putArray("decorations");
    level.putArray("prefabGroups");
    ObjectNode info = level.putArray("prefabs").addObject();
    info.put("name", "game-info");
    info.put("type", "game-info");
    info.putObject("properties").put(GameInfoPrefab.NAME.key(), name);
    return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(level);
  }

  private void write(String name, String level) {
    try {
      Files.createDirectories(assets(name));
      Files.writeString(levelFile(name), level, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Can not create the project " + name, e);
    }
  }

  /**
   * Renames a project.
   *
   * @param name current name
   * @param wanted wanted name
   * @return the new name, made safe and unique
   * @throws IOException if the directory can not be renamed
   */
  public String rename(String name, String wanted) throws IOException {
    String safe = fileName(wanted);
    if (safe.equals(name)) return name;
    // A file system that ignores case finds the project itself under a name that only changes case.
    String renamed = safe.equalsIgnoreCase(name) ? safe : freeName(wanted);
    move(directory(name), directory(renamed));
    // A file system that ignores case still finds the last project under its old name.
    if (last().map(name::equals).orElse(true)) last(renamed);
    return renamed;
  }

  /**
   * Deletes a project with all its files.
   *
   * @param name project name
   * @throws IOException if a file can not be deleted
   */
  public void delete(String name) throws IOException {
    Path directory = directory(name);
    if (!Files.exists(directory)) return;
    try (Stream<Path> files = Files.walk(directory)) {
      for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
    }
  }

  /**
   * Copies an image or sound into the assets of a project, keeping its name. A number is appended
   * if the name is taken.
   *
   * @param name project name
   * @param file image ({@code .png}, {@code .jpg}) or sound ({@code .wav}) to copy
   * @return the internal path of the copy, e.g. {@code images/custom/door.png}
   * @throws IOException if the file can not be copied
   * @throws IllegalArgumentException if the file is neither an image nor a sound the game can play
   */
  public String importAsset(String name, Path file) throws IOException {
    String fileName = file.getFileName().toString();
    ResourceKind kind =
        ResourceKind.of(fileName)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Only images (.png, .jpg) and sounds (.wav) can be added: " + fileName));
    if (kind == ResourceKind.SOUND) checkPlayable(file);
    String extension = ResourceKind.extension(fileName);
    String base = fileName(fileName.substring(0, fileName.length() - extension.length() - 1));
    String unique = base;
    for (int number = 2; taken(name, kind, unique, extension); number++) {
      unique = base + " " + number;
    }
    String path = kind.folder() + "/" + unique + "." + extension;
    Path target = asset(name, path);
    Files.createDirectories(target.getParent());
    Files.copy(file, target, StandardCopyOption.COPY_ATTRIBUTES);
    return path;
  }

  /**
   * Renames an image or sound of a project, keeping its folder and extension.
   *
   * @param name project name
   * @param path internal path of the file, e.g. {@code images/custom/door.png}
   * @param wanted new name, without extension
   * @return the new internal path
   * @throws IOException if the file can not be renamed
   * @throws IllegalArgumentException if the name is taken
   */
  public String renameAsset(String name, String path, String wanted) throws IOException {
    ResourceKind kind =
        ResourceKind.of(path)
            .orElseThrow(() -> new IllegalArgumentException("Unknown file " + path));
    String extension = ResourceKind.extension(path);
    // A typed extension is not doubled.
    String base = fileName(wanted.replaceFirst("(?i)\\." + extension + "$", ""));
    String renamed = path.substring(0, path.lastIndexOf('/') + 1) + base + "." + extension;
    if (renamed.equals(path)) return path;
    // A file system that ignores case finds the file itself under a name that only changes case.
    if (!renamed.equalsIgnoreCase(path) && taken(name, kind, base, extension)) {
      throw new IllegalArgumentException("There already is a file named " + base + "." + extension);
    }
    move(asset(name, path), asset(name, renamed));
    return renamed;
  }

  // A file system that ignores case might take a move that only changes case for a move onto the
  // file itself and skip it, a detour over another name renames it.
  private static void move(Path from, Path to) throws IOException {
    if (Files.exists(to) && Files.isSameFile(from, to)) {
      Path detour = from.resolveSibling(from.getFileName() + ".renaming");
      Files.move(from, detour);
      from = detour;
    }
    Files.move(from, to);
  }

  /**
   * Deletes an image or sound of a project.
   *
   * @param name project name
   * @param path internal path of the file, e.g. {@code images/custom/door.png}
   * @throws IOException if the file can not be deleted
   */
  public void deleteAsset(String name, String path) throws IOException {
    Files.deleteIfExists(asset(name, path));
  }

  // The game plays only the sounds the audio backend reads, e.g. no WAV files with 24 bits.
  private static void checkPlayable(Path file) {
    if (Gdx.audio == null) return;
    try {
      Gdx.audio.newMusic(new FileHandle(file.toFile())).dispose();
    } catch (GdxRuntimeException e) {
      Throwable cause = e;
      while (cause.getCause() != null) cause = cause.getCause();
      throw new IllegalArgumentException(
          "Can not add "
              + file.getFileName()
              + ", the game can not play it: "
              + cause.getMessage());
    }
  }

  // Sounds share one name space with the sounds of the game.
  private boolean taken(String name, ResourceKind kind, String base, String extension) {
    String path = kind.folder() + "/" + base + "." + extension;
    return Files.exists(asset(name, path))
        || (kind == ResourceKind.SOUND && Gdx.files.internal(path).exists());
  }

  private Path asset(String name, String path) {
    Path assets = assets(name).toAbsolutePath().normalize();
    Path file = assets.resolve(path).normalize();
    if (!file.startsWith(assets)) throw new IllegalArgumentException("Not a file of the project");
    return file;
  }
}
