package rooms.christmaskita.prefabs;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.canvas.CanvasDefinition;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PieceNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.SlotNode;
import rooms.christmaskita.canvas.KitaStationNodes;
import rooms.christmaskita.canvas.KitaStationNodes.DieNode;
import rooms.christmaskita.canvas.KitaStationNodes.FieldNode;
import rooms.christmaskita.canvas.KitaStationNodes.FigureNode;
import rooms.christmaskita.canvas.KitaStationNodes.TileNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side minigame at a station once its item is back: rolling the die at the board game table
 * (rule play), dressing up the children at the clothes rack (role play) or setting the photo in the
 * picture frame right.
 *
 * <p>The minigame takes the place of the item receptacle after the item was put there: it stands at
 * the same spot with the same look, starts through {@link #START} and is played again by
 * interacting with it until someone finished it. The first finish raises {@link #DONE}, e.g. to
 * stamp the station or open a door; afterwards the station only shows its done text.
 *
 * <p>As in the other Kita minigames, the client checks the game on its board and only reports the
 * outcome through {@link KitaCanvasNodes#EVENT_DONE}; the server trusts it.
 */
public final class KitaMinigamePrefab extends Prefab {

  static final String TYPE = "kita-minigame";
  private static final String DISPLAY_NAME = "Kita-Minispiel";
  static final String DICE = "Würfelglück";
  static final String DRESS = "Verkleiden";
  static final String PHOTO = "Foto zurechtrücken";
  private static final String STATE_DONE = "done";
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final String PHOTO_IMAGE = "rooms/christmasKita/images/photo_nature.png";
  // The square middle of the 300x224 photo is cut into the tiles.
  private static final int PHOTO_CROP_X = 38;
  private static final int PHOTO_CROP_SIZE = 224;
  private static final InstanceState<boolean[]> DONE_STATE = new InstanceState<>();

  /** Position of the station. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the station, the same as of the receptacle it replaces. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.TableLong);

  /** Which minigame it is. */
  public static final PrefabProperty<String> MODE =
      PrefabProperty.selection("mode", "Minispiel", DICE, List.of(DICE, DRESS, PHOTO));

  /** Text of the station once the minigame was finished. */
  public static final PrefabProperty<String> DONE_TEXT =
      PrefabProperty.string(
          "done-text", "Text nach dem Minispiel", "Geschafft!", v -> !v.isBlank());

  /**
   * Opens the minigame for the player who caused it; without a player nothing happens. An inactive
   * minigame ignores it, so it is linked to the receptacle's placed event, whose earlier links
   * activate the minigame first.
   */
  public static final PrefabAction START =
      PrefabAction.of("start", "Minispiel starten", KitaMinigamePrefab::start);

  /** Raised when a player finished the minigame for the first time. */
  public static final PrefabEvent<Entity> DONE = PrefabEvent.withPlayer("done", "Geschafft");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, MODE, DONE_TEXT);

  /** Creates the minigame definition. */
  public KitaMinigamePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored minigame.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public KitaMinigamePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein kurzes Minispiel an einer Station, nachdem ihr Gegenstand abgelegt wurde:"
        + " Würfelglück, Verkleiden oder Foto zurechtrücken. Lässt sich bis zum Erfolg neu starten.";
  }

  @Override
  public List<String> aliases() {
    return List.of("minigame", "minispiel", "würfel", "verkleiden", "foto");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(START, DONE);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(DONE);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(START);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    boolean[] done = DONE_STATE.start(context.level(), instance.name(), new boolean[1]);
    done[0] =
        restoredState(context, instance).map(s -> s.path(STATE_DONE).asBoolean()).orElse(false);
    Entity station = context.createEntity(instance.name());
    DecoFactory.applyProp(station, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    station.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (done[0]) {
                    DialogFactory.showDialogDialog(value(instance, DONE_TEXT), () -> {}, who.id());
                  } else {
                    play(context, instance, done, who);
                  }
                },
                INTERACTION_RADIUS)));
    return List.of(station);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    DONE_STATE.end(context.level(), instance.name());
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return DONE_STATE
        .get(context.level(), instance.name())
        .filter(done -> done[0])
        .map(done -> JsonNodeFactory.instance.objectNode().put(STATE_DONE, true));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private static void start(ActionContext context) {
    context
        .player()
        .ifPresent(player -> {
          PrefabCreationContext creation = context.creationContext();
          PrefabInstance instance = context.instance();
          // The item was just put into the receptacle; its inventory would stay open behind the
          // intro.
          UIUtils.closeDialogs(DialogType.DefaultTypes.DUAL_INVENTORY, player);
          boolean[] done = DONE_STATE.get(creation.level(), instance.name()).orElseThrow();
          play(creation, instance, done, player);
        });
  }

  // Shows the intro, then the board; the first finish raises DONE after the done sentence.
  private static void play(
      PrefabCreationContext context, PrefabInstance instance, boolean[] done, Entity who) {
    Game game = game(instance.get(MODE));
    DialogFactory.showDialogDialog(
        KitaText.key("ablagespiele." + game.key() + "-intro"),
        () -> {
          UIComponent ui = KitaCanvases.open(game.canvas(), game.nodes(), who);
          ui.registerCallback(
              KitaCanvasNodes.EVENT_DONE,
              payload -> {
                UIUtils.closeDialog(ui, true);
                boolean first = !done[0];
                done[0] = true;
                DialogFactory.showDialogDialog(
                    KitaText.key("ablagespiele." + game.key() + "-done"),
                    () -> {
                      if (first) fire(context, instance, DONE, who);
                    },
                    who.id());
              });
        },
        who.id());
  }

  /**
   * One minigame as it is opened.
   *
   * @param key part of its text keys, e.g. "dice"
   * @param canvas its board
   * @param nodes the nodes on the board
   */
  private record Game(String key, CanvasDefinition canvas, List<CanvasNode> nodes) {}

  // Rolls and the photo are mixed anew on every opening.
  private static Game game(String mode) {
    return switch (mode) {
      case DICE ->
          new Game("dice", KitaCanvases.DICE, dice(ThreadLocalRandom.current().nextLong()));
      case DRESS -> new Game("dress", KitaCanvases.DRESS, dress());
      case PHOTO ->
          new Game("photo", KitaCanvases.PHOTO, photo(ThreadLocalRandom.current().nextLong()));
      default -> throw new IllegalArgumentException("Unknown minigame: " + mode);
    };
  }

  // The fields wind in rows of seven from the top left; the die lies on the right.
  private static List<CanvasNode> dice(long seed) {
    int[] rolls = KitaStationNodes.rolls(seed);
    int fields = KitaStationNodes.fields(rolls);
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.MEMORY,
            KitaText.key("ablagespiele.dice-help"),
            KitaText.key("ablagespiele.dice-message")));
    int perRow = 7;
    for (int index = 0; index < fields; index++) {
      int row = index / perRow;
      int column = row % 2 == 0 ? index % perRow : perRow - 1 - index % perRow;
      nodes.add(
          FieldNode.of(index, index == fields - 1).position(60f + column * 88f, 390f - row * 110f));
    }
    nodes.add(DieNode.of(rolls).position(690f, 230f));
    return nodes;
  }

  /**
   * A child of the dress-up game.
   *
   * @param name name of the child, also the name of its sprite sheet
   * @param hat kind of hat its role needs, also the name of the hat picture
   */
  private record Child(String name, String hat) {}

  private static List<CanvasNode> dress() {
    // The children of the magic school scene; the hats come out of the item in another order.
    List<Child> children =
        List.of(new Child("pia", "crown"), new Child("noah", "top"), new Child("elin", "wizard"));
    List<String> hats = List.of("wizard", "crown", "top");
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM,
            KitaText.key("ablagespiele.dress-help"),
            KitaText.key("ablagespiele.dress-message")));
    Color paper = Color.valueOf("fffaf0ff");
    for (int i = 0; i < children.size(); i++) {
      Child child = children.get(i);
      float x = 110f + i * 230f;
      nodes.add(
          FigureNode.of(
                  i,
                  "character/kita_" + child.name() + "/kita_" + child.name() + ".png",
                  KitaText.key("ablagespiele.dress-" + child.name()),
                  KitaText.key("ablagespiele.dress-role-" + child.hat()))
              .position(x, 90f));
      nodes.add(
          SlotNode.of(i, child.hat(), KitaText.key("ablagespiele.dress-slot"), 170f, 76f, paper)
              .position(x, 300f));
    }
    for (int i = 0; i < hats.size(); i++) {
      String hat = hats.get(i);
      nodes.add(
          PieceNode.of(
                  i,
                  hat,
                  KitaText.key("ablagespiele.dress-hat-" + hat),
                  "rooms/christmasKita/items/hat_" + hat + ".png",
                  paper,
                  170f,
                  64f)
              .wrongText(KitaText.key("ablagespiele.dress-wrong"))
              .position(110f + i * 230f, 410f));
    }
    return nodes;
  }

  // The photo lies two by two in the middle of the board, mixed up.
  private static List<CanvasNode> photo(long seed) {
    int[][] mixed = KitaStationNodes.mixPhoto(seed);
    float size = 150f;
    float left = (KitaCanvasNodes.BOARD_WIDTH - 2f * size) / 2f;
    float bottom = 120f;
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM,
            KitaText.key("ablagespiele.photo-help"),
            KitaText.key("ablagespiele.photo-message")));
    for (int piece = 0; piece < KitaStationNodes.TILES; piece++) {
      int slot = mixed[0][piece];
      nodes.add(
          TileNode.of(
                  piece, slot, mixed[1][piece], PHOTO_IMAGE, PHOTO_CROP_X, PHOTO_CROP_SIZE, size)
              .position(left + (slot % 2) * size, bottom + (1 - slot / 2) * size));
    }
    return nodes;
  }
}
