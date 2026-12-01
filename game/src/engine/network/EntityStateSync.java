package engine.network;

import engine.Entity;
import engine.components.DrawComponent;
import engine.network.codec.Attributes;

/**
 * Carries the state of a feature's components from the server to every client, as named values in
 * the spawn event and the snapshot state of an entity.
 *
 * <p>On the server, {@link #write} runs for every replicated entity whenever a spawn event or a
 * snapshot is built. On a client, {@link #prepare} runs before a spawned entity is built, and
 * {@link #apply} runs with the entity's complete state after its position and draw component are
 * set. On spawn that is before the entity joins the game; other entities of the same spawn batch
 * may still be missing. A snapshot applies its states once every entity in it has its name and
 * position; a delta applies only the entities it changes. A sync writes nothing for entities it
 * does not handle. What missing keys mean on the client is the sync's choice: most leave the entity
 * unchanged, others clear what the server no longer sends (the interaction sync, for example,
 * removes the interaction).
 */
public interface EntityStateSync {

  /**
   * Returns whether the entity is replicated for this sync although it has no {@link
   * DrawComponent}. Writing values does not replicate an entity on its own.
   *
   * <p>The answer must stay the same while the entity lives: an entity that stops being claimed is
   * removed from the clients, one that becomes claimed is spawned there.
   *
   * @param entity server-side entity
   * @return true to replicate the entity, default false
   */
  default boolean claims(Entity entity) {
    return false;
  }

  /**
   * Writes the client-visible state of the entity (server).
   *
   * @param entity server-side entity
   * @param state target of the values
   */
  void write(Entity entity, Attributes.Builder state);

  /**
   * Applies the complete synchronized state to the entity (client).
   *
   * @param entity client-side entity
   * @param state all values the server wrote for the entity
   */
  void apply(Entity entity, Attributes state);

  /**
   * Prepares resources a spawned entity needs before the client builds it, e.g. textures its draw
   * component refers to (client).
   *
   * @param state all values the server wrote for the entity
   */
  default void prepare(Attributes state) {}
}
