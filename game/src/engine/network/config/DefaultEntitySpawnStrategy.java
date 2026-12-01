package engine.network.config;

import engine.Entity;
import engine.network.EntityStateSyncs;
import engine.network.messages.s2c.EntitySpawnEvent;
import java.util.Optional;

/**
 * Default entity spawn strategy.
 *
 * <p>Builds spawn events for the entities {@link EntityStateSyncs#replicates replicated} to
 * clients, with the state the {@link EntityStateSyncs} write.
 */
public final class DefaultEntitySpawnStrategy implements EntitySpawnStrategy {

  /**
   * Builds a spawn event for an entity replicated to clients.
   *
   * @param entity the source entity
   * @return an Optional containing the spawn event or empty if the entity is not eligible
   */
  @Override
  public Optional<EntitySpawnEvent> buildSpawnEvent(Entity entity) {
    if (!EntityStateSyncs.replicates(entity)) return Optional.empty();
    EntitySpawnEvent base = new EntitySpawnEvent(entity);
    return Optional.of(
        EntitySpawnEvent.builder()
            .entityId(base.entityId())
            .positionComponent(base.positionComponent())
            .drawInfo(base.drawInfo())
            .playerComponent(base.playerComponent())
            .characterClassId(base.characterClassId())
            .shaderComponent(base.shaderComponent())
            .attributes(EntityStateSyncs.write(entity))
            .build());
  }
}
