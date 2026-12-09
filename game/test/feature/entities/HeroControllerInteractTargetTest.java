package feature.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.Game;
import engine.components.PositionComponent;
import engine.utils.Point;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests which entity a key press uses through {@link HeroController#findInteractableOrNearest}. */
public class HeroControllerInteractTargetTest {

  @AfterEach
  void tearDown() {
    Game.removeAllEntities();
  }

  /**
   * The entity under the cursor wins if it is in range; otherwise the closest entity in range does,
   * and nothing out of range is ever chosen.
   */
  @Test
  public void cursorFirstThenNearestInRange() {
    Entity hero = entityAt(0, 0);
    Entity near = interactableAt(1, 0);
    Entity far = interactableAt(0, 1.5f);
    interactableAt(5, 0);

    assertEquals(
        Optional.of(far), HeroController.findInteractableOrNearest(hero, new Point(0, 1.5f)));
    assertEquals(
        Optional.of(near), HeroController.findInteractableOrNearest(hero, new Point(3, 3)));
    assertEquals(
        Optional.of(near), HeroController.findInteractableOrNearest(hero, new Point(5, 0)));

    Game.remove(near);
    Game.remove(far);
    assertTrue(HeroController.findInteractableOrNearest(hero, new Point(5, 0)).isEmpty());
  }

  private static Entity entityAt(float x, float y) {
    Entity entity = new Entity();
    entity.add(new PositionComponent(x, y));
    Game.add(entity);
    return entity;
  }

  private static Entity interactableAt(float x, float y) {
    Entity entity = entityAt(x, y);
    entity.add(new InteractionComponent(new Interaction((interacted, interactor) -> {}, 2f)));
    return entity;
  }
}
