package feature.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for {@link CanvasSnapshotCodec} and {@link CanvasLayoutCodec}. */
public class CanvasCodecTest {

  /** Verifies that every field of a node state survives the wire format. */
  @Test
  public void snapshotRoundTrip() {
    CanvasSnapshotCodec codec = new CanvasSnapshotCodec();
    CanvasSnapshot snapshot =
        new CanvasSnapshot(
            List.of(
                new NodeState(
                    "text",
                    "a",
                    NodeOrigin.LOCAL,
                    1.5f,
                    -2f,
                    3,
                    40f,
                    20f,
                    true,
                    false,
                    true,
                    false,
                    Map.of("label", "hello")),
                NodeState.deletion("b")));

    assertEquals(snapshot, codec.decode(codec.encode(snapshot)));
  }

  /** Verifies that a layout and its non-default options survive the wire format. */
  @Test
  public void layoutRoundTrip() {
    CanvasLayoutCodec codec = new CanvasLayoutCodec();
    CanvasOptions options =
        new CanvasOptions()
            .zoom(0.5f, 2f)
            .initialZoom(1.5f)
            .zoomSpeed(0.3f)
            .grid(16f, false)
            .snapToGrid(true)
            .panButton(Input.Buttons.RIGHT)
            .backgroundColor(Color.RED)
            .gridColor(Color.GREEN)
            .selectionColor(Color.BLUE)
            .selectionEnabled(false)
            .multiSelectEnabled(false)
            .rubberBandEnabled(false)
            .keyboardShortcutsEnabled(false)
            .nudgeStep(4f)
            .pruneStaleOverrides(false)
            .pruneStaleTombstones(true);

    CanvasLayout decoded =
        codec.decode(codec.encode(new CanvasLayout("t", 300f, 200f, options, false)));

    assertEquals("t", decoded.title());
    assertEquals(300f, decoded.areaWidth());
    assertEquals(200f, decoded.areaHeight());
    assertEquals(false, decoded.showResetViewButton());
    CanvasOptions actual = decoded.options();
    assertEquals(0.5f, actual.minZoom());
    assertEquals(2f, actual.maxZoom());
    assertEquals(1.5f, actual.initialZoom());
    assertEquals(0.3f, actual.zoomSpeed());
    assertEquals(16f, actual.gridSize());
    assertEquals(false, actual.gridEnabled());
    assertEquals(true, actual.snapToGrid());
    assertEquals(Input.Buttons.RIGHT, actual.panButton());
    assertEquals(Color.RED, actual.backgroundColor());
    assertEquals(Color.GREEN, actual.gridColor());
    assertEquals(Color.BLUE, actual.selectionColor());
    assertEquals(false, actual.selectionEnabled());
    assertEquals(false, actual.multiSelectEnabled());
    assertEquals(false, actual.rubberBandEnabled());
    assertEquals(false, actual.keyboardShortcutsEnabled());
    assertEquals(4f, actual.nudgeStep());
    assertEquals(false, actual.pruneStaleOverrides());
    assertEquals(true, actual.pruneStaleTombstones());
  }
}
