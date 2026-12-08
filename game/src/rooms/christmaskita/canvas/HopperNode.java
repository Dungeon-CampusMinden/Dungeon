package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.NIGHT;
import static rooms.christmaskita.canvas.KitaArt.NIGHT_LIGHT;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.TimeUtils;
import engine.input.ActionId;
import engine.input.GameInput;
import engine.input.UiActions;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.sound.Sounds;
import feature.canvas.CanvasNode;
import feature.canvas.NodeState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import rooms.christmaskita.KitaSounds;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.HopperGame.Kind;
import rooms.christmaskita.canvas.HopperGame.Thing;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;

/**
 * The screen of the arcade cabinet in the office: Wichtel-Hüpfer, see {@link HopperGame}. Space,
 * the up arrow or a click starts a round and jumps; holding jumps higher. The leaderboard next to
 * the score shows Ms Tannberg's record, three children and the player's best round.
 *
 * <p>The round runs on the client alone; at its end the node sends the points as {@link
 * #EVENT_SCORE}, and the server keeps the best round in the save game if it was {@link #possible}.
 */
public final class HopperNode extends CanvasNode {

  /**
   * Server event at the end of a round, with the points as {@link DialogResponseMessage.IntValue}.
   */
  public static final String EVENT_SCORE = "kita-arcade-score";

  /**
   * Ms Tannberg's high score at the top of the leaderboard; a good round of 60 to 90 s beats it.
   */
  public static final int TANNBERG = 880;

  static final String TYPE = "kita.hopper";
  private static final Map<String, Integer> FILLERS =
      Map.of("TAN", TANNBERG, "MIA", 610, "BEN", 420, "ELI", 260);
  private static final float WIDTH = HopperGame.FIELD_WIDTH;
  private static final float HEIGHT = 400f;
  private static final float GROUND = 44f;
  private static final float PIXEL = 2f;
  private static final float STAR_PIXEL = 3f;
  // A crash should not restart the round with the jump that came too late.
  private static final float RESTART_DELAY = 0.8f;
  private static final String ITEMS = "rooms/christmasKita/items/";

  private int best;
  private HopperGame game;
  private float restartIn;
  private boolean mouseHeld;
  private Actor dialog;
  private Label scoreLabel;
  private Label namesLabel;
  private Label pointsLabel;
  private int shownScore = -1;

  HopperNode(String id) {
    super(id, WIDTH, HEIGHT);
  }

  /**
   * Creates the screen.
   *
   * @param best the player's best round so far, 0 if none
   * @return the screen, in the middle of the board
   */
  public static HopperNode of(int best) {
    HopperNode node = KitaCanvasNodes.fixed(new HopperNode("hopper"));
    node.best = best;
    node.position((KitaCanvasNodes.BOARD_WIDTH - WIDTH) / 2f, 84f);
    return node;
  }

  /**
   * Tells whether a round can have earned the points in the given time, e.g. since the cabinet was
   * opened or the last round ended.
   *
   * @param score reported points
   * @param millis longest possible length of the round
   * @return whether the points are possible
   */
  public static boolean possible(int score, long millis) {
    return score >= 0 && score <= HopperGame.MOST_POINTS_PER_SECOND * (millis / 1000 + 1);
  }

  @Override
  public String typeId() {
    return TYPE;
  }

