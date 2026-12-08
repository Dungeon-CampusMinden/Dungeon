package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.components.DrawComponent;
import engine.level.elements.ILevel;
import engine.utils.components.draw.DepthLayer;
import engine.utils.components.draw.animation.AnimationConfig;
import engine.utils.components.draw.state.State;
import engine.utils.components.draw.state.StateMachine;
import engine.utils.components.path.SimpleIPath;
import feature.interaction.keypad.KeypadComponent;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.prefabs.types.KeypadPrefab;
import feature.tasks.TaskComponent;
import java.util.List;
import java.util.Optional;
import rooms.christmaskita.meta.KitaTracking;
import tools.jackson.databind.JsonNode;

/**
 * Server-side keypad that hangs on a side wall, drawn as a narrow side view like the picture frame.
 *
 * <p>It is a {@link KeypadPrefab} with the same properties, ports and saved state; it differs in
 * its look and checks the code as soon as the last digit is entered. The keypad hangs on the wall,
 * so it casts no shadow on the floor. Place it with its right edge on the west face of the wall.
 */
public final class WallKeypadPrefab extends Prefab {

  static final String TYPE = "kita-wall-keypad";
  private static final String DISPLAY_NAME = "Wand-Zahlenschloss";
  private static final String ART = "rooms/christmasKita/deco/";
  // The side view is 6 pixels wide, a tile 16.
  private static final AnimationConfig SIZE = new AnimationConfig().scaleX(6 / 16f);
  private static final KeypadPrefab KEYPAD = new KeypadPrefab();

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(
          KeypadPrefab.POSITION,
          KeypadPrefab.CODE,
          KeypadPrefab.SHOW_DIGIT_COUNT,
          KeypadPrefab.CLEAR_ON_WRONG);

  /** Creates the wall keypad definition. */
  public WallKeypadPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored wall keypad.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public WallKeypadPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Zahlenschloss wie das Keypad, aber als schmale Seitenansicht an einer Seitenwand."
        + " Der rechte Rand liegt an der Westseite der Wand.";
  }

  @Override
  public List<String> aliases() {
    return List.of("keypad", "zahlenschloss", "code", "wand");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(KeypadPrefab.CORRECT_CODE, KeypadPrefab.WRONG_CODE, KeypadPrefab.CODE_INPUT);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(KeypadPrefab.CORRECT_CODE, KeypadPrefab.WRONG_CODE);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    List<Entity> entities = KEYPAD.create(context, instance);
    Entity keypad = entities.getFirst();
    State closed = new State("closed", new SimpleIPath(ART + "keypad_side_off.png"), SIZE);
    State open = new State("open", new SimpleIPath(ART + "keypad_side_on.png"), SIZE);
    StateMachine looks = new StateMachine(List.of(closed, open));
    looks.addTransition(closed, "open", open);
    DrawComponent draw = new DrawComponent(looks);
    draw.depth(DepthLayer.BackgroundDeco.depth());
    KeypadComponent state = keypad.fetch(KeypadComponent.class).orElseThrow();
    state.submitWhenFull(true);
    keypad
        .fetch(TaskComponent.class)
        .orElseThrow()
        .tracking(KitaTracking.task(KitaTracking.Puzzle.KEYPAD, instance.name()));
    // A loaded save restores an unlocked keypad without the signal a correct code sends.
    if (state.unlocked()) draw.sendSignal("open");
    keypad.add(draw);
    return entities;
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return KEYPAD.captureState(context, instance, entities);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    KEYPAD.renderEditorFeedback(level, instance, feedback, selected);
  }
}
