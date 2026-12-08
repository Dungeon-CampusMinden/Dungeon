package rooms.christmaskita.canvas;

import static rooms.christmaskita.canvas.KitaArt.CARD;
import static rooms.christmaskita.canvas.KitaArt.GO;
import static rooms.christmaskita.canvas.KitaArt.GOLD;
import static rooms.christmaskita.canvas.KitaArt.INK;
import static rooms.christmaskita.canvas.KitaArt.MUTED;
import static rooms.christmaskita.canvas.KitaArt.NIGHT;
import static rooms.christmaskita.canvas.KitaArt.NIGHT_LIGHT;
import static rooms.christmaskita.canvas.KitaArt.SNOW;
import static rooms.christmaskita.canvas.KitaArt.SNOW_SHADE;
import static rooms.christmaskita.canvas.KitaArt.STOP;
import static rooms.christmaskita.canvas.KitaArt.WOOD;
import static rooms.christmaskita.canvas.KitaArt.WOOD_DARK;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasNodeType;
import feature.canvas.NodeState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes.Mood;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ObservationNode;

/**
 * Canvas node types of the Christmas Kita play scenes and repairs: choosing a reaction inside a
 * scene, the tower of cones (Tower of Hanoi), the sliding poster and searching a hidden cape.
 *
 * <p>Like {@link KitaCanvasNodes}, every node reads its content from its state and tells the server
 * only the outcome.
 */
public final class KitaGameNodes {

  // Separates the entries of a list in a node prop.
  private static final String SEPARATOR = "\u001f";

  private KitaGameNodes() {}

  /** Registers the node types; called by {@link KitaCanvasNodes#register()}. */
  static void register() {
    CanvasNodeType.register(ChoiceNode.TYPE, state -> new ChoiceNode(state.id()));
    CanvasNodeType.register(HanoiNode.TYPE, state -> new HanoiNode(state.id()));
    CanvasNodeType.register(SlideNode.TYPE, state -> new SlideNode(state.id()));
    CanvasNodeType.register(SpotNode.TYPE, state -> new SpotNode(state.id()));
    CanvasNodeType.register(HopperNode.TYPE, state -> new HopperNode(state.id()));
  }

  private static void done(CanvasNode node) {
    if (node.canvas() != null) node.canvas().fireServerEvent(KitaCanvasNodes.EVENT_DONE);
  }

  private static String join(List<String> values) {
    return String.join(SEPARATOR, values);
  }

  private static List<String> split(String value) {
    return value.isEmpty() ? List.of() : List.of(value.split(SEPARATOR, -1));
  }

  private static Label centered(int size, Color color) {
    Label label = KitaArt.label("", size, color, true);
    label.setWrap(true);
    label.setAlignment(Align.center);
    return label;
  }

  // ------------------------------------------------------------------ choosing a reaction

  /**
   * The question of a play scene with its answers, below the observation cards. It appears once
   * every card was looked at, so the scene stays in sight while players choose.
   *
   * <p>Choosing shows what happens and the feedback; "Weiter" reports the answer to the server
   * through {@link KitaCanvasNodes#EVENT_ANSWER}. An answer that was chosen wrong before only earns
   * a comment of Fridolin, and the player chooses again.
   */
  public static final class ChoiceNode extends CanvasNode {

    static final String TYPE = "kita.choice";
    private static final float WIDTH = 780f;
    private static final float HEIGHT = 230f;
    private static final float OPTION_HEIGHT = 74f;
    private static final float CONTINUE_WIDTH = 170f;

    private enum Phase {
      OPTIONS,
      RESULT,
      COMMENT,
      SENT
    }

    private String question = "";
    private List<String> options = List.of();
    private List<String> results = List.of();
    private String comments = "";
    private int correct;
    private Set<Integer> tried = Set.of();
    private Phase phase = Phase.OPTIONS;
    private int chosen = -1;
    private int commentCount;
    private Label questionLabel;
    private final List<Label> optionLabels = new ArrayList<>();
    private Label resultLabel;
    private Label continueLabel;

    ChoiceNode(String id) {
      super(id, WIDTH, HEIGHT);
    }

