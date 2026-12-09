package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.level.elements.ILevel;
import engine.utils.Point;
import engine.utils.components.draw.state.State;
import engine.utils.components.draw.state.StateMachine;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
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
import feature.utils.EntityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side gift players unwrap in a minigame by dragging the wrapping paper off the box.
 *
 * <p>The content is an item held from another prefab, e.g. a {@link KitaItemPrefab}. The first
 * player who unwraps the gift gets it; afterwards only the open box and the torn paper are left.
 */
public final class GiftPrefab extends Prefab {

  static final String TYPE = "gift";
  private static final String DISPLAY_NAME = "Geschenk";
  private static final String STATE_UNWRAPPED = "unwrapped";
  private static final String OPEN_SIGNAL = "open";
  private static final float INTERACTION_RADIUS = 1.2f;
  private static final float BOX_X = 470f;
  private static final float BOX_Y = 150f;
  private static final float BOX_SIZE = 230f;
  private static final InstanceState<boolean[]> UNWRAPPED = new InstanceState<>();
  private static final InstanceState<List<UIComponent>> OPEN = new InstanceState<>();

  /** Position of the gift. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the gift. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.FolderRed);

  /** Text on the gift tag, e.g. a riddle about the content. */
  public static final PrefabProperty<String> TAG =
      PrefabProperty.string("tag", "Anhänger", "Für die Kita!", value -> true);

  /** Text shown once the box is open, e.g. what kind of play its content stands for. */
  public static final PrefabProperty<String> FOUND_TEXT =
      PrefabProperty.string("found-text", "Text beim Auspacken", "", value -> true);

  /** Number of paper scraps covering the box. */
  public static final PrefabProperty<Integer> PAPERS =
      PrefabProperty.integer("papers", "Papierfetzen", 14, 9, KitaCanvases.MAX_PAPERS);

  /** Text shown when the gift is interacted with after it was unwrapped. */
  public static final PrefabProperty<String> EMPTY_TEXT =
      PrefabProperty.string(
          "empty-text", "Text wenn leer", "Nur noch Geschenkpapier übrig.", value -> true);

  /** Game flag that unlocks the gift, e.g. once the room it belongs to is open. */
  public static final PrefabProperty<String> REQUIRED_FLAG = KitaPrefabs.requiredFlag();

  /** Text while the gift is locked. */
  public static final PrefabProperty<String> LOCKED_TEXT =
      KitaPrefabs.lockedText("Das Paket ist noch zugeklebt.");

  /** Item inside the gift, held by the gift. */
  public static final ArtifactSlot<ItemArtifact> CONTENT =
      ArtifactSlot.single("content", "Inhalt", ArtifactType.ITEM).holding();

