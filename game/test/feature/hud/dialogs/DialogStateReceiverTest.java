package feature.hud.dialogs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.scenes.scene2d.Group;
import engine.network.codec.Attributes;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for {@link DialogStateReceiver}. */
public class DialogStateReceiverTest {

  /** A receiver inside another one, like the canvas of a sorting board, gets the state as well. */
  @Test
  public void receiverInsideAReceiverIsFound() {
    Group dialog = new Group();
    Part board = new Part();
    Part canvas = new Part();
    board.addActor(new Group());
    board.addActor(canvas);
    dialog.addActor(board);

    assertEquals(List.of(board, canvas), DialogStateReceiver.receivers(dialog).toList());
  }

  private static final class Part extends Group implements DialogStateReceiver {
    @Override
    public void applyState(Attributes values, boolean full) {}
  }
}
