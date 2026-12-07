package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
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
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ButtonNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.MarbleNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side workshop where players build a marble run themselves in up to three rounds. Fewer
 * rounds skip the easy ones.
 *
 * <p>The workshop opens once a game flag is set, e.g. after the toys are back in place. Finishing
 * the last round raises {@link #FINISHED}, e.g. to stamp a station.
 */
public final class WorkshopPrefab extends Prefab {

  static final String TYPE = "workshop";
  private static final String DISPLAY_NAME = "Werkstatt";
  private static final String STATE_DONE = "done";
  private static final int MAX_ROUNDS = 3;
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final InstanceState<boolean[]> DONE_STATE = new InstanceState<>();

  /** Position of the workshop. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the workshop. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.TableLong);

  /** Game flag that opens the workshop; empty opens it right away. */
  public static final PrefabProperty<String> REQUIRED_FLAG = KitaPrefabs.requiredFlag();

  /** Number of rounds; fewer rounds start with a harder one. */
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
      List.of(POSITION, DECO, ROUNDS, REQUIRED_FLAG, LOCKED_TEXT, DONE_TEXT);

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
    return "Eine Murmelbahn-Werkstatt mit bis zu drei Runden: Rinnen drehen, bis die Murmel"
        + " durchrollt. Sie öffnet, sobald ein Flag gesetzt ist.";
  }

  @Override
  public List<String> aliases() {
    return List.of("workshop", "werkstatt", "murmelbahn", "minigame");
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
    List<CanvasNode> nodes = marble(round, value(instance, ROUNDS));
    UIComponent ui = KitaCanvases.open(KitaCanvases.MARBLE, nodes, who);
    ui.registerCallback(
        KitaCanvasNodes.EVENT_DONE,
        payload -> {
          UIUtils.closeDialog(ui, true);
          if (round < MAX_ROUNDS) {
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
   * Returns the progress before the task of a round, e.g. "Bahn 2 von 3: ".
   *
   * @param word name of a round
   * @param round round, counted from 1
   * @param rounds number of rounds played
   * @return the progress, empty for a single round
   */
  static String progress(String word, int round, int rounds) {
    if (rounds == 1) return "";
    return word + " " + (round - firstRound(rounds) + 1) + " von " + rounds + ": ";
  }

  private static List<CanvasNode> marble(int round, int rounds) {
    // Paths of the three runs; the marble enters on the left of the start row.
    String[] paths = {"RRDDR", "RRDDRRDDR", "RRDDRRRUURR"};
    int[][] grids = {{5, 3, 0}, {7, 5, 0}, {8, 5, 2}};
    String[] names = {"Erste Kurve", "Um den Schneehaufen", "Bergauf zum Stern"};
    int[] grid = grids[round - 1];
    float width = grid[0] * 76f;
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM,
            progress("Bahn", round, rounds)
                + names[round - 1]
                + ". Klick eine Rinne, um sie zu drehen.",
            "Ausprobieren, rollen lassen, wieder ändern."));
    nodes.add(
        MarbleNode.of(paths[round - 1], grid[0], grid[1], grid[2], 2412L * round)
            .position((KitaCanvasNodes.BOARD_WIDTH - width) / 2f + 45f, 100f));
    // Left of the grid, where the marble waits at the entry.
    nodes.add(ButtonNode.of("Murmel loslassen").size(118f, 70f).position(14f, 250f));
    return nodes;
  }
}
