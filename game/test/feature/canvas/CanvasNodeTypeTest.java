package feature.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import feature.canvas.nodes.ImageNode;
import feature.canvas.nodes.LabelNode;
import feature.canvas.nodes.SocketNode;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for {@link CanvasNodeType#valid}: the server's check of node states from clients. */
public class CanvasNodeTypeTest {

  /** A state the canvas of a player wrote passes; one beyond the rules of its type does not. */
  @Test
  public void statesBeyondTheRulesOfTheirTypeAreInvalid() {
    NodeState socket = new SocketNode("socket", "socket", 64).toState();
    NodeState image =
        NodeState.of(ImageNode.TYPE, "image", NodeOrigin.LOCAL, 0, 0, 10, 10)
            .withProps(Map.of(ImageNode.PROP_PATH, "items/key.png"));

    assertTrue(CanvasNodeType.valid(socket));
    assertTrue(CanvasNodeType.valid(image));
    assertTrue(CanvasNodeType.valid(new LabelNode("label", "label").toState()));
    assertFalse(
        CanvasNodeType.valid(socket.withProps(Map.of(SocketNode.PROP_SOCKET_COUNT, "999"))));
    assertFalse(CanvasNodeType.valid(image.withProps(Map.of(ImageNode.PROP_PATH, "../key.png"))));
    assertFalse(CanvasNodeType.valid(socket.withPosition(Float.NaN, 0)));
    assertFalse(CanvasNodeType.valid(NodeState.deletion("socket").withProps(socket.props())));
    assertFalse(CanvasNodeType.valid(new LabelNode("label", "[img=/home/key.png]").toState()));
    assertFalse(CanvasNodeType.valid(new LabelNode("label", "[img=a b/../../key.png]").toState()));
    assertFalse(CanvasNodeType.valid(new LabelNode("label", "[font=a b/../x.ttf]text").toState()));
    assertFalse(
        CanvasNodeType.valid(
            new LabelNode("label", "[img-block path=\"a b/../x.png\"]").toState()));
    assertFalse(
        CanvasNodeType.valid(
            new LabelNode("label", "label")
                .toState()
                .withProps(Map.of(LabelNode.PROP_FONT_SIZE, "129"))));
    assertFalse(CanvasNodeType.valid(new SocketNode("socket", "[img=/home/key.png]", 1).toState()));
    assertFalse(
        CanvasNodeType.valid(
            new SocketNode("socket", "socket", 1)
                .socket(0, new LabelNode("child", "[img=/home/key.png]"))
                .toState()));
    // A node without a count in the state reads its sockets up to the count it has.
    assertFalse(
        CanvasNodeType.valid(
            NodeState.of(socket.typeId(), "socket", NodeOrigin.LOCAL, 0, 0, 10, 10)
                .withProps(Map.of("socket.0", "unreadable"))));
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
}
