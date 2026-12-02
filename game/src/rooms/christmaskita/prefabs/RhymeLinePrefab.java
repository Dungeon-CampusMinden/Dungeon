package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.Game;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.components.CollideComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.ActionContext;
import feature.prefabs.GameFlags;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side line of one of Fridolin's rhymes, hidden somewhere in the Kita. Finding it records
 * the line in Fridolin's rhyme book, see {@link RhymeBookPrefab}.
 *
 * <p>A visible line lies at its position, players walk over it and pick it up; it disappears once
 * found. A hidden one has no decoration and is handed out through {@link #FIND}, e.g. as the reward
 * of a workshop. Found lines are game flags, so they are saved.
 */
public final class RhymeLinePrefab extends Prefab {

  static final String TYPE = "rhyme-line";
  private static final String DISPLAY_NAME = "Reimzeile";
  private static final float INTERACTION_RADIUS = 1.3f;
  private static final String STATE_FOUND = "found";

  /** Position of the line. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Whether the line lies in the level; a hidden line is only handed out through Find. */
  public static final PrefabProperty<Boolean> VISIBLE =
      PrefabProperty.bool("visible", "Sichtbar", true);

  /** Look of the line. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.SheetWritten2)
          .visibleWhen(values -> VISIBLE.get(values));

  /** Rhyme the line belongs to. */
  public static final PrefabProperty<Integer> RHYME =
      PrefabProperty.integer("rhyme", "Reim", 1, 1, 4);

  /** Line of the rhyme. */
  public static final PrefabProperty<Integer> LINE =
      PrefabProperty.integer("line", "Zeile", 1, 1, 2);

  /** Text of the line. */
  public static final PrefabProperty<String> TEXT =
      PrefabProperty.string("text", "Zeile", "Eine Zeile.", value -> !value.isBlank());

  /** Where the line is found, shown before the line. */
  public static final PrefabProperty<String> FIND_TEXT =
      PrefabProperty.string("find-text", "Fundtext", "Hier steckt ein winziger Zettel:", v -> true);

  /** Raised when a player found the line. */
  public static final PrefabEvent<Entity> FOUND = PrefabEvent.withPlayer("found", "Gefunden");

  /** Hands the line to the triggering player. */
  public static final PrefabAction FIND = PrefabAction.of("find", "Finden", RhymeLinePrefab::find);

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, VISIBLE, DECO, RHYME, LINE, TEXT, FIND_TEXT);

  /** Creates the rhyme line definition. */
  public RhymeLinePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored rhyme line.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public RhymeLinePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  /**
   * Returns the game flag that is set once a line was found.
   *
   * @param rhyme rhyme of the line
   * @param line line of the rhyme
   * @return flag name
   */
  static String flag(int rhyme, int line) {
    return "reimzeile-" + rhyme + "-" + line;
  }

  @Override
  public String description() {
    return "Eine Zeile von Fridolins Reimen. Wer sie findet, hat sie im Reimbuch. Sichtbar liegt"
        + " sie im Level, versteckt wird sie über 'Finden' vergeben, z. B. von einer Werkstatt.";
  }

  @Override
  public List<String> aliases() {
    return List.of("rhyme", "reim", "zeile", "vers", "line");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(FIND, FOUND);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return instance.get(VISIBLE) ? List.of() : List.of(FIND);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    if (!value(instance, VISIBLE)) return List.of();
    // Flags are restored after the level, so the saved state tells whether the line was found.
    boolean found =
        restoredState(context, instance).map(s -> s.path(STATE_FOUND).asBoolean()).orElse(false);
    if (found) return List.of();
    Entity paper = context.createEntity(instance.name());
    DecoFactory.applyProp(paper, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    // A note on the floor must not block the way.
    paper.remove(CollideComponent.class);
    paper.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  reveal(context, instance, who);
                  Game.remove(self);
                },
                INTERACTION_RADIUS)));
    return List.of(paper);
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    if (!GameFlags.isSet(flag(instance.get(RHYME), instance.get(LINE)))) return Optional.empty();
    return Optional.of(JsonNodeFactory.instance.objectNode().put(STATE_FOUND, true));
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(
        value(instance, RHYME) + "/" + value(instance, LINE) + " " + value(instance, TEXT));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    if (value(instance, VISIBLE)) feedback.point(value(instance, POSITION), instance.name());
  }

  private static void find(ActionContext context) {
    for (Entity player : context.players()) {
      reveal(context.creationContext(), context.instance(), player);
    }
  }

  private static void reveal(PrefabCreationContext context, PrefabInstance instance, Entity who) {
    String flag = flag(instance.get(RHYME), instance.get(LINE));
    String line = "„" + instance.get(TEXT) + "“";
    if (GameFlags.isSet(flag)) {
      DialogFactory.showDialogDialog(
          "Diesen Zettel hast du schon eingesteckt:[p]" + line, () -> {}, who.id());
      return;
    }
    GameFlags.set(flag, Optional.of(who));
    DialogFactory.showDialogDialog(
        instance.get(FIND_TEXT) + "[p]" + line + "[p]Du steckst den Zettel ein.",
        () -> fire(context, instance, FOUND, who),
        who.id());
  }
}
