package rooms.christmaskita;

import com.badlogic.gdx.graphics.Color;
import engine.Game;
import engine.game.ClientStarter;
import engine.game.ECSManagement;
import engine.game.GameStarter;
import engine.game.MainMenu;
import engine.game.ServerProcess;
import engine.game.ServerStarter;
import engine.language.Language;
import engine.language.Localization;
import engine.tracking.TrackingConsentFeature;
import engine.utils.Tuple;
import engine.utils.logging.DungeonLoggerConfig;
import feature.components.Debugger;
import feature.credits.CreditsFeature;
import feature.emote.EmoteSystem;
import feature.entities.CharacterClass;
import feature.entities.HeroController;
import feature.questlog.QuestLogUI;
import feature.save.GameSaves;
import feature.survey.SurveyFeature;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import rooms.christmaskita.level.ChristmasKitaClientLevel;
import rooms.christmaskita.level.ChristmasKitaLevel;
import rooms.christmaskita.meta.KitaAchievements;
import rooms.christmaskita.prefabs.KitaPrefabs;

/**
 * Entry point for "Spiel der Spiele – Weihnachten in der Kita", an escape room about play in early
 * childhood education. The room is built from prefabs in the level editor, see KONZEPT.md.
 */
public final class ChristmasKita {

  /** Room ID used by tracking, surveys and the credits file. */
  public static final String ROOM_ID = "christmas-kita";

  private static final String LEVEL_KEY = "christmaskita";
  private static final String TRACKING_OPERATOR_EMAIL = "amatutat@hsbi.de";
  private static final String MENU_BACKGROUND_IMAGE =
      "rooms/christmasKita/menu/menu_background.png";
  private static final Color MENU_ACCENT_COLOR = new Color(0.98f, 0.8f, 0.33f, 1f);
  private static final CharacterClass[] CHARACTER_CLASSES = {
    CharacterClass.KITA_TRAINEE_WOMAN, CharacterClass.KITA_TRAINEE_MAN
  };

  /**
   * Adds the debug systems to every run while developing the room. The level editor with its save
   * path comes with {@code --leveleditor} instead.
   */
  public static final boolean DEBUG_MODE = false;

  private static UUID runId = UUID.randomUUID();
  private static final TrackingConsentFeature TRACKING_CONSENT =
      new TrackingConsentFeature(
          ROOM_ID, TRACKING_OPERATOR_EMAIL, () -> runId, KitaSave::updateTrackingConsent);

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
    initTracking(args);

    ServerStarter server =
        ServerStarter.builder(ChristmasKita::serverSetup)
            .characterClasses(CHARACTER_CLASSES)
            .levels(Tuple.of(LEVEL_KEY, ChristmasKitaLevel.class))
            .onConfigure(ChristmasKita::registerContent)
            .onFrame(HeroController::drainAndApplyInputs)
            .build();

    ClientStarter client =
        ClientStarter.builder(server, ChristmasKitaClient::clientSetup)
            .levels(Tuple.of(LEVEL_KEY, ChristmasKitaClientLevel.class))
            .initLocalization(ChristmasKita::initLocalization)
            .onConfigure(ChristmasKita::registerContent)
            .build();

    GameStarter game =
        GameStarter.builder("Spiel der Spiele: Weihnachten in der Kita", ChristmasKita.class)
            .backgroundImage(MENU_BACKGROUND_IMAGE)
            .accentColor(MENU_ACCENT_COLOR)
            .localizedTitle(Language.EN, "Game of Games: Christmas at the Daycare")
            .language(Language.DE)
            .levelEditor("levels/christmasKita")
            .saveGame(LEVEL_KEY)
            .creditsRoomId(ROOM_ID)
            .startupConsent(TRACKING_CONSENT::startupPrompt)
            .trackingSettings(TRACKING_CONSENT::settings)
            .build();

    MainMenu.run(args, game, client, server);
  }

  // A continued run keeps its run ID. The engine only reads a saved decision on the server, so the
  // menu takes the remembered decision as if it had just been chosen and does not ask again.
  private static void initTracking(String[] args) {
    List<String> arguments = List.of(args);
    Optional<KitaSave.RunData> saved = KitaSave.read();
    if (arguments.contains(GameSaves.LOAD_ARGUMENT)) {
      runId = saved.map(KitaSave.RunData::runId).orElseGet(UUID::randomUUID);
    }
    Boolean decision = saved.map(KitaSave.RunData::trackingConsent).orElse(null);
    if (decision != null && System.getProperty(ServerProcess.TRACKING_CONSENT_PROPERTY) == null) {
      System.setProperty(ServerProcess.TRACKING_CONSENT_PROPERTY, decision.toString());
    }
    TRACKING_CONSENT.initialize(args, () -> decision);
    if (arguments.contains(ServerProcess.SERVER_ARGUMENT)) {
      KitaSave.write(new KitaSave.RunData(runId, TRACKING_CONSENT.decision()));
    }
  }

  /** Registers texts, achievements, credits and surveys on the server and on every client. */
  static void registerContent() {
    initLocalization();
    KitaAchievements.register();
    CreditsFeature.register();
    SurveyFeature.register();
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
