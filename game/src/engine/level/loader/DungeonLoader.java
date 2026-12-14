package engine.level.loader;

import engine.Game;
import engine.level.DungeonLevel;
import engine.level.Tile;
import engine.level.elements.ILevel;
import engine.utils.IVoidFunction;
import engine.utils.Tuple;
import engine.utils.components.path.IPath;
import engine.utils.components.path.SimpleIPath;
import engine.utils.logging.DungeonLogger;
import feature.level.MissingLevelException;
import feature.utils.EntityUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import java.util.stream.Stream;

/**
 * The DungeonLoader class is used to load {@link DungeonLevel} in the game. It is used to load
 * levels in a specific order or to load a specific level. The DungeonLoader class is used to load
 * levels from the file system or from a jar file.
 *
 * @see DungeonLevel
 */
public class DungeonLoader {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(DungeonLoader.class);
  private static final Random RANDOM = new Random();
  private static final String LEVEL_PATH_PREFIX = "/levels";
  private static final Map<String, List<String>> LEVELS = new HashMap<>();

  static {
    getAllLevelFilePaths();
  }

  private static final List<Tuple<String, Class<? extends DungeonLevel>>> levelOrder =
      new ArrayList<>();
  private static int currentLevel = -1;
  private static OptionalInt currentVariant = OptionalInt.empty();
  private static String currentLevelAssetPath;
  private static IVoidFunction afterAllLevels =
      () -> {
        System.out.println("Game Over!");
        System.out.println("You have passed all " + currentLevel + " levels!");
        Game.complete();
      };

  // Private constructor to prevent instantiation, as this class is a static utility class.
  private DungeonLoader() {}

  private static void getAllLevelFilePaths() {
    var levelResource = DungeonLoader.class.getResource(LEVEL_PATH_PREFIX);
    if (levelResource == null) {
      return;
    }
    if (levelResource.toString().startsWith("jar:")) {
      try {
        getAllLevelFilePathsFromJar(levelResource.toURI());
      } catch (IOException | URISyntaxException e) {
        LOGGER.warn("Failed to load level files from jar: {}", e.getMessage());
      }
    } else {
      try {
        getAllLevelFilePathsFromFileSystem(levelResource.toURI());
      } catch (IOException | URISyntaxException e) {
        LOGGER.warn("Failed to load level files from file system: {}", e.getMessage());
      }
    }
  }

  private static void getAllLevelFilePathsFromFileSystem(URI uri) throws IOException {
    Path path = Paths.get(uri);
    parseLevelFiles(path, false);
  }

  private static void getAllLevelFilePathsFromJar(URI uri) throws IOException {
    try (FileSystem fileSystem = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
      Path path = fileSystem.getPath(LEVEL_PATH_PREFIX);
      parseLevelFiles(path, true);
    }
  }

  private static void parseLevelFiles(Path path, boolean isJar) throws IOException {
    try (Stream<Path> paths = Files.walk(path)) {
      paths
          .filter(Files::isRegularFile)
          .forEach(file -> {
            String fileName = file.getFileName().toString();
            if (fileName.endsWith(".level")) {
              String[] parts = fileName.split("_");
              if (parts.length == 2) {
                String levelName = parts[0];
                String levelFilePath = file.toString();
                LEVELS
                    .computeIfAbsent(levelName, k -> new ArrayList<>())
                    .add(isJar ? "jar:" + levelFilePath : levelFilePath);
              } else {
                LOGGER.warn("Invalid level file name: {}", fileName);
              }
            }
          });
    }
  }

  /**
   * Adds a level to the level order.
   *
   * @param level A {@link Tuple} containing the level name and the level handler class. The level
   *     name is converted to lowercase.
   * @see #levelOrder()
   * @see #loadNextLevel()
   */
  @SafeVarargs
  public static void addLevel(Tuple<String, Class<? extends DungeonLevel>>... level) {
    for (Tuple<String, Class<? extends DungeonLevel>> t : level) {
      levelOrder.add(new Tuple<>(t.a().toLowerCase(), t.b()));
    }
  }

  /**
   * Sets the only level file of a level, instead of the files found below {@code levels/}.
   *
   * <p>The file is either a path in the file system or, prefixed with {@code jar:}, an absolute
   * classpath resource (e.g. {@code jar:/custom-game/level_1.level}).
   *
   * @param levelName The name of the level (in lowercase).
   * @param levelFilePath The level file to load for the level.
   */
  public static void levelFile(String levelName, String levelFilePath) {
    LEVELS.put(
        levelName.toLowerCase(),
        new ArrayList<>(List.of(Objects.requireNonNull(levelFilePath, "levelFilePath"))));
  }

  /**
   * Returns the current level order.
   *
   * @return The current level order.
   */
  public static List<String> levelOrder() {
    return levelOrder.stream().map(Tuple::a).toList();
  }

