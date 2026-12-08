package rooms.christmaskita.meta;

import static rooms.christmaskita.meta.KitaTracking.Puzzle.ADVENT_CALENDAR;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.CABLES;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.CARDBOARD_BRIDGE;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.ELF_DOOR;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.FINALE;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.GIFT_BOXES;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.GIFT_DICE;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.GIFT_HATS;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.IMAGE_PUZZLE;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.KEYPAD;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.MARBLE_RUN;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.MEMORY;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.MOTTO;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.OFFICE;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.PHOTO_FRAME;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.RHYME_1;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.RHYME_2;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.RHYME_3;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.RHYME_4;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.RHYME_BOOK;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.SCENE_LEGO;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.SCENE_TAG;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.SCENE_UPROAR;
import static rooms.christmaskita.meta.KitaTracking.Puzzle.SCENE_WIZARD_SCHOOL;

import engine.Entity;
import engine.level.elements.ILevel;
import feature.prefabs.GameFlags;
import feature.prefabs.PrefabRuntime;
import feature.timer.WorldTimerComponent;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import rooms.christmaskita.meta.KitaTracking.Puzzle;
import rooms.christmaskita.prefabs.AdventCalendarPrefab;
import rooms.christmaskita.prefabs.ArcadePrefab;
import rooms.christmaskita.prefabs.GiftPrefab;
import rooms.christmaskita.prefabs.MemoryPrefab;
import rooms.christmaskita.prefabs.RhymeRiddlePrefab;
import rooms.christmaskita.prefabs.WhackFridolinPrefab;

/**
 * Follows the progress of the Christmas Kita on the server: records puzzle starts and solutions,
 * unlocks the achievements and sets the time in the closing text.
 *
 * <p>Most puzzles end with a game flag of the level, a few with an event of their prefab. Answers
 * and hints come in from the scene, rhyme and phone prefabs.
 */
public final class KitaProgress {

  // The steps of the house phone in game order and the puzzle each step is about.
  private static final List<Map.Entry<String, Puzzle>> PHONE_STEPS =
      List.of(
          Map.entry("gr1-offen", PHOTO_FRAME),
          Map.entry("buero-offen", OFFICE),
          Map.entry("stauraum-offen", KEYPAD),
          Map.entry("theater-offen", SCENE_UPROAR),
          Map.entry("archiv-offen", SCENE_WIZARD_SCHOOL),
          Map.entry("garten-offen", IMAGE_PUZZLE),
          Map.entry("gr2-offen", MOTTO),
          Map.entry("bauecke-offen", MARBLE_RUN),
          Map.entry("spiel-draussen", SCENE_TAG),
          Map.entry("lichterkette", CABLES),
          Map.entry("spiel-konstruktion", CARDBOARD_BRIDGE),
          Map.entry("reime-komplett", RHYME_BOOK),
          Map.entry("wichteltuer-offen", ELF_DOOR),
          Map.entry("fertig", FINALE));

  // The puzzles a flag makes accessible: first the next puzzle of the phone, then those off it.
  private static final Map<String, List<Puzzle>> STARTS =
      Map.ofEntries(
          Map.entry("gr1-offen", List.of(OFFICE)),
          Map.entry("buero-offen", List.of(KEYPAD)),
          Map.entry("stauraum-offen", List.of(SCENE_UPROAR, GIFT_DICE, GIFT_HATS, GIFT_BOXES)),
          Map.entry("theater-offen", List.of(SCENE_WIZARD_SCHOOL)),
          Map.entry("archiv-offen", List.of(IMAGE_PUZZLE, MEMORY)),
          Map.entry("garten-offen", List.of(MOTTO)),
          Map.entry("gr2-offen", List.of(MARBLE_RUN)),
          Map.entry("bauecke-offen", List.of(SCENE_TAG, SCENE_LEGO)),
          Map.entry("spiel-draussen", List.of(CABLES)),
          Map.entry("lichterkette", List.of(CARDBOARD_BRIDGE)),
          Map.entry("spiel-konstruktion", List.of(RHYME_BOOK)),
          Map.entry("reime-komplett", List.of(ELF_DOOR)),
          Map.entry("wichteltuer-offen", List.of(FINALE)),
          Map.entry("sofa-bereit", List.of(RHYME_1)),
          Map.entry("reim-1-geloest", List.of(RHYME_2)),
          Map.entry("reim-2-geloest", List.of(RHYME_3)),
          Map.entry("reim-3-geloest", List.of(RHYME_4)));

