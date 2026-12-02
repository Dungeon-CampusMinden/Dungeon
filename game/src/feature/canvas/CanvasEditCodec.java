package feature.canvas;

import com.google.protobuf.InvalidProtocolBufferException;
import engine.network.codec.CustomValueCodec;

/** Transports a {@link CanvasEdit}, the one canvas value a client sends to the server. */
public final class CanvasEditCodec implements CustomValueCodec<CanvasEdit> {

  /** Creates the codec; instantiated once by the starter. */
  public CanvasEditCodec() {}

  @Override
  public String typeId() {
    return "canvas.edit";
  }

  @Override
  public Class<CanvasEdit> type() {
    return CanvasEdit.class;
  }

  @Override
  public byte[] encode(CanvasEdit value) {
    engine.network.proto.common.CanvasEdit.Builder proto =
        engine.network.proto.common.CanvasEdit.newBuilder().setNumber(value.number());
    value.nodes().forEach(state -> proto.addNodes(CanvasSnapshotCodec.toProto(state)));
    proto.addAllHeld(value.held());
    return CanvasSnapshotCodec.bytes(proto.build());
  }

  @Override
  public CanvasEdit decode(byte[] data) {
    try {
      engine.network.proto.common.CanvasEdit proto =
          engine.network.proto.common.CanvasEdit.parseFrom(data);
      return new CanvasEdit(
          proto.getNumber(),
          proto.getNodesList().stream().map(CanvasSnapshotCodec::fromProto).toList(),
          proto.getHeldList());
    } catch (InvalidProtocolBufferException | IllegalStateException e) {
      throw new IllegalArgumentException("Could not decode CanvasEdit", e);
    }
  }

  @Override
  public boolean clientMaySend() {
    return true;
  }
}
