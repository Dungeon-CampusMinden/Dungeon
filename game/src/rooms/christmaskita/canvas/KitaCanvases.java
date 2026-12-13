package rooms.christmaskita.canvas;

import engine.Entity;
import feature.canvas.CanvasContext;
import feature.canvas.CanvasDefinition;
import feature.canvas.CanvasMaker;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasSharing;
import feature.canvas.CanvasStore;
import feature.components.UIComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import rooms.christmaskita.KitaText;

/**
 * Canvas definitions of the Christmas Kita minigames.
 *
 * <p>Prefabs pass the nodes of one opening to {@link #open}, so every prefab instance can show its
 * own content on the same definition. On clients the definitions only supply blank prototypes for
 * every node id a minigame can use; the server snapshot fills them. Local changes are not kept
 * between openings. Every canvas also gets a {@link KitaKeysNode}, so its minigame can be played
 * with the keyboard.
 */
public final class KitaCanvases {

  /** Highest number of memory cards. */
  public static final int MAX_CARDS = 16;

  /** Highest number of paper scraps on a gift. */
  public static final int MAX_PAPERS = 40;

  /** Highest number of books on a shelf. */
  public static final int MAX_BOOKS = 8;

  // Nodes of the opening in progress; the definitions read them while CanvasDefinition#open runs.
  private static List<CanvasNode> pending = List.of();

  /** Advent calendar with 24 doors. */
  public static final CanvasDefinition ADVENT =
      define(
          "kita-advent", KitaText.key("canvas.title-advent"), true, KitaCanvases::adventPrototypes);

  /** Memory game. */
  public static final CanvasDefinition MEMORY =
      define(
          "kita-memory", KitaText.key("canvas.title-memory"), true, KitaCanvases::memoryPrototypes);

  /** Gift to unwrap. */
  public static final CanvasDefinition GIFT =
      define("kita-gift", KitaText.key("canvas.title-gift"), true, KitaCanvases::giftPrototypes);

  /** Bookshelf to browse. */
  public static final CanvasDefinition BOOKSHELF =
      define(
          "kita-bookshelf",
          KitaText.key("canvas.title-bookshelf"),
          true,
          KitaCanvases::bookshelfPrototypes);

  /** Highest number of slots and pieces of a laying puzzle. */
  public static final int MAX_PIECES = 12;

  /** Number of observations of a play scene. */
  public static final int OBSERVATIONS = 3;

  /** Number of lines of Fridolin's rhymes. */
  public static final int LINES = 8;

  /** A play scene: observe first, then choose how to react below the cards. */
  public static final CanvasDefinition SCENE =
      define("kita-scene", KitaText.key("canvas.title-scene"), true, KitaCanvases::scenePrototypes);

  /** Repairing what Fridolin broke after a wrong answer. Players can not close it. */
  public static final CanvasDefinition REPAIR =
      define(
          "kita-repair",
          KitaText.key("canvas.title-repair"),
          false,
          KitaCanvases::repairPrototypes);

  /** Hau den Fridolin after a wrong answer. Players can not close it. */
  public static final CanvasDefinition WHACK =
      define("kita-whack", KitaText.key("whack.title"), false, KitaCanvases::whackPrototypes);

  /** The cardboard bridge workshop. */
  public static final CanvasDefinition BRIDGE =
      define(
          "kita-bridge", KitaText.key("canvas.title-bridge"), true, KitaCanvases::bridgePrototypes);

  /** The marble run workshop. */
  public static final CanvasDefinition MARBLE =
      define(
          "kita-marble", KitaText.key("canvas.title-marble"), true, KitaCanvases::marblePrototypes);

  /** Fridolin's rhyme book. */
  public static final CanvasDefinition RHYME_BOOK =
      define(
          "kita-rhymes", KitaText.key("canvas.title-rhymes"), true, KitaCanvases::rhymePrototypes);

  /** Wichtel-Hüpfer on the arcade cabinet in the office. */
  public static final CanvasDefinition ARCADE =
      define(
          "kita-arcade",
          KitaText.key("arcade.title"),
          true,
          nodes -> {
            nodes.add(new HopperNode("hopper"));
            return nodes;
          });

  /** Rolling the die at the board game table. */
  public static final CanvasDefinition DICE =
      define("kita-dice", KitaText.key("ablagespiele.title-dice"), true, KitaStationNodes::dice);

  /** Dressing up the children at the clothes rack. */
  public static final CanvasDefinition DRESS =
      define("kita-dress", KitaText.key("ablagespiele.title-dress"), true, KitaStationNodes::dress);

  /** Setting the photo in the picture frame right. */
  public static final CanvasDefinition PHOTO =
      define("kita-photo", KitaText.key("ablagespiele.title-photo"), true, KitaStationNodes::photo);

  private KitaCanvases() {}

  /**
   * Opens a canvas for one player with the given nodes.
   *
   * @param definition canvas to open
   * @param nodes nodes of this opening
   * @param who player that sees the canvas
   * @return the shown dialog; register server events on it
   */
  public static UIComponent open(CanvasDefinition definition, List<CanvasNode> nodes, Entity who) {
    pending = List.copyOf(nodes);
    try {
      return definition.open(who.id(), who.id());
    } finally {
      pending = List.of();
    }
  }

