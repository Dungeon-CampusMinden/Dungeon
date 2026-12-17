package rooms.christmaskita.prefabs;

import engine.Component;
import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.level.elements.ILevel;
import engine.utils.Point;
import engine.utils.components.draw.state.State;
import engine.utils.components.draw.state.StateMachine;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.ArtifactInput;
import feature.prefabs.ArtifactSlot;
import feature.prefabs.ArtifactType;
import feature.prefabs.GameFlags;
import feature.prefabs.ItemArtifact;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.prefabs.types.FlagReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side door with a keyhole of one slot, e.g. Fridolin's elf door that opens for the golden
 * key only once everything else is done.
 *
 * <p>Interacting shows the text on the door and then opens the keyhole next to the player's
 * inventory. The key goes back into the player's inventory with the text of the first condition
 * whose flag is still missing; once every flag is set, the door takes the key and raises {@link
 * #OPENED}. Any other item goes straight back.
 */
public final class ElfDoorPrefab extends Prefab implements FlagReader {

  /** Highest number of conditions. */
  public static final int MAX_CONDITIONS = 8;

  static final String TYPE = "kita-elf-door";
  private static final String DISPLAY_NAME = "Wichteltür";
  private static final String STATE_OPEN = "open";

  /** Position of the door. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Decoration shown for the door. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Dekoration", Deco.KitaElfDoor);

  /** Decoration shown once the door is open. */
  public static final PrefabProperty<String> OPEN_DECO =
      PrefabProperty.decoration("open-deco", "Dekoration offen", Deco.KitaElfDoorOpen);

  /** Title of the keyhole in the inventory dialog. */
  public static final PrefabProperty<String> TITLE =
      PrefabProperty.string("title", "Titel", "Schlüsselloch", value -> true);

  /** Text on the door, shown before the keyhole opens; empty opens it right away. */
  public static final PrefabProperty<String> TEXT =
      PrefabProperty.string("text", "Text an der Tür", "", value -> true);

  /** Text shown instead of the keyhole once the door is open. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string("done-text", "Text wenn offen", "Die Tür steht offen.", value -> true);

  /** Number of conditions. */
  public static final PrefabProperty<Integer> CONDITIONS =
      PrefabProperty.integer("condition-count", "Anzahl Bedingungen", 1, 0, MAX_CONDITIONS);

  /** Flag of a condition, checked in order. */
  public static final List<PrefabProperty<String>> FLAGS =
      KitaPrefabs.texts(CONDITIONS, MAX_CONDITIONS, "flag", "Flag", i -> "flag-" + (i + 1));

  /** Answer through the door while the flag of a condition is missing. */
  public static final List<PrefabProperty<String>> MISSING_TEXTS =
      KitaPrefabs.texts(
          CONDITIONS, MAX_CONDITIONS, "missing", "Antwort solange Flag fehlt", i -> "Noch nicht.");

  /** Kind of item that opens the door. */
  public static final ArtifactSlot<ItemArtifact> KEY =
      ArtifactSlot.single("key", "Schlüssel", ArtifactType.ITEM);

  /** Raised when a player opened the door with the key, with the player as payload. */
  public static final PrefabEvent<Entity> OPENED = PrefabEvent.withPlayer("opened", "Geöffnet");

  /**
   * Raised when a player put another item than the key into the keyhole, with the player as
   * payload. The item is back in the player's inventory by then.
   */
  public static final PrefabEvent<Entity> WRONG_ITEM =
      PrefabEvent.withPlayer("wrong-item", "Falscher Gegenstand");

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the elf door definition. */
  public ElfDoorPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored elf door.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public ElfDoorPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Eine Tür mit einem Schlüsselloch für einen Gegenstand. Der Schlüssel öffnet sie erst,"
        + " wenn alle Flags gesetzt sind; sonst kommt er mit der Antwort zur ersten fehlenden"
        + " Bedingung zurück.";
  }

  @Override
  public List<String> aliases() {
    return List.of("wichtel", "tür", "door", "schlüsselloch", "keyhole");
  }

  @Override
  public List<String> readFlags(PrefabInstance instance) {
    return IntStream.range(0, instance.get(CONDITIONS))
        .mapToObj(i -> instance.get(FLAGS.get(i)))
        .toList();
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(KEY, OPENED, WRONG_ITEM);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(OPENED, WRONG_ITEM);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity door = context.createEntity(instance.name());
    Deco closed = Deco.valueOf(value(instance, DECO));
    Deco opened = Deco.valueOf(value(instance, OPEN_DECO));
    door.add(new PositionComponent(value(instance, POSITION)));
    State closedLook = new State("closed", closed.path(), closed.config());
    State openLook = new State(STATE_OPEN, opened.path(), opened.config());
    StateMachine looks = new StateMachine(List.of(closedLook, openLook));
    looks.addTransition(closedLook, STATE_OPEN, openLook);
    DrawComponent draw = new DrawComponent(looks);
    draw.depth(closed.defaultDepth());
    door.add(draw);
    DoorState state = new DoorState();
    state.open =
        restoredState(context, instance).map(s -> s.path(STATE_OPEN).asBoolean()).orElse(false);
    if (state.open) draw.sendSignal(STATE_OPEN);
    door.add(state);
    InventoryComponent keyhole = new InventoryComponent(1);
    door.add(keyhole);
    ArtifactInput<ItemArtifact> key = input(context, instance, KEY);

    keyhole.onItemAdded(item -> {
      if (item == null || state.open) return;
      Entity player = keyhole.lastMove().map(InventoryComponent.Move::player).orElse(null);
      if (player == null) return;
      if (key.value().filter(kind -> kind.matches(item)).isEmpty()) {
        keyhole.remove(item);
        KitaPrefabs.giveWithoutNotice(player, item);
        fire(context, instance, WRONG_ITEM, player);
        return;
      }
      Optional<String> missing = missing(instance);
      if (missing.isPresent()) {
        keyhole.remove(item);
        KitaPrefabs.giveWithoutNotice(player, item);
        DialogFactory.showDialogDialog(missing.get(), () -> {}, player.id());
        return;
      }
      state.open = true;
      keyhole.remove(item);
      draw.sendSignal(STATE_OPEN);
      fire(context, instance, OPENED, player);
    });

    String text = value(instance, TEXT);
    String done = value(instance, DONE_TEXT);
    String title = value(instance, TITLE);
    door.add(
        new InteractionComponent(
            new Interaction((interacted, who) -> {
              if (state.open) {
                DialogFactory.showDialogDialog(done, () -> {}, who.id());
              } else if (!text.isBlank()) {
                DialogFactory.showDialogDialog(text, () -> open(interacted, who, title), who.id());
              } else {
                open(interacted, who, title);
              }
            })));
    return List.of(door);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return entities.stream()
        .flatMap(entity -> entity.fetch(DoorState.class).stream())
        .findFirst()
        .map(state -> JsonNodeFactory.instance.objectNode().put(STATE_OPEN, state.open));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  // The answer to the first condition whose flag is missing, empty once all are set.
  private static Optional<String> missing(PrefabInstance instance) {
    return IntStream.range(0, instance.get(CONDITIONS))
        .filter(i -> !GameFlags.isSet(instance.get(FLAGS.get(i))))
        .mapToObj(i -> instance.get(MISSING_TEXTS.get(i)))
        .findFirst();
  }

  private static void open(Entity door, Entity player, String title) {
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, door.id())
            .put(DialogContextKeys.SECONDARY_TITLE, title)
            .put(DialogContextKeys.OWNER_ENTITY, player.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties =
        new ArrayList<>(List.of(POSITION, DECO, OPEN_DECO, TITLE, TEXT, DONE_TEXT, CONDITIONS));
    for (int i = 0; i < MAX_CONDITIONS; i++) {
      properties.add(FLAGS.get(i));
      properties.add(MISSING_TEXTS.get(i));
    }
    return List.copyOf(properties);
  }

  /** Whether the door is open, kept on the door for saving. */
  private static final class DoorState implements Component {
    private boolean open;
  }
}