  private static final Map<String, Puzzle> SOLVED_BY_FLAG =
      Map.ofEntries(
          Map.entry("gr1-offen", PHOTO_FRAME),
          Map.entry("buero-offen", OFFICE),
          Map.entry("stauraum-offen", KEYPAD),
          Map.entry("szene-remmidemmi", SCENE_UPROAR),
          Map.entry("szene-zauberschule", SCENE_WIZARD_SCHOOL),
          Map.entry("szene-lego", SCENE_LEGO),
          Map.entry("szene-fangen", SCENE_TAG),
          Map.entry("garten-offen", IMAGE_PUZZLE),
          Map.entry("gr2-offen", MOTTO),
          Map.entry("murmelbahn", MARBLE_RUN),
          Map.entry("lichterkette", CABLES),
          Map.entry("kartonbruecke", CARDBOARD_BRIDGE),
          Map.entry("reime-komplett", RHYME_BOOK),
          Map.entry("wichteltuer-offen", ELF_DOOR),
          Map.entry("reim-1-geloest", RHYME_1),
          Map.entry("reim-2-geloest", RHYME_2),
          Map.entry("reim-3-geloest", RHYME_3),
          Map.entry("fertig", FINALE));

  private static final Map<String, KitaAchievements> ACHIEVEMENT_BY_FLAG =
      Map.of(
          "gr1-offen", KitaAchievements.FIRST_ROOM,
          "raeume-offen", KitaAchievements.ALL_ROOMS,
          "reime-komplett", KitaAchievements.RHYME_BOOK);

  private static final Map<String, Puzzle> SCENES =
      Map.of(
          "szene-remmidemmi", SCENE_UPROAR,
          "szene-zauberschule", SCENE_WIZARD_SCHOOL,
          "szene-lego", SCENE_LEGO,
          "szene-fangen", SCENE_TAG);
  private static final Map<String, Puzzle> RHYMES =
      Map.of("reim-1", RHYME_1, "reim-2", RHYME_2, "reim-3", RHYME_3, "reim-4", RHYME_4);
  private static final Map<String, Puzzle> GIFTS =
      Map.of("paket-wuerfel", GIFT_DICE, "paket-huete", GIFT_HATS, "paket-kartons", GIFT_BOXES);
  private static final List<String> PRANKS =
      List.of("streich-lego", "streich-zauberschule", "streich-remmidemmi", "streich-fangen");
  private static final String ARCADE = "arcade-automat";

  // Flags of this class itself; flags keep them in the savegame for the achievements at the end.
  private static final String HINT_FLAG = "telefon-hinweis";
  private static final String DETAIL_FLAG = "telefon-detail";
  private static final String RHYME_MISSED_FLAG = "reim-daneben";
  private static final String TOO_LATE_FLAG = "zu-spaet";
  private static final long QUICK_REMAINING_MS = 20 * 60_000;

  private static Runnable unsubscribe = () -> {};

  private KitaProgress() {}

  /**
   * Starts following the progress of a freshly loaded level.
   *
   * @param level server-side level of the room
   */
  public static void follow(ILevel level) {
    // Flag listeners outlive the level, so a restarted game must not count twice.
    unsubscribe.run();
    Set<String> flags = new HashSet<>(SOLVED_BY_FLAG.keySet());
    flags.addAll(STARTS.keySet());
    flags.addAll(ACHIEVEMENT_BY_FLAG.keySet());
    unsubscribe = GameFlags.listen(flags, KitaProgress::flagsChanged);

    KitaTracking.started(PHOTO_FRAME);
    KitaTracking.started(ADVENT_CALENDAR);
    PrefabRuntime.listen(
        level,
        "adventskalender",
        AdventCalendarPrefab.LAST_OPENED,
        player -> {
          KitaTracking.solved(ADVENT_CALENDAR);
          KitaAchievements.ADVENT_CALENDAR.unlock(player);
        });
    PrefabRuntime.listen(
        level, "archiv-memory", MemoryPrefab.SOLVED, player -> KitaTracking.solved(MEMORY));
    GIFTS.forEach((gift, puzzle) ->
        PrefabRuntime.listen(
            level, gift, GiftPrefab.UNWRAPPED_EVENT, player -> KitaTracking.solved(puzzle)));
    PrefabRuntime.listen(level, "reim-4", RhymeRiddlePrefab.SOLVED, player -> finished(level));
    PRANKS.forEach(prank ->
        PrefabRuntime.listen(
            level, prank, WhackFridolinPrefab.DONE, KitaAchievements.FRIDOLIN_WHACKED::unlock));
    PrefabRuntime.listen(
        level, ARCADE, ArcadePrefab.PLAYED, KitaAchievements.TANNBERG_SECRET::unlock);
    PrefabRuntime.listen(
        level, ARCADE, ArcadePrefab.RECORD_BROKEN, KitaAchievements.HIGHSCORE::unlock);
  }