  private static CanvasDefinition define(
      String id,
      String title,
      boolean closable,
      Function<List<CanvasNode>, List<CanvasNode>> prototypes) {
    return CanvasMaker.define(
        id,
        KitaCanvases.class,
        canvas ->
            canvas
                .title(title)
                .areaSize(KitaCanvasNodes.BOARD_WIDTH, KitaCanvasNodes.BOARD_HEIGHT)
                .showResetViewButton(false)
                .closable(closable)
                // The countdown to the party keeps running while a minigame is open.
                .pauseGame(false)
                .options(options ->
                    options
                        // Each opening shows its own content for one player, and the server keeps
                        // the minigame state; a state shared under the canvas id would bring back
                        // the nodes of an earlier opening.
                        .sharing(CanvasSharing.NONE)
                        .zoom(1f, 1f)
                        .grid(32f, false)
                        .snapToGrid(false)
                        .panButton(-1)
                        .selectionEnabled(false)
                        .multiSelectEnabled(false)
                        .rubberBandEnabled(false)
                        .keyboardShortcutsEnabled(false))
                .nodes(context -> nodes(context, prototypes)));
  }

  private static List<CanvasNode> nodes(
      CanvasContext context, Function<List<CanvasNode>, List<CanvasNode>> prototypes) {
    if (!context.prototypeRun()) {
      List<CanvasNode> nodes = new ArrayList<>(pending);
      nodes.add(KitaKeysNode.of());
      return nodes;
    }
    // Every prefab instance shares the definition, and the server holds the minigame state, so
    // local changes of an earlier opening, e.g. moved paper of another gift, must not come back.
    CanvasStore.clear(context.canvasId());
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(new KitaCanvasNodes.BoardNode(KitaCanvasNodes.BOARD_ID));
    nodes.add(KitaKeysNode.of());
    return prototypes.apply(nodes);
  }

  private static List<CanvasNode> adventPrototypes(List<CanvasNode> nodes) {
    for (int number = 1; number <= 24; number++) {
      nodes.add(new KitaCanvasNodes.DoorNode("door-" + number));
    }
    return nodes;
  }

  private static List<CanvasNode> memoryPrototypes(List<CanvasNode> nodes) {
    for (int index = 0; index < MAX_CARDS; index++) {
      nodes.add(new KitaCanvasNodes.CardNode("card-" + index));
    }
    return nodes;
  }

  private static List<CanvasNode> giftPrototypes(List<CanvasNode> nodes) {
    nodes.add(new KitaCanvasNodes.NoteNode("tag"));
    nodes.add(new KitaCanvasNodes.BoxNode("box"));
    for (int index = 0; index < MAX_PAPERS; index++) {
      nodes.add(new KitaCanvasNodes.PaperNode("paper-" + index));
    }
    return nodes;
  }

  private static List<CanvasNode> bookshelfPrototypes(List<CanvasNode> nodes) {
    for (int index = 0; index < MAX_BOOKS; index++) {
      nodes.add(new KitaCanvasNodes.BookNode("book-" + index));
    }
    return nodes;
  }

  private static List<CanvasNode> scenePrototypes(List<CanvasNode> nodes) {
    for (int index = 0; index < OBSERVATIONS; index++) {
      nodes.add(new KitaPuzzleNodes.ObservationNode("observation-" + index));
    }
    nodes.add(new KitaGameNodes.ChoiceNode("choices"));
    return nodes;
  }

  private static List<CanvasNode> repairPrototypes(List<CanvasNode> nodes) {
    layPrototypes(nodes);
    nodes.add(new KitaGameNodes.HanoiNode("hanoi"));
    nodes.add(new KitaGameNodes.SlideNode("slide"));
    return nodes;
  }

  private static List<CanvasNode> whackPrototypes(List<CanvasNode> nodes) {
    nodes.add(new WhackNode("whack"));
    return nodes;
  }

  private static List<CanvasNode> layPrototypes(List<CanvasNode> nodes) {
    for (int index = 0; index < MAX_PIECES; index++) {
      nodes.add(new KitaPuzzleNodes.SlotNode("slot-" + index));
      nodes.add(new KitaPuzzleNodes.PieceNode("piece-" + index));
    }
    nodes.add(new KitaPuzzleNodes.ButtonNode("button"));
    return nodes;
  }

  private static List<CanvasNode> bridgePrototypes(List<CanvasNode> nodes) {
    layPrototypes(nodes);
    nodes.add(new KitaPuzzleNodes.SledNode("sled"));
    return nodes;
  }

  private static List<CanvasNode> marblePrototypes(List<CanvasNode> nodes) {
    nodes.add(new MarbleNode("marble"));
    nodes.add(new KitaPuzzleNodes.ButtonNode("button"));
    return nodes;
  }

  private static List<CanvasNode> rhymePrototypes(List<CanvasNode> nodes) {
    for (int index = 0; index < LINES; index++) {
      nodes.add(new KitaPuzzleNodes.LineNode("line-" + index));
    }
    for (int index = 0; index < LINES / 2; index++) {
      nodes.add(new KitaPuzzleNodes.PageNode("page-" + index));
    }
    return nodes;
  }
}
