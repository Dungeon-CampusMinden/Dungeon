package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.Game;
import engine.components.VelocityComponent;
import engine.level.elements.ILevel;
import engine.level.elements.tile.DoorTile;
import engine.utils.Direction;
import engine.utils.Point;
import engine.utils.Vector2;
import feature.components.CollideComponent;
import feature.entities.NPCFactory;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.ActionContext;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.systems.EventScheduler;
import feature.utils.EntityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side character that speaks to the players once and then leaves, e.g. the head of the Kita
 * greeting the player after the intro or Fridolin running off to his elf door.
 *
 * <p>{@link #SPEAK} (or talking to the character) shows its dialogs one after another. Once the
 * first player read the last one, the character walks along its waypoints and is removed at the
 * last waypoint as soon as no player can see it there. It does not come back after loading.
 */
public final class LeavingNpcPrefab extends Prefab {

  /** Highest number of dialogs. */
  public static final int MAX_DIALOGS = 4;

  /** Highest number of waypoints. */
  public static final int MAX_WAYPOINTS = 7;

  static final String TYPE = "leaving-npc";
  private static final String DISPLAY_NAME = "Abgehende Figur";
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final float WAYPOINT_REACHED = 0.2f;
  private static final long TICK_MS = 30;
  private static final long DOOR_RETRY_MS = TICK_MS * 10;
  // Half the visible area around a hero in tiles, plus a margin for the sprite.
  private static final float VIEW_HALF_WIDTH = 14.5f;
  private static final float VIEW_HALF_HEIGHT = 8.5f;
  private static final String STATE_GONE = "gone";
  private static final String KITA_LEADER = "Kita-Leiterin";
  private static final String FRIDOLIN = "Fridolin";
  private static final InstanceState<Walk> WALKS = new InstanceState<>();

  /** Raised once the first player read the last dialog, before the character walks off. */
  public static final PrefabEvent<Void> SPOKEN = PrefabEvent.signal("spoken", "Ausgeredet");

  /** Raised once the character left. */
  public static final PrefabEvent<Void> LEFT = PrefabEvent.signal("left", "Gegangen");

  /** Lets the character speak to the triggering players and leave afterwards. */
  public static final PrefabAction SPEAK =
      PrefabAction.of("speak", "Ansprechen", LeavingNpcPrefab::speak);

  /** Start position. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the character. */
  public static final PrefabProperty<String> CHARACTER =
      PrefabProperty.selection(
          "character",
          "Figur",
          "Wizard",
          List.of("Wizard", "Knight", "Villager", "Rogue", KITA_LEADER, FRIDOLIN));

  /** Walking speed in tiles per second. */
  public static final PrefabProperty<Integer> SPEED =
      PrefabProperty.integer("speed", "Tempo", 4, 1, 10);

  /** Number of dialogs. */
  public static final PrefabProperty<Integer> DIALOG_COUNT =
      PrefabProperty.integer("dialog-count", "Anzahl Dialoge", 1, 1, MAX_DIALOGS);

  /** Dialog scripts, shown in order. */
  public static final List<PrefabProperty<String>> DIALOGS =
      KitaPrefabs.texts(DIALOG_COUNT, MAX_DIALOGS, "dialog", "Dialog", i -> "Hallo!");

  /** Number of waypoints. */
  public static final PrefabProperty<Integer> WAYPOINT_COUNT =
      PrefabProperty.integer("waypoint-count", "Anzahl Wegpunkte", 1, 1, MAX_WAYPOINTS);

  /** Waypoints of the way out for the center of the character, walked in straight lines. */
  public static final List<PrefabProperty<Point>> WAYPOINTS = waypoints();

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the leaving character definition. */
  public LeavingNpcPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored character.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public LeavingNpcPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Eine Figur, die die Spielenden einmal anspricht (z. B. nach dem Intro) und danach"
        + " über ihre Wegpunkte davonläuft. Am letzten Wegpunkt verschwindet sie, sobald niemand"
        + " sie mehr sieht.";
  }

  @Override
  public List<String> aliases() {
    return List.of("npc", "begrüßung", "leitung", "greeter");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(SPEAK, SPOKEN, LEFT);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(SPEAK);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    boolean gone =
        restoredState(context, instance).map(s -> s.path(STATE_GONE).asBoolean()).orElse(false);
    Walk walk = WALKS.start(context.level(), instance.name(), new Walk());
    walk.gone = gone;
    if (gone) return List.of();
    Entity npc = context.createEntity(instance.name());
    String character = value(instance, CHARACTER);
    NPCFactory.createNPC(npc, value(instance, POSITION), sprite(character));
    // The Kita characters stand in the middle of a 1.6 tiles wide sprite, the others fill one.
    float left = character.equals(KITA_LEADER) || character.equals(FRIDOLIN) ? 0.4f : 0.1f;
    npc.remove(CollideComponent.class);
    npc.add(new CollideComponent(Vector2.of(left, 0.1f), Vector2.of(0.8f, 0.8f)).isSolid(true));
    npc.add(new VelocityComponent(value(instance, SPEED)));
    KitaPrefabs.face(npc, Direction.DOWN);
    npc.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> talk(context, instance, walk, self, List.of(who)),
                INTERACTION_RADIUS)));
    walk.npc = npc;
    return List.of(npc);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    // Once spoken, the character counts as gone: after loading, it does not greet again.
    return WALKS
        .get(context.level(), instance.name())
        .filter(walk -> walk.spoken || walk.gone)
        .map(walk -> JsonNodeFactory.instance.objectNode().put(STATE_GONE, true));
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    WALKS
        .end(context.level(), instance.name())
        .filter(walk -> walk.timer != null)
        .ifPresent(walk -> EventScheduler.cancelAction(walk.timer));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
    for (int i = 0; i < instance.get(WAYPOINT_COUNT); i++) {
      feedback.point(instance.get(WAYPOINTS.get(i)), instance.name() + " " + (i + 1));
    }
  }

  private static void speak(ActionContext context) {
    PrefabInstance instance = context.instance();
    WALKS
        .get(context.level(), instance.name())
        .filter(walk -> walk.npc != null)
        .ifPresent(
            walk -> talk(context.creationContext(), instance, walk, walk.npc, context.players()));
  }

  private static void talk(
      PrefabCreationContext context,
      PrefabInstance instance,
      Walk walk,
      Entity npc,
      List<Entity> players) {
    if (walk.spoken) return;
    walk.spoken = true;
    for (Entity player : players) {
      KitaPrefabs.face(npc, KitaPrefabs.directionTo(npc, player));
      say(context, instance, walk, player, 0);
    }
  }

  private static void say(
      PrefabCreationContext context, PrefabInstance instance, Walk walk, Entity who, int index) {
    DialogFactory.showDialogDialog(
        instance.get(DIALOGS.get(index)),
        () -> {
          if (index + 1 < instance.get(DIALOG_COUNT)) {
            say(context, instance, walk, who, index + 1);
          } else if (!walk.walking) {
            fire(context, instance, SPOKEN, null);
            leave(context, instance, walk);
          }
        },
        who.id());
  }

  private static void leave(PrefabCreationContext context, PrefabInstance instance, Walk walk) {
    if (walk.walking || walk.npc == null) return;
    walk.walking = true;
    Entity npc = walk.npc;
    npc.remove(InteractionComponent.class);
    // Players must not block the way out. The collider stays for the walls: without it, they are
    // checked at the lower left corner of the sprite, which keeps a wide sprite out of doors.
    npc.fetch(CollideComponent.class).ifPresent(cc -> cc.isSolid(false));
    npc.fetch(VelocityComponent.class).ifPresent(vc -> vc.kinematic(true));
    tick(context, instance, walk, npc);
  }

  // Steers the character every few milliseconds; its velocity carries it in between.
  private static void tick(
      PrefabCreationContext context, PrefabInstance instance, Walk walk, Entity npc) {
    step(context, instance, walk, npc);
    if (!walk.gone) {
      walk.timer = EventScheduler.scheduleAction(() -> tick(context, instance, walk, npc), TICK_MS);
    }
  }

  private static void step(
      PrefabCreationContext context, PrefabInstance instance, Walk walk, Entity npc) {
    if (walk.gone) return;
    Point position = EntityUtils.getPosition(npc);
    if (walk.next >= instance.get(WAYPOINT_COUNT)) {
      if (seen(position)) return;
      walk.gone = true;
      walk.npc = null;
      Game.remove(npc);
      fire(context, instance, LEFT, null);
      if (walk.door != null) closeBehind(walk.door);
      return;
    }
    Point target = instance.get(WAYPOINTS.get(walk.next));
    // A closed door on the way opens for the character and closes again behind it.
    if (walk.door == null) {
      context
          .level()
          .tileAt(target)
          .filter(DoorTile.class::isInstance)
          .map(DoorTile.class::cast)
          .filter(door -> !door.isOpen())
          .ifPresent(door -> {
            door.open();
            walk.door = door;
          });
    }
    Vector2 offset = position.vectorTo(target);
    if (offset.length() < WAYPOINT_REACHED) {
      walk.next++;
      if (walk.door != null && !walk.door.coordinate().equals(target.toCoordinate())) {
        closeBehind(walk.door);
        walk.door = null;
      }
      npc.fetch(VelocityComponent.class).ifPresent(vc -> vc.currentVelocity(Vector2.ZERO));
      return;
    }
    npc.fetch(VelocityComponent.class)
        .ifPresent(vc -> vc.currentVelocity(offset.normalize().scale(vc.maxSpeed())));
  }

  // Waits until no player stands in the doorway, so nobody is shut in the door.
  private static void closeBehind(DoorTile door) {
    boolean blocked =
        Game.allPlayers()
            .map(EntityUtils::getPosition)
            .anyMatch(hero -> door.coordinate().equals(hero.toCoordinate()));
    if (blocked) EventScheduler.scheduleAction(() -> closeBehind(door), DOOR_RETRY_MS);
    else door.close();
  }

  private static boolean seen(Point position) {
    return Game.allPlayers()
        .map(EntityUtils::getPosition)
        .anyMatch(hero ->
            Math.abs(hero.x() - position.x()) < VIEW_HALF_WIDTH
                && Math.abs(hero.y() - position.y()) < VIEW_HALF_HEIGHT);
  }

  private static String sprite(String character) {
    return switch (character) {
      case "Knight" -> "character/knight";
      case "Villager" -> "character/char03";
      case "Rogue" -> "character/rogue";
      case KITA_LEADER -> "character/kita_tannberg";
      case FRIDOLIN -> "character/kita_fridolin";
      default -> "character/wizard";
    };
  }

  private static List<PrefabProperty<Point>> waypoints() {
    List<PrefabProperty<Point>> points = new ArrayList<>(MAX_WAYPOINTS);
    for (int index = 0; index < MAX_WAYPOINTS; index++) {
      int number = index + 1;
      points.add(
          PrefabProperty.point("waypoint-" + number, "Wegpunkt " + number, new Point(0, 0))
              .visibleWhen(values -> WAYPOINT_COUNT.get(values) >= number));
    }
    return List.copyOf(points);
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties =
        new ArrayList<>(List.of(POSITION, CHARACTER, SPEED, DIALOG_COUNT));
    properties.addAll(DIALOGS);
    properties.add(WAYPOINT_COUNT);
    properties.addAll(WAYPOINTS);
    return List.copyOf(properties);
  }

  /** Runtime state of one character. */
  private static final class Walk {
    private Entity npc;
    private boolean spoken;
    private boolean walking;
    private boolean gone;
    private int next;
    private EventScheduler.ScheduledAction timer;
    private DoorTile door;
  }
}
