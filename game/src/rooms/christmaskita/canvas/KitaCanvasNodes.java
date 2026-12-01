package rooms.christmaskita.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Scene2dElementFactory;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasGraphics;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import feature.canvas.nodes.LabelNode;
import java.util.List;

/**
 * Canvas node types of the Christmas Kita minigames.
 *
 * <p>Every node carries its own behavior and reads its content from its state, so a minigame needs
 * no callback-bearing prototypes from the room code: the server sends the configured nodes and the
 * client rebuilds them through {@link CanvasNodeType}. Progress inside a minigame is kept in
 * transient fields, which keeps it out of the client's local canvas overlay; the server only learns
 * the outcome through {@link CanvasArea#fireServerEvent}.
 */
public final class KitaCanvasNodes {

  /** Id of the text panel every Kita canvas shows its messages in. */
  public static final String INFO_ID = "info";

  /** Server event of a door, with the door number as {@link DialogResponseMessage.IntValue}. */
  public static final String EVENT_DOOR = "kita-door";

  /** Server event raised when every memory pair was found. */
  public static final String EVENT_MEMORY_SOLVED = "kita-memory-solved";

  /** Server event raised when the wrapping paper no longer covers the gift box. */
  public static final String EVENT_UNWRAPPED = "kita-unwrapped";

  /** Server event of a book, with the book index as {@link DialogResponseMessage.IntValue}. */
  public static final String EVENT_BOOK = "kita-book";

  private static final Color BORDER = Color.valueOf("f4d03fff");
  private static final Color DARK = Color.valueOf("2b1d16ff");

  private KitaCanvasNodes() {}

  /** Registers the node types; must run in every runtime before a Kita canvas opens. */
  public static void register() {
    if (CanvasNodeType.isRegistered(DoorNode.TYPE)) return;
    CanvasNodeType.register(DoorNode.TYPE, state -> new DoorNode(state.id()));
    CanvasNodeType.register(CardNode.TYPE, state -> new CardNode(state.id()));
    CanvasNodeType.register(PaperNode.TYPE, state -> new PaperNode(state.id()));
    CanvasNodeType.register(BoxNode.TYPE, state -> new BoxNode(state.id()));
    CanvasNodeType.register(BookNode.TYPE, state -> new BookNode(state.id()));
  }

  /**
   * Creates the text panel of a canvas.
   *
   * @param text initial text
   * @param x left edge
   * @param y bottom edge
   * @param maxWidth width the text wraps at
   * @return the panel
   */
  public static LabelNode info(String text, float x, float y, float maxWidth) {
    LabelNode info = new LabelNode(INFO_ID, plain(text));
    info.maxWidth(maxWidth);
    info.color(Color.valueOf("1f3a2eee"));
    info.position(x, y);
    fixed(info);
    return info;
  }

  /**
   * Makes a node a fixed part of the board: players can not move, select or delete it.
   *
   * @param node node to fix
   * @param <N> node type
   * @return the node
   */
  public static <N extends CanvasNode> N fixed(N node) {
    node.movable(false);
    node.selectable(false);
    node.deletable(false);
    return node;
  }

  private static void say(CanvasNode node, String text) {
    CanvasArea area = node.canvas();
    if (area == null) return;
    area.nodeById(INFO_ID)
        .filter(LabelNode.class::isInstance)
        .map(LabelNode.class::cast)
        .ifPresent(info -> info.text(plain(text)));
  }

  /**
   * Replaces typographic characters the canvas font can not show, e.g. German quotes and dashes.
   *
   * @param text text to show on a canvas
   * @return the text with plain quotes, hyphens and dots
   */
  public static String plain(String text) {
    return text.replaceAll("[„“”]", "\"")
        .replaceAll("[‚‘’]", "'")
        .replaceAll("[–—]", "-")
        .replace("…", "...");
  }

  private static Texture texture(String path) {
    if (path == null || path.isBlank() || Game.isHeadless()) return null;
    return TextureMap.instance().textureAt(new SimpleIPath(path));
  }

  // Draws a texture centered in a box, scaled to fit while keeping its aspect ratio.
  private static void drawFitted(
      Batch batch, Texture texture, float alpha, float x, float y, float width, float height) {
    if (texture == null) return;
    float scale = Math.min(width / texture.getWidth(), height / texture.getHeight());
    float drawnWidth = texture.getWidth() * scale;
    float drawnHeight = texture.getHeight() * scale;
    Color previous = batch.getColor().cpy();
    batch.setColor(1f, 1f, 1f, alpha);
    batch.draw(
        texture,
        x + (width - drawnWidth) / 2f,
        y + (height - drawnHeight) / 2f,
        drawnWidth,
        drawnHeight);
    batch.setColor(previous);
  }