  @Override
  protected void buildContent() {
    scoreLabel = KitaArt.label("", 20, GOLD, true);
    namesLabel = KitaArt.label("", 16, SNOW, true);
    pointsLabel = KitaArt.label("", 16, SNOW, true);
    scoreLabel.setAlignment(Align.topLeft);
    namesLabel.setAlignment(Align.topLeft);
    pointsLabel.setAlignment(Align.topRight);
    addActor(scoreLabel);
    addActor(namesLabel);
    addActor(pointsLabel);
    addListener(
        new InputListener() {
          @Override
          public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            mouseHeld = true;
            press();
            return true;
          }

          @Override
          public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
            mouseHeld = false;
          }
        });
  }

  @Override
  protected void layoutContent() {
    float top = getHeight() - 12f;
    scoreLabel.setBounds(14f, top - 60f, 320f, 60f);
    namesLabel.setBounds(getWidth() - 190f, top - 120f, 90f, 120f);
    pointsLabel.setBounds(getWidth() - 100f, top - 120f, 86f, 120f);
    int score = game == null ? 0 : game.score();
    int stars = game == null ? 0 : game.stars();
    scoreLabel.setText(
        KitaCanvasNodes.local(KitaText.key("arcade.score", score))
            + "\n"
            + KitaCanvasNodes.local(KitaText.key("arcade.stars", stars)));
    List<Map.Entry<String, Integer>> rows = new ArrayList<>(FILLERS.entrySet());
    if (best > 0) rows.add(Map.entry(KitaCanvasNodes.local(KitaText.key("arcade.you")), best));
    rows.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()));
    StringBuilder names = new StringBuilder();
    StringBuilder points = new StringBuilder();
    for (Map.Entry<String, Integer> row : rows) {
      names.append(row.getKey()).append('\n');
      points.append(row.getValue()).append('\n');
    }
    namesLabel.setText(names);
    pointsLabel.setText(points);
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    dialog = KitaCanvasNodes.listenToDialogKeys(this, dialog, this::jumpKey);
    if (game == null || game.over()) {
      restartIn -= delta;
      return;
    }
    int stars = game.stars();
    game.step(delta, held());
    if (game.stars() > stars) Sounds.playUi(KitaSounds.STAR);
    if (game.over()) finish();
    if (game.score() != shownScore) {
      shownScore = game.score();
      invalidateLayout();
    }
  }

  // The jump keys must not reach the buttons of the dialog.
  private boolean jumpKey(ActionId action) {
    if (!action.equals(UiActions.PRESS) && !action.equals(UiActions.NAV_UP)) return false;
    press();
    return true;
  }

  private boolean held() {
    return mouseHeld || GameInput.pressed(UiActions.PRESS) || GameInput.pressed(UiActions.NAV_UP);
  }

  private void press() {
    if (game != null && !game.over()) {
      if (game.jump()) Sounds.playUi(KitaSounds.JUMP);
      return;
    }
    if (restartIn > 0f) return;
    game = new HopperGame(TimeUtils.millis());
    KitaCanvasNodes.say(this, KitaText.key("arcade.running"), Mood.NEUTRAL);
    invalidateLayout();
  }

  private void finish() {
    int score = game.score();
    boolean record = score > TANNBERG;
    Sounds.playUi(record ? KitaSounds.RECORD : KitaSounds.CRASH);
    KitaCanvasNodes.say(
        this,
        KitaText.key(record ? "arcade.over-record" : "arcade.over", score),
        record ? Mood.GOOD : Mood.BAD);
    best = Math.max(best, score);
    restartIn = RESTART_DELAY;
    invalidateLayout();
    canvas().fireServerEvent(EVENT_SCORE, new DialogResponseMessage.IntValue(score));
  }

  @Override
  protected void drawBackground(Batch batch, float alpha) {
    float x = getX();
    float y = getY();
    float w = getWidth();
    float h = getHeight();
    KitaArt.fill(batch, NIGHT, alpha, x, y, w, h);
    KitaArt.fill(batch, NIGHT_LIGHT, alpha, x, y + GROUND, w, 90f);
    KitaArt.snow(batch, alpha, x, y + GROUND + 90f, w, h - GROUND - 90f, 23L, 40);
    KitaArt.fill(batch, SNOW_SHADE, alpha, x, y, w, GROUND);
    KitaArt.fill(batch, SNOW, alpha, x, y + GROUND - 6f, w, 6f);
    // Dashes in the snow show how fast the ground runs.
    float offset = game == null ? 0f : game.distance() % 60f;
    for (float dash = -offset; dash < w; dash += 60f) {
      KitaArt.fill(batch, SNOW, alpha, x + Math.max(0f, dash), y + 16f, 22f, 4f);
    }
    float ground = y + GROUND;
    if (game != null) {
      for (Thing thing : game.things()) {
        if (thing.taken) continue;
        float tx = x + thing.x;
        float ty = ground + thing.y;
        if (thing.kind == Kind.STAR) {
          KitaArt.sprite(batch, KitaArt.STAR, alpha, tx, ty, STAR_PIXEL);
        } else {
          KitaArt.image(
              batch, picture(thing.kind), alpha, tx, ty, thing.kind.width, thing.kind.height);
        }
      }
    }
    float height = game == null ? 0f : game.height();
    KitaArt.sprite(batch, KitaArt.WICHTEL, alpha, x + HopperGame.PLAYER_X, ground + height, PIXEL);
    KitaArt.outline(batch, INK, alpha, x, y, w, h, 4f);
  }

  private static String picture(Kind kind) {
    return ITEMS
        + switch (kind) {
          case SNOWBALL -> "snowball.png";
          case GIFT -> "gift.png";
          default -> "gift_stack.png";
        };
  }

  @Override
  protected void writeProps(NodeState.Props props) {
    props.put("best", best);
  }

  @Override
  protected void readProps(NodeState state) {
    best = state.intProp("best", 0);
  }
}
