package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.GO;
import static rooms.christmaskita.canvas.KitaArt.GOLD;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import engine.input.ActionId;
import engine.input.GameInput;
import engine.input.InputDevice;
import engine.input.UiActions;
import feature.canvas.CanvasNode;
import feature.hud.dialogs.DialogInput;
import feature.interaction.phone.Dialer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import rooms.christmaskita.canvas.KitaCanvasNodes.BoxNode;
import rooms.christmaskita.canvas.KitaCanvasNodes.CardNode;
import rooms.christmaskita.canvas.KitaCanvasNodes.PaperNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ButtonNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.LineNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PageNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PieceNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.SlotNode;

/**
 * Plays the minigames of a Kita canvas with the keyboard: the arrow keys move a golden frame to the
 * nearest card, scrap of paper, piece, rhyme line, marble run or button in their direction, {@link
 * UiActions#PRESS} turns the card, pushes the paper off the box, presses the button, or picks up
 * the piece or line. On the marble run the frame walks tile by tile and the press clicks the tile.
 * The number keys hit the hills of Hau den Fridolin. With a piece or line in hand the frame moves
 * over the slots or pages and the press lays it there; pressing on the held piece itself puts it
 * back where it started. The mouse keeps working, and the pad keeps its cursor, like the cable
 * puzzle.
 *
 * <p>Every Kita canvas gets this node, see {@link KitaCanvases}; a canvas without such nodes leaves
 * the keys to the dialog.
 */
public final class KitaKeysNode extends CanvasNode {

  // Id of the node on every Kita canvas.
  static final String ID = "keys";

  static final String TYPE = "kita.keys";

  // The dialog that sends the keys; a new opening brings a new dialog.
  private Actor dialog;
  private CanvasNode focus;
  private CanvasNode held;

  KitaKeysNode(String id) {
    super(id, KitaCanvasNodes.BOARD_WIDTH, KitaCanvasNodes.BOARD_HEIGHT);
    setTouchable(Touchable.disabled);
  }

  /**
   * Creates the node.
   *
   * @return the node, above every other node
   */
  static KitaKeysNode of() {
    KitaKeysNode keys = KitaCanvasNodes.fixed(new KitaKeysNode(ID));
    keys.z(1000);
    return keys;
  }

  @Override
  public String typeId() {
    return TYPE;
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    if (getStage() == null) return;
    // Dialogs lie directly on the stage and receive the keys there, see DialogInput.
    Actor top = this;
    while (top.getParent() != null && top.getParent() != getStage().getRoot()) {
      top = top.getParent();
    }
    if (top == dialog) return;
    dialog = top;
    dialog.addListener(event ->
        event instanceof DialogInput.UiActionEvent action
            && GameInput.device() != InputDevice.PAD
            && key(action.action()));
  }

  private boolean key(ActionId action) {
    int number = Dialer.DIGITS.indexOf(action);
    if (number > 0) {
      List<WhackNode> gardens = KitaCanvasNodes.all(this, WhackNode.class);
      gardens.forEach(garden -> garden.hit(WhackNode.hillOf(number)));
      return !gardens.isEmpty();
    }
    List<CanvasNode> targets = targets();
    if (targets.isEmpty()) return false;
    if (action.equals(UiActions.PRESS)) {
      if (focus == null || !targets.contains(focus)) {
        focus = targets.getFirst();
      } else {
        press();
        targets = targets();
        if (!targets.contains(focus)) focus = nearest(targets);
      }
      return true;
    }
    float dx = 0f;
    float dy = 0f;
    if (action.equals(UiActions.NAV_LEFT)) dx = -1f;
    else if (action.equals(UiActions.NAV_RIGHT)) dx = 1f;
    else if (action.equals(UiActions.NAV_UP)) dy = 1f;
    else if (action.equals(UiActions.NAV_DOWN)) dy = -1f;
    else return false;
    // On the marble run the frame walks over the tiles and leaves the grid at its edge.
    if (focus instanceof MarbleNode marble && marble.moveCursor((int) dx, (int) dy)) return true;
    focus = focus == null || !targets.contains(focus) ? targets.getFirst() : step(targets, dx, dy);
    return true;
  }

