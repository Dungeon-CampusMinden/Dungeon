package feature.interaction.combinationlock;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.logging.DungeonLogger;

/**
 * Carries the wheels of a combination lock, so a client can render the {@link CombinationLockUI} of
 * a lock owned by the server.
 */
public final class CombinationLockSync implements EntityStateSync {

  /** The digits the wheels show. */
  public static final Attributes.Key<String> DIGITS =
      Attributes.Key.of("combinationLock.digits", String.class);

  /** The selected wheel. */
  public static final Attributes.Key<Integer> SELECTED =
      Attributes.Key.of("combinationLock.selected", Integer.class);

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CombinationLockSync.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(CombinationLockComponent.class)
        .ifPresent(
            component -> state.put(DIGITS, component.digits()).put(SELECTED, component.selected()));
  }

  /**
   * Creates or replaces the lock component if the number of wheels differs; state without a lock
   * leaves the entity unchanged.
   */
  @Override
  public void apply(Entity entity, Attributes state) {
    String digits = state.find(DIGITS).orElse(null);
    if (digits == null) return;
    int selected = state.require(SELECTED);
    if (!digits.matches("[0-9]+") || selected < 0 || selected >= digits.length()) {
      LOGGER.warn("Ignoring invalid combination lock state for entity {}", entity.id());
      return;
    }

    CombinationLockComponent component =
        entity
            .fetch(CombinationLockComponent.class)
            .filter(current -> current.wheels() == digits.length())
            .orElseGet(() -> {
              CombinationLockComponent created = new CombinationLockComponent(digits.length());
              entity.add(created);
              return created;
            });
    component.digits(digits);
    component.selected(selected);
  }
}
