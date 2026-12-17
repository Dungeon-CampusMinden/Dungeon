package rooms.christmaskita.prefabs;

import engine.level.elements.ILevel;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Runtime state of spawned instances that is not part of an entity, keyed by level and instance
 * name, so a respawned instance never sees stale state.
 *
 * @param <S> state type
 */
final class InstanceState<S> {

  private final Map<ILevel, Map<String, S>> states = new WeakHashMap<>();

  S start(ILevel level, String name, S state) {
    states.computeIfAbsent(level, ignored -> new HashMap<>()).put(name, state);
    return state;
  }

  Optional<S> get(ILevel level, String name) {
    Map<String, S> byName = states.get(level);
    return byName == null ? Optional.empty() : Optional.ofNullable(byName.get(name));
  }

  Optional<S> end(ILevel level, String name) {
    Map<String, S> byName = states.get(level);
    return byName == null ? Optional.empty() : Optional.ofNullable(byName.remove(name));
  }
}
