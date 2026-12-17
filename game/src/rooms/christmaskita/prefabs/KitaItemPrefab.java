package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import engine.utils.components.path.SimpleIPath;
import feature.entities.WorldItemBuilder;
import feature.inventory.items.HintItem;
import feature.prefabs.ActionContext;
import feature.prefabs.ArtifactOutput;
import feature.prefabs.ArtifactType;
import feature.prefabs.ItemArtifact;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabWiring;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side item with an authored name, description, icon and picture, e.g. the marbles hidden in
 * a gift or a photo that opens a door.
 *
 * <p>The item lies at its position unless another prefab holds it through a holding slot, e.g. a
 * gift that hands it out when unwrapped, or {@link #GIVE} is linked: then it goes straight into the
 * inventory, e.g. when a character hands it over. Using the item from the inventory shows its
 * picture.
 */
public final class KitaItemPrefab extends Prefab {

  static final String TYPE = "kita-item";
  private static final String DISPLAY_NAME = "Kita-Gegenstand";
  private static final String STATE_TAKEN = "taken";
  private static final String STATE_GIVEN = "given";
  private static final InstanceState<boolean[]> GIVEN_STATE = new InstanceState<>();

  /** Position of the item while it lies in the level. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Name of the item. */
  public static final PrefabProperty<String> NAME =
      PrefabProperty.string("name", "Name", "Gegenstand", value -> !value.isBlank());

  /** Description shown in the inventory. */
  public static final PrefabProperty<String> DESCRIPTION =
      PrefabProperty.string("description", "Beschreibung", "Ein Gegenstand.", value -> true);

  /** Inventory and world icon. */
  public static final PrefabProperty<String> ICON =
      PrefabProperty.string("icon", "Icon", "items/rpg/item_sack.png", value -> !value.isBlank());

  /** Picture shown when the item is used from the inventory. */
  public static final PrefabProperty<String> IMAGE =
      PrefabProperty.string(
          "image", "Bild beim Benutzen", "items/rpg/item_sack.png", value -> !value.isBlank());

  /** Kind of item, e.g. to require it in an item receptacle or to hold it in a gift. */
  public static final ArtifactOutput<ItemArtifact> ITEM =
      ArtifactOutput.of("item", "Gegenstand", ArtifactType.ITEM);

  /** Puts the item into the inventory of the causing player, only the first time. */
  public static final PrefabAction GIVE =
      PrefabAction.of("give", "Übergeben", KitaItemPrefab::give);

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, NAME, DESCRIPTION, ICON, IMAGE);

  /** Creates the Kita item definition. */
  public KitaItemPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored Kita item.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public KitaItemPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Gegenstand mit eigenem Namen, Icon und Bild. Er liegt im Level, außer ein anderes"
        + " Prefab hält ihn, z. B. ein Geschenk oder der Adventskalender, oder \"Übergeben\" ist"
        + " verbunden: Dann landet er direkt im Inventar.";
  }

  @Override
  public List<String> aliases() {
    return List.of("item", "gegenstand", "foto", "custom item");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(ITEM, GIVE);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(ITEM);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    HintItem item = item(instance);
    // Published even if the item was taken, receptacles still need to recognize it.
    publish(context, instance, ITEM, ItemArtifact.of(item));
    boolean held =
        PrefabWiring.heldOutputs(context.level().activePrefabs(), instance.name())
            .contains(ITEM.key());
    Optional<JsonNode> state = restoredState(context, instance);
    boolean taken = state.map(s -> s.path(STATE_TAKEN).asBoolean()).orElse(false);
    boolean given = state.map(s -> s.path(STATE_GIVEN).asBoolean()).orElse(false);
    GIVEN_STATE.start(context.level(), instance.name(), new boolean[] {given});
    boolean handedOver = !instance.links(GIVE).isEmpty();
    if (held || taken || handedOver) return List.of();
    return List.of(WorldItemBuilder.buildWorldItem(item, value(instance, POSITION)));
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    GIVEN_STATE.end(context.level(), instance.name());
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    if (!entities.isEmpty()) return Optional.empty();
    boolean given = GIVEN_STATE.get(context.level(), instance.name()).map(g -> g[0]).orElse(false);
    return Optional.of(
        JsonNodeFactory.instance.objectNode().put(STATE_TAKEN, true).put(STATE_GIVEN, given));
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(value(instance, NAME));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private static void give(ActionContext context) {
    boolean[] given = GIVEN_STATE.get(context.level(), context.instance().name()).orElse(null);
    List<Entity> players = context.players();
    if (given == null || given[0] || players.isEmpty()) return;
    given[0] = true;
    KitaPrefabs.give(players.getFirst(), item(context.instance()));
  }

  private static HintItem item(PrefabInstance instance) {
    return new HintItem(
        new SimpleIPath(instance.get(IMAGE)),
        new SimpleIPath(instance.get(ICON)),
        instance.get(NAME),
        instance.get(DESCRIPTION));
  }
}
