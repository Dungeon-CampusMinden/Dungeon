package engine.network;

import engine.Entity;
import engine.components.PlayerComponent;
import engine.network.codec.Attributes;

/** Carries the server-side control lock of a hero to the clients. */
final class ControlsLockSync implements EntityStateSync {

  private static final Attributes.Key<Boolean> LOCKED =
      Attributes.Key.of("controlsLocked", Boolean.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(PlayerComponent.class)
        .ifPresent(player -> state.put(LOCKED, player.controlsLocked()));
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    state
        .find(LOCKED)
        .ifPresent(locked ->
            entity.fetch(PlayerComponent.class).ifPresent(player -> player.controlsLocked(locked)));
  }
}
