package feature.hud.elements.richlabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import com.badlogic.gdx.graphics.Color;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks the optional tint of inline images and markup that a label cannot render as written. */
class RichLabelParserTest {

  private static ImageRun image(String markup) {
    List<Run> runs = new RichLabelParser().parse(markup, false);
    return runs.stream()
        .filter(ImageRun.class::isInstance)
        .map(ImageRun.class::cast)
        .findFirst()
        .orElseThrow();
  }

  /** A named color tints the image. */
  @Test
  void namedColorTintsImage() {
    assertEquals(Color.BLACK, image("[img path=hud/input/keyboard_mouse.png color=black]").tint());
  }

  /** A hex color tints the image. */
  @Test
  void hexColorTintsImage() {
    assertEquals(
        Color.valueOf("1f5fa8ff"),
        image("[img path=hud/input/keyboard_mouse.png color=#1f5fa8]").tint());
  }

  /** Without a color the image is drawn unchanged. */
  @Test
  void noColorKeepsImageUntinted() {
    assertEquals(Color.WHITE, image("[img path=hud/input/keyboard_mouse.png]").tint());
  }

  /**
   * Markup a label cannot render as written, like from another player, still parses: a parameter
   * without a name is skipped, and a size stays one the game can build a font for.
   */
  @Test
  void unusableMarkupStillParses() {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5), () -> image("[img =x path=hud/input/keyboard_mouse.png]"));
    TextRun run =
        new RichLabelParser()
            .parse("[size=60000]big", false).stream()
                .filter(TextRun.class::isInstance)
                .map(TextRun.class::cast)
                .findFirst()
                .orElseThrow();
    assertEquals(RichLabelParser.MAX_SIZE, run.sizeOverride());
  }
}