  /**
   * Records an answer to a play scene.
   *
   * @param scene name of the scene instance
   * @param option number of the chosen option, starting at 1
   * @param correct whether it was the right option
   * @param player answering player
   */
  public static void sceneAnswered(String scene, int option, boolean correct, Entity player) {
    Optional.ofNullable(SCENES.get(scene))
        .ifPresent(puzzle ->
            KitaTracking.attempt(puzzle, scene, "choice", String.valueOf(option), correct, player));
  }

  /**
   * Records an answer to a rhyme riddle; a wrong one costs the achievement for all rhymes.
   *
   * @param rhyme name of the rhyme instance
   * @param answerKind {@code text} for a typed answer, {@code choice} for a chosen one
   * @param answer typed text or chosen option
   * @param correct whether the answer was accepted
   * @param player answering player
   */
  public static void rhymeAnswered(
      String rhyme, String answerKind, String answer, boolean correct, Entity player) {
    Puzzle puzzle = RHYMES.get(rhyme);
    if (puzzle == null) return;
    KitaTracking.attempt(puzzle, rhyme, answerKind, answer, correct, player);
    if (!correct) GameFlags.set(RHYME_MISSED_FLAG, Optional.of(player));
  }

  /**
   * Records a hint stage of the house phone.
   *
   * @param stepFlag flag of the step the hint is about
   * @param stage stage of the hint, 1 for the first hint
   * @param player player at the phone
   */
  public static void hintGiven(String stepFlag, int stage, Entity player) {
    phonePuzzle(stepFlag)
        .ifPresent(puzzle -> KitaTracking.hintUsed(puzzle, stepFlag + ":" + stage, player));
    GameFlags.set(HINT_FLAG, Optional.of(player));
    if (stage > 1) GameFlags.set(DETAIL_FLAG, Optional.of(player));
  }

  static Optional<Puzzle> phonePuzzle(String stepFlag) {
    return PHONE_STEPS.stream()
        .filter(step -> step.getKey().equals(stepFlag))
        .map(Map.Entry::getValue)
        .findFirst();
  }

  private static void flagsChanged(GameFlags.Change change) {
    if (change.restored()) return;
    change
        .flags()
        .forEach((flag, exists) -> {
          if (!exists) return;
          STARTS.getOrDefault(flag, List.of()).forEach(KitaTracking::started);
          Optional.ofNullable(SOLVED_BY_FLAG.get(flag)).ifPresent(KitaTracking::solved);
          Optional.ofNullable(ACHIEVEMENT_BY_FLAG.get(flag)).ifPresent(KitaAchievements::unlock);
        });
  }

  // Runs before the level reacts to the last rhyme, so the closing text is ready when it shows.
  private static void finished(ILevel level) {
    KitaTracking.solved(RHYME_4);
    KitaClock.showEndTime(level);
    if (GameFlags.isSet(TOO_LATE_FLAG)) return;
    KitaAchievements.IN_TIME.unlock();
    if (!GameFlags.isSet(RHYME_MISSED_FLAG)) KitaAchievements.ALL_RHYMES.unlock();
    if (!GameFlags.isSet(HINT_FLAG)) KitaAchievements.NO_PHONE.unlock();
    else if (!GameFlags.isSet(DETAIL_FLAG)) KitaAchievements.PHONE_LEVEL_ONE.unlock();
    if (KitaClock.countdown().map(WorldTimerComponent::remainingMs).orElse(0L) > QUICK_REMAINING_MS)
      KitaAchievements.QUICK.unlock();
  }
}
