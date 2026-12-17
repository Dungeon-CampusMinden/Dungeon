package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.canvas.CanvasDefinition;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ButtonNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PieceNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.SledNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.SlotNode;
import rooms.christmaskita.canvas.MarbleNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side workshop where players play a form of play themselves: a marble run (functional play)
 * in up to two rounds, a single round skipping the easy one, or a cardboard bridge (constructive
 * play) built freely in one go. The second marble run is larger and has a fuse.
 *
 * <p>The workshop opens once a game flag is set, e.g. after the toys are back in place. Finishing
 * the last round raises {@link #FINISHED}, e.g. to stamp a station.
 *
 * <p>As in the other Kita minigames, the client checks the run and the bridge test on its board and
 * only reports the outcome through {@link KitaCanvasNodes#EVENT_DONE}; the server trusts it.
 */
public final class WorkshopPrefab extends Prefab {

  static final String TYPE = "workshop";
  private static final String DISPLAY_NAME = "Werkstatt";
  static final String MARBLE = "Murmelbahn";
  static final String BRIDGE = "Kartonbrücke";
  private static final String STATE_DONE = "done";
  private static final int MAX_ROUNDS = 2;
  private static final int BRIDGE_LOAD = 3;
  private static final float FUSE_SECONDS = 75f;
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final InstanceState<boolean[]> DONE_STATE = new InstanceState<>();

  /** Position of the workshop. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the workshop. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.TableLong);

  /** Which workshop it is. */
  public static final PrefabProperty<String> MODE =
      PrefabProperty.selection("mode", "Werkstatt", MARBLE, List.of(MARBLE, BRIDGE));

  /** Game flag that opens the workshop; empty opens it right away. */
  public static final PrefabProperty<String> REQUIRED_FLAG = KitaPrefabs.requiredFlag();

  /** Number of marble runs; fewer rounds start with a harder one. The bridge has one build. */
  public static final PrefabProperty<Integer> ROUNDS =
      PrefabProperty.integer("rounds", "Runden", MAX_ROUNDS, 1, MAX_ROUNDS);

  /** Text while the workshop is closed. */
  public static final PrefabProperty<String> LOCKED_TEXT =
      KitaPrefabs.lockedText("Hier fehlt noch etwas.");

  /** Text after the last round. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string(
          "done-text", "Text nach der letzten Runde", "Geschafft!", v -> !v.isBlank());

  /** Raised when a player finished the last round. */
  public static final PrefabEvent<Entity> FINISHED = PrefabEvent.withPlayer("finished", "Fertig");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, MODE, ROUNDS, REQUIRED_FLAG, LOCKED_TEXT, DONE_TEXT);

  /** Creates the workshop definition. */
  public WorkshopPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored workshop.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public WorkshopPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Eine Werkstatt: Murmelbahn mit bis zu zwei Runden (Kacheln tauschen und drehen, die"
        + " zweite mit Zündschnur) oder Kartonbrücke"
        + " (frei aus Kartons bauen und testen). Sie öffnet, sobald ein Flag gesetzt ist.";
  }

  @Override
  public List<String> aliases() {
    return List.of("workshop", "werkstatt", "murmelbahn", "brücke", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(FINISHED);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(FINISHED);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    boolean[] done = DONE_STATE.start(context.level(), instance.name(), new boolean[1]);
    done[0] =
        restoredState(context, instance).map(s -> s.path(STATE_DONE).asBoolean()).orElse(false);
    Entity table = context.createEntity(instance.name());
    DecoFactory.applyProp(table, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    table.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (KitaPrefabs.locked(
                      value(instance, REQUIRED_FLAG), value(instance, LOCKED_TEXT), who)) {
                    return;
                  }
                  if (done[0]) {
                    DialogFactory.showDialogDialog(value(instance, DONE_TEXT), () -> {}, who.id());
                  } else {
                    round(context, instance, done, who, firstRound(value(instance, ROUNDS)));
                  }
                },
                INTERACTION_RADIUS)));
    return List.of(table);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    DONE_STATE.end(context.level(), instance.name());
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return DONE_STATE
        .get(context.level(), instance.name())
        .filter(done -> done[0])
        .map(done -> JsonNodeFactory.instance.objectNode().put(STATE_DONE, true));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private void round(
      PrefabCreationContext context,
      PrefabInstance instance,
      boolean[] done,
      Entity who,
      int round) {
    boolean marble = value(instance, MODE).equals(MARBLE);
    int rounds = value(instance, ROUNDS);
    CanvasDefinition canvas = marble ? KitaCanvases.MARBLE : KitaCanvases.BRIDGE;
    List<CanvasNode> nodes = marble ? marble(round, rounds) : bridge();
    UIComponent ui = KitaCanvases.open(canvas, nodes, who);
    ui.registerCallback(
        KitaCanvasNodes.EVENT_DONE,
        payload -> {
          UIUtils.closeDialog(ui, true);
          if (marble && round < MAX_ROUNDS) {
            round(context, instance, done, who, round + 1);
            return;
          }
          boolean first = !done[0];
          done[0] = true;
          DialogFactory.showDialogDialog(
              value(instance, DONE_TEXT),
              () -> {
                if (first) fire(context, instance, FINISHED, who);
              },
              who.id());
        });
  }

  /**
   * Returns the first round played; fewer rounds skip the easy ones.
   *
   * @param rounds number of rounds played
   * @return first round, counted from 1
   */
  static int firstRound(int rounds) {
    return MAX_ROUNDS - rounds + 1;
  }

  /**
   * Returns the title of a round, e.g. "Bahn 2 von 3: Zum Üben".
   *
   * @param round round, counted from 1
   * @param rounds number of rounds played
   * @return transport key of the title, without the progress for a single round
   */
  static String title(int round, int rounds) {
    String run = KitaText.key("workshop.run-" + round);
    if (rounds == 1) return run;
    return KitaText.key("workshop.progress", round - firstRound(rounds) + 1, rounds, run);
  }

  private static List<CanvasNode> marble(int round, int rounds) {
    // The first run is small and has no fuse, to learn swapping and turning; every opening gets
    // a new random board.
    boolean last = round == MAX_ROUNDS;
    int columns = last ? 7 : 5;
    int rows = last ? 5 : 4;
    float width = columns * 76f;
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM,
            KitaText.key("workshop.help", title(round, rounds)),
            KitaText.key(last ? "workshop.fuse-message" : "workshop.message")));
    nodes.add(
        MarbleNode.of(columns, rows, new Random().nextLong(), last ? FUSE_SECONDS : 0f)
            .position((KitaCanvasNodes.BOARD_WIDTH - width) / 2f + 45f, 100f));
    // Left of the grid, where the marble waits at the entry.
    nodes.add(ButtonNode.of(KitaText.key("workshop.release")).size(118f, 70f).position(14f, 250f));
    return nodes;
  }

  /**
   * A cardboard box of the bridge.
   *
   * @param length length in cells of the river
   * @param thick whether it is a sturdy box; a thin one only carries the load over one cell
   */
  private record Box(int length, boolean thick) {}

  // One free build: no gaps given, any boxes that hold make a bridge, so many builds are right.
  private static List<CanvasNode> bridge() {
    int cells = 7;
    float unit = 70f;
    List<Box> boxes =
        List.of(
            new Box(3, false),
            new Box(2, true),
            new Box(1, false),
            new Box(3, true),
            new Box(2, false),
            new Box(1, true),
            new Box(2, false),
            new Box(1, false));
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.SNOWFIELD,
            KitaText.key("workshop.bridge-help"),
            KitaText.key("workshop.bridge-message")));
    float x = (KitaCanvasNodes.BOARD_WIDTH - cells * unit) / 2f;
    for (int i = 0; i < cells; i++) {
      nodes.add(SlotNode.cell(i, unit, 66f, true).position(x + i * unit, 330f));
    }
    // The load waits on the left bank and crosses a bridge that holds.
    SledNode sled = SledNode.of();
    nodes.add(sled.position(x - sled.getWidth() - 10f, 340f));
    float px = 40f;
    float py = 220f;
    for (int i = 0; i < boxes.size(); i++) {
      Box box = boxes.get(i);
      float width = box.length() * unit - 10f;
      if (px + width > KitaCanvasNodes.BOARD_WIDTH - 40f) {
        px = 40f;
        py -= 80f;
      }
      // Sturdy boxes are darker and higher; the test shows which ones carry.
      float height = box.thick() ? 56f : 34f;
      int strength = box.thick() || box.length() == 1 ? BRIDGE_LOAD : BRIDGE_LOAD - 2;
      nodes.add(
          PieceNode.carton(i, box.thick(), width, height)
              .box(box.length(), strength)
              .position(px, py + (56f - height) / 2f));
      px += width + 16f;
    }
    nodes.add(
        ButtonNode.of(ButtonNode.MODE_BRIDGE, KitaText.key("workshop.test"), BRIDGE_LOAD)
            .position(600f, 420f));
    return nodes;
  }
}
