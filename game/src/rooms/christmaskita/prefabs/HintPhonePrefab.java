package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Point;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.ChoiceOption;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.GameFlags;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.prefabs.types.FlagReader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.meta.KitaProgress;

/**
 * Server-side phone players can use to ask for a hint. It first asks whether they really want one
 * or rather solve the puzzles themselves.
 *
 * <p>The hints are steps in the order of the game. Each step is done once its game flag is set; the
 * phone gives the hint of the first step that is not done. On request it gives a more concrete tip,
 * then the solution.
 */
public final class HintPhonePrefab extends Prefab implements FlagReader {

  /** Highest number of steps. */
  public static final int MAX_STEPS = 14;

  static final String TYPE = "hint-phone";
  private static final String DISPLAY_NAME = "Hinweis-Telefon";
  private static final float INTERACTION_RADIUS = 1.5f;

  /** Position of the phone. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the phone. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.Phone);

  /** Question before a hint. */
  public static final PrefabProperty<String> QUESTION =
      PrefabProperty.string(
          "question",
          "Rückfrage",
          "Möchtest du wirklich einen Hinweis? Oder knobelst du lieber selbst weiter?",
          v -> !v.isBlank());

  /** Text once every step is done. */
  public static final PrefabProperty<String> ALL_DONE =
      PrefabProperty.string("all-done", "Text wenn alles erledigt", "Alles erledigt!", v -> true);

  /** Number of steps. */
  public static final PrefabProperty<Integer> STEPS =
      PrefabProperty.integer("steps", "Anzahl Schritte", 3, 1, MAX_STEPS);

  /** Flag that marks a step as done. */
  public static final List<PrefabProperty<String>> FLAGS =
      KitaPrefabs.texts(
          STEPS, MAX_STEPS, "flag", "Schritt erledigt bei Flag", i -> "flag-" + (i + 1));

  /** First hint of a step. */
  public static final List<PrefabProperty<String>> HINTS =
      KitaPrefabs.texts(STEPS, MAX_STEPS, "hint", "Hinweis", i -> "Schau dich genau um.");

  /** Concrete hint of a step. */
  public static final List<PrefabProperty<String>> DETAILS =
      KitaPrefabs.texts(STEPS, MAX_STEPS, "detail", "Genauer Hinweis", i -> "");

  /** Solution of a step, given after the concrete hint; a blank concrete hint never offers it. */
  public static final List<PrefabProperty<String>> SOLUTIONS =
      KitaPrefabs.texts(STEPS, MAX_STEPS, "solution", "Lösung", i -> "");

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the hint phone definition. */
  public HintPhonePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored hint phone.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public HintPhonePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Telefon für Hinweise. Es fragt erst, ob man wirklich einen Hinweis möchte, und gibt"
        + " dann den Tipp zum ersten Schritt, dessen Flag noch fehlt. Auf Wunsch folgen ein genauerer"
        + " Tipp und danach die Lösung.";
  }

  @Override
  public List<String> aliases() {
    return List.of("hint", "hinweis", "tipp", "help", "telefon");
  }

  @Override
  public List<String> readFlags(PrefabInstance instance) {
    return IntStream.range(0, instance.get(STEPS))
        .mapToObj(i -> instance.get(FLAGS.get(i)))
        .toList();
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity phone = context.createEntity(instance.name());
    DecoFactory.applyProp(phone, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    phone.add(
        new InteractionComponent(
            new Interaction((self, who) -> ask(instance, who), INTERACTION_RADIUS)));
    return List.of(phone);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  /**
   * Returns hint, concrete hint and solution of the first open step, up to the first blank one.
   *
   * @param instance the phone
   * @return the stages, empty once every step is done
   */
  static List<String> stages(PrefabInstance instance) {
    return openSteps(instance)
        .mapToObj(i ->
            Stream.of(HINTS, DETAILS, SOLUTIONS)
                .map(texts -> instance.get(texts.get(i)))
                .takeWhile(text -> !text.isBlank())
                .toList())
        .findFirst()
        .orElse(List.of());
  }

  private static IntStream openSteps(PrefabInstance instance) {
    return IntStream.range(0, instance.get(STEPS))
        .filter(i -> !GameFlags.isSet(instance.get(FLAGS.get(i))));
  }

  private static void ask(PrefabInstance instance, Entity who) {
    choose(
        instance.get(QUESTION),
        KitaText.key("hint-phone.yes"),
        KitaText.key("hint-phone.no"),
        who,
        yes -> {
          if (!yes) return;
          List<String> stages = stages(instance);
          if (stages.isEmpty()) {
            DialogFactory.showDialogDialog(instance.get(ALL_DONE), () -> {}, who.id());
          } else {
            String step =
                openSteps(instance)
                    .mapToObj(i -> instance.get(FLAGS.get(i)))
                    .findFirst()
                    .orElse("");
            show(step, stages, 0, who);
          }
        });
  }

  private static void show(String step, List<String> stages, int stage, Entity who) {
    KitaProgress.hintGiven(step, stage + 1, who);
    if (stage == stages.size() - 1) {
      DialogFactory.showDialogDialog(stages.get(stage), () -> {}, who.id());
      return;
    }
    choose(
        stages.get(stage),
        KitaText.key(stage == 0 ? "hint-phone.more" : "hint-phone.solution"),
        KitaText.key("hint-phone.enough"),
        who,
        more -> {
          if (more) show(step, stages, stage + 1, who);
        });
  }

  private static void choose(
      String text, String yes, String no, Entity who, Consumer<Boolean> answer) {
    List<ChoiceOption> options =
        new ArrayList<>(List.of(ChoiceOption.of(yes, "yes"), ChoiceOption.of(no, "no")));
    DialogFactory.showMultipleChoiceDialog(
        text,
        "",
        options,
        false,
        false,
        payload ->
            answer.accept(
                payload instanceof DialogResponseMessage.StringValue(String value)
                    && value.equals("yes")),
        () -> {},
        who.id());
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties =
        new ArrayList<>(List.of(POSITION, DECO, QUESTION, ALL_DONE, STEPS));
    for (int i = 0; i < MAX_STEPS; i++) {
      properties.add(FLAGS.get(i));
      properties.add(HINTS.get(i));
      properties.add(DETAILS.get(i));
      properties.add(SOLUTIONS.get(i));
    }
    return List.copyOf(properties);
  }
}