    /**
     * Creates the choice of a scene.
     *
     * @param question question above the answers
     * @param options text of every answer
     * @param results what happens after every answer, with its feedback
     * @param correct index of the right answer
     * @param tried indices of wrong answers the player chose before
     * @param comments Fridolin's comments on an answer chosen again, separated by {@code |}; one is
     *     picked in turn
     * @return the choice
     */
    public static ChoiceNode of(
        String question,
        List<String> options,
        List<String> results,
        int correct,
        Set<Integer> tried,
        String comments) {
      ChoiceNode choice = KitaCanvasNodes.fixed(new ChoiceNode("choices"));
      choice.question = question;
      choice.options = List.copyOf(options);
      choice.results = List.copyOf(results);
      choice.correct = correct;
      choice.tried = Set.copyOf(tried);
      choice.comments = comments;
      return choice;
    }

    // The comments may be a translation key, so they are split in the language of this client.
    private List<String> comments() {
      return Arrays.stream(KitaCanvasNodes.local(comments).split("\\|"))
          .map(String::strip)
          .filter(comment -> !comment.isEmpty())
          .toList();
    }

    private boolean active() {
      List<ObservationNode> cards = KitaCanvasNodes.all(this, ObservationNode.class);
      return cards.stream().allMatch(ObservationNode::seen);
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      // Labels exist only once the node was built for the screen.
      if (questionLabel == null) return;
      boolean active = active();
      boolean showOptions = active && phase == Phase.OPTIONS;
      questionLabel.setText(
          active ? KitaCanvasNodes.local(question) : KitaText.text("canvas.look-first"));
      for (int i = 0; i < optionLabels.size(); i++) {
        optionLabels.get(i).setVisible(showOptions);
        optionLabels.get(i).setColor(tried.contains(i) ? MUTED : INK);
      }
      boolean showResult = active && phase != Phase.OPTIONS;
      resultLabel.setVisible(showResult);
      continueLabel.setVisible(showResult && phase != Phase.SENT);
      continueLabel.setText(
          KitaText.text(phase == Phase.COMMENT ? "canvas.choose-again" : "canvas.continue"));
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (!active() || resultLabel == null) return;
      switch (phase) {
        case OPTIONS -> {
          int index = optionAt(localX, localY);
          if (index < 0) return;
          chosen = index;
          List<String> comments = comments();
          if (tried.contains(index) && !comments.isEmpty()) {
            phase = Phase.COMMENT;
            resultLabel.setText(
                KitaText.text("canvas.giggle", comments.get(commentCount++ % comments.size())));
          } else {
            phase = Phase.RESULT;
            resultLabel.setText(KitaCanvasNodes.local(results.get(index)));
          }
        }
        case RESULT -> {
          if (!onContinue(localX, localY)) return;
          phase = Phase.SENT;
          if (canvas() != null) {
            canvas()
                .fireServerEvent(
                    KitaCanvasNodes.EVENT_ANSWER, new DialogResponseMessage.IntValue(chosen));
          }
        }
        case COMMENT -> {
          if (onContinue(localX, localY)) phase = Phase.OPTIONS;
        }
        default -> {
          // Waiting for the server.
        }
      }
    }

    private boolean onContinue(float localX, float localY) {
      return localX >= getWidth() - CONTINUE_WIDTH - 10f && localY <= 54f;
    }

    // Answers lie in two columns, the first two on top.
    private int optionAt(float localX, float localY) {
      for (int i = 0; i < options.size(); i++) {
        float[] box = optionBox(i);
        if (localX >= box[0]
            && localX <= box[0] + box[2]
            && localY >= box[1]
            && localY <= box[1] + box[3]) {
          return i;
        }
      }
      return -1;
    }

    private float[] optionBox(int index) {
      float width = (getWidth() - 30f) / 2f;
      float x = 10f + (index % 2) * (width + 10f);
      float y = 10f + (1 - index / 2) * (OPTION_HEIGHT + 10f);
      return new float[] {x, y, width, OPTION_HEIGHT};
    }

    @Override
    protected void buildContent() {
      optionLabels.clear();
      questionLabel = centered(18, INK);
      addActor(questionLabel);
      for (String option : options) {
        Label label = centered(14, INK);
        label.setText(KitaCanvasNodes.local(option));
        optionLabels.add(label);
        addActor(label);
      }
      resultLabel = KitaArt.label("", 15, INK, false);
      resultLabel.setWrap(true);
      resultLabel.setAlignment(Align.topLeft);
      addActor(resultLabel);
      continueLabel = centered(17, SNOW);
      addActor(continueLabel);
    }

