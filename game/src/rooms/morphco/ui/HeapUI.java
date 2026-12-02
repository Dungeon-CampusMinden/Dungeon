package rooms.morphco.ui;

import static engine.input.Binding.key;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.RandomXS128;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import engine.input.ActionId;
import engine.input.ContextSpec;
import engine.input.GameInput;
import engine.input.InputDevice;
import engine.input.UiActions;
import engine.sound.Sounds;
import engine.utils.Cursors;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import feature.canvas.CanvasGraphics;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasSharing;
import feature.canvas.NodeState;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import java.util.ArrayList;
import java.util.List;
import rooms.morphco.util.MorphCoSounds;

/**
 * A heap to dig through: the waste paper basket in F-04 and the pile in A-12.
 *
 * <p>Loose pieces lie on a bed in the middle of the canvas. A click tosses a piece aside, a drag
 * pulls it away. Without a mouse, tab and the left and right arrow keys pick one of the {@link
 * #choices()}, and space or enter uses it. With the pad, A tosses the piece under the cursor at
 * once.
 *
 * <p>All players at a heap see the same heap. The pieces start from the places and turns of the
 * heap's seed in {@link MorphCoDialogs#HEAP_SEED}, and the canvas shares where a piece lies,
 * relative to the bed, in its props: a piece another player tosses flies off here too, one they
 * drag slides along.
 */
abstract class HeapUI extends MorphCoConsoleUI {

  /** Picks the next choice without a mouse. */
  static final ActionId NEXT =
      new ActionId("morphco", "trash_next", key(Keys.TAB), key(Keys.RIGHT));

  /** Picks the previous choice without a mouse. */
  static final ActionId PREVIOUS = new ActionId("morphco", "trash_previous", key(Keys.LEFT));

  /** Uses the picked choice without a mouse. */
  static final ActionId USE =
      new ActionId("morphco", "trash_use", key(Keys.SPACE), key(Keys.ENTER));

  /**
   * Input of the heaps: everything a plain dialog takes, so the pad cursor works, and the keys that
   * pick and use a piece. Left and right take only the pad, since the arrow keys pick a piece.
   */
  static final ContextSpec INPUT =
      UiActions.modal(
              "morphco_trash",
              UiActions.NAV_UP,
              UiActions.NAV_DOWN,
              UiActions.CLICK,
              NEXT,
              PREVIOUS,
              USE)
          .padOnly(UiActions.NAV_LEFT, UiActions.NAV_RIGHT);

  /** Width of the bed the heap lies on. */
  static final float BED_WIDTH = 560;

  /** Height of the bed the heap lies on. */
  static final float BED_HEIGHT = 360;

  /** Width of the bed's steel rim. */
  static final float RIM = 16;

  /** Seconds a tossed piece flies. */
  static final float TOSS_SECONDS = .5f;

  /** Seconds a piece takes to follow a drag of another player, a little longer than they come. */
  private static final float SLIDE_SECONDS = .1f;

  /** Seconds a word on a piece takes to fade in or out. */
  private static final float WORD_FADE_SECONDS = .15f;

  private static final float MARGIN = 16;
  private static final String PROP_X = "heapX";
  private static final String PROP_Y = "heapY";
  private static final String PROP_SPIN = "heapSpin";
  private static final String PROP_TOSSES = "heapTosses";
  private static final String PROP_Z = "heapZ";

  private final RandomXS128 random;
  private final CanvasNode bed;
  private final List<CanvasNode> lying = new ArrayList<>();
  private float fieldWidth;
  private CanvasNode focused;
  private boolean drawn;

  /**
   * Creates the dialog with the bed, but nothing on it yet.
   *
   * @param context dialog context of the server dialog
   * @param title localized title
   * @param instruction localized instruction
   * @param help localized text of the help popup
   * @param bed the bed, {@link #BED_WIDTH} by {@link #BED_HEIGHT}
   */
  HeapUI(DialogContext context, String title, String instruction, String help, CanvasNode bed) {
    super(context, title, instruction, help, CanvasSharing.PROPS);
    random = new RandomXS128(context.find(MorphCoDialogs.HEAP_SEED, Integer.class).orElse(0));
    this.bed = area().addNode(bed);
    UIUtils.onUiAction(this, NEXT, () -> focusNext(1));
    UIUtils.onUiAction(this, PREVIOUS, () -> focusNext(-1));
    UIUtils.onUiAction(this, USE, this::useFocused);
  }

