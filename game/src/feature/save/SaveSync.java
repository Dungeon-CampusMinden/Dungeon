package feature.save;

import engine.Entity;
import engine.components.PlayerComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import feature.hud.AutoSaveIndicator;

/**
 * Tells clients when the server wrote a save of the {@link GameSaves save system}, so they can
 * confirm it with the {@link AutoSaveIndicator}.
 */
public final class SaveSync implements EntityStateSync {

  /** The save revision, set on player entities while the game saves itself. */
  public static final Attributes.Key<Integer> SAVE_REVISION =
      Attributes.Key.of("game-save-revision", Integer.class);

  // Save revision the client saw first in this session, saves up to it are not confirmed.
  private static int firstSeen = -1;

  /** Forgets the revisions of the previous session, called when the client connects. */
  static void reset() {
    firstSeen = -1;
    AutoSaveIndicator.reset();
  }

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (GameSaves.enabled() && entity.isPresent(PlayerComponent.class)) {
      state.put(SAVE_REVISION, GameSaves.revision());
    }
  }

  /** Confirms a new save. */
  @Override
  public void apply(Entity entity, Attributes state) {
    state.find(SAVE_REVISION).ifPresent(SaveSync::accept);
  }

  private static void accept(int revision) {
    if (firstSeen < 0) {
      // Saves written before the client joined are not confirmed.
      firstSeen = revision;
      return;
    }
    AutoSaveIndicator.acceptRevision(String.valueOf(revision));
  }
}
