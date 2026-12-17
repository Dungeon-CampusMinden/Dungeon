package rooms.christmaskita.prefabs;

import com.badlogic.gdx.utils.TimeUtils;
import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Point;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.HopperNode;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Server-side arcade cabinet with Wichtel-Hüpfer, a secret in Helen's office. Her high score leads
 * the leaderboard; the best round of the run is kept in the save game.
 *
 * <p>The first finished round of an opening raises {@link #PLAYED}, the first round of an opening
 * that beats Helen raises {@link #RECORD_BROKEN}, e.g. to unlock achievements. The first time her
 * record falls, she sends a message once the cabinet is closed.
 *
 * <p>As in the other Kita minigames, the client plays the round and reports only its points through
 * {@link HopperNode#EVENT_SCORE}. The server ignores points no round could have earned since the
 * cabinet was opened or the last round ended, see {@link HopperNode#possible}.
 */
public final class ArcadePrefab extends Prefab {

  static final String TYPE = "kita-arcade";
  private static final String DISPLAY_NAME = "Arcade-Automat";
  private static final String STATE_BEST = "best";
  private static final String STATE_MESSAGED = "messaged";
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final InstanceState<Scores> SCORES = new InstanceState<>();

  /** Position of the cabinet. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the cabinet. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.KitaArcadeMachine);

  /** Game flag that makes the cabinet usable; empty allows it right away. */
  public static final PrefabProperty<String> REQUIRED_FLAG = KitaPrefabs.requiredFlag();

  /** Text while the cabinet can not be used. */
  public static final PrefabProperty<String> LOCKED_TEXT =
      KitaPrefabs.lockedText("Ein alter Arcade-Automat. Der Bildschirm ist dunkel.");

  /** Raised with the player when the first round of an opening ends. */
  public static final PrefabEvent<Entity> PLAYED = PrefabEvent.withPlayer("played", "Gespielt");

  /** Raised with the player when a round beats Helen, at most once per opening. */
  public static final PrefabEvent<Entity> RECORD_BROKEN =
      PrefabEvent.withPlayer("record-broken", "Rekord geknackt");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, REQUIRED_FLAG, LOCKED_TEXT);

  /** Best round of the run and whether Helen already sent her message. */
  static final class Scores {
    int best;
    boolean messaged;
  }

  /** Creates the cabinet definition. */
  public ArcadePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored cabinet.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public ArcadePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Arcade-Automat mit dem Jump-and-Run Wichtel-Hüpfer und Helens Rekord in der"
        + " Bestenliste. Meldet das erste Spiel und das Knacken des Rekords.";
  }

  @Override
  public List<String> aliases() {
    return List.of("arcade", "automat", "jump and run", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(PLAYED, RECORD_BROKEN);
  }

  @Override
  protected List<PrefabPort> outputsToUse(PrefabInstance instance) {
    return List.of(PLAYED, RECORD_BROKEN);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Scores scores = SCORES.start(context.level(), instance.name(), new Scores());
    restoredState(context, instance)
        .ifPresent(state -> {
          scores.best = state.path(STATE_BEST).asInt();
          scores.messaged = state.path(STATE_MESSAGED).asBoolean();
        });
    Entity cabinet = context.createEntity(instance.name());
    DecoFactory.applyProp(cabinet, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    cabinet.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (KitaPrefabs.locked(
                      value(instance, REQUIRED_FLAG), value(instance, LOCKED_TEXT), who)) {
                    return;
                  }
                  play(context, instance, scores, who);
                },
                INTERACTION_RADIUS)));
    return List.of(cabinet);
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    SCORES.end(context.level(), instance.name());
  }

  @Override
  public Optional<JsonNode> captureState(
      PrefabCreationContext context, PrefabInstance instance, List<Entity> entities) {
    return SCORES
        .get(context.level(), instance.name())
        .filter(scores -> scores.best > 0)
        .map(scores ->
            JsonNodeFactory.instance
                .objectNode()
                .put(STATE_BEST, scores.best)
                .put(STATE_MESSAGED, scores.messaged));
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private void play(
      PrefabCreationContext context, PrefabInstance instance, Scores scores, Entity who) {
    List<CanvasNode> nodes =
        List.of(
            KitaCanvasNodes.BoardNode.of(
                KitaCanvasNodes.Style.ADVENT,
                KitaText.key("arcade.help"),
                KitaText.key("arcade.ready")),
            HopperNode.of(scores.best));
    UIComponent ui = KitaCanvases.open(KitaCanvases.ARCADE, nodes, who);
    AtomicBoolean played = new AtomicBoolean();
    AtomicBoolean beaten = new AtomicBoolean();
    AtomicLong roundSince = new AtomicLong(TimeUtils.millis());
    ui.registerCallback(
        HopperNode.EVENT_SCORE,
        payload -> {
          if (!(payload instanceof DialogResponseMessage.IntValue(int score))) return;
          long now = TimeUtils.millis();
          scored(
              scores,
              played,
              beaten,
              score,
              now - roundSince.getAndSet(now),
              event -> fire(context, instance, event, who));
        });
    ui.registerCallback(
        DialogContextKeys.ON_CLOSE,
        data -> {
          if (!beaten.get() || scores.messaged) return;
          scores.messaged = true;
          DialogFactory.showDialogDialog(KitaText.key("arcade.message"), () -> {}, who.id());
        });
  }

  // Points that no round of this length can reach count for nothing.
  static void scored(
      Scores scores,
      AtomicBoolean played,
      AtomicBoolean beaten,
      int score,
      long millis,
      Consumer<PrefabEvent<Entity>> raise) {
    if (!HopperNode.possible(score, millis)) return;
    scores.best = Math.max(scores.best, score);
    if (!played.getAndSet(true)) raise.accept(PLAYED);
    if (score > HopperNode.TANNBERG && !beaten.getAndSet(true)) raise.accept(RECORD_BROKEN);
  }
}
