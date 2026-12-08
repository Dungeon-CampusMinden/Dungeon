package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.systems.VelocitySystem;
import engine.utils.Direction;
import engine.utils.Vector2;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.inventory.Item;
import feature.inventory.items.HintItem;
import feature.prefabs.GameFlags;
import feature.prefabs.ItemArtifact;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabRegistry;
import feature.prefabs.PrefabWiring;
import feature.puzzle.PuzzlePieceItem;
import feature.utils.EntityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import rooms.christmaskita.canvas.KitaCanvasNodes;

/**
 * Registers the Christmas Kita prefabs and holds helpers they share.
 *
 * <p>{@link #register()} must run in every runtime before levels are parsed, because the prefab and
 * canvas node types are looked up by their serialized IDs.
 */
public final class KitaPrefabs {

  private KitaPrefabs() {}

  /** Registers all room prefabs and canvas node types; repeated calls are no-ops. */
  public static void register() {
    KitaCanvasNodes.register();
    if (PrefabRegistry.find(KitaItemPrefab.TYPE).isPresent()) return;
    PrefabRegistry.register(new KitaItemPrefab(), KitaItemPrefab::new);
    PrefabRegistry.register(new AdventCalendarPrefab(), AdventCalendarPrefab::new);
    PrefabRegistry.register(new GiftPrefab(), GiftPrefab::new);
    PrefabRegistry.register(new MemoryPrefab(), MemoryPrefab::new);
    PrefabRegistry.register(new BookshelfPrefab(), BookshelfPrefab::new);
    PrefabRegistry.register(new PlayScenePrefab(), PlayScenePrefab::new);
    PrefabRegistry.register(new RhymeRiddlePrefab(), RhymeRiddlePrefab::new);
    PrefabRegistry.register(new RepairPrefab(), RepairPrefab::new);
    PrefabRegistry.register(new WorkshopPrefab(), WorkshopPrefab::new);
    PrefabRegistry.register(new KitaTaskPrefab(), KitaTaskPrefab::new);
    PrefabRegistry.register(new RhymeLinePrefab(), RhymeLinePrefab::new);
    PrefabRegistry.register(new RhymeBookPrefab(), RhymeBookPrefab::new);
    PrefabRegistry.register(new HintPhonePrefab(), HintPhonePrefab::new);
    PrefabRegistry.register(new LeavingNpcPrefab(), LeavingNpcPrefab::new);
    PrefabRegistry.register(new KitaChildPrefab(), KitaChildPrefab::new);
    PrefabRegistry.register(new WallKeypadPrefab(), WallKeypadPrefab::new);
    PrefabRegistry.register(new MottoSignPrefab(), MottoSignPrefab::new);
    PrefabRegistry.register(new ElfDoorPrefab(), ElfDoorPrefab::new);
    PrefabRegistry.register(new WhackFridolinPrefab(), WhackFridolinPrefab::new);
    PrefabRegistry.register(new ArcadePrefab(), ArcadePrefab::new);
    PrefabRegistry.register(new KitaMinigamePrefab(), KitaMinigamePrefab::new);
    ItemNotice.register();
  }

  /**
   * Creates a list of text properties of which only the first {@code count} are shown, e.g. the
   * answers of a scene.
   *
   * @param count property holding the number of used entries
   * @param max number of entries
   * @param key key prefix, entries are numbered from 1
   * @param name editor name prefix
   * @param defaults default text by zero-based index
   * @return one property per entry
   */
  static List<PrefabProperty<String>> texts(
      PrefabProperty<Integer> count,
      int max,
      String key,
      String name,
      IntFunction<String> defaults) {
    List<PrefabProperty<String>> entries = new ArrayList<>(max);
    for (int index = 0; index < max; index++) {
      int number = index + 1;
      entries.add(
          PrefabProperty.string(
                  key + "-" + number, name + " " + number, defaults.apply(index), value -> true)
              .visibleWhen(values -> count.get(values) >= number));
    }
    return List.copyOf(entries);
  }

  /**
   * Creates the property of a game flag that unlocks a minigame; empty unlocks it right away.
   *
   * @return the property
   */
  static PrefabProperty<String> requiredFlag() {
    return PrefabProperty.string("required-flag", "Benötigtes Flag", "", value -> true);
  }

