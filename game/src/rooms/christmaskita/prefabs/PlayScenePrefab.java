package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import feature.hud.dialogs.ChoiceOption;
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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side play scene: a situation from everyday Kita life with a question about how a teacher
 * reacts best, e.g. two children fighting over the last Lego brick.
 *
 * <p>{@link #SHOW} plays the scene and asks the question. A wrong answer shows its own feedback and
 * asks again, unless {@link #WRONG_ANSWER} is linked: then the scene waits for {@link #ASK_AGAIN},
 * e.g. until the player finished a prank. The right answer shows the feedback of the scene and
 * raises {@link #SOLVED}. Once solved, the scene shows a closing text instead. Link the Interacted
 * event of the children, e.g. NPCs in Advanced mode, to {@link #SHOW}.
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

  /** The scene, may contain several pages separated by {@code [p]}. */
  public static final PrefabProperty<String> SCENE =
      PrefabProperty.string("scene", "Szene", "Zwei Kinder streiten sich.", v -> !v.isBlank());

  /** Question asked after the scene. */
  public static final PrefabProperty<String> QUESTION =
      PrefabProperty.string(
          "question",
          "Frage",
          "Wie reagiert die pädagogische Fachkraft am besten?",
          value -> !value.isBlank());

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
    return "Eine Spielszene mit Frage und Antworten; jede Antwort hat ihr eigenes Feedback. Nach"
        + " einer falschen Antwort wird erneut gefragt, außer 'Falsch beantwortet' ist verknüpft:"
        + " dann wartet die Szene auf 'Erneut fragen', z. B. nach einem Wichtelstreich.";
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
      } else {
        ask(context, solved, player, instance.get(SCENE) + "[p]" + instance.get(QUESTION));
      }
    }
  }

  private static void ask(ActionContext context, boolean[] solved, Entity player, String script) {
    PrefabInstance instance = context.instance();
    List<ChoiceOption> options = new ArrayList<>();
    for (int index = 0; index < instance.get(OPTION_COUNT); index++) {
      options.add(ChoiceOption.of(instance.get(OPTIONS.get(index)), String.valueOf(index)));
    }
    DialogFactory.showMultipleChoiceDialog(
        script,
        "",
        options,
        false,
        true,
        payload -> {
          if (!(payload instanceof DialogResponseMessage.StringValue(String value))) return;
          int chosen = Integer.parseInt(value);
          String feedback = instance.get(FEEDBACK.get(chosen));
          if (chosen + 1 == instance.get(CORRECT)) {
            DialogFactory.showDialogDialog(
                feedback,
                () -> {
                  if (solved[0]) return;
                  solved[0] = true;
                  fire(context.creationContext(), instance, SOLVED, player);
                },
                player.id());
          } else {
            DialogFactory.showDialogDialog(
                feedback, () -> answeredWrong(context, solved, player), player.id());
          }
        },
        () -> {},
        player.id());
  }

  private static void answeredWrong(ActionContext context, boolean[] solved, Entity player) {
    PrefabInstance instance = context.instance();
    PrefabCreationContext creation = context.creationContext();
    if (!KitaPrefabs.linked(creation, instance, WRONG_ANSWER)) {
      ask(context, solved, player, instance.get(QUESTION));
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
      if (waiting.remove(player.id())) ask(context, solved, player, instance.get(QUESTION));
    }
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties =
        new ArrayList<>(List.of(SCENE, QUESTION, OPTION_COUNT, CORRECT));
    for (int index = 0; index < MAX_OPTIONS; index++) {
      properties.add(OPTIONS.get(index));
      properties.add(FEEDBACK.get(index));
    }
    properties.add(SOLVED_TEXT);
    return List.copyOf(properties);
  }
}
