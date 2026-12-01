package rooms.lasthour.starter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import engine.Game;
import engine.game.PreRunConfiguration;
import engine.network.ConnectionListener;
import engine.utils.Tuple;
import engine.utils.components.draw.TextureGenerator;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.draw.shader.HueRemapShader;
import engine.utils.components.draw.shader.ShaderList;
import engine.utils.settings.ClientSettings;
import feature.components.Debugger;
import feature.credits.CreditsFeature;
import feature.entities.CharacterClass;
import feature.hud.AutoSaveIndicator;
import feature.input.systems.ControlsDialogSystem;
import feature.puzzle.PuzzlePieceItem;
import feature.survey.SurveyFeature;
import feature.systems.AttributeBarSystem;
import java.util.List;
import rooms.lasthour.level.LastHourLevel;
import rooms.lasthour.modules.computer.ComputerFactory;
import rooms.lasthour.modules.computer.ComputerStateSyncSystem;
import rooms.lasthour.modules.usbstick.UsbStickItem;
import rooms.lasthour.util.LastHourAchievements;
import rooms.lasthour.util.translation.TranslationKey;

/** The main class for the Multiplayer Client for development and testing purposes. */
public final class LastHourClient {

  private static final String BACKGROUND_MUSIC = "sounds/forest_bgm.wav";
  private static Music backgroundMusic;

  /** Pre-run registrations for the client (custom dialogs and items). */
  public static void registerClientContent() {
    LastHourAchievements.register();
    registerCustomDialogs();
    UsbStickItem.ensureRegistration();
    PuzzlePieceItem.ensureRegistration();
  }

  /** In-loop client setup (entity spawn handler, systems, connection listener). */
  public static void clientSetup() {
    AutoSaveIndicator.reset();
    LastHourLevel.ensureClientPuzzles();
    Game.add(new ControlsDialogSystem(() -> TranslationKey.PostIntroDialogText2));
    if (TheLastHour.DEBUG_MODE) {
      Game.add(new Debugger());
    }
    TheLastHour.registerLocalWorldTimerSystem();
    Game.remove(AttributeBarSystem.class);
    Game.add(new ComputerStateSyncSystem());

    setupMusic();
    staticRenderTextures();

    Game.network()
        .addConnectionListener(
            new ConnectionListener() {
              @Override
              public void onConnected() {
                Game.windowTitle("TheLastHour Client - " + PreRunConfiguration.username());
              }

              @Override
              public void onDisconnected(String reason) {}
            });
  }

  private static void registerCustomDialogs() {
    ComputerFactory.ensureRegistration();
    CreditsFeature.register();
    SurveyFeature.register();
  }

  private static final List<Tuple<String, Color>> USB_TEXTURES =
      List.of(
          Tuple.of("items/usb-side-green.png", Color.GREEN),
          Tuple.of("items/usb-side-blue.png", Color.BLUE),
          Tuple.of("items/usb-side-yellow.png", Color.YELLOW));

  /** Statically renders the needed textures. */
  private static void staticRenderTextures() {
    String basePath = "items/usb-side-red.png";
    float baseHue = 0.0f;

    for (Tuple<String, Color> usbTexture : USB_TEXTURES) {
      ShaderList shaderList = new ShaderList();

      String outTexturePath = usbTexture.a();
      Color color = usbTexture.b();
      float[] hsv = new float[3];
      shaderList.add("hueRemap", new HueRemapShader(baseHue, color.toHsv(hsv)[0] / 360f));

      TextureGenerator.registerRenderShaderTexture(basePath, outTexturePath, shaderList);
    }

    // Put the first frame of the idle animation of the rogue and the char03 characters into a
    // special texture in "@gen/char03.png" and "@gen/rogue.png", so they can be used for Dialogs
    // without needing to parse the spritesheet again.
    registerCharacterPortrait(CharacterClass.THE_LAST_HOUR_ROGUE, ROGUE_PORTRAIT_PATH);
    registerCharacterPortrait(CharacterClass.THE_LAST_HOUR_CHAR03, CHAR03_PORTRAIT_PATH);
  }

  /** Path of the generated portrait texture for the Rogue character. */
  public static final String ROGUE_PORTRAIT_PATH = "@gen/rogue.png";

  /** Path of the generated portrait texture for the Char03 character. */
  public static final String CHAR03_PORTRAIT_PATH = "@gen/char03.png";

  /** Width / height in pixels of a single frame in the character spritesheets. */
  private static final int CHARACTER_FRAME_SIZE = 32;

  private static final int CHARACTER_FRAME_PADDING = 8;

  /**
   * Extracts the first frame from the given character's spritesheet and registers it as a
   * standalone texture in the {@link TextureMap} under {@code outPath}.
   *
   * @param characterClass character whose sprite sheet should be sampled
   * @param outPath virtual texture-map output path for the generated portrait
   */
  private static void registerCharacterPortrait(CharacterClass characterClass, String outPath) {
    String sheetPath = characterClass.textures().pathString();
    if (!sheetPath.endsWith(".png")) {
      sheetPath = sheetPath + "/" + sheetPath.substring(sheetPath.lastIndexOf('/') + 1) + ".png";
    }
    TextureGenerator.registerSpritesheetRegionTexture(
        sheetPath,
        CHARACTER_FRAME_PADDING,
        CHARACTER_FRAME_PADDING,
        CHARACTER_FRAME_SIZE - CHARACTER_FRAME_PADDING * 2,
        CHARACTER_FRAME_SIZE - CHARACTER_FRAME_PADDING * 2,
        outPath);
  }

  /**
   * Initializes and starts the background music for the game, and sets up listeners to adjust the
   * volume based on client settings changes.
   */
  private static void setupMusic() {
    backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(BACKGROUND_MUSIC));
    backgroundMusic.setLooping(true);
    backgroundMusic.play();
    backgroundMusic.setVolume(
        ClientSettings.musicVolume() / 100f * ClientSettings.masterVolume() / 100f);

    ClientSettings.setOnVolumeChange((key, value) -> {
      if (key.equals(ClientSettings.KEY_MUSIC_VOLUME)
          || key.equals(ClientSettings.KEY_MASTER_VOLUME)) {
        backgroundMusic.setVolume(
            ClientSettings.musicVolume() / 100f * ClientSettings.masterVolume() / 100f);
      }
    });
  }
}
