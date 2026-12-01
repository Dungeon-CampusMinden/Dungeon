package engine.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Entity;
import engine.network.codec.Attributes;
import engine.network.messages.s2c.EntitySpawnEvent;
import feature.interaction.InteractionComponent;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests which entities without a draw component the server replicates. */
class EntityStateSyncsTest {

  private static final Attributes.Key<String> MARK = Attributes.Key.of("mark", String.class);

  // Claims and marks entities named "claimed".
  private static final EntityStateSync CLAIMING =
      new EntityStateSync() {
        @Override
        public boolean claims(Entity entity) {
          return "claimed".equals(entity.name());
        }

        @Override
        public void write(Entity entity, Attributes.Builder state) {
          if (claims(entity)) state.put(MARK, "set");
        }

        @Override
        public void apply(Entity entity, Attributes state) {}
      };

  @AfterEach
  void resetSyncs() {
    EntityStateSyncs.use(List.of());
  }

  /** A claimed entity without position and draw component spawns with its state. */
  @Test
  void claimedEntityWithoutDrawComponentSpawnsWithItsState() {
    EntityStateSyncs.use(List.of(CLAIMING));

    Entity claimed = new Entity("claimed");
    assertTrue(EntityStateSyncs.replicates(claimed));
    EntitySpawnEvent event = EntityStateSyncs.spawnEvent(claimed);

    assertNull(event.positionComponent());
    assertNull(event.drawInfo());
    assertEquals("set", event.attributes().require(MARK));
  }

  /** A sync that throws does not keep the syncs after it from writing. */
  @Test
  void failingSyncLeavesTheOthersUnaffected() {
    EntityStateSync failing =
        new EntityStateSync() {
          @Override
          public void write(Entity entity, Attributes.Builder state) {
            throw new IllegalStateException("broken");
          }

          @Override
          public void apply(Entity entity, Attributes state) {}
        };
    EntityStateSyncs.use(List.of(failing, CLAIMING));

    assertEquals("set", EntityStateSyncs.write(new Entity("claimed")).require(MARK));
  }

  /** Written state alone, such as an interaction, does not replicate an entity. */
  @Test
  void unclaimedEntityWithoutDrawComponentStaysOnTheServer() {
    Entity entity = new Entity("other");
    entity.add(new InteractionComponent());

    assertFalse(EntityStateSyncs.write(entity).isEmpty());
    assertFalse(EntityStateSyncs.replicates(entity));
  }
}
