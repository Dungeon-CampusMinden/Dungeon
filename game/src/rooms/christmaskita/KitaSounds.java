package rooms.christmaskita;

import engine.sound.ISound;

/**
 * Sounds of the Christmas Kita. Popups and the arcade play them on the client of the player they
 * belong to, see {@link engine.sound.Sounds#playUi(ISound)}.
 */
public enum KitaSounds implements ISound {
  /** A new item lands in the backpack. */
  ITEM("kenney_ui_confirmation_003", .6f),
  /** The gnome of Wichtel-Hüpfer jumps. */
  JUMP("retro_beep_01", .35f),
  /** The gnome catches a star. */
  STAR("kenney_ui_glass_006", .5f),
  /** The gnome runs into a snowball or a gift. */
  CRASH("retro_event_wrong", .5f),
  /** A round beats Ms Tannberg's high score. */
  RECORD("retro_event_correct", .6f);

  private final String soundName;
  private final float volume;

  KitaSounds(String soundName, float volume) {
    this.soundName = soundName;
    this.volume = volume;
  }

  @Override
  public String soundName() {
    return soundName;
  }

  @Override
  public float volume() {
    return volume;
  }
}