  /** Base of the Kita nodes: a node with one centered text label. */
  private abstract static class TextNode extends CanvasNode {

    private Label label;

    TextNode(String id, float width, float height) {
      super(id, width, height);
    }

    /** Returns the text the label shows right now. */
    abstract String labelText();

    int fontSize() {
      return 22;
    }

    Color fontColor() {
      return Color.WHITE;
    }

    @Override
    protected void buildContent() {
      label = Scene2dElementFactory.createLabel(labelText(), fontSize(), fontColor());
      label.setAlignment(Align.center);
      label.setWrap(true);
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      if (label == null) return;
      label.setSize(getWidth() - 8f, getHeight() - 8f);
      label.setPosition(4f, 4f);
    }

    /** Updates the label after the state it shows changed. */
    void refresh() {
      if (label != null) label.setText(labelText());
    }
  }

  /**
   * A door of the advent calendar. Opening a closed door reports its number to the server, which
   * hands out a reward if the door hides one.
   */
  public static final class DoorNode extends TextNode {

    static final String TYPE = "kita.door";
    private static final Color[] COLORS = {
      Color.valueOf("a93226ff"), Color.valueOf("1e8449ff"), Color.valueOf("7d3c98ff")
    };
    private static final Color INSIDE = Color.valueOf("fdf2e9ff");

    private int number;
    private boolean opened;
    private boolean locked;
    private String image = "";
    private String text = "";
    private String lockedText = "";
    // Opened in this dialog, before the server confirmed it with a new snapshot.
    private boolean openedHere;

    DoorNode(String id) {
      super(id, 72f, 72f);
    }

    /**
     * Creates a door.
     *
     * @param number door number, 1 to 24
     * @param opened whether the door is open already
     * @param locked whether the door can not be opened yet
     * @param image picture behind the door, or empty
     * @param text text behind the door
     * @param lockedText text shown while the door is locked
     * @return the door
     */
    public static DoorNode of(
        int number, boolean opened, boolean locked, String image, String text, String lockedText) {
      DoorNode door = fixed(new DoorNode("door-" + number));
      door.number = number;
      door.opened = opened;
      door.locked = locked;
      door.image = image;
      door.text = text;
      door.lockedText = lockedText;
      return door;
    }

    private boolean isOpen() {
      return opened || openedHere;
    }

    @Override
    String labelText() {
      return isOpen() && !image.isBlank() ? "" : String.valueOf(number);
    }

    @Override
    Color fontColor() {
      return isOpen() ? DARK : Color.WHITE;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (locked && !isOpen()) {
        say(this, lockedText);
        return;
      }
      if (!isOpen()) {
        openedHere = true;
        rebuildContent();
        if (canvas() != null) {
          canvas().fireServerEvent(EVENT_DOOR, new DialogResponseMessage.IntValue(number));
        }
      }
      say(this, "Türchen " + number + ": " + text);
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha) {
      float x = getX();
      float y = getY();
      if (isOpen()) {
        CanvasGraphics.fill(batch, INSIDE, parentAlpha, x, y, getWidth(), getHeight());
        drawFitted(batch, texture(image), parentAlpha, x + 10f, y + 10f, 52f, 52f);
      } else {
        Color color = locked ? Color.DARK_GRAY : COLORS[number % COLORS.length];
        CanvasGraphics.fill(batch, color, parentAlpha, x, y, getWidth(), getHeight());
        // A small knob, so it reads as a door.
        CanvasGraphics.fill(batch, BORDER, parentAlpha, x + getWidth() - 14f, y + 32f, 6f, 6f);
      }
      CanvasGraphics.outline(batch, BORDER, parentAlpha, x, y, getWidth(), getHeight(), 3f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("number", number);
      props.put("opened", opened);
      props.put("locked", locked);
      props.put("image", image);
      props.put("text", text);
      props.put("lockedText", lockedText);
    }

    @Override
    protected void readProps(NodeState state) {
      number = state.intProp("number", 0);
      opened = state.boolProp("opened", false);
      locked = state.boolProp("locked", false);
      image = state.prop("image", "");
      text = state.prop("text", "");
      lockedText = state.prop("lockedText", "");
      rebuildContent();
    }
  }

  /**
   * A memory card. Two cards with the same pair number form a pair; once all pairs are found the
   * server is told so.
   */
  public static final class CardNode extends TextNode {

    static final String TYPE = "kita.card";
    private static final float FLIP_BACK_DELAY = 0.9f;
    private static final Color BACK = Color.valueOf("1a5276ff");
    private static final Color FRONT = Color.valueOf("fdfefeff");
    private static final Color FOUND = Color.valueOf("d5f5e3ff");

    private int pair;
    private String front = "";
    private boolean solved;
    private boolean faceUp;
    private boolean matched;
    // Counts the times the card was turned up, so a delayed flip-back only hides the same turn.
    private int turns;

