package feature.interaction.cables;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for the server's check of every plug in {@link CablesComponent}. */
class CablesComponentTest {

  // Cable 0 belongs in socket 1 and cable 1 in socket 0.
  private static final CablePuzzle PUZZLE =
      new CablePuzzle(
          List.of(
              new CablePuzzle.Cable("a", Color.RED, 1), new CablePuzzle.Cable("b", Color.BLUE, 0)),
          List.of("B", "A"));

  private final Entity player = new Entity();
  private final List<String> reactions = new ArrayList<>();

  private CablesComponent cables(boolean staysSolved) {
    CablesComponent cables = new CablesComponent(PUZZLE, staysSolved);
    cables.onWrongPlug(who -> reactions.add("wrong"));
    cables.onConnected(who -> reactions.add("connected"));
    return cables;
  }

  @Test
  void onlyTheSocketOfACableKeepsIt() {
    CablesComponent cables = cables(true);

    assertEquals(List.of(CablePuzzle.LOOSE, CablePuzzle.LOOSE), cables.plug(0, 0, player));
    assertEquals(List.of(1, CablePuzzle.LOOSE), cables.plug(0, 1, player));
    assertEquals(List.of("wrong"), reactions);
    assertFalse(cables.connected());

    assertEquals(List.of(1, 0), cables.plug(1, 0, player));
    assertEquals(List.of("wrong", "connected"), reactions);
    assertTrue(cables.connected());
  }

  @Test
  void puzzleThatDoesNotStaySolvedHangsLooseAgain() {
    CablesComponent cables = cables(false);
    cables.plug(0, 1, player);

    // The plugging player still gets the connected wiring.
    assertEquals(List.of(1, 0), cables.plug(1, 0, player));
    assertEquals(List.of("connected"), reactions);
    assertFalse(cables.connected());
  }
}