  /**
   * Returns the name of the current level (in lowercase).
   *
   * @return The name of the current level.
   * @throws IndexOutOfBoundsException If the current level index is out of bounds.
   */
  public static String currentLevel() {
    return levelOrder.get(currentLevel).a().toLowerCase();
  }

  /**
   * Returns the level handler for the given level name.
   *
   * @param levelName The name of the level.
   * @return The level handler for the given level name. (null if not found)
   * @see DungeonLevel
   */
  public static Optional<Class<? extends DungeonLevel>> levelHandler(String levelName) {
    for (Tuple<String, Class<? extends DungeonLevel>> level : levelOrder) {
      if (level.a().equalsIgnoreCase(levelName)) {
        return Optional.of(level.b());
      }
    }
    return Optional.empty();
  }

  private static ILevel getRandomVariant(String levelName) {
    List<String> levelVariants = LEVELS.get(levelName);

    if (levelVariants == null || levelVariants.isEmpty()) {
      throw new MissingLevelException(levelName);
    }

    // Random Level Variant Path
    int variant = RANDOM.nextInt(levelVariants.size());
    currentVariant = OptionalInt.of(variant);
    String levelAssetPath = levelVariants.get(variant);
    currentLevelAssetPath = levelAssetPath;
    IPath levelPath = new SimpleIPath(levelAssetPath);

    return DungeonLoader.loadFromPath(levelPath);
  }

  /**
   * Loads the next level in the level order.
   *
   * <p>If the current level is the last level in the level order, it will execute the callback
   * function set by {@link #afterAllLevels(IVoidFunction)}. Default is to close the game with a
   * "Game Over!" message.
   *
   * <p>It chooses a random variant of the next level.
   */
  public static void loadNextLevel() {
    DungeonLoader.currentLevel++;
    try {
      Game.currentLevel(getRandomVariant(currentLevel()));
    } catch (MissingLevelException | IndexOutOfBoundsException e) {
      afterAllLevels.execute();
    }
  }

  /**
   * Sets the callback function that will be executed after all levels are completed.
   *
   * <p>Default is to close the game with a "Game Over!" message.
   *
   * @param afterAllLevels The callback function to execute after all levels are completed.
   * @see IVoidFunction
   * @see #loadNextLevel()
   */
  public static void afterAllLevels(IVoidFunction afterAllLevels) {
    DungeonLoader.afterAllLevels = afterAllLevels;
  }

  /**
   * Loads a specific level (with a random variant).
   *
   * @param levelName The name of the level.
   */
  public static void loadLevel(String levelName) {
    setCurrentLevelByLevelName(levelName);
    Game.currentLevel(getRandomVariant(levelName));
  }

  /**
   * Loads an already constructed level under a registered logical level name.
   *
   * <p>This method performs no resource lookup, variant selection, or parsing. It installs the
   * supplied instance through {@link Game#currentLevel(ILevel)}, which triggers the normal
   * level-load callback of an installed LevelSystem. Both arguments and the registered level name
   * are validated before the current logical level is changed.
   *
   * @param levelName The already registered logical name of the level.
   * @param level The exact in-memory level instance to install.
   * @throws NullPointerException If {@code levelName} or {@code level} is {@code null}.
   * @throws MissingLevelException If {@code levelName} is not registered.
   */
  public static void loadInMemoryLevel(String levelName, DungeonLevel level) {
    String requiredName = Objects.requireNonNull(levelName, "levelName");
    DungeonLevel requiredLevel = Objects.requireNonNull(level, "level");
    int registeredIndex = registeredLevelIndex(requiredName);
    if (registeredIndex < 0) {
      throw new MissingLevelException(requiredName);
    }

    currentLevel = registeredIndex;
    currentVariant = OptionalInt.empty();
    currentLevelAssetPath = null;
    Game.currentLevel(requiredLevel);
  }

  /**
   * Loads a specific level (with a random variant).
   *
   * @param levelIndex The index of the level.
   * @throws IndexOutOfBoundsException If the level index is out of bounds.
   */
  public static void loadLevel(int levelIndex) {
    if (levelIndex < 0 || levelIndex >= levelOrder.size()) {
      throw new IndexOutOfBoundsException("Level index is out of bounds: " + levelIndex);
    }
    loadLevel(levelOrder.get(levelIndex).a());
    currentLevel = levelIndex;
  }

