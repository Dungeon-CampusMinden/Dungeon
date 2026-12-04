package rooms.christmaskita.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import engine.System;
import engine.utils.settings.ClientSettings;

/**
 * Plays the quiet background music of the Christmas Kita on this client. The track loops and
 * follows the music and master volume settings.
 */
public final class ChristmasKitaMusic extends System {

  private static final String MUSIC = "rooms/christmasKita/music/silent_night.mp3";
  // The settings start the music slider low; the gain keeps the track audible but in the
  // background.
  private static final float MUSIC_GAIN = 2f;

  private Music music;

  /** Creates the music system. */
  public ChristmasKitaMusic() {
    super(AuthoritativeSide.CLIENT);
  }

  @Override
  public void execute() {
    if (music != null) return;
    music = Gdx.audio.newMusic(Gdx.files.internal(MUSIC));
    music.setLooping(true);
    ClientSettings.addVolumeListener((key, value) -> updateVolume());
    updateVolume();
    music.play();
  }

  private void updateVolume() {
    float volume = ClientSettings.musicVolume() / 100f * ClientSettings.masterVolume() / 100f;
    music.setVolume(Math.min(1f, volume * MUSIC_GAIN));
  }
}
