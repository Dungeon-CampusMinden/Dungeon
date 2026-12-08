package feature.prefabs.types;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.language.Language;
import engine.level.elements.ILevel;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabInstanceCodec;
import feature.prefabs.PrefabProblem;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Authored marker describing the game a level is played in: its name and main menu.
 *
 * <p>Games exported from the standalone level editor read it from the level file before the game
 * starts, see {@link #info(String)}. Levels of the hand-made games ignore it.
 */
public final class GameInfoPrefab extends Prefab {

  /** Value of {@link #MENU_MUSIC} that plays no music. */
  public static final String NO_MUSIC = "none";

  private static final String TYPE = "game-info";
  private static final String DISPLAY_NAME = "Game Info";
  private static final ObjectMapper MAPPER = JsonMapper.builder().build();

  /** Name of the game, shown in the main menu and the window title. */
  public static final PrefabProperty<String> NAME =
      PrefabProperty.string("name", "Game Name", "My Dungeon Game", value -> !value.isBlank());

  /** Language of the game. */
  public static final PrefabProperty<String> LANGUAGE =
      PrefabProperty.selection(
          "language",
          "Language",
          Language.EN.name(),
          Arrays.stream(Language.values()).map(Language::name).toList());

  /** Color of the game name in the main menu. */
  public static final PrefabProperty<Color> ACCENT_COLOR =
      PrefabProperty.color("accentColor", "Name Color", new Color(0.92f, 0.74f, 0.22f, 1f));

  /** Image covering the main menu, an image path; empty for none. */
  public static final PrefabProperty<String> MENU_BACKGROUND =
      PrefabProperty.string("menuBackground", "Menu Background", "", value -> true);

  /** Music looping in the main menu, a sound name or {@link #NO_MUSIC}. */
  public static final PrefabProperty<String> MENU_MUSIC =
      PrefabProperty.openSelection(
          "menuMusic",
          "Menu Music",
          NO_MUSIC,
          () ->
              Stream.concat(Stream.of(NO_MUSIC), SoundEffectPrefab.soundNames().stream()).toList());

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(NAME, LANGUAGE, ACCENT_COLOR, MENU_BACKGROUND, MENU_MUSIC);

  /** Creates the game-info definition. */
  public GameInfoPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored game info.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public GameInfoPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Name, language and main menu of the game this level is exported as. A level has at"
        + " most one.";
  }

  @Override
  public List<String> aliases() {
    return List.of("title", "menu", "export", "settings", "name");
  }

  @Override
  public List<PrefabProblem> problems(ILevel level, PrefabInstance instance) {
    List<PrefabProblem> problems = new ArrayList<>();
    if (instance.active()) {
      String others = PrefabAssets.otherActive(level, instance, other -> true);
      if (!others.isEmpty()) {
        problems.add(PrefabProblem.error(instance.name(), "Describes the game, as " + others));
      }
    }
    if (!value(instance, MENU_BACKGROUND).isBlank()) {
      problems.addAll(PrefabAssets.missingImage(instance, MENU_BACKGROUND));
    }
    if (!NO_MUSIC.equals(value(instance, MENU_MUSIC))) {
      problems.addAll(PrefabAssets.missingSound(instance, MENU_MUSIC));
    }
    return problems;
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    return List.of();
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(value(instance, NAME));
  }

  /**
   * Reads the game info of a level file without loading the level, e.g. to show the main menu.
   *
   * <p>The first active game info is used; missing or invalid values are the defaults.
   *
   * @param levelJson content of a level file
   * @return the game info, the defaults if the level has none
   */
  public static Info info(String levelJson) {
    JsonNode properties = MAPPER.createObjectNode();
    try {
      for (JsonNode record : MAPPER.readTree(levelJson).path("prefabs")) {
        if (record instanceof ObjectNode object
            && TYPE.equals(object.path("type").asText())
            && PrefabInstanceCodec.decodeActive(object)) {
          properties = object.path("properties");
          break;
        }
      }
    } catch (RuntimeException e) {
      // An unreadable level describes no game.
    }
    String music = read(properties, MENU_MUSIC);
    return new Info(
        read(properties, NAME),
        Language.valueOf(read(properties, LANGUAGE)),
        read(properties, ACCENT_COLOR),
        Optional.of(read(properties, MENU_BACKGROUND)).filter(path -> !path.isBlank()),
        Optional.of(music).filter(name -> !NO_MUSIC.equals(name)));
  }

  private static <T> T read(JsonNode properties, PrefabProperty<T> property) {
    JsonNode node = properties.get(property.key());
    if (node == null || node.isNull()) return property.defaultValue();
    try {
      return property.decode(node);
    } catch (RuntimeException e) {
      return property.defaultValue();
    }
  }

  /**
   * Game info read from a level file.
   *
   * @param name name of the game
   * @param language language of the game
   * @param accentColor color of the name in the main menu
   * @param menuBackground image path of the main menu background
   * @param menuMusic sound name of the main menu music
   */
  public record Info(
      String name,
      Language language,
      Color accentColor,
      Optional<String> menuBackground,
      Optional<String> menuMusic) {}
}