    CardNode(String id) {
      super(id, 84f, 84f);
    }

    /**
     * Creates a card.
     *
     * @param index position of the card, also its id
     * @param pair pair number
     * @param front picture of the pair
     * @param solved whether the memory was solved before, which shows every card
     * @return the card
     */
    public static CardNode of(int index, int pair, String front, boolean solved) {
      CardNode card = fixed(new CardNode("card-" + index));
      card.pair = pair;
      card.front = front;
      card.solved = solved;
      return card;
    }

    private boolean shown() {
      return solved || matched || faceUp;
    }

    @Override
    String labelText() {
      return shown() ? "" : "?";
    }

    @Override
    Color fontColor() {
      return BORDER;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (shown() || canvas() == null) return;
      List<CardNode> open = others().stream().filter(c -> c.faceUp && !c.matched).toList();
      if (open.size() >= 2) {
        // The previous pair is still showing; hide it right away instead of waiting.
        open.forEach(CardNode::hide);
        open = List.of();
      }
      faceUp = true;
      turns++;
      refresh();
      if (open.isEmpty()) return;
      CardNode other = open.getFirst();
      if (other.pair == pair) {
        matched = true;
        other.matched = true;
        boolean done = others().stream().allMatch(card -> card.matched);
        say(this, done ? "Alle Paare gefunden!" : "Ein Paar!");
        if (done) canvas().fireServerEvent(EVENT_MEMORY_SOLVED);
        return;
      }
      int turn = turns;
      int otherTurn = other.turns;
      addAction(
          Actions.delay(
              FLIP_BACK_DELAY,
              Actions.run(() -> {
                if (turns == turn && faceUp && !matched) hide();
                if (other.turns == otherTurn && other.faceUp && !other.matched) other.hide();
              })));
    }

    private void hide() {
      faceUp = false;
      refresh();
    }

    private List<CardNode> others() {
      return canvas().nodes().stream()
          .filter(CardNode.class::isInstance)
          .map(CardNode.class::cast)
          .toList();
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha) {
      float x = getX();
      float y = getY();
      if (shown()) {
        Color color = matched || solved ? FOUND : FRONT;
        CanvasGraphics.fill(batch, color, parentAlpha, x, y, getWidth(), getHeight());
        drawFitted(batch, texture(front), parentAlpha, x + 12f, y + 12f, 60f, 60f);
      } else {
        CanvasGraphics.fill(batch, BACK, parentAlpha, x, y, getWidth(), getHeight());
      }
      CanvasGraphics.outline(batch, BORDER, parentAlpha, x, y, getWidth(), getHeight(), 3f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("pair", pair);
      props.put("front", front);
      props.put("solved", solved);
    }

    @Override
    protected void readProps(NodeState state) {
      pair = state.intProp("pair", 0);
      front = state.prop("front", "");
      solved = state.boolProp("solved", false);
      rebuildContent();
    }
  }

  /**
   * The gift box under the wrapping paper. It shows its content once no paper covers it any more.
   */
  public static final class BoxNode extends TextNode {

    static final String TYPE = "kita.box";
    private static final Color CARDBOARD = Color.valueOf("ca8a4bff");
    private static final Color RIBBON = Color.valueOf("f4d03fff");

    private String image = "";
    private String content = "";
    private boolean unwrapped;
    private boolean revealedHere;

