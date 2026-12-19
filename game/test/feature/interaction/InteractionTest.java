package feature.interaction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import engine.Entity;
import engine.components.PositionComponent;
import engine.utils.Direction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests for the reach of an {@link Interaction}. */
class InteractionTest {

  /**
   * An object at the origin with range 2 can be used from within the range and, if it faces a
   * direction, only from strictly inside its opening angle around that direction.
   *
   * @param direction direction the object faces
   * @param angle opening angle in degrees
   * @param x x position of the player
   * @param y y position of the player
   * @param inReach whether the player can use the object
   */
  @ParameterizedTest(name = "{0} {1}° from ({2}, {3}): {4}")
  @CsvSource({
    "NONE, 180, 0, 1, true",
    "NONE, 180, 0, 2.5, false",
    "DOWN, 180, 0, -1, true",
    "DOWN, 180, 0, -2, true",
    "DOWN, 180, 0, -2.5, false",
    "DOWN, 180, 0, 1, false",
    "DOWN, 180, 1, 0, false",
    "DOWN, 180, -1, -0.1, true",
    "DOWN, 180, 0, 0, false",
    "DOWN, 360, 0, 1, true",
    "RIGHT, 180, 1, 0, true",
    "RIGHT, 180, -1, 0, false",
    "DOWN, 90, 0.5, -1, true",
    "DOWN, 90, 1, -0.5, false",
    "DOWN, 90, 0, 1, false",
  })
  void reachesOnlyInFront(Direction direction, float angle, float x, float y, boolean inReach) {
    Interaction interaction = new Interaction((target, who) -> {}, 2, true, direction, angle);
    Entity object = new Entity("object");
    object.add(new PositionComponent(0, 0));
    Entity player = new Entity("player");
    player.add(new PositionComponent(x, y));

    assertEquals(inReach, interaction.inReach(object, player));
  }
}
