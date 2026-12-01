package rooms.soulweaver.network;

import engine.Entity;
import engine.Game;
import engine.level.elements.ILevel;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import rooms.soulweaver.level.SoulweaverBinding;
import rooms.soulweaver.level.SoulweaverDecisions;
import rooms.soulweaver.level.SoulweaverHelp;
import rooms.soulweaver.level.SoulweaverMethods;
import rooms.soulweaver.level.SoulweaverTerminal;

/**
 * Carries the Soulweaver room state on the golem the terminal controls: terminal, help, methods
 * workshop, decisions and binding. Each part travels as one value in the room's text encoding and
 * changes rarely, so a change resends the part whole.
 */
public final class SoulweaverStateSync implements EntityStateSync {

  private static final Attributes.Key<String> TERMINAL =
      Attributes.Key.of("soulweaver.terminal", String.class);
  private static final Attributes.Key<String> HELP =
      Attributes.Key.of(SoulweaverHelp.ID, String.class);
  private static final Attributes.Key<String> METHODS =
      Attributes.Key.of(SoulweaverMethods.ID, String.class);
  private static final Attributes.Key<String> DECISIONS =
      Attributes.Key.of(SoulweaverDecisions.ID, String.class);
  private static final Attributes.Key<String> BINDING =
      Attributes.Key.of("soulweaver.binding", String.class);

  // The last encoding of each part, reused while the part stays equal (server).
  private final Map<Attributes.Key<String>, EncodedState> encoded = new HashMap<>();
  private ILevel encodedLevel;

  private record EncodedState(Object state, String value) {}

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    SoulweaverTerminal.state()
        .filter(terminal -> terminal.golemId() == entity.id())
        .ifPresent(terminal -> {
          ILevel level = Game.currentLevel().orElse(null);
          if (level != encodedLevel) {
            encoded.clear();
            encodedLevel = level;
          }
          state.put(TERMINAL, encode(TERMINAL, terminal, SoulweaverTerminal::encode));
          SoulweaverHelp.state()
              .ifPresent(help -> state.put(HELP, encode(HELP, help, SoulweaverHelp::encode)));
          if (terminal.finished())
            SoulweaverMethods.state()
                // The opening dialog carries the untouched starting program.
                .filter(methods -> methods.revision() > 0)
                .ifPresent(methods ->
                    state.put(METHODS, encode(METHODS, methods, SoulweaverMethods::encode)));
          SoulweaverDecisions.state()
              .ifPresent(decisions ->
                  state.put(DECISIONS, encode(DECISIONS, decisions, SoulweaverDecisions::encode)));
          SoulweaverBinding.state()
              .ifPresent(binding ->
                  state.put(BINDING, encode(BINDING, binding, SoulweaverBinding::encode)));
        });
  }

  /** Hands each part to its client state; decisions first, the other parts may read them. */
  @Override
  public void apply(Entity entity, Attributes state) {
    state.find(DECISIONS).ifPresent(SoulweaverDecisions::receive);
    state.find(HELP).ifPresent(SoulweaverHelp::receive);
    state.find(METHODS).ifPresent(SoulweaverMethods::receive);
    state.find(BINDING).ifPresent(SoulweaverBinding::receive);
    state.find(TERMINAL).ifPresent(SoulweaverTerminal::receive);
  }

  private <T> String encode(Attributes.Key<String> key, T state, Function<T, String> encoder) {
    EncodedState previous = encoded.get(key);
    if (previous != null && previous.state().equals(state)) return previous.value();
    String value = encoder.apply(state);
    encoded.put(key, new EncodedState(state, value));
    return value;
  }
}
