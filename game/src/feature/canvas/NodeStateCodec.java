package feature.canvas;

import com.google.protobuf.InvalidProtocolBufferException;
import engine.network.codec.CustomValueCodec;
import engine.network.proto.common.CanvasNodeState;

/**
 * Transports a single {@link NodeState}: the state of one node of a shared canvas, as the server
 * sends it to the players who have the canvas open. Equal states encode to equal bytes.
 */
public final class NodeStateCodec implements CustomValueCodec<NodeState> {

  /** Creates the codec; instantiated once by the starter. */
  public NodeStateCodec() {}

  @Override
  public String typeId() {
    return "canvas.nodeState";
  }

  @Override
  public Class<NodeState> type() {
    return NodeState.class;
  }

  @Override
  public byte[] encode(NodeState value) {
    return CanvasSnapshotCodec.bytes(CanvasSnapshotCodec.toProto(value));
  }

  @Override
  public NodeState decode(byte[] data) {
    try {
      return CanvasSnapshotCodec.fromProto(CanvasNodeState.parseFrom(data));
    } catch (InvalidProtocolBufferException e) {
      throw new IllegalStateException("Could not decode NodeState", e);
    }
  }
}
