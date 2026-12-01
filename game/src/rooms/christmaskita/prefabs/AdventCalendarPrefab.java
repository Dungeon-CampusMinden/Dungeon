package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Point;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogContextKeys;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.inventory.Item;
import feature.prefabs.ActionContext;
import feature.prefabs.ArtifactInput;
import feature.prefabs.ArtifactSlot;
import feature.prefabs.ArtifactType;
import feature.prefabs.ItemArtifact;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.save.GameSaves;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * Server-side advent calendar: a decoration that opens a canvas with 24 doors.
 *
 * <p>Up to {@link #MAX_REWARDS} doors hide an item held from another prefab, e.g. a photo or a
 * puzzle piece; the first player opening such a door gets it. The other doors show short texts.
 * Door 24 can stay locked until {@link #UNLOCK_LAST} runs. Opened doors are shared by all players.
 */
public final class AdventCalendarPrefab extends Prefab {

  /** Highest number of reward doors. */
  public static final int MAX_REWARDS = 6;

  static final String TYPE = "advent-calendar";
  private static final String DISPLAY_NAME = "Adventskalender";
  private static final int DOORS = 24;
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final long LAYOUT_SEED = 2412L;
  private static final InstanceState<State> STATES = new InstanceState<>();
  private static final InstanceState<List<UIComponent>> OPEN = new InstanceState<>();

  // Texts of the doors without reward, by door number - 1.
  private static final List<String> TEXTS =
      List.of(
          "Ein Schokoladentaler. Lecker! Fridolin hat schon reingebissen.",
          "Spielen ist die liebste Arbeit der Kinder – sagt Fridolin.",
          "Ein Zettel: \"Ich hab die Schere im Bastelschrank versteckt. Hihi. – F.\"",
          "Wusstest du? Kinder spielen im Kita-Alter oft mehrere Stunden am Tag.",
          "Ein winziger Wichtelhut. Er passt dir leider nicht.",
          "Nikolaus war da! Im Türchen liegt eine Nuss.",
          "\"Spiel braucht Zeit, Raum und jemanden, der zuschaut, statt zu stören.\" – F.",
          "Ein Glitzerstern. Er klebt sofort an deinem Ärmel fest.",
          "Ein Zettel: \"Wer hat Lust auf Fangen? Ich bin's! Nein, du!\"",
          "Ein Mini-Schneemann aus Watte.",
          "Wusstest du? Im Rollenspiel üben Kinder, die Welt mit anderen Augen zu sehen.",
          "Ein Tannenzapfen. Daraus wird bestimmt noch etwas Großes.",
          "Fridolin hat hier nur ein Gähnen hinterlassen.",
          "\"Ein Stock kann ein Pferd sein. Oder ein Zauberstab. Oder ein Stock.\" – F.",
          "Eine Murmel? Nein, nur eine sehr runde Rosine.",
          "Wusstest du? Beim Bauen lernen Kinder ganz nebenbei Statik.",
          "Ein Zettel: \"Die Großen spielen viel zu selten. Schade eigentlich.\"",
          "Ein Lebkuchenherz mit der Aufschrift: \"Spielkind\".",
          "Ein Zettel: \"Bitte nicht aufräumen. Das ist Kunst! – Die Bauecke\"",
          "Ein Glöckchen. Es klingelt, wenn man lacht.",
          "Wusstest du? Regelspiele üben Warten, Verlieren und Gewinnen.",
          "Eine Tasse Kinderpunsch (leer). Fridolin war durstig.",
          "\"Morgen ist Heiligabend. Bist du bereit für das Sofa?\" – F.",
          "Frohe Weihnachten!");

  /** Position of the calendar. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the calendar. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.Board);

  /** Number of reward doors. */
  public static final PrefabProperty<Integer> REWARD_COUNT =
      PrefabProperty.integer("reward-count", "Anzahl Belohnungen", 1, 0, MAX_REWARDS);

  /** Door number of every reward. */
  public static final List<PrefabProperty<Integer>> REWARD_DOORS =
      IntStream.range(0, MAX_REWARDS)
          .mapToObj(index ->
              PrefabProperty.integer(
                      "reward-" + (index + 1) + "-door",
                      "Belohnung " + (index + 1) + ": Türchen",
                      index * 4 + 3,
                      1,
                      DOORS - 1)
                  .visibleWhen(values -> REWARD_COUNT.get(values) > index))
          .toList();

  /** Text shown behind every reward door. */
  public static final List<PrefabProperty<String>> REWARD_TEXTS =
      KitaPrefabs.texts(
          REWARD_COUNT, MAX_REWARDS, "reward-text", "Belohnung: Text", i -> "Da liegt etwas!");

  /** Item hidden behind every reward door, held by the calendar. */
  public static final List<ArtifactSlot<ItemArtifact>> REWARDS =
      IntStream.range(0, MAX_REWARDS)
          .mapToObj(index ->
              ArtifactSlot.single(
                      "reward-" + (index + 1), "Belohnung " + (index + 1), ArtifactType.ITEM)
                  .holding())
          .toList();

  /** Whether door 24 is locked until {@link #UNLOCK_LAST} runs. */
  public static final PrefabProperty<Boolean> LAST_LOCKED =
      PrefabProperty.bool("last-locked", "Türchen 24 verschlossen", true);

  /** Text shown while door 24 is locked. */
  public static final PrefabProperty<String> LAST_LOCKED_TEXT =
      PrefabProperty.string(
          "last-locked-text",
          "Türchen 24: Text solange verschlossen",
          "Türchen 24 klemmt. Erst an Heiligabend!",
          value -> true);

  /** Text behind door 24. */
  public static final PrefabProperty<String> LAST_TEXT =
      PrefabProperty.string("last-text", "Türchen 24: Text", TEXTS.getLast(), value -> true);

  /** Raised when a player opened a reward door and got its item. */
  public static final PrefabEvent<Entity> REWARD_FOUND =
      PrefabEvent.withPlayer("reward-found", "Belohnung gefunden");

  /** Raised when a player opened door 24. */
  public static final PrefabEvent<Entity> LAST_OPENED =
      PrefabEvent.withPlayer("last-opened", "Türchen 24 geöffnet");

  /** Unlocks door 24. */
  public static final PrefabAction UNLOCK_LAST =
      PrefabAction.of("unlock-last", "Türchen 24 freigeben", AdventCalendarPrefab::unlockLast);

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the advent calendar definition. */
  public AdventCalendarPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored advent calendar.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public AdventCalendarPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Adventskalender mit 24 Türchen als Minigame. Hinter einzelnen Türchen liegen"
        + " Gegenstände anderer Prefabs, z. B. Fotos oder Puzzleteile; Türchen 24 öffnet sich erst"
        + " über die Aktion 'Türchen 24 freigeben'.";
  }

  @Override
  public List<String> aliases() {
    return List.of("advent", "calendar", "kalender", "minigame", "weihnachten");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    List<PrefabPort> ports = new ArrayList<>(REWARDS);
    ports.add(UNLOCK_LAST);
    ports.add(REWARD_FOUND);
    ports.add(LAST_OPENED);
    return ports;
  }

  @Override
  protected boolean isPortAvailable(PrefabInstance instance, PrefabPort port) {
    int index = REWARDS.indexOf(port);
    return index < 0 || index < instance.get(REWARD_COUNT);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    // Handing out rewards is enough of a purpose.
    boolean rewards = REWARDS.stream().anyMatch(slot -> !instance.links(slot).isEmpty());
    return rewards ? List.of() : List.of(REWARD_FOUND, LAST_OPENED);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    State state = STATES.start(context.level(), instance.name(), new State());
    restoredState(context, instance).ifPresent(state::restore);
    List<UIComponent> open = OPEN.start(context.level(), instance.name(), new ArrayList<>());
    List<ArtifactInput<ItemArtifact>> rewards =
        REWARDS.stream().map(slot -> input(context, instance, slot)).toList();

    Entity calendar = context.createEntity(instance.name());
    DecoFactory.applyProp(calendar, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    calendar.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  UIComponent ui =
                      KitaCanvases.open(KitaCanvases.ADVENT, nodes(instance, state, rewards), who);
                  open.add(ui);
                  ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> open.remove(ui));
                  ui.registerCallback(
                      KitaCanvasNodes.EVENT_DOOR,
                      payload -> {
                        if (payload instanceof DialogResponseMessage.IntValue(int number)) {
                          openDoor(context, instance, state, rewards, who, number);
                        }
                      });
                },
                INTERACTION_RADIUS)));
    return List.of(calendar);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    STATES.end(context.level(), instance.name());
    OPEN.end(context.level(), instance.name()).ifPresent(KitaPrefabs::closeAll);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return STATES.get(context.level(), instance.name()).map(State::capture);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private static void openDoor(
      PrefabCreationContext context,
      PrefabInstance instance,
      State state,
      List<ArtifactInput<ItemArtifact>> rewards,
      Entity who,
      int number) {
    if (number < 1 || number > DOORS || state.opened.contains(number)) return;
    if (number == DOORS && isLastLocked(instance, state)) return;
    state.opened.add(number);
    GameSaves.requestSave();
    int reward = rewardAt(instance, number);
    if (reward >= 0 && state.given.add(reward)) {
      Optional<Item> item = rewards.get(reward).value().flatMap(ItemArtifact::create);
      if (item.isPresent()) {
        KitaPrefabs.give(who, item.get());
        fire(context, instance, REWARD_FOUND, who);
      }
    }
    if (number == DOORS) fire(context, instance, LAST_OPENED, who);
  }

  private static void unlockLast(ActionContext context) {
    STATES
        .get(context.level(), context.instance().name())
        .ifPresent(state -> {
          state.lastUnlocked = true;
          GameSaves.requestSave();
        });
  }

  private static boolean isLastLocked(PrefabInstance instance, State state) {
    return instance.get(LAST_LOCKED) && !state.lastUnlocked;
  }

  // Index of the reward behind a door, or -1.
  private static int rewardAt(PrefabInstance instance, int number) {
    for (int index = 0; index < instance.get(REWARD_COUNT); index++) {
      if (instance.get(REWARD_DOORS.get(index)) == number) return index;
    }
    return -1;
  }

  private static List<CanvasNode> nodes(
      PrefabInstance instance, State state, List<ArtifactInput<ItemArtifact>> rewards) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ADVENT,
            "Fridolin hat 24 Türchen gebastelt. Klick eins an!",
            "Hinter manchen Türchen liegt mehr als Schokolade ..."));
    // Real calendars mix the numbers; a fixed seed keeps every door in its place.
    List<Integer> slots = new ArrayList<>(IntStream.range(0, DOORS).boxed().toList());
    Collections.shuffle(slots, new Random(LAYOUT_SEED));
    for (int number = 1; number <= DOORS; number++) {
      int slot = slots.get(number - 1);
      String image = "";
      String text = TEXTS.get(number - 1);
      int reward = rewardAt(instance, number);
      if (reward >= 0) {
        text = instance.get(REWARD_TEXTS.get(reward));
        image = rewards.get(reward).value().map(KitaPrefabs::icon).orElse("");
      }
      if (number == DOORS) text = instance.get(LAST_TEXT);
      KitaCanvasNodes.DoorNode door =
          KitaCanvasNodes.DoorNode.of(
              number,
              state.opened.contains(number),
              number == DOORS && isLastLocked(instance, state),
              image,
              text,
              instance.get(LAST_LOCKED_TEXT));
      door.position(54f + (slot % 8) * 96f, 380f - (slot / 8) * 100f);
      nodes.add(door);
    }
    return nodes;
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties = new ArrayList<>(List.of(POSITION, DECO, REWARD_COUNT));
    for (int index = 0; index < MAX_REWARDS; index++) {
      properties.add(REWARD_DOORS.get(index));
      properties.add(REWARD_TEXTS.get(index));
    }
    properties.addAll(List.of(LAST_LOCKED, LAST_LOCKED_TEXT, LAST_TEXT));
    return List.copyOf(properties);
  }

  /** Doors opened by any player, rewards handed out and whether door 24 was unlocked. */
  private static final class State {
    private final Set<Integer> opened = new TreeSet<>();
    private final Set<Integer> given = new TreeSet<>();
    private boolean lastUnlocked;

    private JsonNode capture() {
      ObjectNode json = JsonNodeFactory.instance.objectNode();
      ArrayNode openedJson = json.putArray("opened");
      opened.forEach(openedJson::add);
      ArrayNode givenJson = json.putArray("given");
      given.forEach(givenJson::add);
      json.put("last-unlocked", lastUnlocked);
      return json;
    }

    private void restore(JsonNode json) {
      json.path("opened").forEach(number -> opened.add(number.asInt()));
      json.path("given").forEach(index -> given.add(index.asInt()));
      lastUnlocked = json.path("last-unlocked").asBoolean();
    }
  }
}
