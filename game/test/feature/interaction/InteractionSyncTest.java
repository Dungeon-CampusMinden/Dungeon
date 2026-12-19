package feature.interaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import engine.Entity;
import engine.network.codec.Attributes;
import engine.utils.Direction;
import org.junit.jupiter.api.Test;

/** Tests for the interaction sync. */
class InteractionSyncTest {

  /** The client takes the server's range and drops the interaction once the server has none. */
  @Test
  void clientFollowsTheServerInteraction() {
    InteractionSync sync = new InteractionSync();
    Entity server = new Entity("server");
    server.add(new InteractionComponent(new Interaction((target, who) -> {}, 3.5f)));
    Attributes.Builder state = Attributes.builder();
    sync.write(server, state);
    Entity client = new Entity("client");

    sync.apply(client, state.build());
    assertEquals(
        3.5f, client.fetch(InteractionComponent.class).orElseThrow().interaction().range());

    sync.apply(client, Attributes.EMPTY);
    assertFalse(client.isPresent(InteractionComponent.class));
  }

  /**
   * The client takes the direction and angle of the server's interaction and rebuilds its own when
   * one of them changes or the direction is gone.
   */
  @Test
  void clientFollowsTheDirectionAndAngle() {
    InteractionSync sync = new InteractionSync();
    Entity client = new Entity("client");

    sync.apply(client, stateOf(Direction.DOWN, 90));
    assertEquals(Direction.DOWN, interactionOf(client).direction());
    assertEquals(90, interactionOf(client).angle());

    sync.apply(client, stateOf(Direction.UP, 90));
    assertEquals(Direction.UP, interactionOf(client).direction());

    sync.apply(client, stateOf(Direction.UP, 120));
    assertEquals(120, interactionOf(client).angle());

    sync.apply(client, stateOf(Direction.NONE, Interaction.DEFAULT_ANGLE));
    assertEquals(Direction.NONE, interactionOf(client).direction());
  }

  private static Attributes stateOf(Direction direction, float angle) {
    Entity server = new Entity("server");
    server.add(
        new InteractionComponent(new Interaction((target, who) -> {}, 2, true, direction, angle)));
    Attributes.Builder state = Attributes.builder();
    new InteractionSync().write(server, state);
    return state.build();
  }

  private static Interaction interactionOf(Entity entity) {
    return entity.fetch(InteractionComponent.class).orElseThrow().interaction();
  }
}
