package rooms.morphco.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import engine.Game;
import engine.network.codec.Attributes;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasSharing;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogStateReceiver;
import feature.hud.dialogs.HeadlessDialogGroup;
import feature.interaction.sorting.SortBoard;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import rooms.morphco.puzzles.CircumfixPuzzle;
import rooms.morphco.util.MorphCoText;

/**
 * The circumfix assembly station: a left bowl, a right bowl and a larger bowl in the middle, on a
 * workbench.
 *
 * <p>All players at the station work on the same bowls. The tray shows the circumfix parts that the
 * connected players carry, as the server names them in the shared state of the station together
 * with the circumfixes assembled so far. Assembling sends {@code LEFT|RIGHT} to the server, which
 * removes the parts from the inventories. The station stays open: a fitting pair leaves the tray
 * and the circumfix appears in the middle bowl, for everyone. Task and controls are in the help
 * popup, so the tray and the middle bowl carry no labels and the middle bowl has no name plate.
 */
final class StationUI extends MorphCoConsoleUI implements DialogStateReceiver {

  private static final String LEFT = "left";
  private static final String RIGHT = "right";
  private static final float SIDE_HEIGHT = MorphCoSortBoard.HEADER + 140;
  private static final float MIDDLE_HEIGHT = MorphCoSortBoard.HEADER + 210;

  private final SortBoard board =
      new MorphCoSortBoard(area(), MorphCoSortBoard.Look.BOWL, this::changed);
  private final PanelNode tray = area().addNode(new PanelNode("tray", PanelNode.Look.BELT, 10));
  private final PanelNode bench = area().addNode(new PanelNode("bench", PanelNode.Look.BENCH, 0));
  // Home slot per part on the tray, in the order of the tray.
  private Map<String, SortBoard.Slot> slots = new LinkedHashMap<>();
  private final SortBoard.Bin left;
  private final SortBoard.Bin right;
  private final MiddleBowl middle = area().addNode(new MiddleBowl());
  private List<CircumfixPuzzle.Circumfix> assembled = List.of();

  private StationUI(DialogContext context) {
    super(
        context,
        MorphCoText.text("ui.station.title"),
        "",
        MorphCoText.text("ui.station.instruction") + "\n\n" + MorphCoText.text("ui.station.help"),
        CanvasSharing.PROPS);
    bench.z(-1);
    left = board.addBin(LEFT, MorphCoText.text("ui.station.left"), 1, SIDE_HEIGHT);
    right = board.addBin(RIGHT, MorphCoText.text("ui.station.right"), 1, SIDE_HEIGHT);
    middle.refresh();

    button("ui.station.assemble", true, this::assemble);
  }

  /**
   * Builds the dialog or a headless placeholder on the server.
   *
   * @param context dialog context
   * @return dialog group
   */
  static Group build(DialogContext context) {
    if (Game.isHeadless()) return new HeadlessDialogGroup();
    return new StationUI(context);
  }

  @Override
  protected float arrange(float width, float height) {
    float top = -MorphCoSortBoard.belt(tray, List.copyOf(slots.values()), 0, width) - 24;
    // The bowls stand side by side on the bench, the one in the middle is larger.
    float side = Math.min(280, width * .24f);
    float large = Math.min(440, width * .36f);
    float gap = (width - 2 * side - large) / 4;
    float benchHeight = MIDDLE_HEIGHT + 40;
    float floor = top - MIDDLE_HEIGHT - 16;
    left.size(side, SIDE_HEIGHT).position(gap, floor);
    middle.size(large, MIDDLE_HEIGHT).position(2 * gap + side, floor);
    right.size(side, SIDE_HEIGHT).position(3 * gap + side + large, floor);
    bench.size(width, benchHeight).position(0, top - benchHeight);
    board.arrange();
    return -top + benchHeight;
  }

  private static Optional<String> inBowl(Map<String, String> placement, String bowl) {
    return placement.entrySet().stream()
        .filter(entry -> entry.getValue().equals(bowl))
        .map(Map.Entry::getKey)
        .findFirst();
  }

