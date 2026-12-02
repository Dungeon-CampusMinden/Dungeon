package feature.prefabs.types;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.logging.DungeonLogger;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.inventory.Item;
import feature.inventory.ItemRegistry;
import feature.prefabs.ArtifactOutput;
import feature.prefabs.ArtifactType;
import feature.prefabs.ItemArtifact;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProblem;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabRuntime;
import feature.prefabs.PrefabWiring;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Shared list of items authored on a prefab, e.g. the contents of an item spawner.
 *
 * <p>The list has up to {@link #MAX_ITEMS} entries, each chosen from the {@link ItemRegistry}.
 * Every entry is also exposed as an item artifact, so other prefabs can e.g. wait for one of the
 * items. Prefabs only offer the artifacts of the used entries, see {@link #isPortAvailable}.
 */
final class PrefabItems {

  /** Maximum number of items in the list. */
  static final int MAX_ITEMS = 6;

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(PrefabItems.class);
  private static final String DEFAULT_ITEM = "ItemKey";

  /** Number of items in the list. */
  static final PrefabProperty<Integer> COUNT =
      PrefabProperty.integer("item-count", "Item Count", 1, 1, MAX_ITEMS);

  /** Registry ID of every list entry, only shown up to {@link #COUNT}. */
  static final List<PrefabProperty<String>> ITEMS = itemProperties();

  /** Artifact of every list entry, published while the instance is spawned. */
  static final List<ArtifactOutput<ItemArtifact>> OUTPUTS = itemOutputs();

  private PrefabItems() {}

  /**
   * Returns the properties of the item list.
   *
   * @return the count followed by the entries
   */
  static List<PrefabProperty<?>> properties() {
    List<PrefabProperty<?>> properties = new ArrayList<>();
    properties.add(COUNT);
    properties.addAll(ITEMS);
    return properties;
  }

  /**
   * Creates the items of an instance and publishes their artifacts.
   *
   * <p>Entries whose item can not be created, e.g. because its class is not registered in this
   * session, are skipped with a warning.
   *
   * @param level owning level
   * @param instance normalized instance
   * @return the created items, in list order
   */
  static List<Item> create(ILevel level, PrefabInstance instance) {
    List<Item> items = new ArrayList<>();
    int count = COUNT.get(instance);
    for (int index = 0; index < count; index++) {
      String id = ITEMS.get(index).get(instance);
      Optional<Item> item = create(id);
      if (item.isEmpty()) {
        LOGGER.warn("Prefab '" + instance.name() + "' can not create item '" + id + "'.");
        continue;
      }
      ArtifactOutput<ItemArtifact> output = OUTPUTS.get(index);
      PrefabRuntime.publish(level, instance.name(), output, ItemArtifact.of(item.get()));
      // A held item is handed out by its holder, e.g. as a reward, not placed by this instance.
      if (!PrefabWiring.heldOutputs(level.activePrefabs(), instance.name())
          .contains(output.key())) {
        items.add(item.get());
      }
    }
    return items;
  }

  /**
   * Returns whether an instance offers a port, which is false for the artifacts of entries beyond
   * its {@link #COUNT}.
   *
   * @param instance instance with an item list
   * @param port port of the prefab type
   * @return false if the port is the artifact of an unused entry
   */
  static boolean isPortAvailable(PrefabInstance instance, PrefabPort port) {
    int index = OUTPUTS.indexOf(port);
    return index < 0 || index < COUNT.get(instance);
  }

  /**
   * Adds an interaction that opens the inventory of a container next to the player's inventory.
   *
   * @param container container entity with an {@link InventoryComponent}
   * @param title title of the container in the dialog; empty lets the dialog name it
   */
  static void addInventoryInteraction(Entity container, String title) {
    container.add(
        new InteractionComponent(
            new Interaction(
                (interacted, interactor) -> openInventory(interacted, interactor, title))));
  }

  /**
   * Opens the inventory of a container next to the inventory of a player.
   *
   * @param container container entity with an {@link InventoryComponent}
   * @param player player that looks into the container
   * @param title title of the container in the dialog; empty lets the dialog name it
   */
  static void openInventory(Entity container, Entity player, String title) {
    if (player.fetch(InventoryComponent.class).isEmpty()) return;
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, container.id())
            .put(DialogContextKeys.SECONDARY_TITLE, title)
            .put(DialogContextKeys.OWNER_ENTITY, player.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
  }

  /**
   * Checks whether an item named by a property of an instance exists.
   *
   * @param instance normalized instance
   * @param property item property of its prefab type, see {@link #choices}
   * @return an error if the item does not exist; empty if it exists or no items are registered
   */
  static List<PrefabProblem> unknownItem(PrefabInstance instance, PrefabProperty<String> property) {
    List<String> known = choices();
    return PrefabAssets.missing(
        instance, property, "item", id -> known.isEmpty() || known.contains(id));
  }

  /**
   * Checks whether the used items of an instance with an item list exist.
   *
   * @param instance normalized instance with an item list
   * @return an error for every item that does not exist
   */
  static List<PrefabProblem> unknownItems(PrefabInstance instance) {
    List<PrefabProblem> problems = new ArrayList<>();
    int count = COUNT.get(instance);
    for (int index = 0; index < count; index++) {
      problems.addAll(unknownItem(instance, ITEMS.get(index)));
    }
    return problems;
  }

  static Optional<Item> create(String id) {
    try {
      return new ItemArtifact(id, Map.of(), id).create();
    } catch (RuntimeException exception) {
      return Optional.empty();
    }
  }

  /**
   * Lists the registered items that can be created without further data.
   *
   * @return registry IDs, sorted
   */
  static List<String> choices() {
    return ItemRegistry.entries().entrySet().stream()
        .filter(entry -> ItemArtifact.isInstantiable(entry.getValue()))
        .map(Map.Entry::getKey)
        .sorted(String.CASE_INSENSITIVE_ORDER)
        .toList();
  }

  private static List<PrefabProperty<String>> itemProperties() {
    List<PrefabProperty<String>> properties = new ArrayList<>(MAX_ITEMS);
    for (int index = 0; index < MAX_ITEMS; index++) {
      int number = index + 1;
      PrefabProperty<String> property =
          PrefabProperty.openSelection(
              "item-" + number, "Item " + number, DEFAULT_ITEM, PrefabItems::choices);
      property.visibleWhen(values -> PrefabTextList.usedLength(COUNT, values) >= number);
      properties.add(property);
    }
    return List.copyOf(properties);
  }

  private static List<ArtifactOutput<ItemArtifact>> itemOutputs() {
    List<ArtifactOutput<ItemArtifact>> outputs = new ArrayList<>(MAX_ITEMS);
    for (int index = 0; index < MAX_ITEMS; index++) {
      int number = index + 1;
      outputs.add(ArtifactOutput.of("item-" + number, "Item " + number, ArtifactType.ITEM));
    }
    return List.copyOf(outputs);
  }
}
