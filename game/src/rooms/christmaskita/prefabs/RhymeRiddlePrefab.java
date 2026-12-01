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
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Server-side riddle answered in free text, with help for players who get stuck.
 *
 * <p>Answers are compared leniently: case, umlauts, spaces and punctuation do not matter, and an
 * answer inside a longer text counts. After the first wrong answer the riddle shows a hint, after
 * the second it offers two choices, the right term and its opposite.
 */
public final class RhymeRiddlePrefab extends Prefab {

  static final String TYPE = "rhyme-riddle";
  private static final String DISPLAY_NAME = "Reimrätsel";
  private static final int FAILS_UNTIL_CHOICE = 2;
  // Wrong answers per player id of the spawned instances.
  private static final InstanceState<Map<Integer, Integer>> FAILS = new InstanceState<>();

  /** Title of the dialog. */
  public static final PrefabProperty<String> TITLE =
      PrefabProperty.string("title", "Titel", "Fridolins Reim", value -> true);

  /** The riddle. */
  public static final PrefabProperty<String> RHYME =
      PrefabProperty.string("rhyme", "Reim", "Was bin ich?", value -> !value.isBlank());

  /** Accepted answers, separated by {@code |}. */
  public static final PrefabProperty<String> ANSWERS =
      PrefabProperty.string(
          "answers", "Antworten ('|' getrennt)", "Freude", value -> !normalize(value).isEmpty());

  /** Hint shown after the first wrong answer. */
  public static final PrefabProperty<String> HINT =
      PrefabProperty.string("hint", "Hinweis", "Denk noch einmal nach.", value -> true);

  /** Right choice offered after the second wrong answer. */
  public static final PrefabProperty<String> CHOICE_RIGHT =
      PrefabProperty.string("choice-right", "Auswahl: richtig", "Freude", v -> !v.isBlank());

  /** Wrong choice offered after the second wrong answer, e.g. the opposite term. */
  public static final PrefabProperty<String> CHOICE_WRONG =
      PrefabProperty.string("choice-wrong", "Auswahl: falsch", "Langeweile", v -> !v.isBlank());

  /** Text shown after the right answer. */
  public static final PrefabProperty<String> SOLVED_TEXT =
      PrefabProperty.string("solved-text", "Text nach dem Lösen", "Richtig!", v -> !v.isBlank());

  /** Raised when a player solved the riddle. */
  public static final PrefabEvent<Entity> SOLVED = PrefabEvent.withPlayer("solved", "Gelöst");

  /** Shows the riddle to the triggering player, or to every player. */
  public static final PrefabAction SHOW =
      PrefabAction.of("show", "Rätsel zeigen", RhymeRiddlePrefab::show);

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(TITLE, RHYME, ANSWERS, HINT, CHOICE_RIGHT, CHOICE_WRONG, SOLVED_TEXT);

  /** Creates the rhyme riddle definition. */
  public RhymeRiddlePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored rhyme riddle.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public RhymeRiddlePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  /**
   * Checks an answer leniently against the accepted answers.
   *
   * @param input answer of the player
   * @param accepted accepted answers, separated by {@code |}
   * @return true if the input is or contains one of the accepted answers
   */
  static boolean accepts(String input, String accepted) {
    String answer = normalize(input);
    if (answer.isEmpty()) return false;
    return Arrays.stream(accepted.split("\\|"))
        .map(RhymeRiddlePrefab::normalize)
        .filter(option -> !option.isEmpty())
        .anyMatch(answer::contains);
  }

  private static String normalize(String text) {
    return text.toLowerCase(Locale.GERMAN)
        .replace("ä", "ae")
        .replace("ö", "oe")
        .replace("ü", "ue")
        .replace("ß", "ss")
        .replaceAll("[^a-z0-9]", "");
  }

  @Override
  public String description() {
    return "Ein Rätsel mit Freitext-Antwort und Toleranzliste. Nach dem ersten Fehlversuch kommt"
        + " ein Hinweis, nach dem zweiten eine Auswahl aus zwei Begriffen.";
  }

  @Override
  public List<String> aliases() {
    return List.of("riddle", "rätsel", "reim", "question", "answer");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(SHOW, SOLVED);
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
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    FAILS.start(context.level(), instance.name(), new HashMap<>());
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    FAILS.end(context.level(), instance.name());
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(value(instance, ANSWERS));
  }

  private static void show(ActionContext context) {
    Map<Integer, Integer> fails =
        FAILS.get(context.level(), context.instance().name()).orElse(null);
    if (fails == null) return;
    for (Entity player : context.players()) ask(context, fails, player);
  }

  private static void ask(ActionContext context, Map<Integer, Integer> fails, Entity player) {
    PrefabInstance instance = context.instance();
    int failed = fails.getOrDefault(player.id(), 0);
    if (failed >= FAILS_UNTIL_CHOICE) {
      choose(context, player);
      return;
    }
    String text = instance.get(RHYME);
    if (failed > 0) text += "\n\nHinweis: " + instance.get(HINT);
    DialogFactory.showInputDialog(
        text,
        instance.get(TITLE),
        "",
        "Deine Antwort",
        "Antworten",
        "Später",
        payload -> {
          String answer =
              payload instanceof DialogResponseMessage.StringValue(String value) ? value : "";
          if (accepts(answer, instance.get(ANSWERS))) {
            solved(context, player);
            return;
          }
          int now = fails.merge(player.id(), 1, Integer::sum);
          String reply =
              now >= FAILS_UNTIL_CHOICE
                  ? "Hm, noch nicht. Ich mach's dir leichter - such dir eins aus!"
                  : "Das ist es nicht. Hier ein Hinweis: " + instance.get(HINT);
          DialogFactory.showDialogDialog(reply, () -> ask(context, fails, player), player.id());
        },
        () -> {},
        player.id());
  }

  private static void choose(ActionContext context, Entity player) {
    PrefabInstance instance = context.instance();
    List<ChoiceOption> options =
        new ArrayList<>(
            List.of(
                ChoiceOption.of(instance.get(CHOICE_RIGHT), "right"),
                ChoiceOption.of(instance.get(CHOICE_WRONG), "wrong")));
    Collections.shuffle(options);
    DialogFactory.showMultipleChoiceDialog(
        instance.get(RHYME),
        instance.get(TITLE),
        options,
        false,
        true,
        payload -> {
          if (payload instanceof DialogResponseMessage.StringValue(String value)
              && value.equals("right")) {
            solved(context, player);
          } else {
            DialogFactory.showDialogDialog(
                "Nein, das Gegenteil! Lies den Reim noch einmal.",
                () -> choose(context, player),
                player.id());
          }
        },
        () -> {},
        player.id());
  }

  private static void solved(ActionContext context, Entity player) {
    PrefabInstance instance = context.instance();
    DialogFactory.showDialogDialog(
        instance.get(SOLVED_TEXT),
        () -> fire(context.creationContext(), instance, SOLVED, player),
        player.id());
  }
}
