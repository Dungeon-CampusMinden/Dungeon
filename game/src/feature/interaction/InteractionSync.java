package feature.interaction;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.Direction;

/**
 * Carries the interaction range, and the direction and opening angle of an interaction with a
 * direction, of replicated entities the player can interact with, so a client targets the same
 * entities as the server. The interaction itself runs on the server; an entity without the range
 * has no interaction on the client either.
 */
public final class InteractionSync implements EntityStateSync {

  /** Interaction range; absent for entities without interaction. */
  public static final Attributes.Key<Float> RANGE =
      Attributes.Key.of("interaction.range", Float.class);

  /** Name of the {@link Direction} the interaction faces; absent for interactions without one. */
  public static final Attributes.Key<String> DIRECTION =
      Attributes.Key.of("interaction.direction", String.class);

  /** Opening angle in degrees; absent for interactions without a direction. */
  public static final Attributes.Key<Float> ANGLE =
      Attributes.Key.of("interaction.angle", Float.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(InteractionComponent.class)
        .map(InteractionComponent::interaction)
        .ifPresent(interaction -> {
          state.put(RANGE, interaction.range());
          if (interaction.direction() != Direction.NONE) {
            state.put(DIRECTION, interaction.direction().name());
            state.put(ANGLE, interaction.angle());
          }
        });
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    Float range = state.find(RANGE).orElse(null);
    if (range == null) {
      entity.remove(InteractionComponent.class);
      return;
    }
    Direction direction = state.find(DIRECTION).map(Direction::valueOf).orElse(Direction.NONE);
    float angle = state.find(ANGLE).orElse(Interaction.DEFAULT_ANGLE);
    boolean current =
        entity
            .fetch(InteractionComponent.class)
            .map(InteractionComponent::interaction)
            .map(interaction ->
                interaction.range() == range
                    && interaction.direction() == direction
                    && interaction.angle() == angle)
            .orElse(false);
    if (!current) {
      entity.add(
          new InteractionComponent(
              new Interaction(
                  (target, who) -> {}, range, Interaction.DEFAULT_REPEATABLE, direction, angle)));
    }
  }
}
