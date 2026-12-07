package rooms.christmaskita.prefabs;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.level.elements.ILevel;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasUI;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.prefabs.ActionContext;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaGameNodes.HanoiNode;
import rooms.christmaskita.canvas.KitaGameNodes.SlideNode;
import rooms.christmaskita.canvas.KitaGameNodes.SpotNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ButtonNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PieceNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.SlotNode;

/**
 * Server-side consequence of a wrong answer that fits the situation: Fridolin breaks something, and
 * the player puts it right again in a minigame before going on, e.g. the torn sketch of the Lego
 * scene. The minigame can not be closed.
 *
 * <p>A repair has up to {@link #MAX_STAGES} stages, each with its own minigame and texts. Every
 * start of a player takes the next stage, the last one repeats; so later mistakes in a scene can
 * lead to other, e.g. easier, minigames. Link a wrong answer to {@link #START} and {@link #DONE}
 * back to what continues, e.g. Ask Again of the same scene.
 */
public final class RepairPrefab extends Prefab {

  static final String TYPE = "repair";
  private static final String DISPLAY_NAME = "Wiedergutmachung";
  static final String SKETCH = "Fahrzeugskizze";
  static final String INVITATION = "Einladung";
  static final String TOWER = "Zapfenturm";
  static final String TRACK = "Rundkurs";
  static final String DEN = "Höhle";
  static final String POSTER = "Plakat";
  static final String CAPE = "Umhang suchen";
  static final String BRICK_LABEL = "Kistenetikett";
  static final String BRICK = "Stein suchen";
  static final String BOARD = "Spielbrett";
  static final String DICE = "Würfel suchen";
  static final String SIGN = "Laufbahn-Schild";
  static final String HAT = "Mütze suchen";

  /** Highest number of stages. */
  public static final int MAX_STAGES = 3;

  private static final float PIECE_W = 170f;
  private static final float PIECE_H = 66f;
  private static final float SLOT_W = 180f;
  private static final float SLOT_H = 76f;
  // Free places for loose pieces, left and right of the puzzle.
  private static final float[][] TRAY = {
    {25f, 380f}, {665f, 380f}, {25f, 290f}, {665f, 290f},
    {25f, 200f}, {665f, 200f}, {25f, 110f}, {665f, 110f}
  };
  private static final InstanceState<Set<Integer>> RUNNING = new InstanceState<>();
  // How often every player started the repair; picks the stage.
  private static final InstanceState<Map<Integer, Integer>> STARTS = new InstanceState<>();

  /** Number of stages. */
  public static final PrefabProperty<Integer> STAGES =
      PrefabProperty.integer("stages", "Anzahl Stufen", 1, 1, MAX_STAGES);

  /** Minigame of every stage. */
  public static final List<PrefabProperty<String>> MODES = modes();

  /** What Fridolin did, shown before the minigame of every stage. */
  public static final List<PrefabProperty<String>> INTROS =
      KitaPrefabs.texts(
          STAGES, MAX_STAGES, "intro", "Text davor", i -> "Fridolin hat etwas kaputt gemacht!");

  /** Text after the minigame of every stage. */
  public static final List<PrefabProperty<String>> DONE_TEXTS =
      KitaPrefabs.texts(
          STAGES,
          MAX_STAGES,
          "done-text",
          "Text danach",
          i -> "Wieder heil. Versuch es noch einmal!");

  /** Raised when a player finished the repair. */
  public static final PrefabEvent<Entity> DONE = PrefabEvent.withPlayer("done", "Erledigt");

