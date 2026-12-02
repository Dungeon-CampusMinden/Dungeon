package escaperoom.foundation.multiplayer.bootstrap;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import java.util.Objects;

/**
 * Replicates the host's data-only marker entity with the room-input identity as its only value.
 *
 * <p>The host registers it through its server starter; a joining client reads the identity from the
 * marker's spawn event in {@link ClientBootstrapCoordinator}.
 */
public final class BootstrapMarkerSync implements EntityStateSync {
  private final Entity markerEntity;
  private final String roomInputSha256;

  /**
   * Creates the sync for one caller-owned marker entity.
   *
   * @param markerEntity exact caller-owned data-only marker entity
   * @param roomInputSha256 canonical complete DEER-project identity
   */
  public BootstrapMarkerSync(final Entity markerEntity, final String roomInputSha256) {
    this.markerEntity = Objects.requireNonNull(markerEntity, "markerEntity");
    this.roomInputSha256 = BootstrapMarker.requireRoomInputSha256(roomInputSha256);
  }

  @Override
  public boolean claims(final Entity entity) {
    return entity == markerEntity;
  }

  @Override
  public void write(final Entity entity, final Attributes.Builder state) {
    if (claims(entity)) state.put(BootstrapMarker.KEY, roomInputSha256);
  }

  @Override
  public void apply(final Entity entity, final Attributes state) {}
}
