package feature.interaction.cables;

import com.badlogic.gdx.graphics.Color;
import feature.hud.dialogs.DialogContext;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Loose cables and the sockets they belong in: every cable has exactly one socket.
 *
 * <p>A cable shows a label and a color, a socket only a label. Labels may be translation keys, the
 * displaying client translates them. A socket label may differ from the label of its cable, e.g. a
 * term and its definition.
 *
 * @param cables the cables, from top to bottom
 * @param sockets the socket labels, from top to bottom
 */
public record CablePuzzle(List<Cable> cables, List<String> sockets) {

  /** Fewest cables of a puzzle. */
  public static final int MIN_CABLES = 2;

  /** Most cables of a puzzle; more do not fit on the screen. */
  public static final int MAX_CABLES = 8;

  /** Socket of a cable that hangs loose. */
  public static final int LOOSE = -1;

  // Dialog attributes of the puzzle; the socket each cable belongs in stays on the server.
  private static final String LABELS = "cablesLabels";
  private static final String COLORS = "cablesColors";
  private static final String SOCKETS = "cablesSockets";
  private static final String WIRING = "cablesWiring";

  /**
   * A loose cable.
   *
   * @param label text on its plug
   * @param color color of the cable and its plug
   * @param socket index of the socket it belongs in
   */
  public record Cable(String label, Color color, int socket) {}

  /**
   * Creates a puzzle.
   *
   * @throws IllegalArgumentException if there are fewer than {@link #MIN_CABLES} or more than
   *     {@link #MAX_CABLES} cables, or if the sockets do not take exactly one cable each
   */
  public CablePuzzle {
    cables = List.copyOf(cables);
    sockets = List.copyOf(sockets);
    if (cables.size() < MIN_CABLES || cables.size() > MAX_CABLES) {
      throw new IllegalArgumentException(
          "A cable puzzle has " + MIN_CABLES + " to " + MAX_CABLES + " cables: " + cables.size());
    }
    List<Integer> taken = cables.stream().map(Cable::socket).sorted().toList();
    if (!taken.equals(IntStream.range(0, sockets.size()).boxed().toList())) {
      throw new IllegalArgumentException(
          "Every socket takes exactly one cable: " + cables + ", " + sockets);
    }
  }

  /**
   * What a cable dialog shows: the puzzle without the socket each cable belongs in.
   *
   * @param labels text on the plug of every cable, from top to bottom
   * @param colors color of every cable and its plug
   * @param sockets the socket labels, from top to bottom
   * @param wiring the socket every cable sat in when the dialog opened, or {@link #LOOSE}
   */
  public record View(
      List<String> labels, List<Color> colors, List<String> sockets, List<Integer> wiring) {

    /**
     * Reads the view that {@link CablePuzzle#put} put into a dialog context.
     *
     * @param context dialog context of a cable dialog
     * @return the view
     */
    public static View from(DialogContext context) {
      return new View(
          List.of(context.require(LABELS, String[].class)),
          Arrays.stream(context.require(COLORS, String[].class)).map(Color::valueOf).toList(),
          List.of(context.require(SOCKETS, String[].class)),
          Arrays.stream(context.require(WIRING, int[].class)).boxed().toList());
    }
  }

  /**
   * Puts the puzzle into the context of a dialog, so the client can show it, see {@link View}.
   *
   * @param context builder of the dialog context
   * @param wiring the socket every cable sits in, or {@link #LOOSE}
   */
  public void put(DialogContext.Builder context, List<Integer> wiring) {
    context
        .put(LABELS, cables.stream().map(Cable::label).toArray(String[]::new))
        .put(COLORS, cables.stream().map(cable -> cable.color().toString()).toArray(String[]::new))
        .put(SOCKETS, sockets.toArray(String[]::new))
        .put(WIRING, wiring.stream().mapToInt(Integer::intValue).toArray());
  }

  /**
   * Checks whether a cable belongs in a socket.
   *
   * @param cable index of the cable
   * @param socket index of the socket
   * @return true if the socket takes the cable
   */
  public boolean fits(int cable, int socket) {
    return cables.get(cable).socket() == socket;
  }
}
