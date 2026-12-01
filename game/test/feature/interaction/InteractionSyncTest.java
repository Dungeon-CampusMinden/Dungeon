package feature.interaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import engine.Entity;
import engine.network.codec.Attributes;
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
}
