package engine.network.codec;

import engine.network.messages.s2c.EntitySpawnEvent;
import engine.network.messages.s2c.EntityState;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Reads and writes entity attributes as text, for room code that still handles entity state as a
 * string map. Goes once the rooms write their state through entity state syncs.
 */
public final class LegacyMetadata {

  private LegacyMetadata() {}

  /**
   * Converts text values to attributes of strings.
   *
   * @param metadata the values by name
   * @return the attributes
   */
  public static Attributes attributes(Map<String, String> metadata) {
    Attributes.Builder builder = Attributes.builder();
    metadata.forEach((name, value) -> builder.put(Attributes.Key.of(name, String.class), value));
    return builder.build();
  }

  /**
   * Converts attributes to text values.
   *
   * @param attributes the attributes
   * @return every value as text, by name
   */
  public static Map<String, String> metadata(Attributes attributes) {
    Map<String, String> metadata = new LinkedHashMap<>();
    attributes.values().forEach((name, value) -> metadata.put(name, String.valueOf(value)));
    return metadata;
  }

  /**
   * Adds text values to attributes; typed values of the same name stay.
   *
   * @param attributes the attributes to start from
   * @param metadata the text values to add
   * @return the merged attributes
   */
  public static Attributes merge(Attributes attributes, Map<String, String> metadata) {
    return Attributes.builder().putAll(attributes(metadata)).putAll(attributes).build();
  }

  /**
   * Reads the attributes of a spawn event as text.
   *
   * @param event the spawn event
   * @return every value as text, by name
   */
  public static Map<String, String> metadata(EntitySpawnEvent event) {
    return metadata(event.attributes());
  }

  /**
   * Reads the attributes of an entity state as text.
   *
   * @param state the entity state
   * @return every value as text, by name, or empty if there are none
   */
  public static Optional<Map<String, String>> metadata(EntityState state) {
    return state.attributes().isEmpty()
        ? Optional.empty()
        : Optional.of(metadata(state.attributes()));
  }
}
