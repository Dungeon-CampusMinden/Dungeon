package rooms.christmaskita;

import com.badlogic.gdx.graphics.Color;
import engine.Game;
import engine.game.ClientStarter;
import engine.game.ECSManagement;
import engine.game.GameStarter;
import engine.game.MainMenu;
import engine.game.ServerStarter;
import engine.language.Language;
import engine.language.Localization;
import engine.utils.Tuple;
import engine.utils.logging.DungeonLoggerConfig;
import feature.components.Debugger;
import feature.emote.EmoteSystem;
import feature.entities.CharacterClass;
import feature.entities.HeroController;
import feature.questlog.QuestLogUI;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import java.util.logging.Level;
import rooms.christmaskita.level.ChristmasKitaClientLevel;
import rooms.christmaskita.level.ChristmasKitaLevel;
import rooms.christmaskita.prefabs.KitaPrefabs;

/**
 * Entry point for "Spiel der Spiele – Weihnachten in der Kita", an escape room about play in early
 * childhood education. The room is built from prefabs in the level editor, see KONZEPT.md.
 */
public final class ChristmasKita {

  private static final String LEVEL_KEY = "christmaskita";
  private static final String MENU_BACKGROUND_IMAGE =
      "rooms/christmasKita/menu/menu_background.png";
  private static final Color MENU_ACCENT_COLOR = new Color(0.98f, 0.8f, 0.33f, 1f);
  private static final CharacterClass[] CHARACTER_CLASSES = {
    CharacterClass.KITA_TRAINEE_WOMAN, CharacterClass.KITA_TRAINEE_MAN
  };

  /** Enables debug systems and the level editor while developing the room. */
  public static final boolean DEBUG_MODE = true;

  private ChristmasKita() {}

  /**
   * Starts the room.
   *
   * @param args command-line arguments; {@code --leveleditor} opens the level editor
   */
  public static void main(String[] args) {
    KitaPrefabs.register();
    QuestLogUI.register();
    // The floors bring their own variants; the engine's checker tint would lay a grid over them.
    Game.enableCheckPattern(false);
    DungeonLoggerConfig.builder()
        .consoleLevel(Level.WARNING)
        .enableConsole(true)
        .enableFile(false)
        .build();

    ServerStarter server =
        ServerStarter.builder(ChristmasKita::serverSetup)
            .characterClasses(CHARACTER_CLASSES)
            .levels(Tuple.of(LEVEL_KEY, ChristmasKitaLevel.class))
            .onConfigure(ChristmasKita::initLocalization)
            .onFrame(HeroController::drainAndApplyInputs)
            .build();

    ClientStarter client =
        ClientStarter.builder(server, ChristmasKitaClient::clientSetup)
            .levels(Tuple.of(LEVEL_KEY, ChristmasKitaClientLevel.class))
            .initLocalization(ChristmasKita::initLocalization)
            .build();

    GameStarter game =
        GameStarter.builder("Spiel der Spiele: Weihnachten in der Kita", ChristmasKita.class)
            .backgroundImage(MENU_BACKGROUND_IMAGE)
            .accentColor(MENU_ACCENT_COLOR)
            .localizedTitle(Language.EN, "Game of Games: Christmas at the Daycare")
            .language(Language.DE)
            .levelEditor("levels/christmasKita")
            .saveGame(LEVEL_KEY)
            .build();

    MainMenu.run(args, game, client, server);
  }

  /** Registers the shared escape-room texts, the room texts and the room translator. */
  static void initLocalization() {
    Localization localization = Game.localization();
    localization.registerTranslationFile(Language.DE, "language/escapeRoom/de.json");
    localization.registerTranslationFile(Language.EN, "language/escapeRoom/en.json");
    localization.registerTranslationFile(Language.DE, "language/christmasKita/de.json");
    localization.registerTranslationFile(Language.EN, "language/christmasKita/en.json");
    localization.setCurrentTranslator(new KitaTranslator());
  }

  private static void serverSetup() {
    ECSManagement.remove(AttributeBarSystem.class);
    ECSManagement.add(new EmoteSystem());
    if (DEBUG_MODE && !Game.isHeadless()) {
      ECSManagement.add(new Debugger());
      ECSManagement.add(new DebugDrawSystem());
      ECSManagement.add(new LevelEditorSystem());
    }
  }
}
