package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import rooms.christmaskita.canvas.HopperGame.Kind;

/** Tests the rules of Wichtel-Hüpfer: what a jump clears, how stars count and the record. */
class HopperGameTest {

  private static final float FRAME = 1f / 60f;
  private static final float FRONT = HopperGame.PLAYER_X + HopperGame.PLAYER_WIDTH;

  @Test
  void tapClearsGiftButOnlyHeldJumpClearsStack() {
    assertFalse(jumpOver(Kind.GIFT, false).over());
    assertTrue(jumpOver(Kind.GIFT_STACK, false).over());
    assertFalse(jumpOver(Kind.GIFT_STACK, true).over());
  }

  @Test
  void starCountsTenPointsAndObstacleEndsRound() {
    HopperGame game = new HopperGame(1);
    game.add(Kind.STAR, FRONT + 10f, 0f);
    game.add(Kind.SNOWBALL, FRONT + 100f, 0f);
    while (!game.over()) game.step(FRAME, false);
    assertEquals(1, game.stars());
    assertEquals((int) (game.distance() / 50f) + 10, game.score());
    float distance = game.distance();
    game.step(FRAME, false);
    assertEquals(distance, game.distance());
  }

  @Test
  void goodRoundBeatsTannbergAfterOneToOneAndAHalfMinutes() {
    for (long seed = 1; seed <= 5; seed++) {
      HopperGame game = new HopperGame(seed);
      while (!game.over() && game.score() <= HopperNode.TANNBERG && game.time() < 120f) {
        play(game);
        game.step(FRAME, true);
      }
      assertFalse(game.over(), "seed " + seed);
      assertTrue(game.time() >= 60f && game.time() <= 90f, "seed " + seed + ": " + game.time());
      assertTrue(HopperNode.possible(game.score(), (long) (game.time() * 1000)), "seed " + seed);
    }
  }

  @Test
  void pointsNoRoundCanEarnInTheTimeAreImpossible() {
    assertFalse(HopperNode.possible(HopperNode.TANNBERG + 1, 10_000));
    assertFalse(HopperNode.possible(-1, 60_000));
  }

  private static HopperGame jumpOver(Kind kind, boolean held) {
    HopperGame game = new HopperGame(1);
    game.add(kind, FRONT + 60f, 0f);
    while (!game.over() && game.distance() < 300f) {
      if (game.distance() >= 40f) game.jump();
      game.step(FRAME, held);
    }
    return game;
  }

  // Jumps shortly before the next obstacle, and for a high star only if it lands before the next
  // obstacle.
  private static void play(HopperGame game) {
    float speed = game.time() > 0f ? game.distance() / game.time() : 240f;
    float lead = 30f + speed * 0.1f;
    float obstacle =
        (float)
            game.things().stream()
                .filter(
                    thing -> thing.kind != Kind.STAR && thing.x + thing.kind.width > FRONT - 30f)
                .mapToDouble(thing -> thing.x - FRONT)
                .min()
                .orElse(Double.MAX_VALUE);
    boolean star =
        game.things().stream()
            .anyMatch(thing ->
                thing.kind == Kind.STAR
                    && !thing.taken
                    && thing.y > 20f
                    && thing.x - FRONT < lead
                    && thing.x - FRONT > 0f
                    && obstacle > lead + speed * 1.1f);
    if (obstacle < lead || star) game.jump();
  }
}
