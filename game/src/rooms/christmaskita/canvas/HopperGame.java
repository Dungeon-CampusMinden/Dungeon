package rooms.christmaskita.canvas;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Rules of Wichtel-Hüpfer without any drawing: the gnome runs on the spot at the left, the world
 * scrolls towards it ever faster, a jump clears snowballs and gift stacks, and stars on the way
 * count extra. One hit ends the round.
 *
 * <p>Lengths are board pixels with the ground at y = 0, times are seconds. A tap jumps over a
 * snowball or a single gift, only a held jump clears a stack of two gifts and reaches the high
 * stars.
 */
final class HopperGame {

  /** What scrolls past, with the size of its hit box. */
  enum Kind {
    SNOWBALL(24f, 22f),
    GIFT(28f, 28f),
    GIFT_STACK(28f, 54f),
    STAR(24f, 24f);

    final float width;
    final float height;

    Kind(float width, float height) {
      this.width = width;
      this.height = height;
    }
  }

  /** Something on the track; obstacles end the round, stars are collected. */
  static final class Thing {
    final Kind kind;
    final float y;
    float x;
    boolean taken;

    Thing(Kind kind, float x, float y) {
      this.kind = kind;
      this.x = x;
      this.y = y;
    }
  }

  static final float FIELD_WIDTH = 780f;
  static final float PLAYER_X = 90f;
  static final float PLAYER_WIDTH = 26f;
  static final float PLAYER_HEIGHT = 32f;
  private static final int STAR_POINTS = 10;
  private static final float PIXELS_PER_POINT = 50f;
  private static final float START_SPEED = 240f;
  private static final float ACCELERATION = 5f;
  private static final float MAX_SPEED = 540f;
  private static final float GRAVITY = 2200f;
  // Holding the jump softens gravity on the way up; letting go caps the climb.
  private static final float HELD_GRAVITY = 1150f;
  private static final float JUMP_SPEED = 640f;
  private static final float TAP_SPEED = 420f;
  // Hit boxes are a little smaller than the pictures, so grazing a corner does not count.
  private static final float GRACE = 4f;
  // Seconds of running between two obstacles; the shortest gap shrinks over the round.
  private static final float FIRST_GAP = 1.7f;
  private static final float LAST_GAP = 1.05f;
  private static final float GAP_SHRINK = 0.012f;

  /** Most points a second can bring: full speed and a star after every obstacle. */
  static final int MOST_POINTS_PER_SECOND =
      (int) Math.ceil(MAX_SPEED / PIXELS_PER_POINT + STAR_POINTS / LAST_GAP);

  private static final float GAP_SPREAD = 0.6f;
  private static final float STACKS_FROM = 15f;
  private static final float STAR_CHANCE = 0.6f;
  private static final float[] STAR_HEIGHTS = {12f, 64f, 124f};
  // Long frames, e.g. after a hitch, are cut so nothing tunnels through an obstacle.
  private static final float MAX_STEP = 0.05f;

  private final Random random;
  private final List<Thing> things = new ArrayList<>();
  private float height;
  private float rise;
  private boolean grounded = true;
  private float speed = START_SPEED;
  private float distance;
  private float time;
  private float untilNext = FIELD_WIDTH * 0.6f;
  private int stars;
  private boolean over;

  /**
   * Starts a round.
   *
   * @param seed seed of the track
   */
  HopperGame(long seed) {
    random = new Random(seed);
  }

  /**
   * Lets the gnome jump if it stands on the ground.
   *
   * @return whether it jumped
   */
  boolean jump() {
    if (over || !grounded) return false;
    rise = JUMP_SPEED;
    grounded = false;
    return true;
  }

  /**
   * Advances the round.
   *
   * @param delta seconds since the last step
   * @param held whether the jump is held
   */
  void step(float delta, boolean held) {
    if (over) return;
    float dt = Math.min(delta, MAX_STEP);
    time += dt;
    speed = Math.min(MAX_SPEED, speed + ACCELERATION * dt);
    float moved = speed * dt;
    distance += moved;
    if (!grounded) {
      if (!held) rise = Math.min(rise, TAP_SPEED);
      rise -= (held && rise > 0f ? HELD_GRAVITY : GRAVITY) * dt;
      height += rise * dt;
      if (height <= 0f) {
        height = 0f;
        rise = 0f;
        grounded = true;
      }
    }
    for (Thing thing : things) thing.x -= moved;
    things.removeIf(thing -> thing.x + thing.kind.width < 0f);
    untilNext -= moved;
    if (untilNext <= 0f) spawn();
    for (Thing thing : things) {
      if (thing.taken || !hits(thing)) continue;
      if (thing.kind != Kind.STAR) {
        over = true;
        return;
      }
      thing.taken = true;
      stars++;
    }
  }

  /**
   * Puts something on the track.
   *
   * @param kind what it is
   * @param x left edge
   * @param y bottom edge
   */
  void add(Kind kind, float x, float y) {
    things.add(new Thing(kind, x, y));
  }

  private void spawn() {
    float shortest = Math.max(LAST_GAP, FIRST_GAP - time * GAP_SHRINK);
    float gap = speed * (shortest + random.nextFloat() * GAP_SPREAD);
    Kind kind =
        time >= STACKS_FROM && random.nextInt(3) == 0
            ? Kind.GIFT_STACK
            : random.nextBoolean() ? Kind.SNOWBALL : Kind.GIFT;
    add(kind, FIELD_WIDTH, 0f);
    if (random.nextFloat() < STAR_CHANCE) {
      add(Kind.STAR, FIELD_WIDTH + gap / 2f, STAR_HEIGHTS[random.nextInt(STAR_HEIGHTS.length)]);
    }
    untilNext = gap;
  }

  private boolean hits(Thing thing) {
    return PLAYER_X + GRACE < thing.x + thing.kind.width - GRACE
        && thing.x + GRACE < PLAYER_X + PLAYER_WIDTH - GRACE
        && height + GRACE < thing.y + thing.kind.height - GRACE
        && thing.y + GRACE < height + PLAYER_HEIGHT - GRACE;
  }

  List<Thing> things() {
    return things;
  }

  float height() {
    return height;
  }

  float distance() {
    return distance;
  }

  float time() {
    return time;
  }

  boolean over() {
    return over;
  }

  int stars() {
    return stars;
  }

  /**
   * Returns the points of the round so far: one per 50 pixels run and ten per star.
   *
   * @return points
   */
  int score() {
    return (int) (distance / PIXELS_PER_POINT) + stars * STAR_POINTS;
  }
}