    BoxNode(String id) {
      super(id, 220f, 220f);
      // Clicks pass through, so the box never comes to the front over the paper.
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates the box.
     *
     * @param image picture of the content, or empty for an empty box
     * @param content name of the content
     * @param unwrapped whether the gift was unwrapped before
     * @return the box
     */
    public static BoxNode of(String image, String content, boolean unwrapped) {
      BoxNode box = fixed(new BoxNode("box"));
      box.image = image;
      box.content = content;
      box.unwrapped = unwrapped;
      return box;
    }

    @Override
    String labelText() {
      return "";
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    /** Reveals the content once the last paper left the box. */
    void checkUncovered() {
      if (unwrapped || revealedHere || canvas() == null) return;
      Rectangle bounds = bounds();
      boolean covered =
          canvas().nodes().stream()
              .filter(PaperNode.class::isInstance)
              .anyMatch(paper -> paper.bounds().overlaps(bounds));
      if (covered) return;
      revealedHere = true;
      say(this, content.isBlank() ? "Das Geschenk ist leer." : "Im Geschenk: " + content + "!");
      canvas().fireServerEvent(EVENT_UNWRAPPED);
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha) {
      float x = getX();
      float y = getY();
      float width = getWidth();
      float height = getHeight();
      CanvasGraphics.fill(batch, CARDBOARD, parentAlpha, x, y, width, height);
      if (unwrapped || revealedHere) {
        drawFitted(batch, texture(image), parentAlpha, x + 30f, y + 30f, width - 60f, height - 60f);
      } else {
        CanvasGraphics.fill(batch, RIBBON, parentAlpha, x + width / 2f - 10f, y, 20f, height);
        CanvasGraphics.fill(batch, RIBBON, parentAlpha, x, y + height / 2f - 10f, width, 20f);
      }
      CanvasGraphics.outline(batch, DARK, parentAlpha, x, y, width, height, 3f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("image", image);
      props.put("content", content);
      props.put("unwrapped", unwrapped);
    }

    @Override
    protected void readProps(NodeState state) {
      image = state.prop("image", "");
      content = state.prop("content", "");
      unwrapped = state.boolProp("unwrapped", false);
    }
  }

  /** A scrap of wrapping paper players drag off the gift box. */
  public static final class PaperNode extends CanvasNode {

    static final String TYPE = "kita.paper";
    private static final Color[] PAPERS = {
      Color.valueOf("c0392bff"), Color.valueOf("229954ff"), Color.valueOf("2e86c1ff")
    };
    private static final Color STRIPE = new Color(1f, 1f, 1f, 0.55f);

    private int pattern;

    PaperNode(String id) {
      super(id, 90f, 90f);
    }

    /**
     * Creates a scrap of paper.
     *
     * @param index index of the scrap, also its id
     * @param pattern paper color and stripe pattern
     * @return the scrap
     */
    public static PaperNode of(int index, int pattern) {
      PaperNode paper = new PaperNode("paper-" + index);
      paper.pattern = pattern;
      paper.selectable(true);
      paper.deletable(false);
      return paper;
    }

    @Override
    protected void buildContent() {
      // Paper has no text.
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (canvas() == null) return;
      canvas()
          .nodeById("box")
          .filter(BoxNode.class::isInstance)
          .map(BoxNode.class::cast)
          .ifPresent(BoxNode::checkUncovered);
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha) {
      float x = getX();
      float y = getY();
      Color paper = PAPERS[Math.floorMod(pattern, PAPERS.length)];
      CanvasGraphics.fill(batch, paper, parentAlpha, x, y, getWidth(), getHeight());
      float step = 14f + Math.floorMod(pattern, 3) * 4f;
      for (float offset = 6f; offset < getWidth(); offset += step) {
        CanvasGraphics.fill(batch, STRIPE, parentAlpha, x + offset, y, 4f, getHeight());
      }
      CanvasGraphics.outline(batch, DARK, parentAlpha, x, y, getWidth(), getHeight(), 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("pattern", pattern);
    }

    @Override
    protected void readProps(NodeState state) {
      pattern = state.intProp("pattern", 0);
    }
  }

  /** A book on the shelf; clicking it shows its text. */
  public static final class BookNode extends TextNode {

    static final String TYPE = "kita.book";
    private static final Color[] COVERS = {
      Color.valueOf("922b21ff"),
      Color.valueOf("1f618dff"),
      Color.valueOf("196f3dff"),
      Color.valueOf("7e5109ff"),
      Color.valueOf("6c3483ff"),
      Color.valueOf("117864ff"),
      Color.valueOf("b9770eff"),
      Color.valueOf("5d6d7eff")
    };

    private int index;
    private String title = "";
    private String text = "";

    BookNode(String id) {
      super(id, 110f, 140f);
    }

    /**
     * Creates a book.
     *
     * @param index index of the book, also its id and cover color
     * @param title title on the cover
     * @param text text inside
     * @return the book
     */
    public static BookNode of(int index, String title, String text) {
      BookNode book = fixed(new BookNode("book-" + index));
      book.index = index;
      book.title = title;
      book.text = text;
      return book;
    }

    @Override
    String labelText() {
      return plain(title);
    }

    @Override
    int fontSize() {
      return 16;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      say(this, title + "[n][n]" + text);
      if (canvas() != null) {
        canvas().fireServerEvent(EVENT_BOOK, new DialogResponseMessage.IntValue(index));
      }
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha) {
      Color cover = COVERS[Math.floorMod(index, COVERS.length)];
      CanvasGraphics.fill(batch, cover, parentAlpha, getX(), getY(), getWidth(), getHeight());
      CanvasGraphics.fill(batch, DARK, parentAlpha, getX(), getY(), 10f, getHeight());
      CanvasGraphics.outline(
          batch, BORDER, parentAlpha, getX(), getY(), getWidth(), getHeight(), 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("index", index);
      props.put("title", title);
      props.put("text", text);
    }

    @Override
    protected void readProps(NodeState state) {
      index = state.intProp("index", 0);
      title = state.prop("title", "");
      text = state.prop("text", "");
      rebuildContent();
    }
  }
}
