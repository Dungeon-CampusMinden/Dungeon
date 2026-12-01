package engine.network.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;

import engine.network.codec.converters.s2c.DialogFeedbackConverter;
import engine.network.messages.s2c.DialogFeedbackMessage;
import org.junit.jupiter.api.Test;

/** Verifies transport of targeted live dialog feedback. */
class DialogFeedbackConverterTest {

  private static final DialogFeedbackConverter CONVERTER = new DialogFeedbackConverter();

  @Test
  void roundTripPreservesDialogAndAttributes() {
    DialogFeedbackMessage message =
        new DialogFeedbackMessage(
            "dialog-terminal",
            Attributes.builder()
                .put(Attributes.Key.of("message", String.class), "computer.feedback-correct")
                .put(Attributes.Key.of("successful", Boolean.class), true)
                .build());

    var proto = CONVERTER.toProto(message);
    DialogFeedbackMessage roundTrip = CONVERTER.fromProto(proto);

    assertEquals(message, roundTrip);
  }
}
