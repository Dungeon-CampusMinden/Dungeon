package feature.prefabs.types;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.Game;
import engine.game.PreRunConfiguration;
import engine.level.elements.ILevel;
import engine.network.messages.s2c.GameOverEvent;
import engine.time.PlayClock;
import feature.credits.CreditsFeature;
import feature.prefabs.ActionContext;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabAction;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.save.GameSaves;
import feature.survey.SurveyFeature;
import feature.systems.LevelEditorSystem;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Server-side logic prefab that ends the game for all players.
 *
 * <p>The result decides how the play time ends: a solved game also deletes the save, a failed one
 * keeps it, so the players can try again from there. Before the game ends, the room's credits and
 * its post-game survey can follow. While editing levels, quitting is only shown as a message.
 */
public final class QuitGamePrefab extends Prefab {

  private static final String TYPE = "quit-game";
  private static final String DISPLAY_NAME = "Quit Game";
  private static final String RESULT_SOLVED = "Solved";
  private static final String RESULT_FAILED = "Failed";
  private static final String REASON = "Game finished";

  /** Whether the players solved the game. */
  public static final PrefabProperty<String> RESULT =
      PrefabProperty.selection(
          "result", "Result", RESULT_SOLVED, List.of(RESULT_SOLVED, RESULT_FAILED));

  /** Room ID of the credits file shown before the game ends; empty shows none. */
  public static final PrefabProperty<String> CREDITS =
      PrefabProperty.string("credits", "Credits Room ID (empty = none)", "", value -> true);

  /** Whether the post-game survey of the tracked room follows the credits. */
  public static final PrefabProperty<Boolean> POST_SURVEY =
      PrefabProperty.bool("post-survey", "Post-Game Survey", false);

  /** Quits the game. */
  public static final PrefabAction QUIT = PrefabAction.of("quit", "Quit", QuitGamePrefab::quit);

  private static final List<PrefabProperty<?>> PROPERTIES = List.of(RESULT, CREDITS, POST_SURVEY);
  // Whether the ending of an instance runs; every player who finishes an outro quits again.
  private static final SpawnState<AtomicBoolean> ENDING = new SpawnState<>();

  /** Creates the quit-game definition. */
  public QuitGamePrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored quit-game instance.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public QuitGamePrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ends the game for all players as solved or failed, e.g. after the outro.";
  }

  @Override
  public List<String> aliases() {
    return List.of("end game", "exit", "win", "lose", "finish");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(QUIT);
  }

  @Override
  protected List<PrefabAction> actionsToRun(PrefabInstance instance) {
    return List.of(QUIT);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    ENDING.start(context.level(), instance.name(), new AtomicBoolean());
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    ENDING.end(context.level(), instance.name());
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(value(instance, RESULT).toLowerCase());
  }

  private static void quit(ActionContext context) {
    boolean solved = context.value(RESULT).equals(RESULT_SOLVED);
    if (LevelEditing.active()) {
      LevelEditorSystem.showFeedback(
          "Quit Game (" + (solved ? "solved" : "failed") + ") is skipped while editing",
          Color.YELLOW);
      return;
    }
    boolean ending =
        ENDING
            .get(context.level(), context.instance().name())
            .map(started -> started.getAndSet(true))
            .orElse(false);
    if (ending) return;
    Game.playClock().end(solved ? PlayClock.Outcome.SUCCESS : PlayClock.Outcome.FAILURE);
    // A solved game cannot be continued, a failed one restarts from its last save.
    if (solved) GameSaves.delete();
    Runnable end =
        context.value(POST_SURVEY)
            ? () -> SurveyFeature.show(SurveyFeature.Phase.POST, QuitGamePrefab::complete)
            : QuitGamePrefab::complete;
    String credits = context.value(CREDITS);
    if (credits.isBlank()) end.run();
    else CreditsFeature.showAfterGame(credits, end);
  }

  private static void complete() {
    if (PreRunConfiguration.multiplayerEnabled()) {
      Game.network().broadcast(new GameOverEvent(REASON), true);
    }
    Game.complete();
  }
}
