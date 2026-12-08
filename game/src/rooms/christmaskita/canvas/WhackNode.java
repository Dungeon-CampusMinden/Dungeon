package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.RED;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.sound.CoreSounds;
import engine.sound.Sounds;
import feature.canvas.CanvasNode;
import feature.canvas.NodeState;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * Hau den Fridolin: a snowy garden with nine snow hills Fridolin looks out of. Clicking him, or
 * pressing the number of his hill, hits him with a toy hammer; every hit makes him a little faster.
 * The hills count 1 to 9 row by row from the top left, like the labels on them.
 */
public final class WhackNode extends CanvasNode {

  static final String TYPE = "kita.whack";
  static final float WIDTH = 780f;
  static final float HEIGHT = 380f;
  private static final int HILLS = 9;
  private static final float PIXEL = 4f;
  private static final float BURST = 0.45f;
  private static final Color GROUND = Color.valueOf("e8f1faff");

  private int needed = 3;
  private int hits;
  private int hill = -1;
  private int lastHill = -1;
  // Seconds Fridolin stays out, seconds until he comes out again, and how far he is out.
  private float stay;
  private float wait = 0.8f;
  private float rise;
  private boolean struck;
  // Seconds left of the stars and the hammer of the last hit, and where they show.
  private float burst;
  private int burstHill;
  private final Random random = new Random();
  private final List<Label> numbers = new ArrayList<>();

  WhackNode(String id) {
    super(id, WIDTH, HEIGHT);
  }

  /**
   * Creates the garden.
   *
   * @param needed number of hits needed
   * @return the garden
   */
  public static WhackNode of(int needed) {
    WhackNode garden = KitaCanvasNodes.fixed(new WhackNode("whack"));
    garden.needed = needed;
    return garden;
  }

  @Override
  public String typeId() {
    return TYPE;
  }

  /**
   * Returns how fast Fridolin is after some hits.
   *
   * @param hits hits so far
   * @return speed factor, 1 before the first hit
   */
  static float speed(int hits) {
    return 1f + 0.12f * hits;
  }

  /**
   * Returns the hill of a number key.
   *
   * @param number number on the hill, 1 to 9
   * @return index of the hill, rows counted from the bottom
   */
  static int hillOf(int number) {
    int row = 2 - (number - 1) / 3;
    return row * 3 + (number - 1) % 3;
  }

  private static float hillX(int index) {
    return 130f + (index % 3) * 260f;
  }

  private static float hillY(int index) {
    return 40f + (index / 3) * 100f;
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    burst = Math.max(0f, burst - delta);
    if (hits >= needed) return;
    if (hill < 0) {
      wait -= delta;
      if (wait > 0f) return;
      do {
        hill = random.nextInt(HILLS);
      } while (hill == lastHill);
      stay = 1.15f / speed(hits);
      rise = 0f;
      struck = false;
      return;
    }
    rise = Math.min(1f, rise + delta * 6f);
    stay -= delta;
    if (stay <= 0f) {
      lastHill = hill;
      hill = -1;
      wait = (0.35f + random.nextFloat() * 0.5f) / speed(hits);
    }
  }

  @Override
  public void onClick(float localX, float localY, int button) {
    for (int index = 0; index < HILLS; index++) {
      float dx = localX - hillX(index);
      float dy = localY - (hillY(index) + 10f + (index == hill ? 50f * rise : 0f));
      if (dx * dx + dy * dy <= 60f * 60f) {
        hit(index);
        return;
      }
    }
  }