    @Override
    protected void layoutContent() {
      float w = getWidth();
      float h = getHeight();
      questionLabel.setBounds(10f, h - 44f, w - 20f, 36f);
      for (int i = 0; i < optionLabels.size(); i++) {
        float[] box = optionBox(i);
        optionLabels.get(i).setBounds(box[0] + 8f, box[1] + 4f, box[2] - 16f, box[3] - 8f);
      }
      resultLabel.setBounds(26f, 64f, w - 52f, h - 116f);
      continueLabel.setBounds(w - CONTINUE_WIDTH - 10f, 10f, CONTINUE_WIDTH, 44f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float h = getHeight();
      KitaArt.panel(batch, CARD, alpha, x, y, w, h);
      if (!active()) return;
      if (phase == Phase.OPTIONS) {
        for (int i = 0; i < options.size(); i++) {
          float[] box = optionBox(i);
          Color fill = tried.contains(i) ? SNOW_SHADE : Color.valueOf("fdf2d0ff");
          KitaArt.shadow(batch, alpha, x + box[0], y + box[1], box[2], box[3], 3f);
          KitaArt.fill(batch, fill, alpha, x + box[0], y + box[1], box[2], box[3]);
          KitaArt.outline(batch, INK, alpha, x + box[0], y + box[1], box[2], box[3], 2f);
        }
        return;
      }
      boolean good = phase != Phase.COMMENT && chosen == correct;
      Color tint = good ? GO : STOP;
      KitaArt.fill(batch, tint, alpha * 0.18f, x + 10f, y + 60f, w - 20f, h - 108f);
      KitaArt.fill(batch, tint, alpha, x + 10f, y + 60f, 8f, h - 108f);
      if (phase == Phase.COMMENT) {
        KitaArt.sprite(batch, KitaArt.WICHTEL, alpha, x + 24f, y + 6f, 2.5f);
      }
      if (phase != Phase.SENT) {
        float bx = x + w - CONTINUE_WIDTH - 10f;
        KitaArt.shadow(batch, alpha, bx, y + 10f, CONTINUE_WIDTH, 44f, 4f);
        KitaArt.fill(batch, GO, alpha, bx, y + 10f, CONTINUE_WIDTH, 44f);
        KitaArt.outline(batch, INK, alpha, bx, y + 10f, CONTINUE_WIDTH, 44f, 2f);
      }
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("question", question);
      props.put("options", join(options));
      props.put("results", join(results));
      props.put("comments", comments);
      props.put("correct", correct);
      props.put(
          "tried", tried.stream().map(String::valueOf).collect(Collectors.joining(SEPARATOR)));
    }

    @Override
    protected void readProps(NodeState state) {
      question = state.prop("question", "");
      options = split(state.prop("options", ""));
      results = split(state.prop("results", ""));
      comments = state.prop("comments", "");
      correct = state.intProp("correct", 0);
      tried = new HashSet<>();
      for (String index : split(state.prop("tried", ""))) tried.add(Integer.parseInt(index));
      rebuildContent();
    }
  }

  // ------------------------------------------------------------------ the tower of cones

  /**
   * A tower of cones on the left of three places (Tower of Hanoi). Clicking a place lifts its top
   * cone, clicking another sets it down there. A cone never goes on a smaller one; the tower is
   * done once it stands complete on the right.
   */
  public static final class HanoiNode extends CanvasNode {

    static final String TYPE = "kita.hanoi";
    private static final float WIDTH = 720f;
    private static final float HEIGHT = 300f;
    private static final float LAYER = 32f;
    private static final Color[] CONES = {
      Color.valueOf("f0b43cff"),
      Color.valueOf("b5763aff"),
      Color.valueOf("8c5a2bff"),
      Color.valueOf("6e4423ff"),
      Color.valueOf("553319ff"),
      Color.valueOf("3f2612ff")
    };

    private int count = 4;
    private final List<List<Integer>> places = new ArrayList<>();
    private int lifted = -1;
    private int moves;
    private boolean finished;

    HanoiNode(String id) {
      super(id, WIDTH, HEIGHT);
    }

