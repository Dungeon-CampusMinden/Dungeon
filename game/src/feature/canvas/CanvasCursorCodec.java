package feature.canvas;

import com.google.protobuf.InvalidProtocolBufferException;
import engine.network.codec.CustomValueCodec;
import engine.utils.Cursors;

/** Transports a {@link CanvasCursor}, which a client sends and the server passes on. */
public final class CanvasCursorCodec implements CustomValueCodec<CanvasCursor> {

  /** Creates the codec; instantiated once by the starter. */
  public CanvasCursorCodec() {}

  @Override
  public String typeId() {
    return "canvas.cursor";
  }

  @Override
  public Class<CanvasCursor> type() {
    return CanvasCursor.class;
  }

  @Override
  public byte[] encode(CanvasCursor value) {
    return engine.network.proto.common.CanvasCursor.newBuilder()
        .setPlayer(value.player())
        .setShown(value.shown())
        .setX(value.x())
        .setY(value.y())
        .setCursor(value.cursor().name())
        .build()
        .toByteArray();
  }

  @Override
  public CanvasCursor decode(byte[] data) {
    try {
      engine.network.proto.common.CanvasCursor proto =
          engine.network.proto.common.CanvasCursor.parseFrom(data);
      return new CanvasCursor(
          proto.getPlayer(),
          proto.getShown(),
          proto.getX(),
          proto.getY(),
          Cursors.valueOf(proto.getCursor()));
    } catch (InvalidProtocolBufferException e) {
      throw new IllegalArgumentException("Could not decode CanvasCursor", e);
    }
  }

  @Override
  public boolean clientMaySend() {
    return true;
  }
}
