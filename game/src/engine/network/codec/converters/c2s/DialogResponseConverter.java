package engine.network.codec.converters.c2s;

import com.google.protobuf.Parser;
import engine.network.codec.CustomValueCodec;
import engine.network.codec.CustomValueCodecRegistry;
import engine.network.codec.MessageConverter;
import engine.network.codec.ValueCodec;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.proto.common.Value;
import java.io.Serializable;

/** Converter for client-to-server dialog response messages. */
public final class DialogResponseConverter
    implements MessageConverter<
        DialogResponseMessage, engine.network.proto.c2s.DialogResponseMessage> {
  private static final String DIALOG_CLOSED_KEY = "CLOSED";
  private static final byte WIRE_TYPE_ID = 3;

  @Override
  public engine.network.proto.c2s.DialogResponseMessage toProto(DialogResponseMessage message) {
    String callbackKey = message.callbackKey();
    if (callbackKey == null) {
      callbackKey = DIALOG_CLOSED_KEY;
    }
    engine.network.proto.c2s.DialogResponseMessage.Builder builder =
        engine.network.proto.c2s.DialogResponseMessage.newBuilder()
            .setDialogId(message.dialogId())
            .setCallbackKey(callbackKey);
    DialogResponseMessage.Payload payload = message.payload();
    if (payload != null) {
      builder.setPayload(ValueCodec.toProto(value(payload)));
    }
    return builder.build();
  }

  @Override
  public DialogResponseMessage fromProto(engine.network.proto.c2s.DialogResponseMessage proto) {
    String callbackKey = proto.getCallbackKey();
    if (DIALOG_CLOSED_KEY.equals(callbackKey)) {
      callbackKey = null;
    }
    requireClientSendable(proto.getPayload());
    DialogResponseMessage.Payload payload =
        ValueCodec.fromProtoWithArrays(proto.getPayload())
            .map(DialogResponseConverter::payload)
            .orElse(null);
    return new DialogResponseMessage(proto.getDialogId(), callbackKey, payload);
  }

  @Override
  public Class<DialogResponseMessage> domainType() {
    return DialogResponseMessage.class;
  }

  @Override
  public Class<engine.network.proto.c2s.DialogResponseMessage> protoType() {
    return engine.network.proto.c2s.DialogResponseMessage.class;
  }

  @Override
  public Parser<engine.network.proto.c2s.DialogResponseMessage> parser() {
    return engine.network.proto.c2s.DialogResponseMessage.parser();
  }

  @Override
  public byte wireTypeId() {
    return WIRE_TYPE_ID;
  }

  // A response comes from a client: its custom payload is decoded only if the codec allows that.
  private static void requireClientSendable(Value payload) {
    if (payload.getKindCase() != Value.KindCase.CUSTOM_VALUE) return;
    String typeId = payload.getCustomValue().getTypeId();
    if (CustomValueCodecRegistry.global()
        .byTypeId(typeId)
        .filter(CustomValueCodec::clientMaySend)
        .isEmpty()) {
      throw new IllegalArgumentException(
          "Clients may not send the custom type '" + typeId + "' in a dialog response");
    }
  }

  // The value a built-in payload wraps; any other payload is itself a value with a codec.
  private static Object value(DialogResponseMessage.Payload payload) {
    return switch (payload) {
      case DialogResponseMessage.StringValue(String value) -> value;
      case DialogResponseMessage.IntValue(int value) -> value;
      case DialogResponseMessage.LongValue(long value) -> value;
      case DialogResponseMessage.FloatValue(float value) -> value;
      case DialogResponseMessage.DoubleValue(double value) -> value;
      case DialogResponseMessage.BoolValue(boolean value) -> value;
      case DialogResponseMessage.StringList(String[] values) -> values;
      case DialogResponseMessage.IntList(int[] values) -> values;
      case DialogResponseMessage.CustomPayload(Serializable value) -> value;
      default -> payload;
    };
  }

  private static DialogResponseMessage.Payload payload(Object value) {
    return switch (value) {
      case String string -> new DialogResponseMessage.StringValue(string);
      case Integer number -> new DialogResponseMessage.IntValue(number);
      case Long number -> new DialogResponseMessage.LongValue(number);
      case Float number -> new DialogResponseMessage.FloatValue(number);
      case Double number -> new DialogResponseMessage.DoubleValue(number);
      case Boolean flag -> new DialogResponseMessage.BoolValue(flag);
      case String[] strings -> new DialogResponseMessage.StringList(strings);
      case int[] ints -> new DialogResponseMessage.IntList(ints);
      case DialogResponseMessage.Payload payload -> payload;
      case Serializable custom -> new DialogResponseMessage.CustomPayload(custom);
      default ->
          throw new IllegalArgumentException(
              "Unsupported dialog response payload type: " + value.getClass().getName());
    };
  }
}