    /**
     * Creates the tower.
     *
     * @param cones number of cones, the smallest is the star on top
     * @return the tower
     */
    public static HanoiNode of(int cones) {
      HanoiNode tower = KitaCanvasNodes.fixed(new HanoiNode("hanoi"));
      tower.count = cones;
      tower.build();
      return tower;
    }

    private void build() {
      places.clear();
      for (int i = 0; i < 3; i++) places.add(new ArrayList<>());
      // Sizes from the bottom: the largest cone is count, the star on top is 1.
      for (int size = count; size >= 1; size--) places.getFirst().add(size);
      lifted = -1;
      moves = 0;
      finished = false;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (finished) return;
      int place = Math.min(2, Math.max(0, (int) (localX / (getWidth() / 3f))));
      if (lifted < 0) {
        if (!places.get(place).isEmpty()) lifted = place;
        return;
      }
      if (lifted == place) {
        lifted = -1;
        return;
      }
      List<Integer> from = places.get(lifted);
      List<Integer> to = places.get(place);
      int cone = from.getLast();
      lifted = -1;
      if (!to.isEmpty() && to.getLast() < cone) {
        KitaCanvasNodes.say(this, KitaText.text("canvas.tower-tips"), Mood.BAD);
        return;
      }
      to.add(from.removeLast());
      moves++;
      if (places.get(2).size() == count) {
        finished = true;
        KitaCanvasNodes.say(this, KitaText.text("canvas.tower-done", moves), Mood.GOOD);
        done(this);
      } else {
        KitaCanvasNodes.say(this, KitaText.text("canvas.tower-move", moves), Mood.NEUTRAL);
      }
    }

    @Override
    protected void buildContent() {
      // The tower shows no text.
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float w = getWidth();
      float third = w / 3f;
      // Three table tops; the right one is the quiet table the tower moves to.
      for (int place = 0; place < 3; place++) {
        float px = x + place * third + 14f;
        Color top = place == 2 ? Color.valueOf("cfe8d4ff") : SNOW_SHADE;
        KitaArt.fill(batch, top, alpha * 0.7f, px, y, third - 28f, 24f);
        KitaArt.outline(batch, INK, alpha * 0.6f, px, y, third - 28f, 24f, 2f);
        KitaArt.fill(
            batch,
            WOOD_DARK,
            alpha,
            x + place * third + third / 2f - 4f,
            y + 24f,
            8f,
            (count + 1) * LAYER);
      }
      for (int place = 0; place < 3; place++) {
        List<Integer> stack = places.get(place);
        float center = x + place * third + third / 2f;
        for (int level = 0; level < stack.size(); level++) {
          boolean up = place == lifted && level == stack.size() - 1;
          float cy = up ? y + 24f + (count + 1.4f) * LAYER : y + 24f + level * LAYER;
          drawCone(batch, alpha, center, cy, stack.get(level));
        }
      }
      if (lifted >= 0) {
        KitaArt.outline(
            batch, GOLD, alpha, x + lifted * third + 6f, y - 4f, third - 12f, getHeight() + 4f, 3f);
      }
    }

    private void drawCone(Batch batch, float alpha, float center, float cy, int size) {
      if (size == 1) {
        float starWidth = KitaArt.spriteWidth(KitaArt.STAR, 4f);
        KitaArt.sprite(batch, KitaArt.STAR, alpha, center - starWidth / 2f, cy + 2f, 4f);
        return;
      }
      float width = 46f + size * 30f;
      Color color = CONES[Math.min(size - 1, CONES.length - 1)];
      KitaArt.shadow(batch, alpha, center - width / 2f, cy + 2f, width, LAYER - 4f, 3f);
      KitaArt.fill(batch, color, alpha, center - width / 2f, cy + 2f, width, LAYER - 4f);
      // Scales of a cone.
      Color scale = color.cpy().mul(0.8f, 0.8f, 0.8f, 1f);
      for (float sx = center - width / 2f + 8f; sx < center + width / 2f - 10f; sx += 16f) {
        KitaArt.fill(batch, scale, alpha, sx, cy + 8f, 8f, LAYER - 16f);
      }
      KitaArt.outline(batch, INK, alpha, center - width / 2f, cy + 2f, width, LAYER - 4f, 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("count", count);
    }

    @Override
    protected void readProps(NodeState state) {
      count = state.intProp("count", 4);
      build();
    }
  }