  private void press() {
    if (held != null) {
      CanvasNode piece = held;
      held = null;
      if (focus == piece) {
        if (piece instanceof PieceNode box) box.home();
        return;
      }
      // Taking a piece out of its slot frees the slot, as dragging does.
      piece.onMove(0f, 0f);
      piece.position(
          focus.centerX() - piece.getWidth() / 2f, focus.centerY() - piece.getHeight() / 2f);
      piece.onDrop(piece.centerX(), piece.centerY());
      focus = piece;
      return;
    }
    switch (focus) {
      case CardNode card -> card.onClick(0f, 0f, 0);
      case ButtonNode button -> button.onClick(0f, 0f, 0);
      case MarbleNode marble -> marble.pressCursor();
      case PaperNode paper -> pushAside(paper);
      default -> {
        held = focus;
        focus = nearest(targets());
      }
    }
  }

  // Lays the scrap left of the box, where it no longer covers it.
  private void pushAside(PaperNode paper) {
    box()
        .ifPresent(box -> {
          paper.position(box.x() - paper.getWidth() - 12f, paper.y());
          paper.onDrop(paper.centerX(), paper.centerY());
        });
  }

  private Optional<BoxNode> box() {
    return KitaCanvasNodes.all(this, BoxNode.class).stream().findFirst();
  }

  // What the frame can mark: with a piece in hand the places to lay it and the piece itself,
  // otherwise everything that takes a press.
  private List<CanvasNode> targets() {
    List<CanvasNode> targets = new ArrayList<>();
    if (canvas() == null) return targets;
    if (held != null) {
      // The held piece comes first, so it wins a tie with the slot it lies in.
      targets.add(held);
      if (held instanceof PieceNode) targets.addAll(KitaCanvasNodes.all(this, SlotNode.class));
      if (held instanceof LineNode) targets.addAll(KitaCanvasNodes.all(this, PageNode.class));
      return targets;
    }
    Rectangle covered = box().map(BoxNode::bounds).orElse(null);
    for (CanvasNode node : canvas().nodes()) {
      boolean target =
          switch (node) {
            case CardNode card -> !card.shown();
            case PaperNode paper -> covered != null && paper.bounds().overlaps(covered);
            case PieceNode piece -> piece.movable();
            case LineNode line -> line.movable();
            case ButtonNode button -> button.shown();
            case MarbleNode marble -> marble.playable();
            default -> false;
          };
      if (target) targets.add(node);
    }
    // Reading order: rows from the top, then from the left.
    targets.sort(
        Comparator.comparingDouble((CanvasNode node) -> -Math.round(node.centerY() / 40f))
            .thenComparingDouble(CanvasNode::centerX));
    return targets;
  }

  // The target nearest to the frame, or to the held piece.
  private CanvasNode nearest(List<CanvasNode> targets) {
    if (targets.isEmpty()) return null;
    CanvasNode from = held != null ? held : focus;
    if (from == null || targets.size() == 1) return targets.getFirst();
    return targets.stream()
        .filter(node -> node != from)
        .min(
            Comparator.comparingDouble(node ->
                Math.hypot(node.centerX() - from.centerX(), node.centerY() - from.centerY())))
        .orElseThrow();
  }

  // The nearest target in a direction; the frame stays where nothing lies that way.
  private CanvasNode step(List<CanvasNode> targets, float dx, float dy) {
    return targets.stream()
        .filter(node -> node != focus)
        .filter(node ->
            (node.centerX() - focus.centerX()) * dx + (node.centerY() - focus.centerY()) * dy > 1f)
        .min(Comparator.comparingDouble(node -> distance(focus, node, dx, dy)))
        .orElse(focus);
  }

  // Distance between the centers; sideways offsets count double, so the frame keeps its line.
  private static double distance(CanvasNode from, CanvasNode to, float dx, float dy) {
    float x = to.centerX() - from.centerX();
    float y = to.centerY() - from.centerY();
    float along = x * dx + y * dy;
    float across = x * dy - y * dx;
    return Math.hypot(along, 2f * across);
  }

  @Override
  protected void buildContent() {
    // The frame shows no text.
  }

  @Override
  protected void drawBackground(Batch batch, float alpha) {
    if (held != null) frame(batch, alpha, held.bounds(), GO);
    if (focus == null || focus.canvas() == null) return;
    Rectangle marked = focus instanceof MarbleNode marble ? marble.cursor() : focus.bounds();
    frame(batch, alpha, marked, GOLD);
  }

  private static void frame(Batch batch, float alpha, Rectangle area, Color color) {
    KitaArt.outline(
        batch, color, alpha, area.x - 5f, area.y - 5f, area.width + 10f, area.height + 10f, 4f);
  }
}
