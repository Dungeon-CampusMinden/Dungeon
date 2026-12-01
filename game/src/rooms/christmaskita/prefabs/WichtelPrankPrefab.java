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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;

/**
 * Server-side consequence of a wrong answer: Fridolin plays a prank, a short minigame the player
 * has to finish before going on. The minigame can not be closed.
 *
 * <p>Link the events of wrong answers to {@link #START}, e.g. the Wrong Answer event of a play
 * scene, and {@link #DONE} back to what continues, e.g. Ask Again of the same scene. Each prank of
 * a player is a bit longer than the one before, up to a limit.
 */
public final class WichtelPrankPrefab extends Prefab {

  static final String TYPE = "wichtel-prank";
  private static final String DISPLAY_NAME = "Wichtelstreich";
  private static final String MODE_ALTERNATE = "Abwechselnd";
  private static final String MODE_CHAOS = "Chaos aufräumen";
  private static final String MODE_CATCH = "Wichtel fangen";
  private static final int MAX_CATCHES = 10;

  // Crates of Fridolin's mess: name and the toys that belong in it.
  private static final List<String> CRATE_NAMES =
      List.of("Bücherkiste", "Verkleidekiste", "Bastelkiste");
  private static final List<List<String>> TOYS =
      List.of(
          List.of(
              "items/rpg/item_book_red.png",
              "items/rpg/item_book_blue.png",
              "items/rpg/item_book_teal.png",
              "items/rpg/item_book_purple.png",
              "items/rpg/item_book_brown.png"),
          List.of(
              "items/rpg/armor_helmet_crusty.png",
              "items/rpg/armor_helmet_gold_horns.png",
              "items/rpg/item_pearl_necklace.png",
              "items/rpg/item_ring_gold_gem_red.png",
              "items/rpg/item_feather_peacock.png"),
          List.of(
              "items/rpg/scissors.png",
              "items/rpg/item_paper.png",
              "items/rpg/item_feather.png",
              "items/rpg/item_leaf.png",
              "items/rpg/item_flower_daisy.png"));

  // Pranks every player got so far, and the players who are in one right now.
  private static final InstanceState<Map<Integer, Integer>> COUNTS = new InstanceState<>();
  private static final InstanceState<Set<Integer>> RUNNING = new InstanceState<>();

  /** Which minigame the prank is. */
  public static final PrefabProperty<String> MODE =
      PrefabProperty.selection(
          "mode", "Streich", MODE_ALTERNATE, List.of(MODE_ALTERNATE, MODE_CHAOS, MODE_CATCH));

  /** What Fridolin says before he tips over the crates. */
  public static final PrefabProperty<String> CHAOS_TEXT =
      PrefabProperty.string(
          "chaos-text",
          "Text vor dem Chaos",
          "Falsch geraten! Zur Strafe kippe ich die Spielkisten aus. Räum erst mal auf!",
          value -> !value.isBlank());

  /** What Fridolin says before he runs off. */
  public static final PrefabProperty<String> CATCH_TEXT =
      PrefabProperty.string(
          "catch-text",
          "Text vor dem Fangen",
          "Daneben! Die richtige Antwort hab ich mir geschnappt. Fang mich doch!",
          value -> !value.isBlank());

  /** Toys in the first mess. */
  public static final PrefabProperty<Integer> TOY_COUNT =
      PrefabProperty.integer("toys", "Spielsachen beim ersten Mal", 6, 3, KitaCanvases.MAX_TOYS);

  /** Catches needed the first time. */
  public static final PrefabProperty<Integer> CATCH_COUNT =
      PrefabProperty.integer("catches", "Treffer beim ersten Mal", 3, 1, MAX_CATCHES);

  /** How much longer every further prank of a player gets. */
  public static final PrefabProperty<Integer> GROWTH =
      PrefabProperty.integer("growth", "Steigerung pro Streich", 1, 0, 5);

  /** What Fridolin says after the prank. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string(
          "done-text",
          "Text danach",
          "Na gut, na gut. Versuch es noch einmal!",
          value -> !value.isBlank());

  /** Raised when a player finished the prank. */
  public static final PrefabEvent<Entity> DONE = PrefabEvent.withPlayer("done", "Erledigt");

  /** Starts a prank for the triggering player, or for every player. */
  public static final PrefabAction START =
      PrefabAction.of("start", "Streich spielen", WichtelPrankPrefab::start);

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(MODE, CHAOS_TEXT, CATCH_TEXT, TOY_COUNT, CATCH_COUNT, GROWTH, DONE_TEXT);