  // ------------------------------------------------------------------ the sliding poster

  /**
   * A poster cut into a 3×3 sliding puzzle with one gap. Clicking a tile next to the gap slides it
   * into the gap; the poster is done once its letters read the word again.
   */
  public static final class SlideNode extends CanvasNode {

    static final String TYPE = "kita.slide";
    private static final int SIDE = 3;
    private static final float CELL = 104f;
    private static final char GAP = ' ';

    private String word = "ZAUBEREI";
    private String start = "";
    private char[] tiles = new char[0];
    private boolean finished;
    private final List<Label> labels = new ArrayList<>();

    SlideNode(String id) {
      super(id, SIDE * CELL, SIDE * CELL);
    }

    /**
     * Creates the poster.
     *
     * @param word eight letters the tiles read in order, row by row
     * @param start the tiles at the start, row by row, with a space for the gap; it must be
     *     reachable from the solved poster by sliding
     * @return the poster
     */
    public static SlideNode of(String word, String start) {
      SlideNode poster = KitaCanvasNodes.fixed(new SlideNode("slide"));
      poster.word = word;
      poster.start = start;
      poster.build();
      return poster;
    }

    // Word and start may be translation keys, so the tiles are laid in the language of this client.
    private String goal() {
      return KitaCanvasNodes.local(word) + GAP;
    }

    private void build() {
      String shuffled = KitaCanvasNodes.local(start);
      tiles = (shuffled.length() == SIDE * SIDE ? shuffled : goal()).toCharArray();
      finished = false;
    }

    private static List<Integer> neighbours(int index) {
      List<Integer> result = new ArrayList<>();
      int row = index / SIDE;
      int column = index % SIDE;
      if (row > 0) result.add(index - SIDE);
      if (row < SIDE - 1) result.add(index + SIDE);
      if (column > 0) result.add(index - 1);
      if (column < SIDE - 1) result.add(index + 1);
      return result;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (finished) return;
      int column = (int) (localX / CELL);
      int row = SIDE - 1 - (int) (localY / CELL);
      if (column < 0 || column >= SIDE || row < 0 || row >= SIDE) return;
      int index = row * SIDE + column;
      int gap = new String(tiles).indexOf(GAP);
      if (!neighbours(gap).contains(index)) return;
      tiles[gap] = tiles[index];
      tiles[index] = GAP;
      if (new String(tiles).equals(goal())) {
        finished = true;
        KitaCanvasNodes.say(this, KitaText.text("canvas.poster-done", word), Mood.GOOD);
        done(this);
      }
    }

    @Override
    public void act(float delta) {
      super.act(delta);
      for (int i = 0; i < labels.size() && i < tiles.length; i++) {
        labels.get(i).setText(tiles[i] == GAP ? "" : String.valueOf(tiles[i]));
      }
    }

    @Override
    protected void buildContent() {
      labels.clear();
      for (int i = 0; i < SIDE * SIDE; i++) {
        Label label = centered(40, SNOW);
        labels.add(label);
        addActor(label);
      }
    }

    @Override
    protected void layoutContent() {
      for (int i = 0; i < labels.size(); i++) {
        float lx = (i % SIDE) * CELL;
        float ly = (SIDE - 1 - i / SIDE) * CELL;
        labels.get(i).setBounds(lx, ly + 6f, CELL, CELL);
      }
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = SIDE * CELL;
      KitaArt.shadow(batch, alpha, x, y, s, s, 6f);
      KitaArt.fill(batch, WOOD_DARK, alpha, x - 8f, y - 8f, s + 16f, s + 16f);
      KitaArt.fill(batch, Color.valueOf("3b2414ff"), alpha, x, y, s, s);
      for (int i = 0; i < tiles.length; i++) {
        if (tiles[i] == GAP) continue;
        // The tile keeps the color of its place on the finished poster: night sky to gold.
        int home = KitaCanvasNodes.local(word).indexOf(tiles[i]);
        float cx = x + (i % SIDE) * CELL;
        float cy = y + (SIDE - 1 - i / SIDE) * CELL;
        Color color = NIGHT.cpy().lerp(NIGHT_LIGHT, home / 7f);
        KitaArt.fill(batch, color, alpha, cx + 3f, cy + 3f, CELL - 6f, CELL - 6f);
        KitaArt.disc(batch, GOLD, alpha * 0.5f, cx + 18f, cy + CELL - 18f, 5f);
        KitaArt.outline(batch, GOLD, alpha, cx + 3f, cy + 3f, CELL - 6f, CELL - 6f, 2f);
      }
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("word", word);
      props.put("start", start);
    }

