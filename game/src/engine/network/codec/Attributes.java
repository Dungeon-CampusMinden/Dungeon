package engine.network.codec;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable named values of the types {@link ValueCodec} transports, read and written through typed
 * {@link Key}s.
 *
 * <p>A feature defines a key per value it sends, e.g. {@code Key.of("phoneText", String.class)},
 * builds the attributes with {@link #builder()} and reads them with {@link #find(Key)} or {@link
 * #require(Key)}. Two attributes are equal if they hold equal values under the same names; lists
 * are {@link List}s, and a custom type has to be immutable and needs value equality.
 */
public final class Attributes {

  /** Attributes without values. */
  public static final Attributes EMPTY = new Attributes(Map.of());

  private final Map<String, Object> values;

  // Values come from a builder or from the codec, lists already as immutable lists.
  Attributes(Map<String, Object> values) {
    this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
  }

  /**
   * Creates a builder without values.
   *
   * @return a new builder
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the value of a key.
   *
   * @param key the key to look up
   * @param <T> type of the value
   * @return the value, or empty if there is none
   * @throws IllegalArgumentException if the value under the key's name has another type
   */
  public <T> Optional<T> find(Key<T> key) {
    return Optional.ofNullable(values.get(key.name)).map(key::cast);
  }

  /**
   * Returns the value of a key that must be there.
   *
   * @param key the key to look up
   * @param <T> type of the value
   * @return the value
   * @throws IllegalArgumentException if there is no value or it has another type
   */
  public <T> T require(Key<T> key) {
    return find(key)
        .orElseThrow(() -> new IllegalArgumentException("Missing attribute '" + key.name + "'"));
  }

  /**
   * Returns whether there are no values.
   *
   * @return true if there are no values
   */
  public boolean isEmpty() {
    return values.isEmpty();
  }

  /**
   * Returns the names of all values.
   *
   * @return the unmodifiable names
   */
  public Set<String> names() {
    return values.keySet();
  }

  /**
   * Returns the values that the given attributes lack or hold differently.
   *
   * @param before the attributes to compare with
   * @return the new and changed values of this
   */
  public Attributes changedFrom(Attributes before) {
    Map<String, Object> changed = new LinkedHashMap<>();
    values.forEach((name, value) -> {
      if (!value.equals(before.values.get(name))) changed.put(name, value);
    });
    return new Attributes(changed);
  }

  // The values by name, for the codec.
  Map<String, Object> values() {
    return values;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Attributes that && values.equals(that.values);
  }

  @Override
  public int hashCode() {
    return values.hashCode();
  }

  @Override
  public String toString() {
    return "Attributes" + values;
  }

  /**
   * Name and type of one value.
   *
   * @param <T> type of the value
   */
  public static final class Key<T> {
    private final String name;
    private final Class<?> type;
    // Type of the items if the value is a list.
    private final Class<?> itemType;

    private Key(String name, Class<?> type, Class<?> itemType) {
      this.name = Objects.requireNonNull(name, "name");
      this.type = Objects.requireNonNull(type, "type");
      this.itemType = itemType;
    }

    /**
     * Creates the key of a single value.
     *
     * @param name name of the value
     * @param type {@link String}, {@link Integer}, {@link Long}, {@link Float}, {@link Double},
     *     {@link Boolean}, {@link feature.hud.dialogs.ChoiceOptions} or a type with a {@link
     *     CustomValueCodec}
     * @param <T> type of the value
     * @return the key
     * @throws IllegalArgumentException for an array or a collection, since a list of strings or
     *     ints has a key of {@link #strings} or {@link #ints}, and for a primitive type such as
     *     {@code int.class}
     */
    public static <T> Key<T> of(String name, Class<T> type) {
      if (type.isArray() || Collection.class.isAssignableFrom(type)) {
        throw new IllegalArgumentException("Use Key.strings or Key.ints for a list: " + name);
      }
      if (type.isPrimitive()) {
        throw new IllegalArgumentException("Use the wrapper class of " + type + ": " + name);
      }
      return new Key<>(name, type, null);
    }

    /**
     * Creates the key of a list of strings.
     *
     * @param name name of the value
     * @return the key
     */
    public static Key<List<String>> strings(String name) {
      return new Key<>(name, List.class, String.class);
    }

    /**
     * Creates the key of a list of ints.
     *
     * @param name name of the value
     * @return the key
     */
    public static Key<List<Integer>> ints(String name) {
      return new Key<>(name, List.class, Integer.class);
    }

    /**
     * Returns the name the value travels under.
     *
     * @return name of the value
     */
    public String name() {
      return name;
    }

    @SuppressWarnings("unchecked")
    private T cast(Object value) {
      boolean fits =
          type.isInstance(value)
              && (itemType == null || ((List<?>) value).stream().allMatch(itemType::isInstance));
      if (!fits) {
        throw new IllegalArgumentException(
            "Attribute '" + name + "' is not a " + this + ": " + value);
      }
      return (T) value;
    }

    @Override
    public String toString() {
      return itemType == null ? type.getSimpleName() : "list of " + itemType.getSimpleName();
    }
  }

  /** Collects the values of new {@link Attributes}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /**
     * Sets the value of a key.
     *
     * @param key the key
     * @param value the value; a list is copied
     * @param <T> type of the value
     * @return this builder
     */
    public <T> Builder put(Key<T> key, T value) {
      Objects.requireNonNull(value, "value");
      values.put(key.name, value instanceof List<?> list ? List.copyOf(list) : value);
      return this;
    }

    /**
     * Sets all values of other attributes, replacing values of the same name.
     *
     * @param attributes the values to set
     * @return this builder
     */
    public Builder putAll(Attributes attributes) {
      values.putAll(attributes.values);
      return this;
    }

    /**
     * Builds the attributes.
     *
     * @return the immutable attributes
     */
    public Attributes build() {
      return new Attributes(values);
    }
  }
}
