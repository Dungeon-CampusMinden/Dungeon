package rooms.christmaskita.prefabs;

import engine.Component;
import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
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
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * Server-side sign with one place per word of a motto, e.g. three wooden words that open a door
 * once they hang in the right order.
 *
 * <p>Interacting opens the places next to the player's inventory. A word put into its own place
 * stays there and can no longer be taken out; any other item goes straight back into the player's
 * inventory. The intro text shows only on the first interaction, the done text once every place
 * holds its word.
 */
public final class MottoSignPrefab extends Prefab {

  static final String TYPE = "kita-motto-sign";
  private static final String DISPLAY_NAME = "Leitsatz-Schild";
  private static final int WORDS = 3;
  private static final String STATE_PLACED = "placed";
  private static final String STATE_INTRO_SHOWN = "intro-shown";

  /** Position of the sign. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Decoration shown for the sign. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Dekoration", Deco.KitaMottoSign);

  /** Title of the places in the inventory dialog. */
  public static final PrefabProperty<String> TITLE =
      PrefabProperty.string("title", "Titel", "Leitsatz", value -> true);

  /** Text shown on the first interaction, before the places open; empty opens them right away. */
  public static final PrefabProperty<String> INTRO_TEXT =
      PrefabProperty.string("intro-text", "Text beim ersten Mal", "", value -> true);

  /** Text shown instead of the places once every word hangs. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string(
          "done-text", "Text wenn fertig", "Der Leitsatz hängt vollständig.", value -> true);

  /** Kind of item each place waits for, in the order of the motto. */
  public static final List<ArtifactSlot<ItemArtifact>> WORD =
      IntStream.rangeClosed(1, WORDS)
          .mapToObj(n -> ArtifactSlot.single("word-" + n, "Wort " + n, ArtifactType.ITEM))
          .toList();

  /** Raised when a player put the word of a place into it, with the player as payload. */
  public static final List<PrefabEvent<Entity>> WORD_PLACED =
      IntStream.rangeClosed(1, WORDS)
          .mapToObj(n -> PrefabEvent.withPlayer("word-" + n + "-placed", "Wort " + n + " hängt"))
          .toList();

  /**
   * Raised when a player put an item into a place it does not belong to, with the player as
   * payload. The item is back in the player's inventory by then.
   */
  public static final PrefabEvent<Entity> WRONG_ITEM =
      PrefabEvent.withPlayer("wrong-item", "Falscher Gegenstand");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, TITLE, INTRO_TEXT, DONE_TEXT);

  /** Creates the motto sign definition. */
  public MottoSignPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored motto sign.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public MottoSignPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Schild mit je einem Platz für die Wörter eines Leitsatzes. Ein Wort am richtigen"
        + " Platz bleibt hängen und meldet sich, alles andere kommt zurück ins Inventar.";
  }

  @Override
  public List<String> aliases() {
    return List.of("leitsatz", "motto", "schild", "sign");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    List<PrefabPort> ports = new ArrayList<>(WORD);
    ports.addAll(WORD_PLACED);
    ports.add(WRONG_ITEM);
    return ports;
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    List<PrefabPort> ports = new ArrayList<>(WORD_PLACED);
    ports.add(WRONG_ITEM);
    return ports;
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity sign = context.createEntity(instance.name());
    DecoFactory.applyProp(sign, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    SignState state = new SignState();
    restoredState(context, instance)
        .ifPresent(saved -> {
          for (int place = 0; place < WORDS; place++) {
            state.placed[place] = saved.path(STATE_PLACED).path(place).asBoolean();
          }
          state.introShown = saved.path(STATE_INTRO_SHOWN).asBoolean();
        });
    sign.add(state);
    InventoryComponent places = new InventoryComponent(WORDS);
    for (int place = 0; place < WORDS; place++) {
      if (state.placed[place]) places.lock(place);
    }
    sign.add(places);
    List<ArtifactInput<ItemArtifact>> words =
        WORD.stream().map(slot -> input(context, instance, slot)).toList();

    places.onItemAdded(item -> {
      if (item == null) return;
      int place = placeOf(places, item);
      if (state.placed[place]) return;
      Entity player = places.lastMove().map(InventoryComponent.Move::player).orElse(null);
      if (words.get(place).value().filter(word -> word.matches(item)).isPresent()) {
        state.placed[place] = true;
        places.lock(place);
        fire(context, instance, WORD_PLACED.get(place), player);
      } else if (player != null) {
        places.remove(place);
        KitaPrefabs.give(player, item);
        fire(context, instance, WRONG_ITEM, player);
      }
    });

    String intro = value(instance, INTRO_TEXT);
    String done = value(instance, DONE_TEXT);
    String title = value(instance, TITLE);
    sign.add(
        new InteractionComponent(
            new Interaction((interacted, who) -> {
              if (state.allPlaced()) {
                DialogFactory.showDialogDialog(done, () -> {}, who.id());
              } else if (!state.introShown && !intro.isBlank()) {
                state.introShown = true;
                DialogFactory.showDialogDialog(
                    intro, () -> open(interacted, who, title, words), who.id());
              } else {
                open(interacted, who, title, words);
              }
            })));
    return List.of(sign);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return entities.stream()
        .flatMap(entity -> entity.fetch(SignState.class).stream())
        .findFirst()
        .map(state -> {
          ObjectNode saved = JsonNodeFactory.instance.objectNode();
          ArrayNode placed = saved.putArray(STATE_PLACED);
          for (boolean word : state.placed) placed.add(word);
          return saved.put(STATE_INTRO_SHOWN, state.introShown);
        });
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  // A load restores only which words hang, so their items are put back before the dialog opens.
  private static void open(
      Entity sign, Entity player, String title, List<ArtifactInput<ItemArtifact>> words) {
    if (player.fetch(InventoryComponent.class).isEmpty()) return;
    SignState state = sign.fetch(SignState.class).orElseThrow();
    InventoryComponent places = sign.fetch(InventoryComponent.class).orElseThrow();
    for (int place = 0; place < WORDS; place++) {
      if (!state.placed[place] || places.get(place).isPresent()) continue;
      int target = place;
      words
          .get(place)
          .value()
          .flatMap(ItemArtifact::create)
          .ifPresent(word -> places.set(target, word));
    }
    DialogContext dialog =
        DialogContext.builder()
            .type(DialogType.DefaultTypes.DUAL_INVENTORY)
            .put(DialogContextKeys.ENTITY, player.id())
            .put(DialogContextKeys.SECONDARY_ENTITY, sign.id())
            .put(DialogContextKeys.SECONDARY_TITLE, title)
            .put(DialogContextKeys.OWNER_ENTITY, player.id())
            .build();
    player.add(new UIComponent(dialog, true, player.id()));
  }

  private static int placeOf(InventoryComponent places, Item item) {
    Item[] items = places.items();
    for (int place = 0; place < items.length; place++) {
      if (items[place] == item) return place;
    }
    return -1;
  }

  /** Which places hold their word and whether the intro was shown, kept on the sign for saving. */
  private static final class SignState implements Component {
    private final boolean[] placed = new boolean[WORDS];
    private boolean introShown;

    private boolean allPlaced() {
      for (boolean word : placed) {
        if (!word) return false;
      }
      return true;
    }
  }
}
