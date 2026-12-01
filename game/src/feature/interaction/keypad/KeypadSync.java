package feature.interaction.keypad;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;

/**
 * Carries the client-visible state of a numeric or text keypad, so a client can render the {@link
 * KeypadUI} of a keypad owned by the server.
 *
 * <p>Only state needed to render the keypad is sent. Answers, tasks and callbacks remain local to
 * the authoritative server; of a numeric code, only the input limit is sent.
 */
public final class KeypadSync implements EntityStateSync {

  /** Text entered so far. */
  public static final Attributes.Key<String> ENTERED_TEXT =
      Attributes.Key.of("keypad.enteredText", String.class);

  /** Maximum input length. */
  public static final Attributes.Key<Integer> MAX_LENGTH =
      Attributes.Key.of("keypad.maxLength", Integer.class);

  /** Whether the keypad shows the input length. */
  public static final Attributes.Key<Boolean> SHOW_LENGTH =
      Attributes.Key.of("keypad.showLength", Boolean.class);

  /** Whether the keypad is unlocked. */
  public static final Attributes.Key<Boolean> UNLOCKED =
      Attributes.Key.of("keypad.unlocked", Boolean.class);

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(KeypadComponent.class)
        .ifPresent(component ->
            state
                .put(ENTERED_TEXT, component.enteredText())
                .put(MAX_LENGTH, component.maxLength())
                .put(SHOW_LENGTH, component.showLength())
                .put(UNLOCKED, component.unlocked()));
  }

  /**
   * Creates or replaces the keypad component if needed; state without a keypad leaves the entity
   * unchanged.
   */
  @Override
  public void apply(Entity entity, Attributes state) {
    String enteredText = state.find(ENTERED_TEXT).orElse(null);
    if (enteredText == null) return;
    int maxLength = state.require(MAX_LENGTH);
    boolean showLength = state.require(SHOW_LENGTH);

    KeypadComponent component =
        entity
            .fetch(KeypadComponent.class)
            .filter(
                current -> current.maxLength() == maxLength && current.showLength() == showLength)
            .orElseGet(() -> {
              KeypadComponent created = new KeypadComponent(() -> maxLength, showLength);
              entity.add(created);
              return created;
            });
    component.enteredText(enteredText);
    component.unlocked(state.require(UNLOCKED));
  }
}
