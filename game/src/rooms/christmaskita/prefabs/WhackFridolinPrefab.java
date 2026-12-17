package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasUI;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.prefabs.ActionContext;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.WhackNode;

/**
 * Server-side consequence of a wrong answer: Hau den Fridolin. Fridolin looks out of nine snow
 * hills, and the player hits him a few times with a toy hammer before going on. The minigame can
 * not be closed.
 *
 * <p>Link the events of wrong answers to {@link #START}, e.g. the Wrong Answer event of a play
 * scene, and {@link #DONE} back to what continues, e.g. Ask Again of the same scene. {@link #DONE}
 * is also where other features learn that a player hit Fridolin. Each round of a player needs a hit
 * more than the one before, up to {@link #MAX_HITS}; the rounds count across all instances of the
 * level, since a scene usually plays its prank only once.
 */
public final class WhackFridolinPrefab extends Prefab {

  static final String TYPE = "whack-fridolin";
  private static final String DISPLAY_NAME = "Hau den Fridolin";

  /** Most hits a round can need. */
  public static final int MAX_HITS = 5;

  // Rounds every player played so far in the level, and per instance the players in one right now.
  private static final InstanceState<Map<Integer, Integer>> COUNTS = new InstanceState<>();
  private static final InstanceState<Set<Integer>> RUNNING = new InstanceState<>();

  /** What Fridolin says before the round. */
  public static final PrefabProperty<String> INTRO =
      PrefabProperty.string(
          "intro",
          "Text davor",
          "Falsch geraten! Erwisch mich doch, wenn du kannst!",
          value -> !value.isBlank());

  /** Hits needed the first time. */
  public static final PrefabProperty<Integer> HITS =
      PrefabProperty.integer("hits", "Treffer beim ersten Mal", 3, 1, MAX_HITS);

  /** How many hits every further round of a player needs more. */
  public static final PrefabProperty<Integer> GROWTH =
      PrefabProperty.integer("growth", "Steigerung pro Runde", 1, 0, MAX_HITS);

  /** What Fridolin says after the round. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string(
          "done-text", "Text danach", "Aua, schon gut! Versuch es noch einmal.", v -> !v.isBlank());

  /** Raised when a player hit Fridolin often enough. */
  public static final PrefabEvent<Entity> DONE = PrefabEvent.withPlayer("done", "Erledigt");

  /** Starts a round for the triggering player, or for every player. */
  public static final PrefabAction START =
      PrefabAction.of("start", "Hau den Fridolin starten", WhackFridolinPrefab::start);

  private static final List<PrefabProperty<?>> PROPERTIES = List.of(INTRO, HITS, GROWTH, DONE_TEXT);

  /** Creates the definition. */
  public WhackFridolinPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored instance.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public WhackFridolinPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Fridolins Streich nach einer falschen Antwort: Er schaut aus neun Schneehügeln, und man"
        + " haut ihn ein paar Mal mit dem Spielzeughammer (Maus oder Tasten 1-9). Man kann es nicht"
        + " schließen. 'Erledigt' geht danach weiter, z. B. zu 'Erneut fragen' einer Spielszene.";
  }

  @Override
  public List<String> aliases() {
    return List.of("whack", "hauen", "streich", "strafe", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(START, DONE);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(START);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    if (COUNTS.get(context.level(), TYPE).isEmpty()) {
      COUNTS.start(context.level(), TYPE, new HashMap<>());
    }
    RUNNING.start(context.level(), instance.name(), new HashSet<>());
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    RUNNING.end(context.level(), instance.name());
  }

  /**
   * Returns the hits a round needs.
   *
   * @param first hits the first time
   * @param growth hits every further round needs more
   * @param earlier rounds the player played before
   * @return hits needed, at most {@link #MAX_HITS}
   */
  static int hits(int first, int growth, int earlier) {
    return Math.min(MAX_HITS, first + growth * earlier);
  }

  private static void start(ActionContext context) {
    PrefabInstance instance = context.instance();
    Map<Integer, Integer> counts = COUNTS.get(context.level(), TYPE).orElse(null);
    Set<Integer> running = RUNNING.get(context.level(), instance.name()).orElse(null);
    if (counts == null || running == null) return;
    for (Entity player : context.players()) {
      if (!running.add(player.id())) continue;
      int earlier = counts.merge(player.id(), 1, Integer::sum) - 1;
      int hits = hits(instance.get(HITS), instance.get(GROWTH), earlier);
      DialogFactory.showDialogDialog(
          instance.get(INTRO),
          () -> {
            UIComponent ui = KitaCanvases.open(KitaCanvases.WHACK, nodes(hits), player);
            // The close button of the canvas does nothing: the round has to be finished.
            ui.registerCallback(CanvasUI.EVENT_CLOSE, payload -> {});
            ui.registerCallback(
                KitaCanvasNodes.EVENT_DONE,
                payload -> {
                  if (!running.remove(player.id())) return;
                  UIUtils.closeDialog(ui, true);
                  DialogFactory.showDialogDialog(
                      instance.get(DONE_TEXT),
                      () -> fire(context.creationContext(), instance, DONE, player),
                      player.id());
                });
          },
          player.id());
    }
  }

  private static List<CanvasNode> nodes(int hits) {
    return List.of(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.SNOWFIELD,
            KitaText.key("whack.help"),
            KitaText.key("whack.message", hits)),
        WhackNode.of(hits).position(40f, 80f));
  }
}
