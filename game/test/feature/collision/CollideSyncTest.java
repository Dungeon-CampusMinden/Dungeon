package feature.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.components.PositionComponent;
import engine.network.EntityStateSyncs;
import engine.network.codec.Attributes;
import engine.utils.Direction;
import engine.utils.Point;
import feature.components.CollideComponent;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

/** Tests for the collider sync. */
class CollideSyncTest {
  private static final float DELTA = 1e-6f;
  private final CollideSync sync = new CollideSync();

  /** A hitcircle arrives with its size, offset and solidity and follows the entity's position. */
  @Test
  void clientRebuildsHitcircleAtTheEntityPosition() {
    CollideComponent component = new CollideComponent();
    component.collider(new Hitcircle(1.25f, 0.2f, 0.3f));
    component.isSolid(false);
    Entity server = new Entity("server");
    server.add(component);
    Entity client = new Entity("client");
    client.add(new PositionComponent(new Point(4f, 5f)));

    sync.apply(client, state(server));

    CollideComponent restored = client.fetch(CollideComponent.class).orElseThrow();
    assertFalse(restored.isSolid());
    assertTrue(restored.collider() instanceof Hitcircle);
    assertEquals(2.5f, restored.collider().width(), DELTA);
    assertEquals(0.2f, restored.collider().offset().x(), DELTA);
    assertEquals(0.3f, restored.collider().offset().y(), DELTA);
    assertEquals(4f, restored.collider().position().x(), DELTA);
    assertEquals(5f, restored.collider().position().y(), DELTA);
  }

  /** Applying a collider keeps the callbacks of the client's own component. */
  @Test
  void applyKeepsExistingCollisionCallbacks() {
    Entity target = new Entity("target");
    AtomicBoolean entered = new AtomicBoolean(false);
    CollideComponent existing =
        new CollideComponent(
            (self, other, direction) -> entered.set(true), CollideComponent.DEFAULT_COLLIDER);
    target.add(existing);
    Entity server = new Entity("server");
    server.add(new CollideComponent().isSolid(false));

    sync.apply(target, state(server));

    CollideComponent updated = target.fetch(CollideComponent.class).orElseThrow();
    assertSame(existing, updated);
    assertFalse(updated.isSolid());
    updated.onEnter(target, new Entity("other"), Direction.DOWN);
    assertTrue(entered.get());
  }

  /** An invisible wall, a collider without a draw component, is replicated to the clients. */
  @Test
  void colliderWithoutDrawComponentIsReplicated() {
    Entity wall = new Entity("wall");
    wall.add(new PositionComponent(new Point(1f, 1f)));
    wall.add(new CollideComponent());
    EntityStateSyncs.use(List.of(sync));
    try {
      assertTrue(EntityStateSyncs.replicates(wall));
    } finally {
      EntityStateSyncs.use(List.of());
    }
  }

  private Attributes state(Entity entity) {
    Attributes.Builder state = Attributes.builder();
    sync.write(entity, state);
    return state.build();
  }
}