    @Override
    protected void readProps(NodeState state) {
      word = state.prop("word", "ZAUBEREI");
      start = state.prop("start", "");
      build();
      rebuildContent();
    }
  }

  // ------------------------------------------------------------------ searching a hidden thing

  /**
   * A place something may hide at, e.g. behind the curtain. Clicking it looks there; the place
   * where it hides finishes the search.
   */
  public static final class SpotNode extends CanvasNode {

    static final String TYPE = "kita.spot";
    private static final float SIZE = 150f;

    private String title = "";
    private String icon = "";
    private String text = "";
    private boolean hidden;
    private String found = "";
    private boolean searched;
    private Label label;

    SpotNode(String id) {
      super(id, SIZE, SIZE);
    }

    /**
     * Creates a place to search.
     *
     * @param index index of the place, also its id
     * @param title name of the place
     * @param icon picture of the place
     * @param text what one finds there
     * @param hidden whether the sought thing hides here
     * @return the place
     */
    public static SpotNode of(int index, String title, String icon, String text, boolean hidden) {
      SpotNode spot = KitaCanvasNodes.fixed(new SpotNode("spot-" + index));
      spot.title = title;
      spot.icon = icon;
      spot.text = text;
      spot.hidden = hidden;
      return spot;
    }

    /**
     * Sets the picture shown once the sought thing was found here.
     *
     * @param icon picture of the found thing
     * @return this place
     */
    public SpotNode found(String icon) {
      found = icon;
      return this;
    }

    @Override
    public String typeId() {
      return TYPE;
    }

    boolean searched() {
      return searched;
    }

    @Override
    public void onClick(float localX, float localY, int button) {
      if (KitaCanvasNodes.all(this, SpotNode.class).stream().anyMatch(s -> s.hidden && s.searched))
        return;
      searched = true;
      KitaCanvasNodes.say(this, title + ": " + text, hidden ? Mood.GOOD : Mood.NEUTRAL);
      if (hidden) done(this);
    }

    @Override
    protected void buildContent() {
      label = centered(15, INK);
      label.setText(KitaCanvasNodes.local(title));
      addActor(label);
    }

    @Override
    protected void layoutContent() {
      label.setBounds(6f, 6f, getWidth() - 12f, 34f);
    }

    @Override
    protected void drawBackground(Batch batch, float alpha) {
      float x = getX();
      float y = getY();
      float s = getWidth();
      KitaArt.shadow(batch, alpha, x, y, s, s, searched ? 2f : 5f);
      KitaArt.fill(batch, searched ? SNOW_SHADE : CARD, alpha, x, y, s, s);
      KitaArt.fill(batch, WOOD, alpha * 0.25f, x + 2f, y + 2f, s - 4f, 40f);
      if (searched && hidden && !found.isBlank()) {
        KitaArt.disc(batch, GOLD, alpha * 0.4f, x + s / 2f, y + s / 2f + 20f, 50f);
        KitaArt.image(batch, found, alpha, x + 30f, y + 44f, s - 60f, s - 54f);
      } else {
        float shade = searched ? 0.45f : 1f;
        KitaArt.image(batch, icon, alpha * shade, x + 30f, y + 44f, s - 60f, s - 54f);
      }
      KitaArt.outline(batch, searched && hidden ? GO : INK, alpha, x, y, s, s, 2f);
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      props.put("title", title);
      props.put("icon", icon);
      props.put("text", text);
      props.put("hidden", hidden);
      props.put("found", found);
    }

    @Override
    protected void readProps(NodeState state) {
      title = state.prop("title", "");
      icon = state.prop("icon", "");
      text = state.prop("text", "");
      hidden = state.boolProp("hidden", false);
      found = state.prop("found", "");
      rebuildContent();
    }
  }
}
