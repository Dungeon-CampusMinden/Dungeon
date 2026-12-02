package feature.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import feature.canvas.nodes.ImageNode;
import feature.canvas.nodes.LabelNode;
import feature.canvas.nodes.SocketNode;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogType;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for {@link CanvasNodeType#valid}: the server's check of node states from clients. */
public class CanvasNodeTypeTest {

  /** A state the canvas of a player wrote passes; one beyond the rules of its type does not. */
  @Test
  public void statesBeyondTheRulesOfTheirTypeAreInvalid() {
    NodeState socket = new SocketNode("socket", "socket", 2).toState();
    NodeState image =
        new NodeState(
            ImageNode.TYPE,
            "image",
            NodeOrigin.LOCAL,
            0,
            0,
            0,
            10,
            10,
            true,
            true,
            false,
            false,
            Map.of(ImageNode.PROP_PATH, "items/key.png"));

    assertTrue(CanvasNodeType.valid(socket));
    assertTrue(CanvasNodeType.valid(image));
    assertTrue(CanvasNodeType.valid(new LabelNode("label", "label").toState()));
    assertFalse(
        CanvasNodeType.valid(socket.withProps(Map.of(SocketNode.PROP_SOCKET_COUNT, "999"))));
    assertFalse(CanvasNodeType.valid(image.withProps(Map.of(ImageNode.PROP_PATH, "../key.png"))));
    assertFalse(CanvasNodeType.valid(socket.withPosition(Float.NaN, 0)));
  }

  /**
   * The server checks a state against the type it names, so a node of another type ignores it: a
   * socket count passes as a prop of a plain node but never reaches a socket.
   */
  @Test
  public void nodeIgnoresAStateOfAnotherType() {
    SocketNode socket = new SocketNode("socket", "socket", 2);
    NodeState forged =
        new CanvasNode("socket")
            .toState()
            .withProps(Map.of(SocketNode.PROP_SOCKET_COUNT, String.valueOf(Integer.MAX_VALUE)));

    assertTrue(CanvasNodeType.valid(forged));
    socket.applyState(forged);
    assertEquals(2, socket.toState().intProp(SocketNode.PROP_SOCKET_COUNT, -1));
  }

  /** A dialog takes edits for its canvas only if its layout or its type says the canvas shares. */
  @Test
  public void dialogSharesWhatItsTypeDeclares() {
    DialogType declared = () -> "test.sharedCanvas";
    CanvasSync.share(declared, CanvasSharing.PROPS);

    assertEquals(
        CanvasSharing.PROPS, CanvasSync.sharing(DialogContext.builder().type(declared).build()));
    assertEquals(
        CanvasSharing.NONE,
        CanvasSync.sharing(DialogContext.builder().type(() -> "test.plainCanvas").build()));
  }

  /**
   * A canvas in a dialog of an undeclared type shares nothing, even with options that would share:
   * the server would not take its edits.
   */
  @Test
  public void canvasSharesWhatItsDialogDeclares() {
    CanvasArea area = new CanvasArea("canvas", 100, 100, new CanvasOptions());

    area.dialog(DialogContext.builder().type(() -> "test.ownCanvas").build());

    assertFalse(area.shared());
  }
}
