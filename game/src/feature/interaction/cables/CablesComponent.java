package feature.interaction.cables;

import engine.Component;
import engine.Entity;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * A cable puzzle on an entity, such as a fuse box: its cables and sockets, the socket every cable
 * sits in and the reactions to the players' plugging.
 *
 * <p>Only the server holds this component. {@link Cables#show} opens the puzzle for a player and
 * hands every plug the player's dialog sends to this component, which checks it and keeps the
 * cables that went into their sockets. All players plug the same cables.
 */
public class CablesComponent implements Component {

  private final CablePuzzle puzzle;
  private final boolean staysSolved;
  // The socket every cable sits in, or CablePuzzle.LOOSE.
  private final int[] wiring;
  private Consumer<Entity> onConnected = player -> {};
  private Consumer<Entity> onWrongPlug = player -> {};

  /**
   * Creates the component of a puzzle whose cables all hang loose.
   *
   * @param puzzle the cables and sockets
   * @param staysSolved whether the puzzle stays connected once solved; otherwise all cables hang
   *     loose again right after and the puzzle can be solved again
   */
  public CablesComponent(CablePuzzle puzzle, boolean staysSolved) {
    this.puzzle = puzzle;
    this.staysSolved = staysSolved;
    wiring = new int[puzzle.cables().size()];
    Arrays.fill(wiring, CablePuzzle.LOOSE);
  }

  /**
   * Returns the cables and sockets.
   *
   * @return the puzzle
   */
  public CablePuzzle puzzle() {
    return puzzle;
  }

  /**
   * Returns whether all cables are connected. A puzzle that does not stay solved hangs loose again
   * as soon as it has been connected.
   *
   * @return true if every cable sits in its socket
   */
  public boolean connected() {
    return Arrays.stream(wiring).noneMatch(socket -> socket == CablePuzzle.LOOSE);
  }

  /**
   * Plugs all cables in or pulls them all out, e.g. to restore a saved game.
   *
   * @param connected true if the puzzle has been solved
   */
  public void connected(boolean connected) {
    for (int cable = 0; cable < wiring.length; cable++) {
      wiring[cable] = connected ? puzzle.cables().get(cable).socket() : CablePuzzle.LOOSE;
    }
  }

  /**
   * Returns the socket every cable sits in.
   *
   * @return index of the socket of every cable, or {@link CablePuzzle#LOOSE}
   */
  public List<Integer> wiring() {
    return Arrays.stream(wiring).boxed().toList();
  }

  /**
   * Sets the reaction to the last cable going into its socket.
   *
   * @param onConnected receives the player that plugged in the last cable
   */
  public void onConnected(Consumer<Entity> onConnected) {
    this.onConnected = onConnected;
  }

  /**
   * Sets the reaction to a cable put into a socket it does not belong in.
   *
   * @param onWrongPlug receives the player that tried it
   */
  public void onWrongPlug(Consumer<Entity> onWrongPlug) {
    this.onWrongPlug = onWrongPlug;
  }

  /**
   * Plugs a loose cable into a socket for a player. The socket of the cable keeps it; any other
   * socket sends it back and counts as a wrong plug. The last cable connects the puzzle.
   *
   * @param cable index of the cable
   * @param socket index of the socket
   * @param player the player that plugged
   * @return the socket every cable sits in after the plug, or {@link CablePuzzle#LOOSE}; without a
   *     loose cable, the puzzle is connected
   */
  List<Integer> plug(int cable, int socket, Entity player) {
    boolean loose = cable >= 0 && cable < wiring.length && wiring[cable] == CablePuzzle.LOOSE;
    if (!loose || socket < 0 || socket >= wiring.length) return wiring();
    if (!puzzle.fits(cable, socket)) {
      onWrongPlug.accept(player);
      return wiring();
    }
    wiring[cable] = socket;
    List<Integer> plugged = wiring();
    if (connected()) {
      if (!staysSolved) connected(false);
      onConnected.accept(player);
    }
    return plugged;
  }
}