  /**
   * Creates the property of the text shown while the flag of {@link #requiredFlag()} is missing.
   *
   * @param fallback default text
   * @return the property
   */
  static PrefabProperty<String> lockedText(String fallback) {
    return PrefabProperty.string("locked-text", "Text solange gesperrt", fallback, value -> true);
  }

  /**
   * Checks whether a minigame is still locked and tells the player so.
   *
   * @param flag required flag, empty for none
   * @param text text shown while locked
   * @param who interacting player
   * @return true if the flag is missing and the text was shown
   */
  static boolean locked(String flag, String text, Entity who) {
    if (flag.isBlank() || GameFlags.isSet(flag)) return false;
    DialogFactory.showDialogDialog(text, () -> {}, who.id());
    return true;
  }

  /**
   * Checks whether an event of an instance is linked to anything, e.g. to wait for a prank after a
   * wrong answer instead of asking again right away.
   *
   * @param context creation context of the instance
   * @param instance the instance
   * @param event the event
   * @return true if at least one link starts at the event
   */
  static boolean linked(PrefabCreationContext context, PrefabInstance instance, PrefabPort event) {
    return !PrefabWiring.outgoing(context.level().activePrefabs(), instance.name(), event.key())
        .isEmpty();
  }

  /**
   * Gives a new item to a player and shows the player the {@link ItemNotice}, or drops the item at
   * the player's feet if the inventory is full.
   *
   * @param who receiving player
   * @param item item to give
   */
  static void give(Entity who, Item item) {
    if (addOrDrop(who, item)) ItemNotice.show(who, item);
  }

  /**
   * Gives an item to a player without a notice, e.g. back after a wrong try, or drops it at the
   * player's feet if the inventory is full.
   *
   * @param who receiving player
   * @param item item to give
   */
  static void giveWithoutNotice(Entity who, Item item) {
    addOrDrop(who, item);
  }

  private static boolean addOrDrop(Entity who, Item item) {
    boolean added =
        who.fetch(InventoryComponent.class).map(inventory -> inventory.add(item)).orElse(false);
    if (!added) {
      who.fetch(PositionComponent.class).ifPresent(position -> item.drop(position.position()));
    }
    return added;
  }

  /**
   * Returns the picture a minigame shows for an item kind.
   *
   * @param item item kind
   * @return icon path of a Kita item, a generic picture for other items
   */
  static String icon(ItemArtifact item) {
    String sprite = item.itemData().get(HintItem.DATA_KEY_WORLD_SPRITE);
    if (sprite != null) return sprite;
    if (item.itemData().containsKey(PuzzlePieceItem.DATA_KEY_PUZZLE_ID)) {
      return "items/puzzle-piece.png";
    }
    return "items/rpg/item_sack.png";
  }

  /**
   * Closes dialogs a despawned instance still shows.
   *
   * @param open the dialogs to close; emptied afterwards
   */
  static void closeAll(List<UIComponent> open) {
    for (UIComponent ui : List.copyOf(open)) UIUtils.closeDialog(ui, true);
    open.clear();
  }

  /**
   * Turns a character without moving it.
   *
   * @param npc character with a position and draw component
   * @param direction new view direction
   */
  static void face(Entity npc, Direction direction) {
    npc.fetch(PositionComponent.class).ifPresent(position -> position.viewDirection(direction));
    npc.fetch(DrawComponent.class)
        .ifPresent(draw -> draw.sendSignal(VelocitySystem.IDLE_SIGNAL, direction));
  }

  /**
   * Returns the main direction from a character to someone else.
   *
   * @param npc looking character
   * @param who entity to look at
   * @return direction along the larger offset
   */
  static Direction directionTo(Entity npc, Entity who) {
    Vector2 offset = EntityUtils.getPosition(npc).vectorTo(EntityUtils.getPosition(who));
    if (Math.abs(offset.x()) >= Math.abs(offset.y())) {
      return offset.x() > 0 ? Direction.RIGHT : Direction.LEFT;
    }
    return offset.y() > 0 ? Direction.UP : Direction.DOWN;
  }
}