  /** Creates the prank definition. */
  public WichtelPrankPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored prank.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public WichtelPrankPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Fridolins Streich nach einer falschen Antwort: ein kurzes Minigame (Aufräumen oder"
        + " Wichtel fangen), das man nicht schließen kann. 'Erledigt' geht danach weiter, z. B. zu"
        + " 'Erneut fragen' einer Spielszene.";
  }

  @Override
  public List<String> aliases() {
    return List.of("prank", "streich", "strafe", "penalty", "minigame");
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
    COUNTS.start(context.level(), instance.name(), new HashMap<>());
    RUNNING.start(context.level(), instance.name(), new HashSet<>());
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    COUNTS.end(context.level(), instance.name());
    RUNNING.end(context.level(), instance.name());
  }

  private static void start(ActionContext context) {
    PrefabInstance instance = context.instance();
    Map<Integer, Integer> counts = COUNTS.get(context.level(), instance.name()).orElse(null);
    Set<Integer> running = RUNNING.get(context.level(), instance.name()).orElse(null);
    if (counts == null || running == null) return;
    for (Entity player : context.players()) {
      if (!running.add(player.id())) continue;
      int earlier = counts.merge(player.id(), 1, Integer::sum) - 1;
      boolean chaos =
          switch (instance.get(MODE)) {
            case MODE_CHAOS -> true;
            case MODE_CATCH -> false;
            default -> earlier % 2 == 0;
          };
      int extra = earlier * instance.get(GROWTH);
      String intro = instance.get(chaos ? CHAOS_TEXT : CATCH_TEXT);
      DialogFactory.showDialogDialog(
          intro,
          () -> {
            List<CanvasNode> nodes =
                chaos
                    ? chaosNodes(Math.min(KitaCanvases.MAX_TOYS, instance.get(TOY_COUNT) + extra))
                    : catchNodes(Math.min(MAX_CATCHES, instance.get(CATCH_COUNT) + extra));
            UIComponent ui =
                KitaCanvases.open(
                    chaos ? KitaCanvases.PRANK_CHAOS : KitaCanvases.PRANK_CATCH, nodes, player);
            // The close button of the canvas does nothing: the prank has to be finished.
            ui.registerCallback(CanvasUI.EVENT_CLOSE, payload -> {});
            ui.registerCallback(
                KitaCanvasNodes.EVENT_PRANK_DONE,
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

  private static List<CanvasNode> chaosNodes(int toys) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.CHAOS,
            "Fridolin hat die Spielkisten ausgekippt! Zieh alles in die richtige Kiste.",
            "Bücher, Verkleidung oder Basteln?"));
    int[] perKind = new int[KitaCanvases.CRATES];
    for (int toy = 0; toy < toys; toy++) perKind[toy % KitaCanvases.CRATES]++;
    for (int kind = 0; kind < KitaCanvases.CRATES; kind++) {
      nodes.add(
          KitaCanvasNodes.CrateNode.of(
                  kind, CRATE_NAMES.get(kind), TOYS.get(kind).getFirst(), perKind[kind])
              .position(52f + kind * 265f, 86f));
    }
    // The toys lie scattered over free slots above the crates.
    List<Integer> slots = new ArrayList<>();
    for (int slot = 0; slot < 18; slot++) slots.add(slot);
    Random random = new Random();
    Collections.shuffle(slots, random);
    for (int toy = 0; toy < toys; toy++) {
      int kind = toy % KitaCanvases.CRATES;
      String icon = TOYS.get(kind).get((toy / KitaCanvases.CRATES) % TOYS.get(kind).size());
      int slot = slots.get(toy);
      float x = 64f + (slot % 6) * 118f + random.nextFloat() * 30f;
      float y = 250f + (slot / 6) * 70f + random.nextFloat() * 14f;
      nodes.add(KitaCanvasNodes.ToyNode.of(toy, kind, icon).position(x, y));
    }
    return nodes;
  }

  private static List<CanvasNode> catchNodes(int catches) {
    return List.of(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.SNOWFIELD,
            "Fridolin versteckt sich im Schnee. Klick ihn an, wenn er rausschaut!",
            "Erwisch ihn " + catches + "-mal!"),
        KitaCanvasNodes.FieldNode.of(catches).position(40f, 80f));
  }
}
