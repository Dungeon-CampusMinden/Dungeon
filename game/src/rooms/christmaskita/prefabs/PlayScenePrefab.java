package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.canvas.CanvasNode;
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
import feature.prefabs.PrefabProblem;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaGameNodes.ChoiceNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.ObservationNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side play scene: a situation from everyday Kita life with a question about how the player
 * reacts best, e.g. two children fighting over the last Lego brick.
 *
 * <p>{@link #SHOW} opens the scene as a picture with cards to observe; the answers appear below the
 * cards once every card was looked at, so the scene stays in sight. Every answer shows what happens
 * and its feedback. A wrong answer asks again, unless {@link #WRONG_ANSWER} is linked: then the
 * scene waits for {@link #ASK_AGAIN}, e.g. until the player finished a repair. Choosing the same
 * wrong answer again only earns one of Fridolin's comments. The right answer raises {@link
 * #SOLVED}; once solved, the scene shows a closing text instead. Link the Interacted event of the
 * children, e.g. NPCs in Advanced mode, to {@link #SHOW}.
 */
public final class PlayScenePrefab extends Prefab {

  /** Highest number of answers. */
  public static final int MAX_OPTIONS = 4;

  static final String TYPE = "play-scene";
  private static final String DISPLAY_NAME = "Spielszene";
  private static final String STATE_SOLVED = "solved";
  private static final InstanceState<boolean[]> SOLVED_STATE = new InstanceState<>();
  // Players who answered wrong and wait for Ask Again, e.g. until they finished a prank.
  private static final InstanceState<Set<Integer>> WAITING = new InstanceState<>();
  // Wrong answers every player chose so far.
  private static final InstanceState<Map<Integer, Set<Integer>>> TRIED = new InstanceState<>();

  /** The scene, may contain several pages separated by {@code [p]}. */
  public static final PrefabProperty<String> SCENE =
      PrefabProperty.string("scene", "Szene", "Zwei Kinder streiten sich.", v -> !v.isBlank());

  /** Question asked after the scene. */
  public static final PrefabProperty<String> QUESTION =
      PrefabProperty.string("question", "Frage", "Wie reagierst du?", value -> !value.isBlank());

  /** Number of answers. */
  public static final PrefabProperty<Integer> OPTION_COUNT =
      PrefabProperty.integer("option-count", "Anzahl Antworten", 4, 2, MAX_OPTIONS);

  /** Text of every answer. */
  public static final List<PrefabProperty<String>> OPTIONS =
      KitaPrefabs.texts(OPTION_COUNT, MAX_OPTIONS, "option", "Antwort", i -> "Antwort " + (i + 1));

  /** Feedback of every answer; the one of the right answer explains the scene. */
  public static final List<PrefabProperty<String>> FEEDBACK =
      KitaPrefabs.texts(
          OPTION_COUNT, MAX_OPTIONS, "feedback", "Feedback zu Antwort", i -> "Nicht ganz.");

  /** Number of the right answer. */
  public static final PrefabProperty<Integer> CORRECT =
      PrefabProperty.integer("correct", "Richtige Antwort", 1, 1, MAX_OPTIONS);

  /** Highest number of observations. */
  public static final int MAX_OBSERVATIONS = KitaCanvases.OBSERVATIONS;

  /**
   * Number of observations. With observations the scene opens a picture with cards to click, and
   * the answers only appear once every card was looked at.
   */
  public static final PrefabProperty<Integer> OBSERVATION_COUNT =
      PrefabProperty.integer("observation-count", "Anzahl Beobachtungen", 0, 0, MAX_OBSERVATIONS);

  /** Task shown above the observation cards. */
  public static final PrefabProperty<String> OBSERVATION_TASK =
      PrefabProperty.string(
              "observation-task",
              "Beobachtungsauftrag",
              "Was passiert hier? Schau genau hin.",
              v -> true)
          .visibleWhen(values -> OBSERVATION_COUNT.get(values) > 0);

  /** Title of every observation card, e.g. the name of a child. */
  public static final List<PrefabProperty<String>> OBSERVATION_TITLES =
      KitaPrefabs.texts(
          OBSERVATION_COUNT,
          MAX_OBSERVATIONS,
          "observation-title",
          "Beobachtung: Titel",
          i -> "Kind");

  /** What one sees on every observation card. */
  public static final List<PrefabProperty<String>> OBSERVATION_TEXTS =
      KitaPrefabs.texts(
          OBSERVATION_COUNT, MAX_OBSERVATIONS, "observation-text", "Beobachtung: Text", i -> "…");

  /** Picture of every observation card. */
  public static final List<PrefabProperty<String>> OBSERVATION_ICONS =
      KitaPrefabs.texts(
          OBSERVATION_COUNT,
          MAX_OBSERVATIONS,
          "observation-icon",
          "Beobachtung: Bild",
          i -> "items/rpg/item_magnifying_glass.png");

  /** What happens in the scene after every answer, shown before its feedback. */
  public static final List<PrefabProperty<String>> OUTCOMES =
      KitaPrefabs.texts(OPTION_COUNT, MAX_OPTIONS, "outcome", "Folge von Antwort", i -> "");

  /** Fridolin's comments when a player chooses a wrong answer again, separated by {@code |}. */
  public static final PrefabProperty<String> REPEAT_COMMENTS =
      PrefabProperty.string(
          "repeat-comments",
          "Kommentare bei wiederholter falscher Antwort (getrennt durch |)",
          "Das hattest du doch schon. Wird nicht richtiger!",
          v -> true);

  /** Text shown when the scene is shown again after it was solved. */
  public static final PrefabProperty<String> SOLVED_TEXT =
      PrefabProperty.string("solved-text", "Text nach dem Lösen", "Danke!", v -> !v.isBlank());

  /** Raised when a player chose the right answer. */
  public static final PrefabEvent<Entity> SOLVED = PrefabEvent.withPlayer("solved", "Gelöst");

  /**
   * Raised after the feedback of a wrong answer. While it is linked, the scene does not ask again
   * by itself but waits for {@link #ASK_AGAIN}, e.g. after a prank.
   */
  public static final PrefabEvent<Entity> WRONG_ANSWER =
      PrefabEvent.withPlayer("wrong-answer", "Falsch beantwortet");

  /** Asks the question again, but only players who answered it wrong and are waiting. */
  public static final PrefabAction ASK_AGAIN =
      PrefabAction.of("ask-again", "Erneut fragen", PlayScenePrefab::askAgain);

  /** Plays the scene for the triggering player, or for every player. */
  public static final PrefabAction SHOW =
      PrefabAction.of("show", "Szene zeigen", PlayScenePrefab::show);

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the play scene definition. */
  public PlayScenePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored play scene.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public PlayScenePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Eine Spielszene mit Beobachtungskarten, Frage und Antworten im selben Bild; jede Antwort"
        + " hat ihre Folge und ihr Feedback. Nach einer falschen Antwort wird erneut gefragt, außer"
        + " 'Falsch beantwortet' ist verknüpft: dann wartet die Szene auf 'Erneut fragen', z. B."
        + " nach einer Wiedergutmachung. Dieselbe falsche Antwort noch einmal bringt nur einen"
        + " Kommentar.";
  }

  @Override
  public List<String> aliases() {
    return List.of("scene", "szene", "quiz", "question", "situation");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(SHOW, ASK_AGAIN, SOLVED, WRONG_ANSWER);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(SHOW);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(SOLVED);
  }

  @Override
  public List<PrefabProblem> problems(ILevel level, PrefabInstance instance) {
    if (value(instance, CORRECT) <= value(instance, OPTION_COUNT)) return List.of();
    return List.of(
        PrefabProblem.error(
            instance.name(), "Die richtige Antwort ist keine der angezeigten Antworten"));
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    WAITING.start(context.level(), instance.name(), new HashSet<>());
    TRIED.start(context.level(), instance.name(), new HashMap<>());
    boolean[] solved = SOLVED_STATE.start(context.level(), instance.name(), new boolean[1]);
    solved[0] =
        restoredState(context, instance)
            .map(saved -> saved.path(STATE_SOLVED).asBoolean())
            .orElse(false);
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    SOLVED_STATE.end(context.level(), instance.name());
    WAITING.end(context.level(), instance.name());
    TRIED.end(context.level(), instance.name());
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return SOLVED_STATE
        .get(context.level(), instance.name())
        .filter(solved -> solved[0])
        .map(solved -> JsonNodeFactory.instance.objectNode().put(STATE_SOLVED, true));
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    String scene = value(instance, SCENE);
    return Optional.of(scene.length() > 40 ? scene.substring(0, 40) + "…" : scene);
  }

  private static void show(ActionContext context) {
    PrefabInstance instance = context.instance();
    boolean[] solved = SOLVED_STATE.get(context.level(), instance.name()).orElse(null);
    if (solved == null) return;
    for (Entity player : context.players()) {
      if (solved[0]) {
        DialogFactory.showDialogDialog(instance.get(SOLVED_TEXT), () -> {}, player.id());
      } else if (instance.get(OBSERVATION_COUNT) == 0) {
        // Without cards the scene is told first, the picture only holds the question.
        DialogFactory.showDialogDialog(
            instance.get(SCENE), () -> open(context, solved, player, false), player.id());
      } else {
        open(context, solved, player, false);
      }
    }
  }

  // Shows the scene with its cards and the answers below them.
  private static void open(ActionContext context, boolean[] solved, Entity player, boolean seen) {
    PrefabInstance instance = context.instance();
    Set<Integer> tried =
        TRIED
            .get(context.level(), instance.name())
            .map(all -> all.computeIfAbsent(player.id(), id -> new HashSet<>()))
            .orElse(null);
    if (tried == null) return;
    int count = instance.get(OBSERVATION_COUNT);
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM,
            count > 0 ? instance.get(OBSERVATION_TASK) : instance.get(QUESTION),
            count > 0 && !seen ? "Klick die Karten an, um genauer hinzusehen." : ""));
    float width = 230f;
    float gap = 30f;
    float left = (KitaCanvasNodes.BOARD_WIDTH - count * width - (count - 1) * gap) / 2f;
    for (int i = 0; i < count; i++) {
      nodes.add(
          ObservationNode.of(
                  i,
                  instance.get(OBSERVATION_TITLES.get(i)),
                  instance.get(OBSERVATION_TEXTS.get(i)),
                  instance.get(OBSERVATION_ICONS.get(i)))
              .seen(seen)
              .size(width, 170f)
              .position(left + i * (width + gap), 312f));
    }
    List<String> options = new ArrayList<>();
    List<String> results = new ArrayList<>();
    for (int index = 0; index < instance.get(OPTION_COUNT); index++) {
      options.add(instance.get(OPTIONS.get(index)));
      String outcome = instance.get(OUTCOMES.get(index));
      String feedback = instance.get(FEEDBACK.get(index));
      results.add((outcome.isBlank() ? "" : outcome + "\n\n") + feedback.replace("[p]", "\n"));
    }
    List<String> comments =
        Arrays.stream(instance.get(REPEAT_COMMENTS).split("\\|"))
            .map(String::strip)
            .filter(comment -> !comment.isEmpty())
            .toList();
    nodes.add(
        ChoiceNode.of(
                instance.get(QUESTION),
                options,
                results,
                instance.get(CORRECT) - 1,
                tried,
                comments)
            .position((KitaCanvasNodes.BOARD_WIDTH - 780f) / 2f, 76f));
    UIComponent ui = KitaCanvases.open(KitaCanvases.SCENE, nodes, player);
    ui.registerCallback(
        KitaCanvasNodes.EVENT_ANSWER,
        payload -> {
          if (!(payload instanceof DialogResponseMessage.IntValue(int chosen))) return;
          UIUtils.closeDialog(ui, true);
          answered(context, solved, player, tried, chosen);
        });
  }

  private static void answered(
      ActionContext context, boolean[] solved, Entity player, Set<Integer> tried, int chosen) {
    PrefabInstance instance = context.instance();
    PrefabCreationContext creation = context.creationContext();
    if (chosen + 1 == instance.get(CORRECT)) {
      if (solved[0]) return;
      solved[0] = true;
      fire(creation, instance, SOLVED, player);
      return;
    }
    // A wrong answer chosen again, or no repair linked: choose again right away.
    if (!tried.add(chosen) || !KitaPrefabs.linked(creation, instance, WRONG_ANSWER)) {
      open(context, solved, player, true);
      return;
    }
    WAITING.get(context.level(), instance.name()).ifPresent(waiting -> waiting.add(player.id()));
    fire(creation, instance, WRONG_ANSWER, player);
  }

  private static void askAgain(ActionContext context) {
    PrefabInstance instance = context.instance();
    boolean[] solved = SOLVED_STATE.get(context.level(), instance.name()).orElse(null);
    Set<Integer> waiting = WAITING.get(context.level(), instance.name()).orElse(null);
    if (solved == null || waiting == null) return;
    for (Entity player : context.players()) {
      if (waiting.remove(player.id())) open(context, solved, player, true);
    }
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties =
        new ArrayList<>(List.of(SCENE, QUESTION, OPTION_COUNT, CORRECT));
    for (int index = 0; index < MAX_OPTIONS; index++) {
      properties.add(OPTIONS.get(index));
      properties.add(FEEDBACK.get(index));
      properties.add(OUTCOMES.get(index));
    }
    properties.add(SOLVED_TEXT);
    properties.add(REPEAT_COMMENTS);
    properties.add(OBSERVATION_COUNT);
    properties.add(OBSERVATION_TASK);
    for (int index = 0; index < MAX_OBSERVATIONS; index++) {
      properties.add(OBSERVATION_TITLES.get(index));
      properties.add(OBSERVATION_TEXTS.get(index));
      properties.add(OBSERVATION_ICONS.get(index));
    }
    return List.copyOf(properties);
  }
}
