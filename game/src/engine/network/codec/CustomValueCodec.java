package engine.network.codec;

import java.io.Serializable;

/**
 * Codec for a custom type that {@link ValueCodec} carries as bytes, e.g. in dialog attributes,
 * dialog responses and {@link Attributes}.
 *
 * <p>Register implementations via {@link CustomValueCodecRegistry#register(CustomValueCodec)} in
 * every runtime that sends or receives the type. Values compared for changes, like those in {@link
 * Attributes}, have to be immutable and need value equality.
 *
 * @param <T> the custom type, must be {@link Serializable}
 */
public interface CustomValueCodec<T extends Serializable> {

  /**
   * Unique string discriminator written to the protobuf {@code CustomValue.type_id} field.
   *
   * <p>Must be stable across versions; changing it breaks wire compatibility.
   *
   * @return the type identifier; must not be null or blank
   */
  String typeId();

  /**
   * The concrete Java class this codec handles.
   *
   * <p>Used for encode-side dispatch with exact-class matching.
   *
   * @return the handled class; must not be null
   */
  Class<T> type();

  /**
   * Encodes a value to a byte array for protobuf transport.
   *
   * @param value the value to encode; must not be null
   * @return the encoded bytes; must not be null
   */
  byte[] encode(T value);

  /**
   * Decodes a value from a byte array received over protobuf.
   *
   * @param data the encoded bytes; must not be null
   * @return the decoded value; must not be null
   */
  T decode(byte[] data);

  /**
   * Whether clients may send the type to the server, e.g. as the payload of a dialog response. The
   * server rejects every other custom type from a client before decoding it, so only a codec whose
   * {@link #decode} is safe for untrusted bytes allows it.
   *
   * @return true if the server accepts the type from clients
   */
  default boolean clientMaySend() {
    return false;
  }
}
