package feature.canvas;

import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import engine.network.codec.CustomValueCodec;
import engine.network.proto.common.CanvasNodeOrigin;
import engine.network.proto.common.CanvasNodeState;
import java.io.IOException;

/**
 * Transports a {@link CanvasSnapshot} through the dialog attribute channel as a protobuf message.
 * Equal snapshots encode to equal bytes.
 *
 * <p>This is what lets the server hand its current default node set to the client when a canvas
 * dialog is opened. The starter registers the codec, see {@link engine.game.AbstractStarter}, so it
 * is available on both sides before any dialog message is decoded.
 */
public final class CanvasSnapshotCodec implements CustomValueCodec<CanvasSnapshot> {

  /** Creates the codec; instantiated once by the starter. */
  public CanvasSnapshotCodec() {}

  /** Stable wire discriminator; changing it breaks compatibility with older clients. */
  public static final String TYPE_ID = "canvas.snapshot";

  @Override
  public String typeId() {
    return TYPE_ID;
  }

  @Override
  public Class<CanvasSnapshot> type() {
    return CanvasSnapshot.class;
  }

  @Override
  public byte[] encode(CanvasSnapshot value) {
    engine.network.proto.common.CanvasSnapshot.Builder proto =
        engine.network.proto.common.CanvasSnapshot.newBuilder();
    value.nodes().forEach(state -> proto.addNodes(toProto(state)));
    // Deterministic bytes: SocketNode stores an encoded child as a prop, and the canvas compares
    // props to tell which nodes the player changed. Map order must not depend on the JVM.
    return bytes(proto.build());
  }

  // One node as the protobuf message all canvas values carry it in.
  static CanvasNodeState toProto(NodeState state) {
    return CanvasNodeState.newBuilder()
        .setTypeId(state.typeId())
        .setId(state.id())
        .setOrigin(
            switch (state.origin()) {
              case DEFAULT -> CanvasNodeOrigin.CANVAS_NODE_ORIGIN_DEFAULT;
              case LOCAL -> CanvasNodeOrigin.CANVAS_NODE_ORIGIN_LOCAL;
            })
        .setX(state.x())
        .setY(state.y())
        .setZ(state.z())
        .setWidth(state.width())
        .setHeight(state.height())
        .setMovable(state.movable())
        .setDeletable(state.deletable())
        .setSticky(state.sticky())
        .setDeleted(state.deleted())
        .putAllProps(state.props())
        .build();
  }

  // The bytes of a canvas message, equal for equal messages.
  static byte[] bytes(Message message) {
    byte[] bytes = new byte[message.getSerializedSize()];
    CodedOutputStream out = CodedOutputStream.newInstance(bytes);
    out.useDeterministicSerialization();
    try {
      message.writeTo(out);
    } catch (IOException e) {
      throw new IllegalStateException("Could not encode " + message.getClass().getSimpleName(), e);
    }
    return bytes;
  }

  @Override
  public CanvasSnapshot decode(byte[] data) {
    try {
      return new CanvasSnapshot(
          engine.network.proto.common.CanvasSnapshot.parseFrom(data).getNodesList().stream()
              .map(CanvasSnapshotCodec::fromProto)
              .toList());
    } catch (InvalidProtocolBufferException e) {
      throw new IllegalStateException("Could not decode CanvasSnapshot", e);
    }
  }

  static NodeState fromProto(CanvasNodeState proto) {
    NodeOrigin origin =
        switch (proto.getOrigin()) {
          case CANVAS_NODE_ORIGIN_DEFAULT -> NodeOrigin.DEFAULT;
          case CANVAS_NODE_ORIGIN_LOCAL -> NodeOrigin.LOCAL;
          case CANVAS_NODE_ORIGIN_UNSPECIFIED, UNRECOGNIZED ->
              throw new IllegalStateException("Canvas node '" + proto.getId() + "' has no origin");
        };
    return new NodeState(
        proto.getTypeId(),
        proto.getId(),
        origin,
        proto.getX(),
        proto.getY(),
        proto.getZ(),
        proto.getWidth(),
        proto.getHeight(),
        proto.getMovable(),
        proto.getDeletable(),
        proto.getSticky(),
        proto.getDeleted(),
        proto.getPropsMap());
  }
}
