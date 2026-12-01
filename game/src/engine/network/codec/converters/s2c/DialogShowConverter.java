package engine.network.codec.converters.s2c;

import com.google.protobuf.Parser;
import engine.network.codec.MessageConverter;
import engine.network.codec.ValueCodec;
import engine.network.messages.s2c.DialogShowMessage;
import engine.network.proto.common.Attribute;
import engine.network.proto.common.Value;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Converter for server-to-client dialog show messages. */
public final class DialogShowConverter
    implements MessageConverter<DialogShowMessage, engine.network.proto.s2c.DialogShowMessage> {
  private static final byte WIRE_TYPE_ID = 9;

  @Override
  public engine.network.proto.s2c.DialogShowMessage toProto(DialogShowMessage message) {
    return toProto(message.context(), message.canBeClosed());
  }

  @Override
  public DialogShowMessage fromProto(engine.network.proto.s2c.DialogShowMessage proto) {
    return new DialogShowMessage(fromDialogProto(proto), proto.getCanBeClosed());
  }

  @Override
  public Class<DialogShowMessage> domainType() {
    return DialogShowMessage.class;
  }

  @Override
  public Class<engine.network.proto.s2c.DialogShowMessage> protoType() {
    return engine.network.proto.s2c.DialogShowMessage.class;
  }

  @Override
  public Parser<engine.network.proto.s2c.DialogShowMessage> parser() {
    return engine.network.proto.s2c.DialogShowMessage.parser();
  }

  @Override
  public byte wireTypeId() {
    return WIRE_TYPE_ID;
  }

  private static engine.network.proto.s2c.DialogShowMessage toProto(
      DialogContext context, boolean canBeClosed) {
    Objects.requireNonNull(context, "context");
    engine.network.proto.s2c.DialogShowMessage.Builder builder =
        engine.network.proto.s2c.DialogShowMessage.newBuilder()
            .setDialogId(context.dialogId())
            .setDialogType(context.dialogType().type())
            .setCenter(context.center())
            .setCanBeClosed(canBeClosed);

    for (Map.Entry<String, Object> entry : context.attributes().entrySet()) {
      if (entry.getValue() == null) continue;
      builder.addAttributes(
          Attribute.newBuilder()
              .setKey(entry.getKey())
              .setValue(toValue(entry.getKey(), entry.getValue())));
    }

    return builder.build();
  }

  private static DialogContext fromDialogProto(engine.network.proto.s2c.DialogShowMessage proto) {
    Objects.requireNonNull(proto, "proto");
    DialogContext.Builder builder =
        DialogContext.builder()
            .type(resolveDialogType(proto.getDialogType()))
            .center(proto.getCenter());

    if (!proto.getDialogId().isEmpty()) {
      builder.dialogId(proto.getDialogId());
    }

    for (Attribute attribute : proto.getAttributesList()) {
      ValueCodec.fromProtoWithArrays(attribute.getValue())
          .ifPresent(value -> builder.put(attribute.getKey(), value));
    }

    return builder.build();
  }

  private static Value toValue(String key, Object value) {
    // The context holds lists as arrays; a List would come back as an array on the client.
    if (value instanceof List) {
      throw new IllegalArgumentException(
          "Dialog attribute '" + key + "': a list is a String[] or an int[]");
    }
    try {
      return ValueCodec.toProto(value);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Dialog attribute '" + key + "': " + e.getMessage(), e);
    }
  }

  private static DialogType resolveDialogType(String typeString) {
    for (DialogType type : DialogFactory.registeredTypes()) {
      if (type.type().equals(typeString)) {
        return type;
      }
    }
    return new DialogTypeWrapper(typeString);
  }

  private record DialogTypeWrapper(String type) implements DialogType {

    @Override
    public boolean equals(Object obj) {
      if (this == obj) {
        return true;
      }
      if (!(obj instanceof DialogType other)) {
        return false;
      }
      return Objects.equals(type, other.type());
    }
  }
}
