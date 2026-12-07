package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.GO;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.GOLD_DARK;
import static rooms.christmaskita.canvas.KitaArt.GREEN;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.NIGHT;
import static rooms.christmaskita.canvas.KitaArt.NIGHT_LIGHT;
import static rooms.christmaskita.canvas.KitaArt.PANEL;
import static rooms.christmaskita.canvas.KitaArt.RED;
import static rooms.christmaskita.canvas.KitaArt.RED_DARK;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;
import static rooms.christmaskita.canvas.KitaArt.STOP;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.List;
import rooms.christmaskita.KitaText;

/**
 * Canvas node types of the Christmas Kita minigames.
 *
 * <p>Every node carries its own behavior and reads its content from its state, so a minigame needs
 * no callback-bearing prototypes from the room code: the server sends the configured nodes and the
 * client rebuilds them through {@link CanvasNodeType}. Progress inside a minigame is kept in
 * transient fields; the server only learns the outcome through {@link CanvasArea#fireServerEvent}.
 *
 * <p>Every minigame lies on a {@link BoardNode}, which shows the help on top and the messages of
 * the minigame at the bottom.
 */
public final class KitaCanvasNodes {

  /** Id of the board every Kita canvas lies on. */
  public static final String BOARD_ID = "board";

  /** Width of every board. */
  public static final float BOARD_WIDTH = 860f;

  /** Height of every board. */
  public static final float BOARD_HEIGHT = 560f;

  /** Server event of a door, with the door number as {@link DialogResponseMessage.IntValue}. */
  public static final String EVENT_DOOR = "kita-door";

  /** Server event of a book, with the book index as {@link DialogResponseMessage.IntValue}. */
  public static final String EVENT_BOOK = "kita-book";

  /** Server event raised when a minigame was finished, e.g. a repair. */
  public static final String EVENT_DONE = "kita-done";

  /**
   * Server event of the answer chosen in a play scene, with its index as {@link
   * DialogResponseMessage.IntValue}.
   */
  public static final String EVENT_ANSWER = "kita-answer";

  private KitaCanvasNodes() {}

