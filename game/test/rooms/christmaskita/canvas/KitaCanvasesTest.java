package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.graphics.Color;
import engine.network.codec.Attributes;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasDialog;
import feature.canvas.CanvasLayout;
import feature.canvas.CanvasNode;
import feature.canvas.NodeState;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogType;
import org.junit.jupiter.api.Test;

/** Tests that a minigame canvas shows what its opening brings. */
class KitaCanvasesTest {

  /**
   * The scenes share one canvas id. The server state of that id still holds a node as the scene
   * played before left it; the next scene must show its own node.
   */
  @Test
  void nextOpeningKeepsItsOwnNodes() {
    CanvasLayout layout = KitaCanvases.SCENE.layout();
    CanvasArea area = new CanvasArea(KitaCanvases.SCENE.id(), 100, 100, layout.options());
    area.addNode(new CanvasNode("observation-0")).color(Color.BLUE);
    area.dialog(
        DialogContext.builder()
            .type(DialogType.DefaultTypes.CANVAS)
            .put(CanvasDialog.KEY_LAYOUT, layout)
            .build());

    // The key under which CanvasSync keeps a node in the shared state of a canvas.
    Attributes.Key<NodeState> key = Attributes.Key.of("canvasNode:observation-0", NodeState.class);
    NodeState earlier = new CanvasNode("observation-0").color(Color.RED).toState();
    area.applyState(Attributes.builder().put(key, earlier).build(), true);

    assertEquals(Color.BLUE, area.nodeById("observation-0").orElseThrow().color());
  }
}