  /**
   * Swings the hammer at a hill; it hits if Fridolin looks out of it.
   *
   * @param index index of the hill, rows counted from the bottom
   */
  void hit(int index) {
    if (hits >= needed || struck || canvas() == null) return;
    if (index != hill) {
      KitaCanvasNodes.say(this, KitaText.text("whack.miss"), Mood.BAD);
      return;
    }
    struck = true;
    hits++;
    burst = BURST;
    burstHill = hill;
    stay = Math.min(stay, 0.25f);
    // The bong rises with every hit.
    Sounds.playUi(CoreSounds.INTERFACE_TEXTFIELD_TYPED, 0.9f + 0.15f * hits);
    if (hits >= needed) {
      KitaCanvasNodes.say(this, KitaText.text("whack.done"), Mood.GOOD);
      canvas().fireServerEvent(KitaCanvasNodes.EVENT_DONE);
    } else {
      KitaCanvasNodes.say(this, KitaText.text("whack.hit", hits, needed), Mood.GOOD);
    }
  }

  @Override
  protected void buildContent() {
    numbers.clear();
    for (int index = 0; index < HILLS; index++) {
      Label number = KitaArt.label("", 18, INK, true);
      number.setAlignment(Align.center);
      numbers.add(number);
      addActor(number);
    }
  }

  @Override
  protected void layoutContent() {
    for (int number = 1; number <= numbers.size(); number++) {
      int index = hillOf(number);
      Label label = numbers.get(number - 1);
      label.setText(String.valueOf(number));
      label.setBounds(hillX(index) - 15f, hillY(index) - 34f, 30f, 26f);
    }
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
        // The lower half of the dome lies in the snow; the number of the hill stands on it.
        KitaArt.fill(batch, GROUND, alpha, cx - 62f, cy - 36f, 124f, 34f);
        KitaArt.fill(batch, SNOW_SHADE, alpha, cx - 52f, cy - 4f, 104f, 4f);
        if (burst > 0f && index == burstHill) drawBurst(batch, alpha, cx, cy);
      }
    }
    // Hits as stars in the corner.
    for (int star = 0; star < needed; star++) {
      float sx = x + WIDTH - 40f - star * 30f;
      float starAlpha = star < hits ? alpha : alpha * 0.25f;
      KitaArt.sprite(batch, KitaArt.STAR, starAlpha, sx, y + HEIGHT - 24f, 3f);
    }
  }

  private void drawWichtel(Batch batch, float alpha, float cx, float cy) {
    float width = KitaArt.spriteWidth(KitaArt.WICHTEL, PIXEL);
    // He looks out from behind the dome: only head and hat come up over it; a hit ducks him.
    float bottom = cy - 20f + 46f * KitaArt.ease(rise) - (struck ? 12f : 0f);
    KitaArt.sprite(
        batch, KitaArt.WICHTEL, struck ? alpha * 0.6f : alpha, cx - width / 2f, bottom, PIXEL);
  }

  // The toy hammer comes down on Fridolin's hat, and stars fly off where it hit.
  private void drawBurst(Batch batch, float alpha, float cx, float cy) {
    float progress = 1f - burst / BURST;
    float head = cy + 58f;
    float bottom = head + 44f * (1f - KitaArt.ease(progress * 3f));
    KitaArt.fill(batch, WOOD, alpha, cx + 14f, bottom + 12f, 48f, 10f);
    KitaArt.outline(batch, WOOD_DARK, alpha, cx + 14f, bottom + 12f, 48f, 10f, 2f);
    KitaArt.fill(batch, RED, alpha, cx - 16f, bottom, 30f, 34f);
    KitaArt.outline(batch, WOOD_DARK, alpha, cx - 16f, bottom, 30f, 34f, 2f);
    float starAlpha = alpha * (1f - progress);
    KitaArt.disc(batch, GOLD, starAlpha * 0.5f, cx, head, 14f + 20f * progress);
    for (int star = 0; star < 6; star++) {
      double angle = Math.PI * 2 * star / 6 + 0.3;
      float distance = 20f + 60f * progress;
      float sx = cx + (float) Math.cos(angle) * distance - 9f;
      float sy = head + (float) Math.sin(angle) * distance - 9f;
      KitaArt.sprite(batch, KitaArt.STAR, starAlpha, sx, sy, 2.25f);
    }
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