  /**
   * Loads a specific level variant.
   *
   * @param levelName The name of the level.
   * @param variant The index of the level variant.
   */
  public static void loadLevel(String levelName, int variant) {
    setCurrentLevelByLevelName(levelName);
    List<String> levelVariants = LEVELS.get(levelName);
    if (levelVariants == null || levelVariants.isEmpty() || variant >= levelVariants.size()) {
      throw new MissingLevelException(levelName);
    }

    currentVariant = OptionalInt.of(variant);
    String levelAssetPath = levelVariants.get(variant);
    currentLevelAssetPath = levelAssetPath;
    IPath levelPath = new SimpleIPath(levelAssetPath);
    Game.currentLevel(DungeonLoader.loadFromPath(levelPath));

    // Set the local player, if there is one, on the start tile. A server places its players itself.
    Optional<Tile> startTile = Game.currentLevel().orElseThrow().startTile();
    startTile.ifPresentOrElse(
        tile ->
            Game.player()
                .ifPresent(
                    player -> EntityUtils.setPosition(player, tile.position().toCenteredPoint())),
        () -> {
          LOGGER.warn("No start tile found for the current level");
        });
  }

  private static void setCurrentLevelByLevelName(String levelName) {
    DungeonLoader.currentLevel = -1;
    for (int i = 0; i < levelOrder.size(); i++) {
      if (levelOrder.get(i).a().equals(levelName)) {
        DungeonLoader.currentLevel = i;
        break;
      }
    }

    if (currentLevel == -1) {
      throw new MissingLevelException(levelName);
    }
  }

  private static int registeredLevelIndex(String levelName) {
    for (int i = 0; i < levelOrder.size(); i++) {
      if (levelOrder.get(i).a().equals(levelName)) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Reloads the current resource-backed level with the current variant.
   *
   * <p>In-memory levels have no resource variant to reconstruct and therefore cannot be reloaded.
   *
   * @throws IllegalStateException If the current level was installed in memory.
   */
  public static void reloadCurrentLevel() {
    if (currentLevel < 0 || currentLevel >= levelOrder.size()) {
      throw new IndexOutOfBoundsException("Current level index is out of bounds: " + currentLevel);
    }
    int variant =
        currentVariant.orElseThrow(() ->
            new IllegalStateException(
                "Cannot reload an in-memory level without a resource variant"));
    loadLevel(levelOrder.get(currentLevel).a(), variant);
  }

  /**
   * Returns the index of the current level.
   *
   * @return The index of the current level.
   */
  public static int currentLevelIndex() {
    return currentLevel;
  }

  /**
   * Returns the resource variant index of the current level, if one exists.
   *
   * @return The resource variant index, or empty for an in-memory or cleared level.
   */
  public static OptionalInt currentVariantIndex() {
    return currentVariant;
  }

  /**
   * Returns the path of the currently loaded level asset, if it was loaded from a resource file.
   *
   * @return the current level asset path, or empty for an in-memory level.
   */
  public static Optional<String> currentLevelAssetPath() {
    return Optional.ofNullable(currentLevelAssetPath);
  }

  /**
   * Get the number of registered levels.
   *
   * @return Number of registered levels.
   */
  public static int levelCount() {
    return levelOrder.size();
  }

  /**
   * Loads a DungeonLevel from the given path.
   *
   * @param path The path to the level file.
   * @return The loaded DungeonLevel.
   * @throws MissingLevelException If the level file is not found.
   * @throws RuntimeException If an I/O error occurs while reading the level file.
   */
  private static DungeonLevel loadFromPath(IPath path) {
    try {
      BufferedReader reader;
      if (path.pathString().startsWith("jar:")) {
        InputStream is = DungeonLevel.class.getResourceAsStream(path.pathString().substring(4));
        if (is == null) {
          LOGGER.error("Level file not found in jar: {}", path.pathString());
          throw new MissingLevelException(path.toString());
        }
        reader = new BufferedReader(new InputStreamReader(is));
      } else {
        File file = new File(path.pathString());
        if (!file.exists()) {
          LOGGER.error("Level file not found: {}", path.pathString());
          throw new MissingLevelException(path.toString());
        }
        reader = new BufferedReader(new FileReader(file));
      }

      // Closed right away, an open file can not be replaced or moved on Windows.
      try (reader) {
        return LevelParser.parseLevel(reader, currentLevel());
      }
    } catch (IOException e) {
      throw new RuntimeException("Error reading level file", e);
    }
  }

  /**
   * Clears the registered level order while preserving discovered level assets.
   *
   * <p>This is useful when switching between client and authoritative level handlers before the
   * game has started.
   */
  public static void clearLevelOrder() {
    levelOrder.clear();
    currentLevel = -1;
    currentVariant = OptionalInt.empty();
    currentLevelAssetPath = null;
  }

  /**
   * Clears all levels from the DungeonLoader.
   *
   * <p>This method resets the discovered assets, level order, current level index, and current
   * variant presence.
   */
  public static void clearLevels() {
    LEVELS.clear();
    clearLevelOrder();
  }
}