  /** Raised when a player unwrapped the gift and got its content. */
  public static final PrefabEvent<Entity> UNWRAPPED_EVENT =
      PrefabEvent.withPlayer("unwrapped", "Ausgepackt");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, TAG, FOUND_TEXT, PAPERS, EMPTY_TEXT, REQUIRED_FLAG, LOCKED_TEXT);

  /** Creates the gift definition. */
  public GiftPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored gift.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public GiftPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Geschenk, das man im Minigame auspackt, indem man das Papier wegzieht. Der Inhalt"
        + " ist ein Gegenstand eines anderen Prefabs, z. B. eines Kita-Gegenstands. Mit einem Flag"
        + " bleibt es zugeklebt, bis das Flag gesetzt ist.";
  }

  @Override
  public List<String> aliases() {
    return List.of("present", "geschenk", "unwrap", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(CONTENT, UNWRAPPED_EVENT);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    // Handing out the content is enough of a purpose.
    return instance.links(CONTENT).isEmpty() ? List.of(UNWRAPPED_EVENT) : List.of();
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    boolean[] unwrapped = UNWRAPPED.start(context.level(), instance.name(), new boolean[1]);
    unwrapped[0] =
        restoredState(context, instance)
            .map(saved -> saved.path(STATE_UNWRAPPED).asBoolean())
            .orElse(false);
    List<UIComponent> open = OPEN.start(context.level(), instance.name(), new ArrayList<>());
    ArtifactInput<ItemArtifact> content = input(context, instance, CONTENT);

    Entity gift = context.createEntity(instance.name());
    Deco look = Deco.valueOf(value(instance, DECO));
    // Position and look only: a small parcel must not block the way.
    gift.add(new PositionComponent(value(instance, POSITION)));
    State closed = new State("closed", look.path(), look.config());
    State opened = new State(OPEN_SIGNAL, Deco.KitaGiftOpen.path(), Deco.KitaGiftOpen.config());
    StateMachine looks = new StateMachine(List.of(closed, opened));
    looks.addTransition(closed, OPEN_SIGNAL, opened);
    DrawComponent draw = new DrawComponent(looks);
    draw.depth(look.defaultDepth());
    // A loaded save restores an unwrapped gift without the signal of the minigame.
    if (unwrapped[0]) draw.sendSignal(OPEN_SIGNAL);
    gift.add(draw);
    // Without a collider the parcel would sort by its sprite centre and vanish behind the shelves.
    draw.sortOffset(value(instance, POSITION).y() - EntityUtils.getPosition(gift).y());
    gift.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (unwrapped[0]) {
                    DialogFactory.showDialogDialog(value(instance, EMPTY_TEXT), () -> {}, who.id());
                    return;
                  }
                  if (KitaPrefabs.locked(
                      value(instance, REQUIRED_FLAG), value(instance, LOCKED_TEXT), who)) {
                    return;
                  }
                  UIComponent ui =
                      KitaCanvases.open(KitaCanvases.GIFT, nodes(instance, content), who);
                  open.add(ui);
                  ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> open.remove(ui));
                  ui.registerCallback(
                      KitaCanvasNodes.EVENT_UNWRAPPED,
                      payload -> {
                        if (unwrapped[0]) return;
                        unwrapped[0] = true;
                        draw.sendSignal(OPEN_SIGNAL);
                        content
                            .value()
                            .flatMap(ItemArtifact::create)
                            .ifPresent(item -> KitaPrefabs.give(who, item));
                        fire(context, instance, UNWRAPPED_EVENT, who);
                      });
                },
                INTERACTION_RADIUS)));
    return List.of(gift);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    UNWRAPPED.end(context.level(), instance.name());
    OPEN.end(context.level(), instance.name()).ifPresent(KitaPrefabs::closeAll);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return UNWRAPPED
        .get(context.level(), instance.name())
        .filter(unwrapped -> unwrapped[0])
        .map(unwrapped -> JsonNodeFactory.instance.objectNode().put(STATE_UNWRAPPED, true));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private List<CanvasNode> nodes(PrefabInstance instance, ArtifactInput<ItemArtifact> content) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.GIFT, KitaText.key("gift.help"), KitaText.key("gift.message")));
    nodes.add(
        KitaCanvasNodes.NoteNode.of("tag", KitaText.key("gift.tag", value(instance, TAG)))
            .position(50f, 250f));
    String found = value(instance, FOUND_TEXT);
    nodes.add(
        KitaCanvasNodes.BoxNode.of(
                content.value().map(KitaPrefabs::icon).orElse(""),
                content
                    .value()
                    .map(item ->
                        found.isBlank() ? KitaText.key("gift.content", item.displayName()) : found)
                    .orElse(""),
                false)
            .position(BOX_X, BOX_Y));
    // A grid covers the whole box, the remaining scraps lie anywhere on it.
    Random random = new Random(instance.name().hashCode());
    int papers = value(instance, PAPERS);
    for (int index = 0; index < papers; index++) {
      float x;
      float y;
      if (index < 9) {
        x = BOX_X - 8f + (index % 3) * 70f + random.nextFloat() * 6f;
        y = BOX_Y - 8f + (index / 3) * 70f + random.nextFloat() * 6f;
      } else {
        x = BOX_X - 20f + random.nextFloat() * (BOX_SIZE - 60f);
        y = BOX_Y - 20f + random.nextFloat() * (BOX_SIZE - 60f);
      }
      nodes.add(KitaCanvasNodes.PaperNode.of(index, random.nextInt(12)).position(x, y));
    }
    return nodes;
  }
}
