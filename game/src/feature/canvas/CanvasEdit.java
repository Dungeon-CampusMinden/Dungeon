package feature.canvas;

import engine.network.messages.c2s.DialogResponseMessage;
import java.util.List;
import java.util.Objects;

/**
 * The nodes a player changed on a shared canvas, sent to the server, see {@link CanvasSync}.
 *
 * @param number counts the edits of the sending dialog; the server confirms it to the sender
 * @param nodes the changed nodes in their new state, a removed one as {@link NodeState#deletion}
 */
public record CanvasEdit(int number, List<NodeState> nodes)
    implements DialogResponseMessage.Payload {

  /** Copies the nodes. */
  public CanvasEdit {
    nodes = List.copyOf(Objects.requireNonNull(nodes, "nodes"));
  }
}