  @Override
  public void applyState(Attributes values, boolean full) {
    Optional<List<String>> carried = values.find(MorphCoDialogs.FRAGMENTS);
    Optional<List<String>> done = values.find(MorphCoDialogs.ASSEMBLED);
    // The server names both together.
    if (carried.isEmpty() || done.isEmpty()) return;
    List<CircumfixPuzzle.Circumfix> before = assembled;
    assembled =
        Arrays.stream(CircumfixPuzzle.Circumfix.values())
            .filter(circumfix -> done.get().contains(circumfix.name()))
            .toList();
    tray(carried.get());
    middle.refresh();
    changed();
    // An opening station shows what is done without announcing it.
    if (full) return;
    for (CircumfixPuzzle.Circumfix circumfix : assembled) {
      if (before.contains(circumfix)) continue;
      String text =
          MorphCoText.text("world.a12.station-assembled", circumfix.label(), circumfix.example());
      if (assembled.size() == CircumfixPuzzle.Circumfix.values().length) {
        text += " " + MorphCoText.text("world.a12.station-complete");
      }
      feedback(text, true);
    }
  }

  // Puts the carried parts on the tray. A part is named by its fragment, its number among equal
  // fragments and the number of circumfixes assembled so far: every assembly renews the names, so
  // what the players shared about a part that went into a circumfix never meets a later part.
  private void tray(List<String> carried) {
    Map<String, SortBoard.Slot> next = new LinkedHashMap<>();
    Map<CircumfixPuzzle.Fragment, Integer> seen = new HashMap<>();
    for (String name : carried) {
      Optional<CircumfixPuzzle.Fragment> fragment = CircumfixPuzzle.Fragment.parse(name);
      if (fragment.isEmpty()) continue;
      int number = seen.merge(fragment.get(), 1, Integer::sum);
      String id = fragment.get().name() + "#" + number + "@" + assembled.size();
      SortBoard.Slot slot = slots.get(id);
      next.put(id, slot != null ? slot : board.addItem(id, fragment.get().label(), 21));
    }
    slots.keySet().stream().filter(id -> !next.containsKey(id)).forEach(board::removeItems);
    slots = next;
  }

  private static CircumfixPuzzle.Fragment fragment(String item) {
    return CircumfixPuzzle.Fragment.valueOf(item.split("#")[0]);
  }

  private void assemble() {
    Map<String, String> placement = board.placement();
    Optional<String> leftItem = inBowl(placement, LEFT);
    Optional<String> rightItem = inBowl(placement, RIGHT);
    if (leftItem.isEmpty() || rightItem.isEmpty()) {
      feedback(MorphCoText.text("world.a12.station-missing"), false);
      return;
    }
    CircumfixPuzzle.Fragment leftPart = fragment(leftItem.get());
    CircumfixPuzzle.Fragment rightPart = fragment(rightItem.get());
    submit(leftPart.name() + "|" + rightPart.name());
    // A fitting pair comes back from the server as shared state, for everyone at the station.
    if (CircumfixPuzzle.combine(leftPart, rightPart).isEmpty()) {
      feedback(MorphCoText.text("world.a12.station-wrong"), false);
    }
  }

  /** The larger bowl in the middle; the assembled circumfixes lie in its hollow. */
  private final class MiddleBowl extends CanvasNode {
    private final Table pieces = new Table();

    private MiddleBowl() {
      super("middle", 300, MIDDLE_HEIGHT);
      movable(false);
      deletable(false);
      selectable(false);
      setTouchable(Touchable.disabled);
    }

    void refresh() {
      pieces.clearChildren();
      pieces.defaults().padBottom(6);
      if (assembled.isEmpty()) {
        Label empty = MorphCoUI.label(MorphCoText.text("ui.station.empty"), 18, MorphCoUI.TEXT);
        empty.setWrap(false);
        pieces.add(empty).row();
      }
      for (CircumfixPuzzle.Circumfix circumfix : assembled) {
        pieces.add(MorphCoUI.tag(circumfix.label() + " (" + circumfix.example() + ")")).row();
      }
      invalidateLayout();
    }

    @Override
    protected void buildContent() {
      addActor(pieces);
    }

    @Override
    protected void layoutContent() {
      float bowl = height() - MorphCoSortBoard.HEADER;
      Vector2 hollow = MorphCoUI.hollow(0, 0, width(), bowl);
      pieces.pack();
      pieces.setPosition(hollow.x - pieces.getWidth() / 2, hollow.y - pieces.getHeight() / 2 + 3);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      MorphCoUI.bowl(batch, alpha, x(), y(), width(), height() - MorphCoSortBoard.HEADER, null);
    }
  }
}