  /** Starts the repair for the triggering player, or for every player. */
  public static final PrefabAction START =
      PrefabAction.of("start", "Wiedergutmachung starten", RepairPrefab::start);

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the repair definition. */
  public RepairPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored repair.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public RepairPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Wiedergutmachung nach einer falschen Antwort: Fridolin macht etwas kaputt, das zur"
        + " Situation passt, und man bringt es in einem Minigame wieder in Ordnung, z. B. die"
        + " zerrissene Fahrzeugskizze. Mit mehreren Stufen kommt bei jedem Start die nächste.";
  }

  @Override
  public List<String> aliases() {
    return List.of("repair", "reparieren", "streich", "legespiel", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(START, DONE);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(START);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    RUNNING.start(context.level(), instance.name(), new HashSet<>());
    STARTS.start(context.level(), instance.name(), new HashMap<>());
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    RUNNING.end(context.level(), instance.name());
    STARTS.end(context.level(), instance.name());
  }

  private static void start(ActionContext context) {
    PrefabInstance instance = context.instance();
    Set<Integer> running = RUNNING.get(context.level(), instance.name()).orElse(null);
    Map<Integer, Integer> starts = STARTS.get(context.level(), instance.name()).orElse(null);
    if (running == null || starts == null) return;
    for (Entity player : context.players()) {
      if (!running.add(player.id())) continue;
      int stage = Math.min(starts.merge(player.id(), 1, Integer::sum), instance.get(STAGES)) - 1;
      DialogFactory.showDialogDialog(
          instance.get(INTROS.get(stage)),
          () -> {
            UIComponent ui =
                KitaCanvases.open(
                    KitaCanvases.REPAIR, nodes(instance.get(MODES.get(stage))), player);
            ui.registerCallback(CanvasUI.EVENT_CLOSE, payload -> {});
            ui.registerCallback(
                KitaCanvasNodes.EVENT_DONE,
                payload -> {
                  if (!running.remove(player.id())) return;
                  UIUtils.closeDialog(ui, true);
                  DialogFactory.showDialogDialog(
                      instance.get(DONE_TEXTS.get(stage)),
                      () -> fire(context.creationContext(), instance, DONE, player),
                      player.id());
                });
          },
          player.id());
    }
  }

  /**
   * A slot of a layout.
   *
   * @param x left edge in pixels
   * @param y bottom edge in pixels
   * @param kind kind of piece the slot takes
   * @param hint text shown while the slot is empty
   * @param tint color of the slot
   */
  private record Slot(float x, float y, String kind, String hint, Color tint) {}

  /**
   * A loose piece of a layout.
   *
   * @param kind kind of slot the piece fits
   * @param label text on the piece
   * @param icon icon of the piece
   * @param color color of the piece
   * @param wrong text shown when the piece is put in a wrong slot
   */
  private record Piece(String kind, String label, String icon, Color color, String wrong) {}

  static List<CanvasNode> nodes(String mode) {
    String help;
    KitaCanvasNodes.Style style = KitaCanvasNodes.Style.ROOM;
    List<Slot> slots;
    List<Piece> pieces;
    float slotW = SLOT_W;
    float slotH = SLOT_H;
    float pieceW = PIECE_W;
    float pieceH = PIECE_H;
    Color blue = Color.valueOf("5b8fd6ff");
    Color orange = Color.valueOf("f0a04bff");
    Color paper = Color.valueOf("fffaf0ff");
    Color wood = Color.valueOf("c79a63ff");
    switch (mode) {
      case INVITATION -> {
        help = key("invitation.help");
        slots =
            List.of(
                new Slot(340, 380, "question", key("invitation.question-slot"), paper),
                new Slot(240, 280, "wand", key("invitation.wand-slot"), paper),
                new Slot(440, 280, "cape", key("invitation.cape-slot"), paper),
                new Slot(340, 180, "names", key("invitation.names-slot"), paper));
        pieces =
            List.of(
                new Piece("question", key("invitation.question"), "", paper, ""),
                new Piece(
                    "wand", key("invitation.wand"), "items/rpg/item_stick_wizardly.png", paper, ""),
                new Piece(
                    "cape", key("invitation.cape"), "items/rpg/armor_chest_gold.png", paper, ""),
                new Piece("names", key("invitation.names"), "", paper, ""),
                new Piece("none", key("invitation.wait"), "", paper, key("invitation.wait-wrong")));
      }
      case TOWER -> {
        return List.of(
            KitaCanvasNodes.BoardNode.of(style, key("tower.help"), key("tower.message")),
            HanoiNode.of(4).position(70f, 110f));
      }
      case POSTER -> {
        return slide("poster", style);
      }
      case BRICK_LABEL -> {
        return slide("brick-label", style);
      }
      case SIGN -> {
        return slide("sign", KitaCanvasNodes.Style.SNOWFIELD);
      }
      case CAPE -> {
        return search(
            "cape",
            style,
            "items/rpg/armor_chest_gold.png",
            3,
            "items/rpg/item_paper_map.png",
            "items/rpg/item_sack.png",
            "items/rpg/item_stick_wizardly.png",
            "items/rpg/item_torch.png",
            "items/rpg/item_mirror.png",
            "items/rpg/armor_helmet_crusty.png");
      }
      case BRICK -> {
        return search(
            "brick",
            style,
            "items/rpg/item_gem_sapphire.png",
            4,
            "items/rpg/item_sack.png",
            "items/rpg/item_paper_map.png",
            "items/rpg/item_sack.png",
            "items/rpg/item_mirror.png",
            "items/rpg/item_stick.png",
            "items/rpg/item_torch.png");
      }
      case DICE -> {
        return search(
            "dice",
            style,
            "items/rpg/item_gem_quartz.png",
            1,
            "items/rpg/item_stick.png",
            "items/rpg/item_torch.png",
            "items/rpg/item_paper_map.png",
            "items/rpg/item_sack.png",
            "items/rpg/armor_helmet_crusty.png",
            "items/rpg/item_mirror.png");
      }
      case HAT -> {
        return search(
            "hat",
            KitaCanvasNodes.Style.SNOWFIELD,
            "items/rpg/armor_helmet_crusty.png",
            5,
            "items/rpg/item_paper_map.png",
            "items/rpg/item_sack.png",
            "items/rpg/item_stick.png",
            "items/rpg/item_mirror.png",
            "items/rpg/item_torch.png",
            "items/rpg/item_stick_wizardly.png");
      }
      case BOARD -> {
        help = key("board.help");
        String[][] colors = {
          {"red", "e06060ff"}, {"blue", "5b8fd6ff"}, {"yellow", "f0d04bff"}, {"green", "6cbf6cff"}
        };
        slots = new ArrayList<>();
        List<Piece> figures = new ArrayList<>();
        for (int i = 0; i < colors.length; i++) {
          Color color = Color.valueOf(colors[i][1]);
          for (int j = 0; j < 2; j++) {
            slots.add(
                new Slot(
                    205 + j * 220,
                    380 - i * 90,
                    colors[i][0],
                    key("board.house-" + colors[i][0]),
                    color));
          }
        }
        // Mixed so that no figure starts next to its own house.
        int[] order = {2, 0, 3, 1, 1, 3, 0, 2};
        for (int i : order) {
          figures.add(
              new Piece(
                  colors[i][0],
                  key("board.figure-" + colors[i][0]),
                  "",
                  Color.valueOf(colors[i][1]),
                  key("board.wrong")));
        }
        pieces = figures;
      }
      case TRACK -> {
        help = key("track.help");
        style = KitaCanvasNodes.Style.SNOWFIELD;
        Color plate = Color.valueOf("dfe9f3ff");
        slotW = 140f;
        slotH = 70f;
        pieceW = 130f;
        pieceH = 60f;
        String corner = key("track.corner");
        String straight = key("track.straight");
        slots =
            List.of(
                new Slot(210, 370, "corner", corner, plate),
                new Slot(355, 370, "straight", straight, plate),
                new Slot(500, 370, "corner", corner, plate),
                new Slot(210, 280, "straight", straight, plate),
                new Slot(500, 280, "straight", straight, plate),
                new Slot(210, 190, "corner", corner, plate),
                new Slot(355, 190, "bench", key("track.pause"), plate),
                new Slot(500, 190, "corner", corner, plate));
        pieces = new ArrayList<>();
        for (int i = 0; i < 4; i++)
          pieces.add(new Piece("corner", corner, "", plate, key("track.corner-wrong")));
        for (int i = 0; i < 3; i++)
          pieces.add(new Piece("straight", straight, "", plate, key("track.straight-wrong")));
        pieces.add(new Piece("bench", key("track.bench"), "", wood, key("track.bench-wrong")));
      }
      case DEN -> {
        return den(paper, wood);
      }
      default -> {
        help = key("sketch.help");
        String cab = key("sketch.cab");
        String bed = key("sketch.bed");
        String wheel = key("sketch.wheel");
        String wheelWrong = key("sketch.wheel-wrong");
        slots =
            List.of(
                new Slot(200, 300, "cab", cab, blue),
                new Slot(390, 300, "bed", bed, orange),
                new Slot(390, 390, "cargo", key("sketch.cargo-slot"), orange),
                new Slot(200, 205, "wheel", wheel, Color.GRAY),
                new Slot(390, 205, "wheel", wheel, Color.GRAY));
        pieces =
            List.of(
                new Piece("cab", cab, "", blue, key("sketch.cab-wrong")),
                new Piece("bed", bed, "", orange, key("sketch.bed-wrong")),
                new Piece("cargo", key("sketch.cargo"), "", orange, key("sketch.cargo-wrong")),
                new Piece("wheel", wheel, "", Color.GRAY, wheelWrong),
                new Piece("wheel", wheel, "", Color.GRAY, wheelWrong),
                new Piece(
                    "none",
                    key("sketch.manual"),
                    "items/rpg/item_scroll.png",
                    paper,
                    key("sketch.manual-wrong")));
      }
    }
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(KitaCanvasNodes.BoardNode.of(style, help, key("lay-message")));
    for (int i = 0; i < slots.size(); i++) {
      Slot slot = slots.get(i);
      nodes.add(
          SlotNode.of(i, slot.kind(), slot.hint(), slotW, slotH, slot.tint())
              .position(slot.x(), slot.y()));
    }
    for (int i = 0; i < pieces.size(); i++) {
      Piece piece = pieces.get(i);
      float[] place = TRAY[i % TRAY.length];
      nodes.add(
          PieceNode.of(i, piece.kind(), piece.label(), piece.icon(), piece.color(), pieceW, pieceH)
              .wrongText(piece.wrong())
              .position(place[0], place[1]));
    }
    return nodes;
  }

  /**
   * Free build of a den on a meadow: the material may go into any patch, no picture to copy. The
   * build is done once at least three pieces lie on the meadow.
   *
   * @param paper color of the cloth pieces
   * @param wood color of the branches
   * @return the nodes of the build
   */
  private static List<CanvasNode> den(Color paper, Color wood) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM, key("den.help"), key("den.message")));
    float cellW = 140f;
    float cellH = 80f;
    for (int i = 0; i < 9; i++) {
      nodes.add(
          SlotNode.cell(i, cellW, cellH, false)
              .position(220f + (i % 3) * cellW, 370f - (i / 3) * cellH));
    }
    List<Piece> pieces =
        List.of(
            new Piece("", key("den.branch"), "items/rpg/item_stick.png", wood, ""),
            new Piece("", key("den.cloth"), "items/rpg/item_paper_map.png", paper, ""),
            new Piece("", key("den.pillow"), "items/rpg/item_sack.png", paper, ""),
            new Piece("", key("den.branch"), "items/rpg/item_stick.png", wood, ""),
            new Piece("", key("den.cloth"), "items/rpg/item_paper_map.png", paper, ""),
            new Piece("", key("den.pillow"), "items/rpg/item_sack.png", paper, ""));
    for (int i = 0; i < pieces.size(); i++) {
      Piece piece = pieces.get(i);
      float[] place = TRAY[i];
      nodes.add(
          PieceNode.of(i, piece.kind(), piece.label(), piece.icon(), piece.color(), 130f, 66f)
              .position(place[0], place[1]));
    }
    // Between the field and the message; it shows once three pieces lie on the field.
    nodes.add(ButtonNode.of(ButtonNode.MODE_BUILT, key("den.done"), 3).position(320f, 135f));
    return nodes;
  }

  // Transport key of a repair text; the client shows it in its own language.
  private static String key(String key) {
    return KitaText.key("repair." + key);
  }

  /**
   * Sliding puzzle on a board: tiles that read a word once in order.
   *
   * <p>Help, word and shuffled start order are texts under {@code repair.<name>}, so every language
   * has its own word.
   *
   * @param name name of the puzzle's texts
   * @param style look of the board
   * @return the nodes of the puzzle
   */
  private static List<CanvasNode> slide(String name, KitaCanvasNodes.Style style) {
    return List.of(
        KitaCanvasNodes.BoardNode.of(style, key(name + ".help"), key("slide-message")),
        SlideNode.of(key(name + ".word"), key(name + ".start")).position(274f, 104f));
  }

  /**
   * Search on a board: six hiding places, one of them hides what is looked for.
   *
   * <p>Help and the title and text of every place are texts under {@code repair.<name>}.
   *
   * @param name name of the search's texts
   * @param style look of the board
   * @param found icon shown when the right place is found
   * @param hidden index of the place that hides what is looked for
   * @param icons icon of every place
   * @return the nodes of the puzzle
   */
  private static List<CanvasNode> search(
      String name, KitaCanvasNodes.Style style, String found, int hidden, String... icons) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(KitaCanvasNodes.BoardNode.of(style, key(name + ".help"), key("search-message")));
    for (int i = 0; i < icons.length; i++) {
      String place = name + ".place-" + (i + 1);
      nodes.add(
          SpotNode.of(i, key(place), icons[i], key(place + "-text"), i == hidden)
              .found(found)
              .position(105f + (i % 3) * 230f, 300f - (i / 3) * 180f));
    }
    return nodes;
  }

  private static List<PrefabProperty<String>> modes() {
    List<String> choices =
        List.of(
            SKETCH,
            INVITATION,
            TOWER,
            TRACK,
            DEN,
            POSTER,
            CAPE,
            BRICK_LABEL,
            BRICK,
            BOARD,
            DICE,
            SIGN,
            HAT);
    List<PrefabProperty<String>> modes = new ArrayList<>(MAX_STAGES);
    for (int index = 0; index < MAX_STAGES; index++) {
      int number = index + 1;
      modes.add(
          PrefabProperty.selection("mode-" + number, "Minigame " + number, SKETCH, choices)
              .visibleWhen(values -> STAGES.get(values) >= number));
    }
    return List.copyOf(modes);
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties = new ArrayList<>(List.of(STAGES));
    for (int index = 0; index < MAX_STAGES; index++) {
      properties.add(MODES.get(index));
      properties.add(INTROS.get(index));
      properties.add(DONE_TEXTS.get(index));
    }
    return List.copyOf(properties);
  }
}
