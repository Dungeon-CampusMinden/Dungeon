package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.FELT;
import static rooms.christmaskita.canvas.KitaArt.FELT_DARK;
import static rooms.christmaskita.canvas.KitaArt.GO;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.GOLD_DARK;
import static rooms.christmaskita.canvas.KitaArt.GREEN;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.MUTED;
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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.canvas.CanvasArea;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.List;
import java.util.Random;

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

  /** Server event raised when every memory pair was found. */
  public static final String EVENT_MEMORY_SOLVED = "kita-memory-solved";

  /** Server event raised when the wrapping paper lies well away from the gift box. */
  public static final String EVENT_UNWRAPPED = "kita-unwrapped";

  /** Server event of a book, with the book index as {@link DialogResponseMessage.IntValue}. */
  public static final String EVENT_BOOK = "kita-book";

  /** Server event raised when a minigame was finished, e.g. a prank or a repair. */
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
    CanvasNodeType.register(NoteNode.TYPE, state -> new NoteNode(state.id()));
    CanvasNodeType.register(DoorNode.TYPE, state -> new DoorNode(state.id()));
    CanvasNodeType.register(CardNode.TYPE, state -> new CardNode(state.id()));
    CanvasNodeType.register(PaperNode.TYPE, state -> new PaperNode(state.id()));
    CanvasNodeType.register(BoxNode.TYPE, state -> new BoxNode(state.id()));
    CanvasNodeType.register(BookNode.TYPE, state -> new BookNode(state.id()));
    CanvasNodeType.register(ToyNode.TYPE, state -> new ToyNode(state.id()));
    CanvasNodeType.register(CrateNode.TYPE, state -> new CrateNode(state.id()));
    CanvasNodeType.register(FieldNode.TYPE, state -> new FieldNode(state.id()));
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
   * Replaces typographic characters the game fonts can not show, e.g. German quotes and dashes.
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
    /** A table under the gift. */
    GIFT,
    /** Green felt for the memory cards. */
    MEMORY,
    /** A bookshelf with an open book next to it. */
    SHELF,
    /** Fridolin's mess on the Kita floor. */
    CHAOS,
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

    private Style style = Style.GIFT;
    private String help = "";
    private String message = "";
    private Mood mood = Mood.NEUTRAL;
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
      board.help = plain(help);
      board.message = plain(message);
      board.position(0f, 0f);
      board.z(-1000);
      return board;
    }

    void feedback(String text, Mood newMood) {
      message = plain(text);
      mood = newMood;
      if (messageLabel != null) messageLabel.setText(message);
    }

    private boolean dark() {
      return style == Style.ADVENT || style == Style.MEMORY || style == Style.SHELF;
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
        messageLabel.setBounds(60f, 20f, w - 120f, 44f);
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
        case MEMORY -> drawFelt(batch, alpha, x, y, w, h);
        case SHELF -> drawShelf(batch, alpha, x, y, w, h);
        case SNOWFIELD -> drawSnowfield(batch, alpha, x, y, w, h);
        case CHAOS -> drawChaos(batch, alpha, x, y, w, h, true);
        case ROOM -> drawChaos(batch, alpha, x, y, w, h, false);
        default -> drawTable(batch, alpha, x, y, w, h);
      }
      if (style != Style.SHELF) drawMessageNote(batch, alpha, x, y, w);
    }

    private void drawMessageNote(Batch batch, float alpha, float x, float y, float w) {
      KitaArt.panel(batch, CARD, alpha, x + 40f, y + 14f, w - 80f, 56f);
      if (mood != Mood.NEUTRAL && !message.isEmpty()) {
        Color tint = mood == Mood.GOOD ? GO : STOP;
        KitaArt.fill(batch, tint, alpha * 0.22f, x + 42f, y + 16f, w - 84f, 52f);
        KitaArt.fill(batch, tint, alpha, x + 42f, y + 16f, 8f, 52f);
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

    private void drawFelt(Batch batch, float alpha, float x, float y, float w, float h) {
      drawFrame(batch, alpha, x, y, w, h);
      KitaArt.fill(batch, FELT, alpha, x + 16f, y + 16f, w - 32f, h - 32f);
      KitaArt.outline(batch, FELT_DARK, alpha, x + 28f, y + 84f, w - 56f, h - 150f, 3f);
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

    private void drawTable(Batch batch, float alpha, float x, float y, float w, float h) {
      KitaArt.panel(batch, PANEL, alpha, x, y, w, h);
      KitaArt.fill(batch, WOOD, alpha, x + 2f, y + 2f, w - 4f, 190f);
      for (float plank = y + 40f; plank < y + 190f; plank += 38f) {
        KitaArt.fill(batch, WOOD_DARK, alpha * 0.5f, x + 2f, plank, w - 4f, 2f);
      }
      KitaArt.holly(batch, alpha, x + 34f, y + h - 30f);
      KitaArt.holly(batch, alpha, x + w - 34f, y + h - 30f);
    }

    private void drawChaos(
        Batch batch, float alpha, float x, float y, float w, float h, boolean wichtel) {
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
      if (wichtel) KitaArt.sprite(batch, KitaArt.WICHTEL, alpha, x + w - 76f, y + h - 104f, 4f);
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
    }

    @Override
    protected void readProps(NodeState state) {
      style = Style.valueOf(state.prop("style", Style.GIFT.name()));
      help = state.prop("help", "");
      message = state.prop("message", "");
      rebuildContent();
    }
  }

  /** A paper note pinned to the board, e.g. the tag of a gift. */
  public static final class NoteNode extends CanvasNode {

    static final String TYPE = "kita.note";

    private String text = "";
    private Label label;

    NoteNode(String id) {
      super(id, 260f, 180f);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates a note.
     *
     * @param id node id
     * @param text text on the note
     * @return the note
     */
    public static NoteNode of(String id, String text) {
      NoteNode note = fixed(new NoteNode(id));
      note.text = plain(text);
      return note;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      label = KitaArt.label(text, 17, INK, false);
      label.setWrap(true);
      label.setAlignment(Align.center);
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      label.setBounds(18f, 14f, getWidth() - 36f, getHeight() - 44f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      KitaArt.panel(batch, CARD, alpha, x, y, getWidth(), getHeight());
      KitaArt.fill(batch, RED, alpha, x, y + getHeight() - 22f, getWidth(), 22f);
      KitaArt.disc(batch, INK, alpha, x + getWidth() / 2f, y + getHeight() - 11f, 6f);
      KitaArt.disc(batch, CARD, alpha, x + getWidth() / 2f, y + getHeight() - 11f, 4f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("text", text);
    }

    @Override
    protected void readProps(NodeState state) {
      text = state.prop("text", "");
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
      door.text = plain(text);
      door.lockedText = plain(lockedText);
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
      say(this, "Türchen " + number + ": " + text, image.isBlank() ? Mood.NEUTRAL : Mood.GOOD);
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

  /**
   * A memory card that flips over when clicked. Two cards with the same pair number form a pair;
   * once all pairs are found the server is told so.
   */
  public static final class CardNode extends CanvasNode {

    static final String TYPE = "kita.card";
    static final float SIZE = 88f;
    private static final float FLIP_BACK_DELAY = 0.9f;
    private static final float FLIP_SECONDS = 0.22f;

    private int pair;
    private String front = "";
    private boolean solved;
    private boolean faceUp;
    private boolean matched;
    // Counts the times the card was turned up, so a delayed flip-back only hides the same turn.
    private int turns;
    private int hideTurn;
    private float hideIn = -1f;
    // Shown side, 0 = back, 1 = front; follows faceUp over FLIP_SECONDS.
    private float side;

    CardNode(String id) {
      super(id, SIZE, SIZE);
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
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (shown() || canvas() == null) return;
      List<CardNode> open =
          all(this, CardNode.class).stream().filter(card -> card.faceUp && !card.matched).toList();
      if (open.size() >= 2) {
        // The previous pair is still showing; hide it right away instead of waiting.
        open.forEach(CardNode::hide);
        open = List.of();
      }
      faceUp = true;
      turns++;
      if (open.isEmpty()) return;
      CardNode other = open.getFirst();
      if (other.pair == pair) {
        matched = true;
        other.matched = true;
        boolean done = all(this, CardNode.class).stream().allMatch(card -> card.matched);
        say(this, done ? "Alle Paare gefunden!" : "Ein Paar!", Mood.GOOD);
        if (done) canvas().fireServerEvent(EVENT_MEMORY_SOLVED);
        return;
      }
      say(this, "Kein Paar. Merk dir die Bilder!", Mood.NEUTRAL);
      flipBackLater();
      other.flipBackLater();
    }

    private void flipBackLater() {
      hideIn = FLIP_BACK_DELAY;
      hideTurn = turns;
    }

    private void hide() {
      faceUp = false;
      hideIn = -1f;
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (hideIn >= 0f) {
        hideIn -= delta;
        if (hideIn < 0f && turns == hideTurn && !matched) hide();
      }
      float target = shown() ? 1f : 0f;
      float step = delta / FLIP_SECONDS;
      side = side < target ? Math.min(target, side + step) : Math.max(target, side - step);
    }

    @Override
    protected void buildContent() {
      // A card shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = getWidth();
      // The card turns around its vertical axis: it gets narrow and shows the other side.
      float turn = Math.abs((float) Math.cos(side * Math.PI));
      float w = Math.max(2f, s * turn);
      float left = x + (s - w) / 2f;
      KitaArt.shadow(batch, alpha, left, y, w, s, 4f);
      if (side >= 0.5f) {
        boolean found = matched || solved;
        KitaArt.fill(batch, found ? Color.valueOf("e3f4e7ff") : CARD, alpha, left, y, w, s);
        float inner = s - 22f;
        KitaArt.image(
            batch, front, alpha, left + (w - inner * turn) / 2f, y + 11f, inner * turn, inner);
        KitaArt.outline(batch, found ? GO : INK, alpha, left, y, w, s, found ? 3f : 2f);
        return;
      }
      KitaArt.fill(batch, RED, alpha, left, y, w, s);
      KitaArt.outline(batch, GOLD, alpha, left + 5f, y + 5f, w - 10f, s - 10f, 2f);
      for (int row = 0; row < 4; row++) {
        for (int column = row % 2; column < 4; column += 2) {
          float dot = (12f + column * 21f) * turn;
          if (dot < w - 8f)
            KitaArt.disc(batch, RED_DARK, alpha, left + dot, y + 12f + row * 21f, 4f);
        }
      }
      if (turn > 0.3f) {
        float starWidth = KitaArt.spriteWidth(KitaArt.STAR, 4f) * turn;
        KitaArt.disc(batch, RED_DARK, alpha, left + w / 2f, y + s / 2f, 22f * turn);
        KitaArt.sprite(
            batch, KitaArt.STAR, alpha, left + (w - starWidth) / 2f, y + s / 2f - 16f, 4f * turn);
      }
      KitaArt.outline(batch, INK, alpha, left, y, w, s, 2f);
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
      side = solved ? 1f : 0f;
    }
  }

  /**
   * The gift box under the wrapping paper. Once every scrap lies well away from it, outside a
   * margin around the box, the lid comes off and the content rises out of the box.
   */
  public static final class BoxNode extends CanvasNode {

    static final String TYPE = "kita.box";
    static final float SIZE = 230f;
    // Paper has to lie this far away from the box, not just next to it.
    static final float MARGIN = 60f;
    private static final float REVEAL_SECONDS = 0.8f;

    private String image = "";
    private String content = "";
    private boolean unwrapped;
    private boolean revealing;
    private float reveal;

    BoxNode(String id) {
      super(id, SIZE, SIZE);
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
      box.content = plain(content);
      box.unwrapped = unwrapped;
      box.z(-500);
      return box;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    /** Reveals the content once the last paper lies outside the margin around the box. */
    void checkUncovered() {
      if (unwrapped || revealing || canvas() == null) return;
      Rectangle bounds = new Rectangle(bounds());
      bounds.set(
          bounds.x - MARGIN,
          bounds.y - MARGIN,
          bounds.width + 2f * MARGIN,
          bounds.height + 2f * MARGIN);
      boolean covered =
          all(this, PaperNode.class).stream().anyMatch(paper -> paper.bounds().overlaps(bounds));
      if (covered) return;
      revealing = true;
      say(
          this,
          content.isBlank() ? "Das Geschenk ist leer." : "Im Geschenk: " + content + "!",
          Mood.GOOD);
      canvas().fireServerEvent(EVENT_UNWRAPPED);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (revealing && reveal < 1f) reveal = Math.min(1f, reveal + delta / REVEAL_SECONDS);
    }

    @Override
    protected void buildContent() {
      // The box shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = getWidth();
      float progress = unwrapped ? 1f : KitaArt.ease(reveal);
      float bodyHeight = s * 0.72f;
      KitaArt.shadow(batch, alpha, x, y, s, bodyHeight, 6f);
      if (progress <= 0f) {
        // The area the paper has to leave.
        KitaArt.outline(
            batch,
            GOLD,
            alpha * 0.6f,
            x - MARGIN,
            y - MARGIN,
            s + 2f * MARGIN,
            s + 2f * MARGIN,
            2f);
        // A wrapped box: red with a golden ribbon and a bow on the lid.
        KitaArt.fill(batch, RED, alpha, x, y, s, bodyHeight);
        KitaArt.fill(batch, RED_DARK, alpha, x - 8f, y + bodyHeight - 30f, s + 16f, 34f);
        KitaArt.fill(batch, GOLD, alpha, x + s / 2f - 12f, y, 24f, bodyHeight + 4f);
        KitaArt.fill(batch, GOLD, alpha, x, y + bodyHeight / 2f - 12f, s, 24f);
        float bowWidth = KitaArt.spriteWidth(KitaArt.BOW, 7f);
        KitaArt.sprite(batch, KitaArt.BOW, alpha, x + (s - bowWidth) / 2f, y + bodyHeight - 8f, 7f);
        KitaArt.outline(batch, INK, alpha, x, y, s, bodyHeight, 2f);
        return;
      }
      // An open box: the lid lies aside, the content floats up with some sparkle.
      KitaArt.fill(batch, Color.valueOf("ca8a4bff"), alpha, x, y, s, bodyHeight);
      KitaArt.fill(
          batch, Color.valueOf("6b4320ff"), alpha, x + 10f, y + bodyHeight - 26f, s - 20f, 22f);
      KitaArt.outline(batch, INK, alpha, x, y, s, bodyHeight, 2f);
      float lidX = x + s + 10f - 40f * (1f - progress);
      KitaArt.fill(batch, RED_DARK, alpha * progress, lidX, y, 34f, s * 0.5f);
      KitaArt.outline(batch, INK, alpha * progress, lidX, y, 34f, s * 0.5f, 2f);
      float itemSize = 110f * (0.5f + 0.5f * progress);
      float itemY = y + bodyHeight - 40f + 70f * progress;
      float centerX = x + s / 2f;
      float centerY = itemY + itemSize / 2f;
      KitaArt.disc(batch, GOLD, alpha * 0.35f * progress, centerX, centerY, itemSize * 0.75f);
      KitaArt.image(
          batch, image, alpha * progress, x + (s - itemSize) / 2f, itemY, itemSize, itemSize);
      for (int spark = 0; spark < 6; spark++) {
        double angle = spark * Math.PI / 3 + progress * 2;
        float radius = itemSize * 0.8f * progress;
        KitaArt.disc(
            batch,
            GOLD,
            alpha * progress,
            centerX + (float) Math.cos(angle) * radius,
            centerY + (float) Math.sin(angle) * radius,
            4f);
      }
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
    private static final Color[] PAPERS = {RED, GREEN, Color.valueOf("2e6da4ff"), GOLD_DARK};

    private int pattern;

    PaperNode(String id) {
      super(id, 96f, 96f);
    }

    /**
     * Creates a scrap of paper.
     *
     * @param index index of the scrap, also its id
     * @param pattern paper color and pattern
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
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      Color paper = PAPERS[Math.floorMod(pattern, PAPERS.length)];
      KitaArt.shadow(batch, alpha, x, y, w, h, selected() ? 8f : 3f);
      KitaArt.fill(batch, paper, alpha, x, y, w, h);
      switch (Math.floorMod(pattern / PAPERS.length, 3)) {
        case 0 -> {
          for (float px = x + 12f; px < x + w; px += 24f) {
            for (float py = y + 12f; py < y + h; py += 24f) {
              KitaArt.disc(batch, SNOW, alpha * 0.8f, px, py, 4f);
            }
          }
        }
        case 1 -> {
          for (float px = x + 8f; px < x + w; px += 20f) {
            KitaArt.fill(batch, GOLD, alpha, px, y, 6f, h);
          }
        }
        default -> {
          for (float px = x + 6f; px < x + w - 16f; px += 30f) {
            for (float py = y + 6f; py < y + h - 16f; py += 30f) {
              KitaArt.sprite(batch, KitaArt.STAR, alpha, px, py, 2f);
            }
          }
        }
      }
      KitaArt.outline(batch, INK, alpha * 0.6f, x, y, w, h, 1f);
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
      book.title = plain(title);
      book.text = plain(text);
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

  /**
   * A toy Fridolin threw on the floor. Players drag it into the crate of its kind; a wrong crate
   * throws it back.
   */
  public static final class ToyNode extends CanvasNode {

    static final String TYPE = "kita.toy";
    static final float SIZE = 64f;

    private int kind;
    private String icon = "";
    private float homeX = Float.NaN;
    private float homeY;
    private boolean stored;

    ToyNode(String id) {
      super(id, SIZE, SIZE);
    }

    /**
     * Creates a toy.
     *
     * @param index index of the toy, also its id
     * @param kind crate the toy belongs in
     * @param icon picture of the toy
     * @return the toy
     */
    public static ToyNode of(int index, int kind, String icon) {
      ToyNode toy = new ToyNode("toy-" + index);
      toy.kind = kind;
      toy.icon = icon;
      toy.selectable(true);
      toy.deletable(false);
      return toy;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onAdd(CanvasArea area) {
      if (Float.isNaN(homeX)) {
        homeX = x();
        homeY = y();
      }
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      if (stored || canvas() == null) return;
      float cx = x() + getWidth() / 2f;
      float cy = y() + getHeight() / 2f;
      CrateNode crate =
          all(this, CrateNode.class).stream()
              .filter(candidate -> candidate.bounds().contains(cx, cy))
              .findFirst()
              .orElse(null);
      if (crate == null) return;
      if (crate.kind != kind) {
        say(this, "Das gehört nicht in die " + crate.label + "!", Mood.BAD);
        position(homeX, homeY);
        return;
      }
      stored = true;
      setVisible(false);
      setTouchable(Touchable.disabled);
      crate.stored++;
      boolean done = all(this, ToyNode.class).stream().allMatch(toy -> toy.stored);
      say(this, done ? "Alles aufgeräumt!" : "Richtig, ab in die " + crate.label + "!", Mood.GOOD);
      if (done) canvas().fireServerEvent(EVENT_DONE);
    }

    @Override
    protected void buildContent() {
      // A toy shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = getWidth();
      KitaArt.disc(batch, Color.BLACK, alpha * 0.15f, x + s / 2f + 4f, y + s / 2f - 4f, s * 0.48f);
      KitaArt.disc(batch, CARD, alpha, x + s / 2f, y + s / 2f, s * 0.48f);
      KitaArt.image(batch, icon, alpha, x + 10f, y + 10f, s - 20f, s - 20f);
      if (selected()) KitaArt.outline(batch, GOLD, alpha, x, y, s, s, 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("kind", kind);
      props.put("icon", icon);
    }

    @Override
    protected void readProps(NodeState state) {
      kind = state.intProp("kind", 0);
      icon = state.prop("icon", "");
    }
  }

  /** A wooden crate toys of one kind are put into. */
  public static final class CrateNode extends CanvasNode {

    static final String TYPE = "kita.crate";
    static final float WIDTH = 210f;
    static final float HEIGHT = 140f;

    private int kind;
    private String label = "";
    private String icon = "";
    private int needed;
    private int stored;
    private Label nameLabel;
    private Label countLabel;

    CrateNode(String id) {
      super(id, WIDTH, HEIGHT);
      setTouchable(Touchable.disabled);
    }

    /**
     * Creates a crate.
     *
     * @param kind kind of toys the crate takes
     * @param label name of the crate
     * @param icon picture on the crate
     * @param needed number of toys of its kind
     * @return the crate
     */
    public static CrateNode of(int kind, String label, String icon, int needed) {
      CrateNode crate = fixed(new CrateNode("crate-" + kind));
      crate.kind = kind;
      crate.label = plain(label);
      crate.icon = icon;
      crate.needed = needed;
      crate.z(-400);
      return crate;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    protected void buildContent() {
      nameLabel = KitaArt.label(label, 16, INK, true);
      nameLabel.setAlignment(Align.center);
      addActor(nameLabel);
      countLabel = KitaArt.label("", 15, MUTED, true);
      countLabel.setAlignment(Align.center);
      addActor(countLabel);
    }

    @Override
    protected void layoutContent() {
      nameLabel.setBounds(20f, 30f, getWidth() - 40f, 24f);
      countLabel.setBounds(20f, 8f, getWidth() - 40f, 22f);
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (countLabel != null) countLabel.setText(stored + " / " + needed);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      boolean full = stored >= needed;
      KitaArt.shadow(batch, alpha, x, y, w, h, 6f);
      KitaArt.fill(batch, WOOD, alpha, x, y, w, h);
      for (float plank = y + h / 3f; plank < y + h; plank += h / 3f) {
        KitaArt.fill(batch, WOOD_DARK, alpha, x, plank, w, 3f);
      }
      KitaArt.fill(batch, WOOD_DARK, alpha, x + 8f, y, 8f, h);
      KitaArt.fill(batch, WOOD_DARK, alpha, x + w - 16f, y, 8f, h);
      KitaArt.panel(batch, CARD, alpha, x + 16f, y + 6f, w - 32f, 52f);
      KitaArt.disc(batch, CARD, alpha, x + w / 2f, y + h - 30f, 26f);
      KitaArt.image(batch, icon, alpha, x + w / 2f - 18f, y + h - 48f, 36f, 36f);
      KitaArt.outline(batch, full ? GO : INK, alpha, x, y, w, h, full ? 4f : 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("kind", kind);
      props.put("label", label);
      props.put("icon", icon);
      props.put("needed", needed);
    }

    @Override
    protected void readProps(NodeState state) {
      kind = state.intProp("kind", 0);
      label = state.prop("label", "");
      icon = state.prop("icon", "");
      needed = state.intProp("needed", 1);
      rebuildContent();
    }
  }

  /**
   * A snowy garden with nine snow hills Fridolin pops out of. Players catch him by clicking him
   * while he looks out; every catch makes him a little faster.
   */
  public static final class FieldNode extends CanvasNode {

    static final String TYPE = "kita.field";
    static final float WIDTH = 780f;
    static final float HEIGHT = 380f;
    private static final int HILLS = 9;
    private static final float PIXEL = 4f;
    private static final Color GROUND = Color.valueOf("e8f1faff");

    private int needed;
    private int caught;
    private int hill = -1;
    private int lastHill = -1;
    // Seconds Fridolin stays out, seconds until he comes out again, and how far he is out.
    private float stay;
    private float wait = 0.8f;
    private float rise;
    private boolean hit;
    private final Random random = new Random();

    FieldNode(String id) {
      super(id, WIDTH, HEIGHT);
    }

    /**
     * Creates the garden.
     *
     * @param needed number of catches needed
     * @return the garden
     */
    public static FieldNode of(int needed) {
      FieldNode field = fixed(new FieldNode("field"));
      field.needed = needed;
      return field;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    private float speed() {
      return 1f + 0.12f * caught;
    }

    private float hillX(int index) {
      return 130f + (index % 3) * 260f;
    }

    private float hillY(int index) {
      return 40f + (index / 3) * 100f;
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      if (caught >= needed) return;
      if (hill < 0) {
        wait -= delta;
        if (wait > 0f) return;
        do {
          hill = random.nextInt(HILLS);
        } while (hill == lastHill);
        stay = 1.15f / speed();
        rise = 0f;
        hit = false;
        return;
      }
      rise = Math.min(1f, rise + delta * 6f);
      stay -= delta;
      if (stay <= 0f) {
        lastHill = hill;
        hill = -1;
        wait = (0.35f + random.nextFloat() * 0.5f) / speed();
      }
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (hill < 0 || hit || caught >= needed || canvas() == null) return;
      float dx = localX - hillX(hill);
      float dy = localY - (hillY(hill) + 10f + 50f * rise);
      if (dx * dx + dy * dy > 60f * 60f) {
        say(this, "Daneben! Fridolin kichert.", Mood.BAD);
        return;
      }
      hit = true;
      caught++;
      stay = Math.min(stay, 0.25f);
      if (caught >= needed) {
        say(this, "Erwischt! Fridolin gibt auf.", Mood.GOOD);
        canvas().fireServerEvent(EVENT_DONE);
      } else {
        say(this, "Erwischt! " + caught + " von " + needed + ".", Mood.GOOD);
      }
    }

    @Override
    protected void buildContent() {
      // The garden shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      for (int row = 2; row >= 0; row--) {
        for (int column = 0; column < 3; column++) {
          int index = row * 3 + column;
          float cx = x + hillX(index);
          float cy = y + hillY(index);
          // Fridolin sits behind the dome, so it hides his legs while he looks out.
          if (index == hill) drawWichtel(batch, alpha, cx, cy);
          KitaArt.disc(batch, Color.BLACK, alpha * 0.12f, cx + 6f, cy - 4f, 54f);
          KitaArt.disc(batch, SNOW_SHADE, alpha, cx, cy, 52f);
          KitaArt.disc(batch, SNOW, alpha, cx - 6f, cy + 5f, 45f);
          // The lower half of the dome lies in the snow.
          KitaArt.fill(batch, GROUND, alpha, cx - 62f, cy - 36f, 124f, 34f);
          KitaArt.fill(batch, SNOW_SHADE, alpha, cx - 52f, cy - 4f, 104f, 4f);
        }
      }
      // Catches as stars in the corner.
      for (int star = 0; star < needed; star++) {
        float sx = x + WIDTH - 40f - star * 30f;
        float starAlpha = star < caught ? alpha : alpha * 0.25f;
        KitaArt.sprite(batch, KitaArt.STAR, starAlpha, sx, y + HEIGHT - 24f, 3f);
      }
    }

    private void drawWichtel(Batch batch, float alpha, float cx, float cy) {
      float width = KitaArt.spriteWidth(KitaArt.WICHTEL, PIXEL);
      // He looks out from behind the dome: only head and hat come up over it.
      float bottom = cy - 20f + 46f * KitaArt.ease(rise);
      float wichtelAlpha = hit ? alpha * 0.5f : alpha;
      KitaArt.sprite(batch, KitaArt.WICHTEL, wichtelAlpha, cx - width / 2f, bottom, PIXEL);
      if (hit) KitaArt.sprite(batch, KitaArt.STAR, alpha, cx + 14f, bottom + 50f, 3f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("needed", needed);
    }

    @Override
    protected void readProps(NodeState state) {
      needed = state.intProp("needed", 3);
    }
  }
}
