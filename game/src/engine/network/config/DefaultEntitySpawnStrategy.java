package engine.network.config;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.network.EntityStateSyncs;
import engine.network.messages.s2c.EntitySpawnEvent;
import java.util.Optional;

/**
 * Default entity spawn strategy.
 *
 * <p>Only entities with both {@link PositionComponent} and {@link DrawComponent} are eligible for
 * spawn events; their state comes from the {@link EntityStateSyncs}.
 */
public final class DefaultEntitySpawnStrategy implements EntitySpawnStrategy {

  /**
   * Builds a spawn event from an entity if all required components are present.
   *
   * @param entity the source entity
   * @return an Optional containing the spawn event or empty if the entity is not eligible
   */
  @Override
  public Optional<EntitySpawnEvent> buildSpawnEvent(Entity entity) {
    if (entity.isLocal()
        || !entity.isPresent(PositionComponent.class)
        || !entity.isPresent(DrawComponent.class)) {
      return Optional.empty();
    }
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
