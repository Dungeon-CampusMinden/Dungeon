package engine.network.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import engine.network.codec.Attributes.Key;
import feature.hud.dialogs.ChoiceOption;
import feature.hud.dialogs.ChoiceOptions;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for {@link ValueCodec} and {@link Attributes}. */
class ValueCodecTest {

  private static final Key<String> TEXT = Key.of("text", String.class);
  private static final Key<Integer> COUNT = Key.of("count", Integer.class);
  private static final Key<Long> TIME = Key.of("time", Long.class);
  private static final Key<Float> RATIO = Key.of("ratio", Float.class);
  private static final Key<Double> EXACT = Key.of("exact", Double.class);
  private static final Key<Boolean> DONE = Key.of("done", Boolean.class);
  private static final Key<List<String>> NAMES = Key.strings("names");
  private static final Key<List<Integer>> SLOTS = Key.ints("slots");
  private static final Key<List<Integer>> NONE = Key.ints("none");
  private static final Key<ChoiceOptions> OPTIONS = Key.of("options", ChoiceOptions.class);

  /** What arrives equals what was sent, so a receiver can compare states by value. */
  @Test
  void attributesRoundTripToEqualAttributes() {
    Attributes sent =
        Attributes.builder()
            .put(TEXT, "hello")
            .put(COUNT, 3)
            .put(TIME, 5_000_000_000L)
            .put(RATIO, 0.5f)
            .put(EXACT, 0.25)
            .put(DONE, true)
            .put(NAMES, List.of("a", "b"))
            .put(SLOTS, List.of(2, -1))
            .put(NONE, List.of())
            .put(OPTIONS, new ChoiceOptions(List.of(ChoiceOption.of("Yes", "YES"))))
            .build();

    Attributes received = ValueCodec.attributesFromProto(ValueCodec.attributesToProto(sent));

    assertEquals(sent, received);
    assertEquals(List.of(2, -1), received.require(SLOTS));
    assertEquals(List.of(), received.require(NONE));
  }

  @Test
  void keyOfAnotherTypeIsRejected() {
    Attributes attributes = Attributes.builder().put(COUNT, 3).build();

    assertThrows(
        IllegalArgumentException.class, () -> attributes.find(Key.of("count", String.class)));
    assertThrows(IllegalArgumentException.class, () -> attributes.find(Key.strings("count")));
  }

  @Test
  void listKeyOfOtherItemsIsRejected() {
    Attributes attributes = Attributes.builder().put(SLOTS, List.of(2, -1)).build();

    assertThrows(IllegalArgumentException.class, () -> attributes.find(Key.strings("slots")));
  }
}
