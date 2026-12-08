package rooms.christmaskita.meta;

import engine.Entity;
import engine.Game;
import feature.achievements.AchievementManager;
import java.util.Locale;

/**
 * Achievements of the Christmas Kita room; definitions live in {@code
 * achievements/christmas-kita.json}.
 */
public enum KitaAchievements {
  /** Group room I is open again. */
  FIRST_ROOM,
  /** The last door of the advent calendar is open. */
  ADVENT_CALENDAR,
  /** Every room of the Kita is open again. */
  ALL_ROOMS,
  /** All rhymes at the sofa were solved without a wrong answer. */
  ALL_RHYMES,
  /** Fridolin's rhyme book is mended. */
  RHYME_BOOK,
  /** The party was saved before four o'clock. */
  IN_TIME,
  /** The party was saved with more than twenty minutes to spare. */
  QUICK,
  /** The party was saved without the house phone. */
  NO_PHONE,
  /** The party was saved with nothing but first hints from the house phone. */
  PHONE_LEVEL_ONE,
  /** Fridolin was whacked in "Hau den Fridolin". */
  FRIDOLIN_WHACKED,
  /** The arcade high score was beaten. */
  HIGHSCORE,
  /** Mrs Tannberg's secret was found in the arcade. */
  TANNBERG_SECRET;

  /** Definition file inside the assets. */
  public static final String DEFINITION_PATH = "achievements/christmas-kita.json";

  /** Runtime file with the locally recorded unlocks. */
  public static final String STATUS_PATH = "christmas-kita-achievement-unlock.json";

  /** Registers the definitions for the menu, the server and the clients. */
  public static void register() {
    AchievementManager.registerAchievements(DEFINITION_PATH, STATUS_PATH);
  }

  /** Unlocks the achievement for all players from authoritative room logic. */
  public void unlock() {
    if (!Game.isMultiplayerClient()) AchievementManager.instance().pop(id());
  }

  /**
   * Unlocks the achievement for an action of a player; the definition decides the recipients.
   *
   * @param player acting player
   */
  public void unlock(Entity player) {
    if (!Game.isMultiplayerClient()) AchievementManager.instance().popFor(player, id());
  }

  /**
   * Returns the definition and localization key.
   *
   * @return namespaced achievement ID
   */
  public String id() {
    return "christmaskita_" + name().toLowerCase(Locale.ROOT);
  }
}