  /**
   * Returns what the keys can pick, from the first pick on.
   *
   * @return pieces and other nodes that can be used now
   */
  protected abstract List<CanvasNode> choices();

  /**
   * Uses a choice that is not a {@link TossNode}. The keys pick nothing afterwards.
   *
   * @param choice the picked node
   */
  protected void open(CanvasNode choice) {}

  /**
   * Puts a node onto the bed; it keeps its place on the bed when the canvas changes its size.
   *
   * @param node node in bed coordinates, see {@link #place(CanvasNode, Spot, float)}
   * @param <T> type of the node
   * @return the node
   */
  protected final <T extends CanvasNode> T lay(T node) {
    area().addNode(node);
    lying.add(node);
    return node;
  }

  /**
   * Places a piece at a spot, shifted by a random amount so no two heaps look alike.
   *
   * @param piece the piece, before the dialog was drawn
   * @param spot place relative to the bed's center
   * @param jitter largest shift in each direction
   */
  protected final void place(TossNode piece, Spot spot, float jitter) {
    piece.restX = (BED_WIDTH - spot.size()) / 2 + spot.x() + seeded(-jitter, jitter);
    piece.restY = (BED_HEIGHT - spot.size()) / 2 + spot.y() + seeded(-jitter, jitter);
    piece.position(bed.x() + piece.restX, bed.y() + piece.restY);
  }

  /**
   * Returns a random number from the heap's seed. Every player's dialog draws the same numbers in
   * the same order, so the dialog must draw them while it builds the heap, never later.
   *
   * @param min smallest number
   * @param max largest number
   * @return a number between both
   */
  protected final float seeded(float min, float max) {
    return min + random.nextFloat() * (max - min);
  }

  /**
   * Tells whether the dialog has been drawn. Before, it shows shared state at once instead of
   * moving pieces there.
   *
   * @return true from the first frame on
   */
  protected final boolean drawn() {
    return drawn;
  }

  /**
   * Returns the bed.
   *
   * @return the bed node
   */
  protected final CanvasNode bed() {
    return bed;
  }

  /**
   * Tells whether the keys picked a node.
   *
   * @param node the node
   * @return true if it is the current pick
   */
  protected final boolean isFocused(CanvasNode node) {
    return focused == node;
  }

  @Override
  protected final float arrange(float width, float height) {
    fieldWidth = width;
    drawn = true;
    float needed = MARGIN + BED_HEIGHT + MARGIN;
    float x = Math.round((width - BED_WIDTH) / 2);
    float y = -Math.round((Math.max(needed, height) + BED_HEIGHT) / 2);
    float dx = x - bed.x();
    float dy = y - bed.y();
    bed.position(x, y);
    // The pieces keep their place on the bed, even while they fly.
    for (CanvasNode node : lying) node.position(node.x() + dx, node.y() + dy);
    return needed;
  }

  private void focusNext(int step) {
    List<CanvasNode> choices = choices();
    if (choices.isEmpty()) return;
    int index = choices.indexOf(focused);
    focused =
        index < 0 ? choices.getFirst() : choices.get(Math.floorMod(index + step, choices.size()));
  }

  // After a toss the next choice is picked, so space digs on through the heap.
  private void useFocused() {
    if (!choices().contains(focused)) return;
    if (focused instanceof TossNode piece) {
      piece.use();
      if (piece.gone()) focused = choices().stream().findFirst().orElse(null);
    } else {
      open(focused);
      focused = null;
    }
  }

  /**
   * Place of a piece relative to the bed's center, and its size.
   *
   * @param x horizontal offset of the piece's center
   * @param y vertical offset of the piece's center
   * @param size width and height
   */
  record Spot(float x, float y, float size) {}

  /**
   * A loose piece of the heap that can be tossed off the bed or pulled aside.
   *
   * <p>Its props are where it lies, relative to the bed, its turn there, how often it was tossed
   * and its place in the stack; they change at once when a player moves the piece, while the piece
   * itself may still be on its way.
   */
  abstract class TossNode extends CanvasNode {
    private final TextureRegion picture;

