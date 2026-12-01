package engine.network.codec;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry for {@link CustomValueCodec} instances.
 *
 * <p>Provides encode-side lookup by Java class and decode-side lookup by type ID string. Access the
 * shared instance via {@link #global()}. The registry starts empty: the starter registers the
 * codecs of the engine's features, see {@link engine.game.AbstractStarter}, and a room registers
 * its own in the starter's configure callback.
 */
public final class CustomValueCodecRegistry {
  private static volatile CustomValueCodecRegistry globalInstance;

  private final Map<Class<?>, CustomValueCodec<?>> byType = new ConcurrentHashMap<>();
  private final Map<String, CustomValueCodec<?>> byTypeId = new ConcurrentHashMap<>();

  /** Creates an empty registry. */
  public CustomValueCodecRegistry() {}

  /**
   * Returns the shared global registry instance.
   *
   * @return the global registry
   */
  public static CustomValueCodecRegistry global() {
    CustomValueCodecRegistry instance = globalInstance;
    if (instance != null) {
      return instance;
    }
    synchronized (CustomValueCodecRegistry.class) {
      instance = globalInstance;
      if (instance == null) {
        instance = new CustomValueCodecRegistry();
        globalInstance = instance;
      }
    }
    return instance;
  }

  /**
   * Registers a codec. Registering a codec of the same class again does nothing, so a registration
   * may run more than once, e.g. for the client and the server role of one process.
   *
   * @param codec the codec to register
   * @throws IllegalStateException if another codec for the same type or type ID is already
   *     registered
   */
  public void register(CustomValueCodec<?> codec) {
    Objects.requireNonNull(codec, "codec");
    Objects.requireNonNull(codec.typeId(), "codec.typeId()");
    Objects.requireNonNull(codec.type(), "codec.type()");

    CustomValueCodec<?> existingType = byType.putIfAbsent(codec.type(), codec);
    if (existingType != null && existingType.getClass() == codec.getClass()) return;
    if (existingType != null) {
      throw new IllegalStateException(
          "Duplicate CustomValueCodec for type "
              + codec.type().getName()
              + " (existing: "
              + existingType.getClass().getName()
              + ")");
    }

    CustomValueCodec<?> existingTypeId = byTypeId.putIfAbsent(codec.typeId(), codec);
    if (existingTypeId != null) {
      byType.remove(codec.type(), codec);
      throw new IllegalStateException(
          "Duplicate CustomValueCodec for typeId '"
              + codec.typeId()
              + "' (existing: "
              + existingTypeId.getClass().getName()
              + ")");
    }
  }

  /**
   * Looks up a codec by exact Java class.
   *
   * @param type the class to look up
   * @return the codec if one is registered for the class
   */
  public Optional<CustomValueCodec<?>> byType(Class<?> type) {
    return Optional.ofNullable(byType.get(type));
  }

  /**
   * Looks up a codec by type ID string.
   *
   * @param typeId the type discriminator
   * @return the codec if one is registered for the type ID
   */
  public Optional<CustomValueCodec<?>> byTypeId(String typeId) {
    return Optional.ofNullable(byTypeId.get(typeId));
  }
}
