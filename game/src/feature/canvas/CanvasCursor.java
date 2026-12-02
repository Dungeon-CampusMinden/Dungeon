package feature.canvas;

import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Cursors;
import java.util.Objects;

/**
 * Where a player points on a shared canvas, see {@link CanvasCursors}. A client sends its own
 * cursor; the server names the player and passes it on to the others.
 *
 * @param player the number of the player, which picks the colour; the server sets it
 * @param shown whether the pointer is over the canvas; a hidden cursor carries no point
 * @param x the point in world coordinates of the canvas
 * @param y the point in world coordinates of the canvas
 * @param cursor the cursor the player sees
 */
public record CanvasCursor(int player, boolean shown, float x, float y, Cursors cursor)
    implements DialogResponseMessage.Payload {

  /** The cursor of a player whose pointer is not over the canvas. */
  public static final CanvasCursor HIDDEN = new CanvasCursor(0, false, 0, 0, Cursors.DEFAULT);

  /** Checks the cursor. */
  public CanvasCursor {
    Objects.requireNonNull(cursor, "cursor");
  }

  /**
   * Returns the cursor as the cursor of a player.
   *
   * @param number the number of the player
   * @return the same cursor with the player's number
   */
  public CanvasCursor player(int number) {
    return new CanvasCursor(number, shown, x, y, cursor);
  }
}
