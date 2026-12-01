package rooms.morphco.network;

import engine.Entity;
import engine.components.PlayerComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import rooms.morphco.level.IntroSeenComponent;

/** Tells a client which heroes have seen the MorphCo intro, so it starts the room's music. */
public final class IntroSeenSync implements EntityStateSync {

  private static final Attributes.Key<Boolean> INTRO_SEEN =
      Attributes.Key.of("morphCo.introSeen", Boolean.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (entity.isPresent(PlayerComponent.class)) {
      state.put(INTRO_SEEN, entity.isPresent(IntroSeenComponent.class));
    }
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    if (state.find(INTRO_SEEN).orElse(false) && !entity.isPresent(IntroSeenComponent.class)) {
      entity.add(new IntroSeenComponent());
    }
  }
}
