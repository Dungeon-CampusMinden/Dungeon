package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogContextKeys;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.ArtifactInput;
import feature.prefabs.ArtifactSlot;
import feature.prefabs.ArtifactType;
import feature.prefabs.ItemArtifact;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side memory game: a decoration that opens a canvas with face-down picture pairs.
 *
 * <p>Finding all pairs raises {@link #SOLVED} and, the first time, gives the prize, an item held
 * from another prefab.
 */
public final class MemoryPrefab extends Prefab {

  /** Highest number of pairs. */
  public static final int MAX_PAIRS = KitaCanvases.MAX_CARDS / 2;

  static final String TYPE = "memory";
  private static final String DISPLAY_NAME = "Memory";
  private static final String STATE_SOLVED = "solved";
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final List<String> DEFAULT_IMAGES =
      List.of(
          "rooms/christmasKita/items/toy_top.png",
          "rooms/christmasKita/items/toy_drum.png",
          "rooms/christmasKita/items/toy_teddy.png",
          "rooms/christmasKita/items/toy_rocking_horse.png",
          "rooms/christmasKita/items/toy_blocks.png",
          "rooms/christmasKita/items/dice.png",
          "rooms/christmasKita/items/marbles.png",
          "rooms/christmasKita/items/star.png");
  private static final InstanceState<boolean[]> SOLVED_STATE = new InstanceState<>();
  private static final InstanceState<List<UIComponent>> OPEN = new InstanceState<>();

  /** Position of the game. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the game. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.TableShort);

  /** Number of pairs. */
  public static final PrefabProperty<Integer> PAIRS =
      PrefabProperty.integer("pairs", "Anzahl Paare", 6, 2, MAX_PAIRS);

  /** Picture of every pair. */
  public static final List<PrefabProperty<String>> IMAGES =
      KitaPrefabs.texts(PAIRS, MAX_PAIRS, "image", "Bild", DEFAULT_IMAGES::get);

  /** Text shown when a pair is found, e.g. the kind of play its toy stands for. */
  public static final List<PrefabProperty<String>> INFOS =
      KitaPrefabs.texts(PAIRS, MAX_PAIRS, "info", "Text zum Paar", index -> "");

  /** Text shown once all pairs were found. */
  public static final PrefabProperty<String> SOLVED_TEXT =
      PrefabProperty.string("solved-text", "Text nach dem Lösen", "Gewonnen!", value -> true);

  /** Prize for solving the game, held by the game. */
  public static final ArtifactSlot<ItemArtifact> PRIZE =
      ArtifactSlot.single("prize", "Preis", ArtifactType.ITEM).holding();

  /** Game flag that unlocks the memory, e.g. once the room its prize belongs to is open. */
  public static final PrefabProperty<String> REQUIRED_FLAG = KitaPrefabs.requiredFlag();

  /** Text while the memory is locked. */
  public static final PrefabProperty<String> LOCKED_TEXT =
      KitaPrefabs.lockedText("Die Memory-Schachtel ist noch zugeklebt.");

  /** Raised when a player found all pairs. */
  public static final PrefabEvent<Entity> SOLVED = PrefabEvent.withPlayer("solved", "Gelöst");

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the memory definition. */
  public MemoryPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored memory game.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public MemoryPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Memory-Minigame mit 2 bis 8 Bildpaaren. Wer alle Paare findet, bekommt den Preis,"
        + " einen Gegenstand eines anderen Prefabs. Mit einem Flag bleibt es gesperrt, bis das Flag"
        + " gesetzt ist.";
  }

  @Override
  public List<String> aliases() {
    return List.of("memory", "pairs", "paare", "minigame", "cards");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(PRIZE, SOLVED);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    // Handing out the prize is enough of a purpose.
    return instance.links(PRIZE).isEmpty() ? List.of(SOLVED) : List.of();
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    boolean[] solved = SOLVED_STATE.start(context.level(), instance.name(), new boolean[1]);
    solved[0] =
        restoredState(context, instance)
            .map(saved -> saved.path(STATE_SOLVED).asBoolean())
            .orElse(false);
    List<UIComponent> open = OPEN.start(context.level(), instance.name(), new ArrayList<>());
    ArtifactInput<ItemArtifact> prize = input(context, instance, PRIZE);

    Entity table = context.createEntity(instance.name());
    DecoFactory.applyProp(table, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    table.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (!solved[0]
                      && KitaPrefabs.locked(
                          value(instance, REQUIRED_FLAG), value(instance, LOCKED_TEXT), who)) {
                    return;
                  }
                  UIComponent ui =
                      KitaCanvases.open(KitaCanvases.MEMORY, nodes(instance, solved[0]), who);
                  open.add(ui);
                  ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> open.remove(ui));
                  ui.registerCallback(
                      KitaCanvasNodes.EVENT_MEMORY_SOLVED,
                      payload -> {
                        if (!solved[0]) {
                          solved[0] = true;
                          prize
                              .value()
                              .flatMap(ItemArtifact::create)
                              .ifPresent(item -> KitaPrefabs.give(who, item));
                        }
                        fire(context, instance, SOLVED, who);
                      });
                },
                INTERACTION_RADIUS)));
    return List.of(table);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    SOLVED_STATE.end(context.level(), instance.name());
    OPEN.end(context.level(), instance.name()).ifPresent(KitaPrefabs::closeAll);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return SOLVED_STATE
        .get(context.level(), instance.name())
        .filter(solved -> solved[0])
        .map(solved -> JsonNodeFactory.instance.objectNode().put(STATE_SOLVED, true));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private List<CanvasNode> nodes(PrefabInstance instance, boolean solved) {
    int pairs = value(instance, PAIRS);
    List<Integer> deck = new ArrayList<>();
    for (int pair = 0; pair < pairs; pair++) {
      deck.add(pair);
      deck.add(pair);
    }
    Collections.shuffle(deck, new Random());
    int columns = deck.size() <= 12 ? 4 : 6;
    float left = (KitaCanvasNodes.BOARD_WIDTH - columns * 104f + 16f) / 2f;

    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.MEMORY,
            KitaText.key("memory.help"),
            solved ? value(instance, SOLVED_TEXT) : KitaText.key("memory.message")));
    for (int index = 0; index < deck.size(); index++) {
      int pair = deck.get(index);
      nodes.add(
          KitaCanvasNodes.CardNode.of(
                  index,
                  pair,
                  value(instance, IMAGES.get(pair)),
                  value(instance, INFOS.get(pair)),
                  solved)
              // Low on the board: the note of the prize appears above the top row.
              .position(left + (index % columns) * 104f, 300f - (index / columns) * 104f));
    }
    return nodes;
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties = new ArrayList<>(List.of(POSITION, DECO, PAIRS));
    properties.addAll(IMAGES);
    properties.addAll(INFOS);
    properties.add(SOLVED_TEXT);
    properties.add(REQUIRED_FLAG);
    properties.add(LOCKED_TEXT);
    return List.copyOf(properties);
  }
}
