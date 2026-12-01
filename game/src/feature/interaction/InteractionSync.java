package feature.interaction;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;

/**
 * Marks replicated entities that the player can interact with on the server, so a client shows them
 * as interactable. The interaction itself runs on the server.
 */
public final class InteractionSync implements EntityStateSync {

  private static final Attributes.Key<Boolean> INTERACTABLE =
      Attributes.Key.of("entity.interactable", Boolean.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (entity.isPresent(InteractionComponent.class)) state.put(INTERACTABLE, true);
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    if (state.find(INTERACTABLE).orElse(false) && !entity.isPresent(InteractionComponent.class)) {
      entity.add(new InteractionComponent());
    }
  }
}
