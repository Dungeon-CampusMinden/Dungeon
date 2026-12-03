package engine.network.codec.converters.s2c;

import com.google.protobuf.Parser;
import engine.network.codec.MessageConverter;
import engine.network.codec.ValueCodec;
import engine.network.messages.s2c.DialogStateMessage;

/** Converter for server-to-client shared dialog state messages. */
public final class DialogStateConverter
    implements MessageConverter<DialogStateMessage, engine.network.proto.s2c.DialogStateMessage> {
  private static final byte WIRE_TYPE_ID = 38;

  @Override
  public engine.network.proto.s2c.DialogStateMessage toProto(DialogStateMessage message) {
    return engine.network.proto.s2c.DialogStateMessage.newBuilder()
        .setDialogId(message.dialogId())
        .addAllValues(ValueCodec.attributesToProto(message.values()))
        .setFull(message.full())
        .build();
  }

  @Override
  public DialogStateMessage fromProto(engine.network.proto.s2c.DialogStateMessage proto) {
    return new DialogStateMessage(
        proto.getDialogId(),
        ValueCodec.attributesFromProto(proto.getValuesList()),
        proto.getFull());
  }

  @Override
  public Class<DialogStateMessage> domainType() {
    return DialogStateMessage.class;
  }

  @Override
  public Class<engine.network.proto.s2c.DialogStateMessage> protoType() {
    return engine.network.proto.s2c.DialogStateMessage.class;
  }

  @Override
  public Parser<engine.network.proto.s2c.DialogStateMessage> parser() {
    return engine.network.proto.s2c.DialogStateMessage.parser();
  }

  @Override
  public byte wireTypeId() {
    return WIRE_TYPE_ID;
  }
}
