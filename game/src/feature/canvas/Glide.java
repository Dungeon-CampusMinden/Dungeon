package feature.canvas;

/**
 * Where a node or cursor that another player moved is drawn: behind its position by an offset that
 * shrinks to nothing at a steady pace within {@link #WINDOW}. A move that arrives while the offset
 * still shrinks adds to what is left of it, so a drag draws on between the changes the server
 * passes on instead of jumping with each of them.
 */
final class Glide {

  /**
   * How long a move takes to draw: longer than the sharing interval, as the canvas sends after
   * whole frames and messages arrive unevenly, so the drawing does not stop before the next move.
   */
  static final float WINDOW = 1.5f * CanvasSync.INTERVAL;

  // The offset when the last move arrived, and the time left until it is gone.
  private float x;
  private float y;
  private float left;

  /**
   * Starts drawing a move from where it is drawn now.
   *
   * @param dx the old position minus the new one, along x
   * @param dy the old position minus the new one, along y
   */
  void by(float dx, float dy) {
    if (dx == 0 && dy == 0) return;
    x = x() + dx;
    y = y() + dy;
    left = WINDOW;
  }

  /** Draws at the position from now on. */
  void stop() {
    left = 0;
  }

  /**
   * Lets time pass.
   *
   * @param delta the seconds since the last frame
   */
  void act(float delta) {
    left = Math.max(0, left - delta);
  }

  /**
   * Returns how far the drawing is off the position along x.
   *
   * @return the offset to draw at
   */
  float x() {
    return left == 0 ? 0 : x * left / WINDOW;
  }

  /**
   * Returns how far the drawing is off the position along y.
   *
   * @return the offset to draw at
   */
  float y() {
    return left == 0 ? 0 : y * left / WINDOW;
  }
}