    private boolean over;
    private boolean dragging;
    private boolean gone;
    // Kept apart from the actor's rotation and scale, which would also turn and scale its hit area.
    private float spin = seeded(0, 360);
    private float zoom = 1;
    private float restX;
    private float restY;
    private float restSpin = spin;
    private int tosses;

    /**
     * Creates a piece; it lies above the pieces with a lower z.
     *
     * @param id node ID
     * @param size width and height
     * @param z stacking order
     * @param art path of the picture
     */
    TossNode(String id, float size, int z, String art) {
      super(id, size, size);
      picture = new TextureRegion(TextureMap.instance().textureAt(new SimpleIPath(art)));
      z(z);
      selectable(false);
      deletable(false);
      addListener(
          new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
              over = true;
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
              over = false;
            }
          });
    }

    /** Lets the mouse grab the piece and the pad use it at once. */
    final void grabbable() {
      setUserObject(Cursors.GRAB);
      addListener(
          new InputListener() {
            // The pad uses the piece at once; holding it to pull it aside is for the mouse.
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
              if (GameInput.device() != InputDevice.PAD) return false;
              use();
              return true;
            }
          });
    }

    /** What a click, the pad or the keys do with the piece. */
    abstract void use();

    /**
     * Tells whether the pointer rests on the piece.
     *
     * @return true while the pointer is over it
     */
    final boolean over() {
      return over;
    }

    /**
     * Tells whether the mouse drags the piece.
     *
     * @return true while it is dragged
     */
    final boolean dragging() {
      return dragging;
    }

    /**
     * Tells whether the piece has left the heap.
     *
     * @return true once it was tossed or taken
     */
    final boolean gone() {
      return gone;
    }

    /**
     * Takes the piece out of the heap or puts it back; the keys pick only pieces in the heap.
     *
     * @param value true to take it out
     */
    final void gone(boolean value) {
      gone = value;
    }

    /**
     * Turns the piece where it lies.
     *
     * @param degrees angle of the picture
     */
    final void spin(float degrees) {
      spin = degrees;
      restSpin = degrees;
    }

    /** Puts the piece back where it lies, right away. */
    final void settle() {
      clearActions();
      position(bed.x() + restX, bed.y() + restY);
      spin = restSpin;
      zoom = 1;
    }

    /**
     * Tells whether the keys picked the piece while it is still in the heap.
     *
     * @return true if picked
     */
    final boolean picked() {
      return isFocused(this) && !gone;
    }

    /**
     * Puts a word on the piece; it stays hidden until {@link #fadeTag} shows it.
     *
     * @param text the word
     * @return the word, for the subclass to place
     */
    final Table addTag(String text) {
      Table tag = MorphCoUI.tag(text);
      tag.pack();
      tag.getColor().a = 0;
      // The word must not take the pointer away from the piece below it.
      tag.setTouchable(Touchable.disabled);
      addActor(tag);
      return tag;
    }

    /**
     * Fades a word on the piece in or out.
     *
     * @param tag the word from {@link #addTag}
     * @param shown whether the word should show
     * @param delta seconds since the last frame
     */
    final void fadeTag(Table tag, boolean shown, float delta) {
      float fade = (shown ? delta : -delta) / WORD_FADE_SECONDS;
      tag.getColor().a = MathUtils.clamp(tag.getColor().a + fade, 0, 1);
    }

    /**
     * Returns the color the picture is drawn in.
     *
     * @return tint of the picture
     */
    Color tint() {
      return Color.WHITE;
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      Color previous = batch.getColor().cpy();
      // A piece fades as it leaves the heap.
      float shown = alpha * getColor().a;
      // The higher the piece flies, the further its shadow falls.
      float lift = 4 + (zoom - 1) * 50;
      batch.setColor(0, 0, 0, shown * .35f);
      draw(batch, x() + lift, y() - lift);
      Color tint = tint();
      batch.setColor(tint.r, tint.g, tint.b, shown);
      draw(batch, x(), y());
      batch.setColor(previous);
      if (picked())
        CanvasGraphics.outline(batch, MorphCoUI.SIGNAL, alpha, x(), y(), width(), height(), 3);
    }

    private void draw(Batch batch, float x, float y) {
      float half = width() / 2;
      batch.draw(picture, x, y, half, half, width(), height(), zoom, zoom, spin);
    }

    @Override
    public void onMove(float dx, float dy) {
      if (!dragging) {
        dragging = true;
        clearActions();
        zoom = 1.1f;
        Sounds.playUi(MorphCoSounds.RUSTLE, MathUtils.random(.9f, 1.15f));
      }
      super.onMove(dx, dy);
      // The other players see the piece follow the drag.
      restX = x() - bed.x();
      restY = y() - bed.y();
    }

    @Override
    public void onDrop(float worldX, float worldY) {
      dragging = false;
      zoom = 1;
    }

    @Override
    public void onDragCancel() {
      onDrop(x(), y());
    }

    /** Tossed to the nearer side of the bed, the piece lands on the floor next to it. */
    final void toss() {
      gone = true;
      tosses++;
      Sounds.playUi(MorphCoSounds.RUSTLE, MathUtils.random(.9f, 1.15f));
      boolean left = centerX() < bed.centerX();
      float size = width();
      float targetX =
          left
              ? MathUtils.random(0, bed.x() - size * .6f)
              : MathUtils.random(bed.x() + BED_WIDTH - size * .4f, fieldWidth - size);
      restX = targetX - bed.x();
      restY = MathUtils.random(0, BED_HEIGHT - size);
      restSpin = spin + MathUtils.random(240f, 480f) * (left ? 1 : -1);
      fly();
    }

    // Flies to where the piece lies now and turns on the way. It ends exactly there, so every
    // player sees the same heap whatever way the piece took.
    private void fly() {
      clearActions();
      zoom = 1;
      float from = spin;
      float turn = restSpin - from;
      addAction(
          Actions.sequence(
              Actions.parallel(
                  Actions.moveBy(
                      bed.x() + restX - x(),
                      bed.y() + restY - y(),
                      TOSS_SECONDS,
                      Interpolation.pow2Out),
                  new TemporalAction(TOSS_SECONDS) {
                    @Override
                    protected void update(float percent) {
                      spin = from + turn * Interpolation.pow2Out.apply(percent);
                      // Up through the air and down again: the piece grows and shrinks on the way.
                      zoom = 1 + .35f * MathUtils.sin(percent * MathUtils.PI);
                    }
                  }),
              Actions.run(this::settle)));
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put(PROP_X, restX);
      props.put(PROP_Y, restY);
      props.put(PROP_SPIN, restSpin);
      props.put(PROP_TOSSES, tosses);
      // A piece a player touched lies on top, for everyone.
      props.put(PROP_Z, z());
    }

    // Another player moved the piece: it flies off if they tossed it, otherwise it slides along.
    // While this player drags it, the drag counts for where it is; the canvas sends it after this.
    @Override
    protected void readProps(NodeState state) {
      int newTosses = state.intProp(PROP_TOSSES, tosses);
      if (dragging) {
        // A toss of another player still took the piece out of the heap.
        tosses = Math.max(tosses, newTosses);
        if (tosses > 0) gone = true;
        return;
      }
      boolean tossed = newTosses > tosses;
      restX = state.floatProp(PROP_X, restX);
      restY = state.floatProp(PROP_Y, restY);
      restSpin = state.floatProp(PROP_SPIN, restSpin);
      tosses = newTosses;
      z(state.intProp(PROP_Z, z()));
      if (tosses > 0) gone = true;
      if (!drawn) {
        settle();
      } else if (tossed) {
        Sounds.playUi(MorphCoSounds.RUSTLE, MathUtils.random(.9f, 1.15f));
        fly();
      } else {
        // The piece may be in the air from this player's own toss of it.
        clearActions();
        spin = restSpin;
        zoom = 1;
        addAction(
            Actions.sequence(
                Actions.moveBy(bed.x() + restX - x(), bed.y() + restY - y(), SLIDE_SECONDS),
                Actions.run(this::settle)));
      }
    }
  }
}
