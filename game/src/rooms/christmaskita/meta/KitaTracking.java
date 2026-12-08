package rooms.christmaskita.meta;

import engine.Entity;
import engine.tracking.Tracking;
import feature.tasks.TaskTracking;
import java.util.Locale;

/**
 * Server-side tracking hooks for the puzzles of the Christmas Kita room.
 *
 * <p>Every call records the puzzle as started first; the tracking session keeps only the first
 * start and the first solution of a puzzle.
 */
public final class KitaTracking {

  /** Puzzles reported to the tracking backend. */
  public enum Puzzle {
    /** Put the right photo into the frame at group room I. */
    PHOTO_FRAME,
    /** Open the office with the key from group room I. */
    OFFICE,
    /** Enter the code of the storage room keypad. */
    KEYPAD,
    /** Open the advent calendar door by door. */
    ADVENT_CALENDAR,
    /** Unwrap the parcel with the dice. */
    GIFT_DICE,
    /** Unwrap the parcel with the hats. */
    GIFT_HATS,
    /** Unwrap the parcel with the boxes. */
    GIFT_BOXES,
    /** Answer the scene of the noisy game on the piazza. */
    SCENE_UPROAR,
    /** Answer the scene of the wizard school in the theatre. */
    SCENE_WIZARD_SCHOOL,
    /** Answer the scene of the Lego builders. */
    SCENE_LEGO,
    /** Answer the scene of the game of tag in the garden. */
    SCENE_TAG,
    /** Find the pairs of the memory in the archive. */
    MEMORY,
    /** Complete the picture of the hut and pin it to the garden door. */
    IMAGE_PUZZLE,
    /** Hang the three wooden words of the motto. */
    MOTTO,
    /** Build the marble run. */
    MARBLE_RUN,
    /** Plug in the fairy lights of the tree. */
    CABLES,
    /** Build the cardboard bridge. */
    CARDBOARD_BRIDGE,
    /** Mend Fridolin's rhyme book. */
    RHYME_BOOK,
    /** Open Fridolin's elf door. */
    ELF_DOOR,
    /** First rhyme at the sofa. */
    RHYME_1,
    /** Second rhyme at the sofa. */
    RHYME_2,
    /** Third rhyme at the sofa. */
    RHYME_3,
    /** Fourth rhyme at the sofa. */
    RHYME_4,
    /** Solve all rhymes at the sofa and save the party. */
    FINALE;

    /**
     * Returns the stable tracking identifier.
     *
     * @return puzzle ID such as {@code photo-frame}
     */
    public String id() {
      return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
  }

  private KitaTracking() {}

  /**
   * Records that a puzzle became accessible.
   *
   * @param puzzle room puzzle
   */
  public static void started(Puzzle puzzle) {
    Tracking.puzzleStarted(puzzle.id());
  }

  /**
   * Records a puzzle solution.
   *
   * @param puzzle room puzzle
   */
  public static void solved(Puzzle puzzle) {
    started(puzzle);
    Tracking.puzzleSolved(puzzle.id());
  }

  /**
   * Records one server-checked answer.
   *
   * @param puzzle room puzzle
   * @param objectId answered object
   * @param answerKind shape of the raw answer
   * @param rawAnswer submitted answer
   * @param correct whether the server accepted it
   * @param player acting player
   */
  public static void attempt(
      Puzzle puzzle,
      String objectId,
      String answerKind,
      String rawAnswer,
      boolean correct,
      Entity player) {
    started(puzzle);
    Tracking.participantForEntity(player.id())
        .ifPresent(participant ->
            Tracking.attempt(puzzle.id(), objectId, answerKind, rawAnswer, correct, participant));
  }

  /**
   * Returns the identity that records every code typed into a task, e.g. a keypad.
   *
   * @param puzzle room puzzle
   * @param objectId answered object
   * @return tracking identity for the task component
   */
  public static TaskTracking task(Puzzle puzzle, String objectId) {
    return new TaskTracking(puzzle.id(), objectId);
  }

  /**
   * Records a hint stage given by the house phone.
   *
   * @param puzzle puzzle the hint is about
   * @param hintId stable hint identifier: the step flag and the stage, e.g. {@code gr1-offen:2}
   * @param player player who asked
   */
  public static void hintUsed(Puzzle puzzle, String hintId, Entity player) {
    Tracking.participantForEntity(player.id())
        .ifPresent(participant -> Tracking.hintUsed(puzzle.id(), hintId, participant));
  }
}