  /** Registers the node types; must run in every runtime before a Kita canvas opens. */
  public static void register() {
    if (CanvasNodeType.isRegistered(BoardNode.TYPE)) return;
    CanvasNodeType.register(BoardNode.TYPE, state -> new BoardNode(state.id()));
    CanvasNodeType.register(DoorNode.TYPE, state -> new DoorNode(state.id()));
    CanvasNodeType.register(BookNode.TYPE, state -> new BookNode(state.id()));
    KitaPuzzleNodes.register();
    KitaGameNodes.register();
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

  /**
   * Resolves the room's translation keys for this client, turns page breaks into line breaks and
   * replaces typographic characters the game fonts can not show, e.g. German quotes and dashes.
   *
   * @param text text to show on a canvas, may contain translation keys
   * @return the text in the language of this client with plain quotes, hyphens and dots
   */
  static String local(String text) {
    return Game.localization()
        .getCurrentTranslator()
        .translate(text)
        .replace("[p]", "\n")
        .replaceAll("[„“”]", "\"")
        .replaceAll("[‚‘’]", "'")
        .replaceAll("[–—]", "-")
        .replace("…", "...");
  }

  static void say(CanvasNode node, String text, Mood mood) {
    CanvasArea area = node.canvas();
    if (area == null) return;
    area.nodeById(BOARD_ID)
        .filter(BoardNode.class::isInstance)
        .map(BoardNode.class::cast)
        .ifPresent(board -> board.feedback(text, mood));
  }

  static <N extends CanvasNode> List<N> all(CanvasNode node, Class<N> type) {
    if (node.canvas() == null) return List.of();
    return node.canvas().nodes().stream().filter(type::isInstance).map(type::cast).toList();
  }

  /** How a message at the bottom of the board is tinted. */
  enum Mood {
    NEUTRAL,
    GOOD,
    BAD
  }

  /** Look of a board. */
  public enum Style {
    /** Night sky with snowy hills behind the advent calendar doors. */
    ADVENT,
    /** A bookshelf with an open book next to it. */
    SHELF,
    /** A snowy garden Fridolin hides in. */
    SNOWFIELD,
    /** The Kita floor, e.g. behind a play scene or a repair. */
    ROOM
  }

  /**
   * The board a minigame lies on: a panel in the look of the minigame with the help text on top and
   * a note for messages at the bottom; a shelf shows its messages on the pages of an open book.
   */
  public static final class BoardNode extends CanvasNode {

    static final String TYPE = "kita.board";

    private Style style = Style.ROOM;
    private String help = "";
    private String message = "";
    private Mood mood = Mood.NEUTRAL;
    private float noteY = 14f;
    private Label helpLabel;
    private Label messageLabel;

    BoardNode(String id) {
      super(id, BOARD_WIDTH, BOARD_HEIGHT);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates a board.
     *
     * @param style look of the board
     * @param help help text on top
     * @param message first message at the bottom
     * @return the board at the origin of the canvas
     */
    public static BoardNode of(Style style, String help, String message) {
      BoardNode board = fixed(new BoardNode(BOARD_ID));
      board.style = style;
      board.help = help;
      board.message = message;
      board.position(0f, 0f);
      board.z(-1000);
      return board;
    }

    /**
     * Moves the message note up from the bottom edge, e.g. above an answer field.
     *
     * @param y bottom edge of the note
     * @return this board
     */
    public BoardNode noteAt(float y) {
      noteY = y;
      return this;
    }

    void feedback(String text, Mood newMood) {
      message = text;
      mood = newMood;
      if (messageLabel != null) messageLabel.setText(local(message));
    }

    private boolean dark() {
      return style == Style.ADVENT || style == Style.SHELF;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      helpLabel = KitaArt.label(help, 19, dark() ? SNOW : INK, true);
      helpLabel.setAlignment(Align.center);
      helpLabel.setWrap(true);
      addActor(helpLabel);
      boolean pages = style == Style.SHELF;
      messageLabel = KitaArt.label(message, pages ? 16 : 18, INK, !pages);
      messageLabel.setAlignment(pages ? Align.topLeft : Align.center);
      messageLabel.setWrap(true);
      addActor(messageLabel);
    }

    @Override
    protected void layoutContent() {
      float w = getWidth();
      float h = getHeight();
      helpLabel.setBounds(60f, h - 58f, w - 120f, 40f);
      if (style == Style.SHELF) {
        messageLabel.setBounds(w * 0.6f + 30f, 92f, w * 0.4f - 74f, h - 200f);
      } else {
        messageLabel.setBounds(60f, noteY + 6f, w - 120f, 44f);
      }
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      switch (style) {
        case ADVENT -> drawAdvent(batch, alpha, x, y, w, h);
        case SHELF -> drawShelf(batch, alpha, x, y, w, h);
        case SNOWFIELD -> drawSnowfield(batch, alpha, x, y, w, h);
        case ROOM -> drawRoom(batch, alpha, x, y, w, h);
      }
      if (style != Style.SHELF) drawMessageNote(batch, alpha, x, y, w);
    }

    private void drawMessageNote(Batch batch, float alpha, float x, float y, float w) {
      KitaArt.panel(batch, CARD, alpha, x + 40f, y + noteY, w - 80f, 56f);
      if (mood != Mood.NEUTRAL && !message.isEmpty()) {
        Color tint = mood == Mood.GOOD ? GO : STOP;
        KitaArt.fill(batch, tint, alpha * 0.22f, x + 42f, y + noteY + 2f, w - 84f, 52f);
        KitaArt.fill(batch, tint, alpha, x + 42f, y + noteY + 2f, 8f, 52f);
      }
    }

    private void drawFrame(Batch batch, float alpha, float x, float y, float w, float h) {
      KitaArt.shadow(batch, alpha, x, y, w, h, 7f);
      KitaArt.fill(batch, WOOD, alpha, x, y, w, h);
      KitaArt.outline(batch, WOOD_DARK, alpha, x + 6f, y + 6f, w - 12f, h - 12f, 3f);
      KitaArt.outline(batch, INK, alpha, x, y, w, h, 2f);
    }

    private void drawAdvent(Batch batch, float alpha, float x, float y, float w, float h) {
      drawFrame(batch, alpha, x, y, w, h);
      float ix = x + 16f;
      float iy = y + 16f;
      float iw = w - 32f;
      float ih = h - 32f;
      KitaArt.fill(batch, NIGHT, alpha, ix, iy, iw, ih);
      float bandHeight = ih / 8f;
      for (int band = 0; band < 8; band++) {
        float bandAlpha = alpha * (8 - band) / 12f;
        KitaArt.fill(batch, NIGHT_LIGHT, bandAlpha, ix, iy + band * bandHeight, iw, bandHeight);
      }
      KitaArt.disc(batch, Color.valueOf("fff3c4ff"), alpha, ix + iw - 70f, iy + ih - 70f, 26f);
      KitaArt.disc(batch, NIGHT, alpha, ix + iw - 60f, iy + ih - 62f, 22f);
      KitaArt.snow(batch, alpha, ix, iy + 90f, iw, ih - 100f, 7L, 70);
      // Snowy hills along the bottom, kept inside the frame.
      for (float cx = ix + 40f; cx <= ix + iw - 60f; cx += 70f) {
        KitaArt.disc(batch, SNOW_SHADE, alpha, cx + 20f, iy + 92f, 38f);
      }
      for (float cx = ix + 36f; cx <= ix + iw - 36f; cx += 64f) {
        KitaArt.disc(batch, SNOW, alpha, cx, iy + 80f, 34f);
      }
      KitaArt.fill(batch, SNOW, alpha, ix, iy, iw, 82f);
      KitaArt.holly(batch, alpha, x + 34f, y + h - 30f);
      KitaArt.holly(batch, alpha, x + w - 34f, y + h - 30f);
    }

    private void drawShelf(Batch batch, float alpha, float x, float y, float w, float h) {
      drawFrame(batch, alpha, x, y, w, h);
      float shelfWidth = w * 0.6f - 24f;
      KitaArt.fill(batch, WOOD_DARK, alpha, x + 16f, y + 16f, shelfWidth, h - 80f);
      for (float plank : new float[] {y + 24f, y + 236f}) {
        KitaArt.fill(batch, WOOD, alpha, x + 16f, plank, shelfWidth, 18f);
        KitaArt.fill(batch, Color.BLACK, alpha * 0.25f, x + 16f, plank - 6f, shelfWidth, 6f);
      }
      // An open book: two pages with a fold in the middle.
      float bookX = x + w * 0.6f + 6f;
      float bookWidth = w * 0.4f - 30f;
      float bookY = y + 70f;
      float bookHeight = h - 150f;
      KitaArt.shadow(batch, alpha, bookX, bookY, bookWidth, bookHeight, 7f);
      KitaArt.fill(
          batch, RED_DARK, alpha, bookX - 6f, bookY - 6f, bookWidth + 12f, bookHeight + 12f);
      KitaArt.fill(batch, CARD, alpha, bookX, bookY, bookWidth, bookHeight);
      KitaArt.fill(batch, PANEL, alpha, bookX, bookY, 14f, bookHeight);
      for (float line = bookY + 26f; line < bookY + bookHeight - 20f; line += 22f) {
        KitaArt.fill(batch, SNOW_SHADE, alpha * 0.6f, bookX + 22f, line, bookWidth - 40f, 1f);
      }
      KitaArt.outline(batch, INK, alpha, bookX, bookY, bookWidth, bookHeight, 2f);
    }

    private void drawRoom(Batch batch, float alpha, float x, float y, float w, float h) {
      KitaArt.panel(batch, PANEL, alpha, x, y, w, h);
      for (int row = 0; row * 48f < h - 4f; row++) {
        for (int column = 0; column * 48f < w - 4f; column++) {
          if ((row + column) % 2 != 0) continue;
          float tileWidth = Math.min(48f, w - 4f - column * 48f);
          float tileHeight = Math.min(48f, h - 4f - row * 48f);
          KitaArt.fill(
              batch,
              SNOW_SHADE,
              alpha * 0.35f,
              x + 2f + column * 48f,
              y + 2f + row * 48f,
              tileWidth,
              tileHeight);
        }
      }
    }

    private void drawSnowfield(Batch batch, float alpha, float x, float y, float w, float h) {
      KitaArt.panel(batch, Color.valueOf("bfe0f5ff"), alpha, x, y, w, h);
      KitaArt.fill(batch, Color.valueOf("e8f1faff"), alpha, x + 2f, y + 2f, w - 4f, h * 0.74f);
      KitaArt.fill(batch, SNOW_SHADE, alpha, x + 2f, y + h * 0.74f, w - 4f, 3f);
      KitaArt.snow(batch, alpha, x, y + h * 0.76f, w, h * 0.22f, 11L, 30);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("style", style.name());
      props.put("help", help);
      props.put("message", message);
      props.put("note-y", noteY);
    }

    @Override
    protected void readProps(NodeState state) {
      style = Style.valueOf(state.prop("style", Style.ROOM.name()));
      help = state.prop("help", "");
      message = state.prop("message", "");
      noteY = state.floatProp("note-y", 14f);
      rebuildContent();
    }
  }

  /**
   * A door of the advent calendar. Opening a closed door swings it open and reports its number to
   * the server, which hands out a reward if the door hides one.
   */
  public static final class DoorNode extends CanvasNode {

    static final String TYPE = "kita.door";
    static final float SIZE = 80f;
    private static final Color[] COLORS = {RED, GREEN, Color.valueOf("7d3c98ff")};
    private static final float OPEN_SECONDS = 0.35f;

    private int number;
    private boolean opened;
    private boolean locked;
    private String image = "";
    private String text = "";
    private String lockedText = "";
    // How far the door is open, from 0 to 1; opens when the player clicks it.
    private float open;
    private boolean opening;
    private Label numberLabel;
    private Label numberShadow;

    DoorNode(String id) {
      super(id, SIZE, SIZE);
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

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (locked && !opened) {
        say(this, lockedText, Mood.BAD);
        return;
      }
      if (!opened && !opening) {
        opening = true;
        if (canvas() != null) {
          canvas().fireServerEvent(EVENT_DOOR, new DialogResponseMessage.IntValue(number));
        }
      }
      say(
          this,
          KitaText.text("advent.door", number, text),
          image.isBlank() ? Mood.NEUTRAL : Mood.GOOD);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (opening && open < 1f) open = Math.min(1f, open + delta / OPEN_SECONDS);
    }

    @Override
    protected void buildContent() {
      numberShadow = KitaArt.label(String.valueOf(number), 26, INK, true);
      numberLabel = KitaArt.label(String.valueOf(number), 26, locked ? INK : SNOW, true);
      numberShadow.setAlignment(Align.center);
      numberLabel.setAlignment(Align.center);
      addActor(numberShadow);
      addActor(numberLabel);
    }

    @Override
    protected void layoutContent() {
      numberShadow.setBounds(2f, -2f, getWidth(), getHeight());
      numberLabel.setBounds(0f, 0f, getWidth(), getHeight());
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = getWidth();
      float progress = opened ? 1f : KitaArt.ease(open);
      boolean showNumber = progress < 0.5f;
      numberLabel.setVisible(showNumber);
      numberShadow.setVisible(showNumber && !locked);
      KitaArt.shadow(batch, alpha, x, y, s, s, 4f);
      if (progress > 0f) {
        // The niche behind the door with what lies inside.
        KitaArt.fill(batch, WOOD_DARK, alpha, x, y, s, s);
        KitaArt.fill(batch, Color.valueOf("3b2414ff"), alpha, x + 5f, y + 5f, s - 10f, s - 10f);
        float pop = 0.6f + 0.4f * progress;
        float imageSize = (s - 24f) * pop;
        if (image.isBlank()) {
          float starWidth = KitaArt.spriteWidth(KitaArt.STAR, 4f);
          KitaArt.sprite(
              batch, KitaArt.STAR, alpha * progress, x + (s - starWidth) / 2f, y + 24f, 4f);
        } else {
          KitaArt.disc(batch, GOLD, alpha * 0.35f * progress, x + s / 2f, y + s / 2f, s * 0.42f);
          KitaArt.image(
              batch,
              image,
              alpha * progress,
              x + (s - imageSize) / 2f,
              y + (s - imageSize) / 2f,
              imageSize,
              imageSize);
        }
      }
      // The door leaf swings to the left and gets narrower and darker while it opens.
      float leafWidth = progress >= 1f ? 10f : s * (1f - 0.88f * progress);
      Color color = locked ? GOLD : COLORS[number % COLORS.length];
      KitaArt.fill(batch, color, alpha, x, y, leafWidth, s);
      KitaArt.fill(batch, Color.BLACK, alpha * 0.45f * progress, x, y, leafWidth, s);
      if (progress < 0.5f) {
        Color frame = locked ? GOLD_DARK : color.cpy().mul(0.7f, 0.7f, 0.7f, 1f);
        KitaArt.outline(batch, frame, alpha, x + 6f, y + 6f, leafWidth - 12f, s - 12f, 2f);
        KitaArt.disc(batch, locked ? INK : GOLD, alpha, x + leafWidth - 13f, y + s / 2f, 4f);
        if (locked) KitaArt.sprite(batch, KitaArt.STAR, alpha, x + 8f, y + s - 28f, 2f);
      }
      KitaArt.outline(batch, INK, alpha, x, y, s, s, 2f);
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

  /** A book on the shelf; clicking it lifts it out and shows its text on the open book. */
  public static final class BookNode extends CanvasNode {

    static final String TYPE = "kita.book";
    static final float WIDTH = 104f;
    static final float HEIGHT = 140f;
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
    private boolean chosen;
    private Label titleLabel;

    BookNode(String id) {
      super(id, WIDTH, HEIGHT);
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
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      all(this, BookNode.class).forEach(book -> book.chosen = false);
      chosen = true;
      say(this, title + "\n\n" + text, Mood.NEUTRAL);
      if (canvas() != null) {
        canvas().fireServerEvent(EVENT_BOOK, new DialogResponseMessage.IntValue(index));
      }
    }

    @Override
    protected void buildContent() {
      titleLabel = KitaArt.label(title, 11, INK, true);
      titleLabel.setWrap(true);
      titleLabel.setAlignment(Align.center);
      addActor(titleLabel);
    }

    @Override
    protected void layoutContent() {
      titleLabel.setBounds(18f, 32f, getWidth() - 26f, 76f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float lift = chosen ? 10f : 0f;
      titleLabel.setY(32f + lift);
      float x = getX();
      float y = getY() + lift;
      float w = getWidth();
      float h = getHeight();
      Color cover = COVERS[Math.floorMod(index, COVERS.length)];
      KitaArt.shadow(batch, alpha, x, y, w, h, chosen ? 9f : 4f);
      KitaArt.fill(batch, cover, alpha, x, y, w, h);
      KitaArt.fill(batch, cover.cpy().mul(0.6f, 0.6f, 0.6f, 1f), alpha, x, y, 12f, h);
      KitaArt.fill(batch, GOLD, alpha, x + 12f, y + 14f, w - 12f, 4f);
      KitaArt.fill(batch, GOLD, alpha, x + 12f, y + h - 18f, w - 12f, 4f);
      KitaArt.panel(batch, CARD, alpha, x + 16f, y + 30f, w - 22f, 80f);
      KitaArt.outline(batch, chosen ? GOLD : INK, alpha, x, y, w, h, chosen ? 3f : 2f);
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
