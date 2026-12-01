package rooms.gameofgames.network;

import engine.Entity;
import engine.components.PositionComponent;
import engine.network.codec.LegacyMetadata;
import engine.network.config.DefaultEntitySpawnStrategy;
import engine.network.config.EntitySpawnStrategy;
import engine.network.messages.s2c.EntitySpawnEvent;
import feature.collision.LegacyCollideSync;
import feature.interaction.InteractionComponent;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Entity spawn strategy for Game of Games-specific spawn metadata. */
public final class GameOfGamesEntitySpawnStrategy implements EntitySpawnStrategy {
  private static final LegacyCollideSync COLLIDE_SYNC =
      LegacyCollideSync.withPrefix("gog.collider");

  /** Metadata key indicating whether an entity should be treated as interactable on clients. */
  public static final String METADATA_INTERACTABLE = "gog.interactable";

  private final EntitySpawnStrategy delegate = new DefaultEntitySpawnStrategy();

  /**
   * Builds a spawn event and appends Game of Games metadata where needed.
   *
   * @param entity the source entity
   * @return a spawn event when the entity is network relevant
   */
  @Override
  public Optional<EntitySpawnEvent> buildSpawnEvent(Entity entity) {
    Optional<EntitySpawnEvent> defaultSpawn = delegate.buildSpawnEvent(entity);
    Map<String, String> metadata = new HashMap<>();

    if (entity.isPresent(InteractionComponent.class)) {
      metadata.put(METADATA_INTERACTABLE, String.valueOf(true));
    }
    COLLIDE_SYNC.appendMetadata(entity, metadata);

    if (defaultSpawn.isPresent()) {
      EntitySpawnEvent base = defaultSpawn.orElseThrow();
      if (metadata.isEmpty()) {
        return defaultSpawn;
      }
      return Optional.of(
          EntitySpawnEvent.builder()
              .entityId(base.entityId())
              .positionComponent(base.positionComponent())
              .drawInfo(base.drawInfo())
              .playerComponent(base.playerComponent())
              .characterClassId(base.characterClassId())
              .shaderComponent(base.shaderComponent())
              .attributes(LegacyMetadata.merge(base.attributes(), metadata))
              .build());
    }

    if (metadata.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(
        EntitySpawnEvent.builder()
            .entityId(entity.id())
            .positionComponent(entity.fetch(PositionComponent.class).orElse(null))
            .attributes(LegacyMetadata.attributes(metadata))
            .build());
  }
}
