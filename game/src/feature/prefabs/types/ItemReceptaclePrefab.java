package feature.prefabs.types;

import engine.Component;
import engine.Entity;
import engine.components.PositionComponent;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.components.InventoryComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.inventory.Item;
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
import feature.prefabs.PrefabProblem;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabWiring;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Server-side container players can put items into, e.g. a chest that reacts when the picture of a
 * completed puzzle is placed inside.
 *
 * <p>The item kind it waits for is linked from another prefab, such as {@link
 * ImagePuzzlePrefab#COMPLETION_ITEM}. The container starts empty, it only reacts to the items
 * players put inside. It has a single slot: any other item goes straight back to the inventory of
 * the player who put it in, or drops at the player's feet when that inventory is full. With a done
 * text it closes once the required item is inside and only shows that text.
 */
public final class ItemReceptaclePrefab extends Prefab {

  private static final String TYPE = "item-receptacle";
  private static final String DISPLAY_NAME = "Item Receptacle";
  private static final int CAPACITY = 1;

  /** Position of the container. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Decoration shown for the container. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.Cabinet);

  /** Title of the container in the inventory dialog; left empty, the dialog names it itself. */
  public static final PrefabProperty<String> TITLE =
      PrefabProperty.string("title", "Title (empty = default)", "", value -> true);

  /** Whether the required item disappears once it was placed inside. */
  public static final PrefabProperty<Boolean> CONSUME =
      PrefabProperty.bool("consume", "Consume Required Item", false);

  /** Kind of item the container waits for. */
  public static final ArtifactSlot<ItemArtifact> REQUIRED_ITEM =
      ArtifactSlot.single("required-item", "Required Item", ArtifactType.ITEM);

  /** Raised when a player placed the required item inside, with the player as payload. */
  public static final PrefabEvent<Entity> REQUIRED_ITEM_PLACED =
      PrefabEvent.withPlayer("required-item-placed", "Required Item Placed");

  /** Raised when the required item was taken out again. */
  public static final PrefabEvent<Void> REQUIRED_ITEM_REMOVED =
      PrefabEvent.signal("required-item-removed", "Required Item Removed");

  /**
   * Raised when a player placed any other item inside, with the player as payload. The item is back
   * in the player's inventory, or at the player's feet if that is full, by then.
   */
  public static final PrefabEvent<Entity> OTHER_ITEM_PLACED =
      PrefabEvent.withPlayer("other-item-placed", "Other Item Placed");

  /** Text shown instead of the inventory once the required item was placed; empty keeps it open. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string("done-text", "Text When Done (empty = stays open)", "", value -> true);

  private static final String STATE_DONE = "done";

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, TITLE, CONSUME, DONE_TEXT);

  /** Creates the item-receptacle definition. */
  public ItemReceptaclePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored item receptacle.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public ItemReceptaclePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  /**
   * Returns the container entity for this instance when it is currently spawned.
   *
   * @return the currently live container entity, if any
   */
  public Optional<Entity> containerEntity() {
    return liveEntities().stream().findFirst();
  }

  @Override
  public String description() {
    return "A container players put items into. It raises an event when the required item, linked"
        + " from another prefab, is put inside, e.g. the finished puzzle picture into a chest.";
  }

  @Override
  public List<String> aliases() {
    return List.of("chest", "container", "slot", "socket", "deposit");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(REQUIRED_ITEM, REQUIRED_ITEM_PLACED, REQUIRED_ITEM_REMOVED, OTHER_ITEM_PLACED);
  }

  @Override
  public List<PrefabProblem> problems(ILevel level, PrefabInstance instance) {
    if (!instance.links(REQUIRED_ITEM).isEmpty()) return List.of();
    List<String> never = new ArrayList<>();
    for (PrefabEvent<?> event : List.of(REQUIRED_ITEM_PLACED, REQUIRED_ITEM_REMOVED)) {
      if (!PrefabWiring.outgoing(level.prefabs(), instance.name(), event.key()).isEmpty()) {
        never.add("'" + event.displayName() + "'");
      }
    }
    if (never.isEmpty()) return List.of();
    return List.of(
        PrefabProblem.error(
            instance.name(),
            "No item is linked to '"
                + REQUIRED_ITEM.displayName()
                + "', so "
                + String.join(" and ", never)
                + (never.size() == 1 ? " never happens" : " never happen")));
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(REQUIRED_ITEM_PLACED, REQUIRED_ITEM_REMOVED, OTHER_ITEM_PLACED);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity container = context.createEntity(instance.name());
    DecoFactory.applyProp(
        container, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    InventoryComponent inventory = new InventoryComponent(CAPACITY);
    // Restored before the listeners exist, so placing the saved items raises no events.
    restoredState(context, instance)
        .ifPresent(saved -> PrefabStateJson.restoreInventory(saved, inventory));
    container.add(inventory);
    DoneState done = new DoneState();
    done.value =
        restoredState(context, instance).map(s -> s.path(STATE_DONE).asBoolean()).orElse(false);
    container.add(done);

    ArtifactInput<ItemArtifact> required = input(context, instance, REQUIRED_ITEM);
    boolean consume = value(instance, CONSUME);
    boolean[] consuming = {false};
    inventory.onItemAdded(item -> {
      if (item == null) return;
      if (matches(required, item)) {
        if (consume) {
          consuming[0] = true;
          try {
            inventory.remove(item);
          } finally {
            consuming[0] = false;
          }
        }
        done.value = true;
        fire(context, instance, REQUIRED_ITEM_PLACED, mover(inventory));
      } else {
        Entity player = mover(inventory);
        giveBack(inventory, item, player);
        fire(context, instance, OTHER_ITEM_PLACED, player);
      }
    });
    inventory.onItemRemoved(item -> {
      if (item != null && !consuming[0] && matches(required, item)) {
        done.value = false;
        fire(context, instance, REQUIRED_ITEM_REMOVED, null);
      }
    });

    String doneText = value(instance, DONE_TEXT);
    container.add(
        new InteractionComponent(
            new Interaction((interacted, interactor) -> {
              if (done.value && !doneText.isBlank()) {
                DialogFactory.showDialogDialog(doneText, () -> {}, interactor.id());
              } else {
                PrefabItems.openInventory(interacted, interactor, value(instance, TITLE));
              }
            })));
    return List.of(container);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    Optional<JsonNode> state = PrefabStateJson.inventoryState(entities);
    boolean done =
        entities.stream().flatMap(e -> e.fetch(DoneState.class).stream()).anyMatch(d -> d.value);
    if (done && state.orElse(null) instanceof ObjectNode object) object.put(STATE_DONE, true);
    return state;
  }

  /** Whether the required item was placed, kept on the container for saving. */
  private static final class DoneState implements Component {
    private boolean value;
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  // HeroController records the moving player before it moves an item, so it is known here.
  private static Entity mover(InventoryComponent inventory) {
    return inventory.lastMove().map(InventoryComponent.Move::player).orElse(null);
  }

  private static void giveBack(InventoryComponent inventory, Item item, Entity player) {
    if (player == null) return;
    inventory.remove(item);
    boolean added = player.fetch(InventoryComponent.class).map(own -> own.add(item)).orElse(false);
    if (!added) {
      player.fetch(PositionComponent.class).ifPresent(position -> item.drop(position.position()));
    }
  }

  private static boolean matches(ArtifactInput<ItemArtifact> required, Item item) {
    return required.value().filter(kind -> kind.matches(item)).isPresent();
  }
}
