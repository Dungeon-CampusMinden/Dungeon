package rooms.systemRecovery.network;

import engine.Entity;
import engine.Game;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;

/** Carries the tint the server gives the floor tile of one two-dimensional storage cell. */
public final class StorageVisualSync implements EntityStateSync {

  static final Attributes.Key<Integer> TINT =
      Attributes.Key.of("systemRecovery.storage.tint", Integer.class);

  /** Claims the storage cells, which have no draw component of their own. */
  @Override
  public boolean claims(Entity entity) {
    return entity.name() != null && entity.name().startsWith("storage_matrix_cell_");
  }

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (!claims(entity)) return;
    Game.tileAtEntity(entity).ifPresent(tile -> state.put(TINT, tile.tintColor()));
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    state
        .find(TINT)
        .ifPresent(tint -> Game.tileAtEntity(entity).ifPresent(tile -> tile.tintColor(tint)));
  }
}
