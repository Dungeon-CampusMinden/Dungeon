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
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaGameNodes.HanoiNode;
import rooms.christmaskita.canvas.KitaGameNodes.SlideNode;
import rooms.christmaskita.canvas.KitaGameNodes.SpotNode;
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

  /** A slot of a layout: where it is, which kind it takes, what it says while empty. */
  private record Slot(float x, float y, String kind, String hint, Color tint) {}

  /** A loose piece of a layout. */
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
        help =
            "Mira traut sich nicht zu fragen. Schreib ihr eine Einladung der drei: oben die Frage, "
                + "in der Mitte das Kostüm, unten die Namen.";
        slots =
            List.of(
                new Slot(340, 380, "question", "Frage", paper),
                new Slot(240, 280, "wand", "links: Requisite", paper),
                new Slot(440, 280, "cape", "rechts: Kostüm", paper),
                new Slot(340, 180, "names", "Unterschriften", paper));
        pieces =
            List.of(
                new Piece("question", "Magst du unsere Sternenzauberin sein?", "", paper, ""),
                new Piece("wand", "Sternstab", "items/rpg/item_stick_wizardly.png", paper, ""),
                new Piece("cape", "Umhang", "items/rpg/armor_chest_gold.png", paper, ""),
                new Piece("names", "Elin, Noah, Pia", "", paper, ""),
                new Piece(
                    "none",
                    "Warte, bis wir fertig sind.",
                    "",
                    paper,
                    "So fühlt sich Mira nicht eingeladen."));
      }
      case TOWER -> {
        return List.of(
            KitaCanvasNodes.BoardNode.of(
                style,
                "Fridolin hat den Zapfenturm umgestoßen! Bau ihn am ruhigen Tisch rechts wieder "
                    + "auf: immer nur ein Teil, nie ein großes auf ein kleineres.",
                "Klick einen Tisch an, um sein oberstes Teil hochzunehmen."),
            HanoiNode.of(4).position(70f, 110f));
      }
      case POSTER -> {
        return List.of(
            KitaCanvasNodes.BoardNode.of(
                style,
                "Fridolin hat das Plakat der Zauberschule zerschnitten und vertauscht! Schieb die "
                    + "Teile, bis wieder ZAUBEREI dasteht.",
                "Klick ein Teil neben der Lücke, um es hineinzuschieben."),
            SlideNode.of("ZAUBEREI", "IAUE RZEB").position(274f, 104f));
      }
      case CAPE -> {
        String[][] places = {
          {"Vorhang", "items/rpg/item_paper_map.png", "Nur Staub und ein Pappstern."},
          {"Kostümkiste", "items/rpg/item_sack.png", "Hüte, ein Bart, eine Krone. Kein Umhang."},
          {"Requisitenkorb", "items/rpg/item_stick_wizardly.png", "Zauberstäbe, aber kein Umhang."},
          {"Unter der Bühne", "items/rpg/item_torch.png", "Da glitzert etwas! Miras Umhang!"},
          {"Spiegel", "items/rpg/item_mirror.png", "Du siehst nur dich selbst."},
          {"Hutschachtel", "items/rpg/armor_helmet_crusty.png", "Ein Zylinder. Sonst nichts."}
        };
        List<CanvasNode> nodes = new ArrayList<>();
        nodes.add(
            KitaCanvasNodes.BoardNode.of(
                style,
                "Fridolin hat Miras Umhang im Theater versteckt. Such ihn, damit Mira "
                    + "mitspielen kann!",
                "Klick die Verstecke an."));
        for (int i = 0; i < places.length; i++) {
          nodes.add(
              SpotNode.of(i, places[i][0], places[i][1], places[i][2], i == 3)
                  .found("items/rpg/armor_chest_gold.png")
                  .position(105f + (i % 3) * 230f, 300f - (i / 3) * 180f));
        }
        return nodes;
      }
      case TRACK -> {
        help =
            "Fridolin hat die Laufbahn im Schnee verwischt! Leg einen Rundkurs um den "
                + "Sandkasten: Ecken in die Ecken, unten in der Mitte eine Ruhebank für Karla.";
        style = KitaCanvasNodes.Style.SNOWFIELD;
        Color plate = Color.valueOf("dfe9f3ff");
        slotW = 140f;
        slotH = 70f;
        pieceW = 130f;
        pieceH = 60f;
        slots =
            List.of(
                new Slot(210, 370, "corner", "Ecke", plate),
                new Slot(355, 370, "straight", "Gerade", plate),
                new Slot(500, 370, "corner", "Ecke", plate),
                new Slot(210, 280, "straight", "Gerade", plate),
                new Slot(500, 280, "straight", "Gerade", plate),
                new Slot(210, 190, "corner", "Ecke", plate),
                new Slot(355, 190, "bench", "Pause", plate),
                new Slot(500, 190, "corner", "Ecke", plate));
        pieces = new ArrayList<>();
        for (int i = 0; i < 4; i++)
          pieces.add(new Piece("corner", "Ecke", "", plate, "Hier muss eine Ecke hin."));
        for (int i = 0; i < 3; i++)
          pieces.add(new Piece("straight", "Gerade", "", plate, "Hier läuft der Weg geradeaus."));
        pieces.add(new Piece("bench", "Ruhebank", "", wood, "Die Bank gehört unten in die Mitte."));
      }
      case DEN -> {
        help =
            "„Ihr Großen wisst gar nicht mehr, wie freies Spiel geht!“, kichert Fridolin. Bau "
                + "selbst eine Höhle aus dem Material. Ganz ohne Vorlage.";
        slots =
            List.of(
                new Slot(335, 360, "cloth", "Dach", paper),
                new Slot(200, 260, "branch", "Ast", wood),
                new Slot(470, 260, "branch", "Ast", wood),
                new Slot(335, 160, "pillow", "drinnen", paper));
        pieces =
            List.of(
                new Piece("branch", "Ast", "items/rpg/item_stick.png", wood, ""),
                new Piece("branch", "Ast", "items/rpg/item_stick.png", wood, ""),
                new Piece("cloth", "Tuch", "items/rpg/item_paper_map.png", paper, ""),
                new Piece("pillow", "Kissen", "items/rpg/item_sack.png", paper, ""),
                new Piece(
                    "none",
                    "Bastelvorlage",
                    "items/rpg/item_scroll.png",
                    paper,
                    "Eine Vorlage brauchst du nicht. Bau einfach!"));
      }
      default -> {
        help =
            "Fridolin hat die Fahrzeugskizze von Ole und Finn zerrissen! Leg sie wieder "
                + "zusammen: Fahrerhaus links, Ladefläche rechts, Räder unten.";
        slots =
            List.of(
                new Slot(200, 300, "cab", "Fahrerhaus", blue),
                new Slot(390, 300, "bed", "Ladefläche", orange),
                new Slot(390, 390, "cargo", "Ladung", orange),
                new Slot(200, 205, "wheel", "Rad", Color.GRAY),
                new Slot(390, 205, "wheel", "Rad", Color.GRAY));
        pieces =
            List.of(
                new Piece("cab", "Fahrerhaus", "", blue, "Das blaue Fahrerhaus sitzt links."),
                new Piece("bed", "Ladefläche", "", orange, "Die orange Ladefläche sitzt rechts."),
                new Piece(
                    "cargo",
                    "Ladung: der blaue Stein",
                    "",
                    orange,
                    "Die Ladung liegt auf der Ladefläche."),
                new Piece("wheel", "Rad", "", Color.GRAY, "Räder gehören nach unten."),
                new Piece("wheel", "Rad", "", Color.GRAY, "Räder gehören nach unten."),
                new Piece(
                    "none",
                    "Bauanleitung",
                    "items/rpg/item_scroll.png",
                    paper,
                    "Die beiden haben ganz ohne Anleitung gebaut."));
      }
    }
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(KitaCanvasNodes.BoardNode.of(style, help, "Zieh die Teile an ihren Platz."));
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

  private static List<PrefabProperty<String>> modes() {
    List<String> choices = List.of(SKETCH, INVITATION, TOWER, TRACK, DEN, POSTER, CAPE);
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
