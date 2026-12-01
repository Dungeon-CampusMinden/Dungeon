package engine.network.codec;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import engine.network.codec.codecs.TransitionSpeedCodec;
import feature.presentation.TransitionSpeed;
import org.junit.jupiter.api.Test;

/** Tests for {@link CustomValueCodecRegistry}. */
class CustomValueCodecRegistryTest {

  /**
   * A process that applies the client and the server role registers every codec twice. Another
   * codec for the same type is still refused.
   */
  @Test
  void registeringTheSameCodecClassAgainKeepsTheFirst() {
    CustomValueCodecRegistry registry = new CustomValueCodecRegistry();
    TransitionSpeedCodec first = new TransitionSpeedCodec();
    registry.register(first);

    registry.register(new TransitionSpeedCodec());

    assertSame(first, registry.byType(TransitionSpeed.class).orElseThrow());
    assertThrows(IllegalStateException.class, () -> registry.register(new OtherCodec()));
  }

  // Another codec for the type of TransitionSpeedCodec.
  private static final class OtherCodec implements CustomValueCodec<TransitionSpeed> {
    @Override
    public String typeId() {
      return "other";
    }

    @Override
    public Class<TransitionSpeed> type() {
      return TransitionSpeed.class;
    }

    @Override
    public byte[] encode(TransitionSpeed value) {
      return new byte[0];
    }

    @Override
    public TransitionSpeed decode(byte[] data) {
      return TransitionSpeed.SLOW;
    }
  }
}
