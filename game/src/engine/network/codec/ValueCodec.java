package engine.network.codec;

import com.google.protobuf.ByteString;
import engine.network.proto.common.Attribute;
import engine.network.proto.common.CustomValue;
import engine.network.proto.common.DialogChoiceOption;
import engine.network.proto.common.DialogChoiceOptionList;
import engine.network.proto.common.IntList;
import engine.network.proto.common.StringList;
import engine.network.proto.common.Value;
import feature.hud.dialogs.ChoiceOption;
import feature.hud.dialogs.ChoiceOptions;
import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Converts typed values between Java and the protobuf {@link Value}: the one conversion behind
 * dialog attributes, dialog responses and {@link Attributes}.
 *
 * <p>Built in are {@link String}, {@link Integer}, {@link Long}, {@link Float}, {@link Double},
 * {@link Boolean}, lists of strings, lists of ints and {@link ChoiceOptions}. Every other type
 * travels as bytes through the {@link CustomValueCodec} registered for its class in the {@link
 * CustomValueCodecRegistry}.
 */
public final class ValueCodec {

  private ValueCodec() {}

  /**
   * Encodes a value. A list of strings or ints may be a {@link List} or an array; an empty list
   * encodes as a list of strings.
   *
   * @param value the value to encode
   * @return the protobuf value
   * @throws IllegalArgumentException if the type is not built in and has no registered codec
   */
  public static Value toProto(Object value) {
    Objects.requireNonNull(value, "value");
    Value.Builder builder = Value.newBuilder();
    switch (value) {
      case String stringValue -> builder.setStringValue(stringValue);
      case Integer intValue -> builder.setIntValue(intValue);
      case Long longValue -> builder.setLongValue(longValue);
      case Float floatValue -> builder.setFloatValue(floatValue);
      case Double doubleValue -> builder.setDoubleValue(doubleValue);
      case Boolean boolValue -> builder.setBoolValue(boolValue);
      case String[] strings -> builder.setStringList(stringList(Arrays.asList(strings)));
      case int[] ints -> builder.setIntList(intList(Arrays.stream(ints).boxed().toList()));
      case List<?> list -> list(builder, list);
      case ChoiceOptions options -> builder.setChoiceOptionList(choiceOptions(options));
      default -> builder.setCustomValue(custom(value));
    }
    return builder.build();
  }

  /**
   * Decodes a value. Lists of strings and ints come back as immutable {@link List}s.
   *
   * @param value the protobuf value
   * @return the Java value, or empty if the protobuf value is not set
   * @throws IllegalArgumentException if no codec is registered for a custom value
   */
  public static Optional<Object> fromProto(Value value) {
    return Optional.ofNullable(decode(value));
  }

  private static Object decode(Value value) {
    return switch (value.getKindCase()) {
      case STRING_VALUE -> value.getStringValue();
      case INT_VALUE -> value.getIntValue();
      case LONG_VALUE -> value.getLongValue();
      case FLOAT_VALUE -> value.getFloatValue();
      case DOUBLE_VALUE -> value.getDoubleValue();
      case BOOL_VALUE -> value.getBoolValue();
      case STRING_LIST -> List.copyOf(value.getStringList().getValuesList());
      case INT_LIST -> List.copyOf(value.getIntList().getValuesList());
      case CHOICE_OPTION_LIST ->
          new ChoiceOptions(
              value.getChoiceOptionList().getOptionsList().stream()
                  .map(option -> ChoiceOption.of(option.getLabel(), option.getValue()))
                  .toList());
      case CUSTOM_VALUE -> {
        CustomValue custom = value.getCustomValue();
        yield CustomValueCodecRegistry.global()
            .byTypeId(custom.getTypeId())
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "No CustomValueCodec registered for typeId '" + custom.getTypeId() + "'"))
            .decode(custom.getData().toByteArray());
      }
      case KIND_NOT_SET -> null;
    };
  }

  /**
   * Decodes a value like {@link #fromProto(Value)}, but with lists as {@code String[]} and {@code
   * int[]}: the form the dialog context and dialog response payloads hold them in.
   *
   * @param value the protobuf value
   * @return the Java value, or empty if the protobuf value is not set
   */
  public static Optional<Object> fromProtoWithArrays(Value value) {
    return switch (value.getKindCase()) {
      case STRING_LIST -> Optional.of(value.getStringList().getValuesList().toArray(String[]::new));
      case INT_LIST ->
          Optional.of(
              value.getIntList().getValuesList().stream().mapToInt(Integer::intValue).toArray());
      default -> fromProto(value);
    };
  }

  /**
   * Encodes named values.
   *
   * @param attributes the values to encode
   * @return one protobuf attribute per value
   */
  public static List<Attribute> attributesToProto(Attributes attributes) {
    return attributes.values().entrySet().stream()
        .map(entry ->
            Attribute.newBuilder()
                .setKey(entry.getKey())
                .setValue(toProto(entry.getValue()))
                .build())
        .toList();
  }

  /**
   * Decodes named values.
   *
   * @param attributes the protobuf attributes
   * @return the values; an attribute without a value is left out
   */
  public static Attributes attributesFromProto(List<Attribute> attributes) {
    Map<String, Object> values = new LinkedHashMap<>();
    for (Attribute attribute : attributes) {
      fromProto(attribute.getValue()).ifPresent(value -> values.put(attribute.getKey(), value));
    }
    return new Attributes(values);
  }

  private static void list(Value.Builder builder, List<?> list) {
    if (list.stream().allMatch(String.class::isInstance)) {
      builder.setStringList(stringList(list));
    } else if (list.stream().allMatch(Integer.class::isInstance)) {
      builder.setIntList(intList(list));
    } else {
      throw new IllegalArgumentException("A list holds only strings or only ints: " + list);
    }
  }

  private static StringList stringList(List<?> strings) {
    StringList.Builder builder = StringList.newBuilder();
    strings.forEach(item -> builder.addValues((String) item));
    return builder.build();
  }

  private static IntList intList(List<?> ints) {
    IntList.Builder builder = IntList.newBuilder();
    ints.forEach(item -> builder.addValues((Integer) item));
    return builder.build();
  }

  private static DialogChoiceOptionList choiceOptions(ChoiceOptions options) {
    DialogChoiceOptionList.Builder builder = DialogChoiceOptionList.newBuilder();
    for (ChoiceOption option : options.values()) {
      builder.addOptions(
          DialogChoiceOption.newBuilder()
              .setLabel(Objects.requireNonNull(option.label(), "choice option label"))
              .setValue(Objects.requireNonNull(option.value(), "choice option value")));
    }
    return builder.build();
  }

  private static CustomValue custom(Object value) {
    @SuppressWarnings("unchecked")
    CustomValueCodec<Serializable> codec =
        (CustomValueCodec<Serializable>)
            CustomValueCodecRegistry.global()
                .byType(value.getClass())
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Unsupported value type "
                            + value.getClass().getName()
                            + ". Register a CustomValueCodec for this type."));
    return CustomValue.newBuilder()
        .setTypeId(codec.typeId())
        .setData(ByteString.copyFrom(codec.encode((Serializable) value)))
        .build();
  }
}
