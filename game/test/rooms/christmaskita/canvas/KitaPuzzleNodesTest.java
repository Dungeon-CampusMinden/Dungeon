package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import feature.canvas.CanvasArea;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import rooms.christmaskita.canvas.KitaPuzzleNodes.LineNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PageNode;

/** Tests the rules of Fridolin's rhyme book. */
class KitaPuzzleNodesTest {

  /**
   * Every line fits on every page, a full book of wrong rhymes stays open, and lines taken out
   * again make room for the right ones. Only the right book fixes its lines.
   */
  @Test
  void wrongBookStaysOpenUntilLinesAreSwapped() {
    CanvasArea area =
        new CanvasArea(
            KitaCanvases.RHYME_BOOK.id(), 1200, 800, KitaCanvases.RHYME_BOOK.layout().options());
    List<PageNode> pages = new ArrayList<>();
    for (int index = 0; index < 4; index++) {
      PageNode page = area.addNode(PageNode.of(index, false));
      page.size(260f, 150f).position(index * 300f, 0f);
      pages.add(page);
    }
    // Lines 0..7 belong to rhymes 1,1,2,2,3,3,4,4.
    List<LineNode> lines = new ArrayList<>();
    for (int index = 0; index < 8; index++) {
      LineNode line = area.addNode(LineNode.of(index, index / 2 + 1, "line " + index));
      line.size(240f, 48f).position(index * 130f, 600f);
      lines.add(line);
    }

    // Wrong: page 0 gets rhymes 1 and 2, page 1 gets 1 and 2, the rest is right.
    lay(lines.get(0), pages.get(0));
    lay(lines.get(2), pages.get(0));
    lay(lines.get(1), pages.get(1));
    lay(lines.get(3), pages.get(1));
    for (int index = 4; index < 8; index++) lay(lines.get(index), pages.get(index / 2));
    assertTrue(lines.stream().allMatch(LineNode::movable), "a wrong book is not done");

    // Swap lines 1 and 2 through the free places they leave behind.
    lines.get(2).onMove(0f, 300f);
    lines.get(1).onMove(0f, 300f);
    lay(lines.get(1), pages.get(0));
    lay(lines.get(2), pages.get(1));
    assertTrue(lines.stream().noneMatch(LineNode::movable), "the right book is done");
  }

  private static void lay(LineNode line, PageNode page) {
    line.position(page.x() + 10f, page.y() + 10f);
    line.onDrop(0f, 0f);
  }
}
