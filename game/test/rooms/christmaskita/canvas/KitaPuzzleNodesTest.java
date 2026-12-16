package rooms.christmaskita.canvas;

import static org.junit.jupiter.api.Assertions.assertFalse;

import feature.canvas.CanvasArea;
import org.junit.jupiter.api.Test;
import rooms.christmaskita.canvas.KitaPuzzleNodes.LineNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PageNode;

/** Tests the rules of Fridolin's rhyme book. */
class KitaPuzzleNodesTest {

  /** Dropping a line that already lies on a page again must not fill the page. */
  @Test
  void lineOnPageCountsOnce() {
    CanvasArea area =
        new CanvasArea(
            KitaCanvases.RHYME_BOOK.id(), 800, 600, KitaCanvases.RHYME_BOOK.layout().options());
    PageNode page = area.addNode(PageNode.of(0, false));
    page.size(260f, 150f).position(0f, 0f);
    LineNode first = area.addNode(LineNode.of(0, 1, "a"));
    first.size(240f, 48f).position(10f, 50f);
    LineNode second = area.addNode(LineNode.of(1, 1, "b"));
    second.size(240f, 48f).position(500f, 500f);

    first.onDrop(0f, 0f);
    first.onDrop(0f, 0f);
    second.position(page.x() + 10f, page.y() + 10f);
    second.onDrop(0f, 0f);

    assertFalse(second.movable(), "the rhyming line still fits on the page");
  }
}
