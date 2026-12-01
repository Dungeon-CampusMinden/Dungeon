package feature.interaction;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;

/**
 * Carries the interaction range of replicated entities the player can interact with, so a client
 * targets the same entities as the server. The interaction itself runs on the server; an entity
 * without the range has no interaction on the client either.
 */
public final class InteractionSync implements EntityStateSync {

  /** Interaction range; absent for entities without interaction. */
  public static final Attributes.Key<Float> RANGE =
      Attributes.Key.of("interaction.range", Float.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(InteractionComponent.class)
        .ifPresent(component -> state.put(RANGE, component.interaction().range()));
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    Float range = state.find(RANGE).orElse(null);
    if (range == null) {
      entity.remove(InteractionComponent.class);
      return;
    }
    boolean current =
        entity
            .fetch(InteractionComponent.class)
            .map(component -> component.interaction().range() == range)
            .orElse(false);
    if (!current) {
      entity.add(new InteractionComponent(new Interaction((target, who) -> {}, range)));
    }
  }
}
