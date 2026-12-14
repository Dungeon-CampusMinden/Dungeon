package rooms.systemRecovery.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import engine.Entity;
import engine.Game;
import engine.components.PlayerComponent;
import engine.components.PositionComponent;
import engine.game.PreRunConfiguration;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import engine.systems.LevelSystem;
import engine.time.PlayClock;
import engine.tracking.TrackingRuntime;
import engine.utils.IVoidFunction;
import engine.utils.Point;
import engine.utils.Tuple;
import feature.components.CollideComponent;
import feature.credits.CreditsFeature;
import feature.hints.HintSystem;
import feature.hud.dialogs.BlackFadeCutscene;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.petrinet.PetriNetSystem;
import feature.survey.SurveyFeature;
import feature.timer.WorldTimerComponent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import rooms.systemRecovery.SystemRecovery;
import rooms.systemRecovery.level.SystemRecoveryLevel;
import rooms.systemRecovery.petrinet.SystemRecoveryLearningStep;
import rooms.systemRecovery.petrinet.SystemRecoveryProgressNet;
import rooms.systemRecovery.save.SystemRecoveryLoad;
import rooms.systemRecovery.save.SystemRecoverySave;
import rooms.systemRecovery.story.SystemRecoveryDialogTriggers;
import rooms.systemRecovery.story.SystemRecoveryStoryDialogs;
import rooms.systemRecovery.util.SystemRecoveryQuestLogUtil;
import rooms.systemRecovery.util.SystemRecoveryText;
import rooms.systemRecovery.util.tracking.SystemRecoveryPuzzle;
import rooms.systemRecovery.util.tracking.SystemRecoveryPuzzleEvents;
import testingUtils.MockNetworkHandler;
import tracking.core.TrackingInteractionStatus;

/** Exercises the level callbacks with a virtual clock and no real save file or graphics. */
class SystemRecoveryTimerLifecycleTest {

  private final AtomicLong clock = new AtomicLong();
  private final PlayClock playClock = new PlayClock(clock::get);
  private final SystemRecoveryTimeLimit timer =
      new SystemRecoveryTimeLimit(Duration.ofMinutes(4), () -> playClock);
  private final UUID runId = UUID.randomUUID();
  private final SystemRecoveryTimerSystem countdown = new SystemRecoveryTimerSystem();
  private final AtomicReference<Runnable> finishCutscene = new AtomicReference<>();
  private final AtomicReference<List<Tuple<String, Integer>>> cutscenePages =
      new AtomicReference<>();
  private final AtomicReference<IVoidFunction> finishControls = new AtomicReference<>();
  private SystemRecoveryLevel level;
  private Entity player;
  private MockedStatic<SystemRecoverySave> saves;
  private MockedStatic<BlackFadeCutscene> cutscenes;
  private MockedStatic<DialogFactory> dialogs;

  @BeforeEach
  void setUp() throws ReflectiveOperationException {
    Game.removeAllEntities();
    Game.removeAllSystems();
    SystemRecovery.configureDebugMode();
    PreRunConfiguration.multiplayerEnabled(false);
    PreRunConfiguration.isNetworkServer(true);
    MockNetworkHandler.useLocalNetworkHandler();
    Game.add(new LevelSystem());
    Game.currentLevel(null);
    Game.add(new HintSystem());
    Game.add(new PetriNetSystem());
    SystemRecoveryProgressNet.reset();
    SystemRecoveryProgressNet.initialize();
    SystemRecoveryQuestLogUtil.initializeQuestLog();
    Game.playClock().configure(1);

    Map<String, Point> points = Map.of("timer", new Point(1, 1));
    level =
        new SystemRecoveryLevel(
            new LevelElement[][] {{LevelElement.FLOOR}}, DesignLabel.DEFAULT, points);
    setField("resolvedPoints", points);
    setField("timeLimit", timer);
    setField("runId", runId);
    Game.currentLevel(level);
    player = new Entity("Ada");
    player.add(new PlayerComponent(true, "Ada"));
    player.add(new PositionComponent(new Point(1, 1)));
    Game.add(player);
    saves = mockStatic(SystemRecoverySave.class);
    cutscenes = mockStatic(BlackFadeCutscene.class);
    dialogs = mockStatic(DialogFactory.class);
    cutscenes
        .when(() ->
            BlackFadeCutscene.show(
                any(), anyBoolean(), anyBoolean(), anyBoolean(), any(), any(int[].class)))
        .thenAnswer(invocation -> {
          cutscenePages.set(invocation.getArgument(0));
          finishCutscene.set(invocation.getArgument(4));
          return null;
        });
    dialogs
        .when(() ->
            DialogFactory.showDialogDialog(anyString(), any(IVoidFunction.class), any(int[].class)))
        .thenAnswer(invocation -> {
          finishControls.set(invocation.getArgument(1));
          return null;
        });
    invoke("setupTimer");
    Game.add(countdown);
  }

  @AfterEach
  void tearDown() {
    dialogs.close();
    cutscenes.close();
    saves.close();
    Game.currentLevel(null);
    SystemRecoveryProgressNet.reset();
    Game.removeAllEntities();
    Game.removeAllSystems();
    Game.playClock().configure(1);
    SystemRecovery.configureDebugMode();
  }

  @Test
  void timerIsSpawnedAtCustomPointAndHasAnInteraction() {
    Entity display = timerEntity();
    assertEquals(new Point(1, 1), display.fetch(PositionComponent.class).orElseThrow().position());
    assertTrue(display.isPresent(InteractionComponent.class));
    assertEquals(timer, display.fetch(SystemRecoveryTimeLimit.class).orElseThrow());
    display.fetch(InteractionComponent.class).orElseThrow().triggerInteraction(display, player);
    dialogs.verify(() ->
        DialogFactory.showOkDialog(
            eq(SystemRecoveryText.key("timer.remaining", 60)),
            eq(SystemRecoveryText.key("timer.title")),
            any(IVoidFunction.class),
            any(int[].class)));
    assertEquals(3600, display.fetch(WorldTimerComponent.class).orElseThrow().duration());
  }

  @Test
  void timerNamesTheLastStartedMinuteInTheSingularAndThenThePassedDeadline() {
    Entity display = timerEntity();
    InteractionComponent interaction = display.fetch(InteractionComponent.class).orElseThrow();
    for (int seconds : new int[] {61, 60, 0}) {
      playWithRemaining(seconds);
      interaction.triggerInteraction(display, player);
    }

    for (String text :
        List.of(
            SystemRecoveryText.key("timer.remaining", 2),
            SystemRecoveryText.key("timer.remaining-one"),
            SystemRecoveryText.key("timer.expired"))) {
      dialogs.verify(() ->
          DialogFactory.showOkDialog(
              eq(text),
              eq(SystemRecoveryText.key("timer.title")),
              any(IVoidFunction.class),
              any(int[].class)));
    }
  }

  @Test
  void expiredRunKeepsPlayingAndTellsEachPlayerOnce() throws Exception {
    Entity module = new Entity("module");
    module.add(new InteractionComponent(new Interaction((_, _) -> {})));
    Game.add(module);
    setField("terminalsUnlocked", true);
    setField("resolvedPoints", pointsWithFarAwayDialogTriggers());
    setField("introSuppressed", true);
    playWithRemaining(1);
    clock.set(1000);

    assertTrue(timer.expired());
    assertTrue(SystemRecoveryLevel.terminalsUnlocked());
    assertTrue(SystemRecoveryProgressNet.complete(SystemRecoveryLearningStep.ENERGY_ARRAY));
    for (int tick = 0; tick < 3; tick++) {
      countdown.execute();
      Game.playClock().restore(Game.playClock().activeMs() + 1000);
      invoke("onTick");
    }

    dialogs.verify(
        () ->
            DialogFactory.showDialogDialog(
                eq(SystemRecoveryStoryDialogs.TIME_EXPIRED.script()),
                any(IVoidFunction.class),
                eq(new int[] {player.id()})),
        times(1));
    assertFalse(player.fetch(PlayerComponent.class).orElseThrow().controlsLocked());
    assertTrue(module.isPresent(InteractionComponent.class));
    assertEquals(
        SystemRecoveryLearningStep.ENERGY_VALUES,
        SystemRecoveryProgressNet.activeStep().orElseThrow());
    cutscenes.verifyNoInteractions();
  }

  @Test
  void autosaveContinuesAfterTheDeadlineAndLoadsWithoutANewNotice() throws Exception {
    saves
        .when(() -> SystemRecoverySave.capture(any(), any(), any(), any(), any()))
        .thenCallRealMethod();
    setField("resolvedPoints", pointsWithFarAwayDialogTriggers());
    setField("introSuppressed", true);
    SystemRecoveryProgressNet.restoreActiveStep(SystemRecoveryLearningStep.MODULE_ARRAY);

    playWithRemaining(1);
    clock.addAndGet(1000);
    // The save reads the game's clock.
    Game.playClock().restore(playClock.activeMs());
    invoke("onTick");

    assertTrue(timer.expired());
    ArgumentCaptor<SystemRecoverySave.SaveData> written =
        ArgumentCaptor.forClass(SystemRecoverySave.SaveData.class);
    saves.verify(() -> SystemRecoverySave.write(written.capture()), times(1));

    try (MockedStatic<SystemRecoveryLoad> load =
        mockStatic(SystemRecoveryLoad.class, Mockito.CALLS_REAL_METHODS)) {
      // The first checkpoint restores no room entity, which this level does not have.
      load.when(() -> SystemRecoveryLoad.restoreRuntime(written.getValue()))
          .thenReturn(Optional.of(SystemRecoveryLearningStep.ENERGY_ARRAY));
      Method restore =
          SystemRecoveryLevel.class.getDeclaredMethod("restoreSaveIfRequested", Optional.class);
      restore.setAccessible(true);
      assertTrue((boolean) restore.invoke(level, Optional.of(written.getValue())));
    }
    for (int tick = 0; tick < 3; tick++) {
      countdown.execute();
      Game.playClock().restore(Game.playClock().activeMs() + 1000);
      invoke("onTick");
    }
    dialogs.verify(
        () ->
            DialogFactory.showDialogDialog(
                eq(SystemRecoveryStoryDialogs.TIME_EXPIRED.script()),
                any(IVoidFunction.class),
                any(int[].class)),
        never());
  }

  @Test
  void completedRunKeepsItsRemainingTimeAndEndsRegularly() throws Exception {
    playWithRemaining(10);
    SystemRecoveryProgressNet.restoreActiveStep(SystemRecoveryLearningStep.COMPLETE);
    countdown.execute();
    clock.set(Duration.ofHours(1).toMillis());
    countdown.execute();
    assertEquals(10, timer.remainingSeconds());
    assertFalse(timer.expired());
    cutscenes.verifyNoInteractions();

    reachExit();
    assertEquals(SystemRecoveryText.endingPages(), cutscenePages.get());
  }

  @Test
  void completionAfterTheDeadlineEndsWithTheLateOutroCreditsAndSurvey() throws Exception {
    playWithRemaining(1);
    clock.set(1000);
    SystemRecoveryProgressNet.restoreActiveStep(SystemRecoveryLearningStep.COMPLETE);
    countdown.execute();
    // A save written after this late finish has to load as late, too.
    SystemRecoveryTimeLimit loaded =
        new SystemRecoveryTimeLimit(Duration.ofMinutes(4), () -> playClock);
    loaded.restoreFinish(timer.finishedAt());
    assertTrue(loaded.expired());

    AtomicReference<Runnable> finishCredits = new AtomicReference<>();
    AtomicReference<Runnable> finishSurvey = new AtomicReference<>();
    try (MockedStatic<SystemRecoveryPuzzleEvents> events =
            mockStatic(SystemRecoveryPuzzleEvents.class);
        MockedStatic<TrackingRuntime> tracking = mockStatic(TrackingRuntime.class);
        MockedStatic<CreditsFeature> credits = mockStatic(CreditsFeature.class);
        MockedStatic<SurveyFeature> surveys = mockStatic(SurveyFeature.class)) {
      credits
          .when(() ->
              CreditsFeature.showAfterGame(
                  eq(SystemRecovery.CREDITS_ROOM_ID), any(), eq(new int[] {player.id()})))
          .thenAnswer(invocation -> {
            finishCredits.set(invocation.getArgument(1));
            return null;
          });
      surveys
          .when(() -> SurveyFeature.show(eq(SurveyFeature.Phase.POST), any()))
          .thenAnswer(invocation -> {
            finishSurvey.set(invocation.getArgument(1));
            return null;
          });
      reachExit();
      events.verify(() ->
          SystemRecoveryPuzzleEvents.interaction(
              SystemRecoveryPuzzle.SYSTEM_CORE,
              "exit",
              "leave",
              TrackingInteractionStatus.COMPLETED,
              "after-deadline",
              player));
      // A late finish still solves the room.
      tracking.verify(() ->
          TrackingRuntime.playClockChanged(
              new PlayClock.Transition(
                  PlayClock.Event.ENDED,
                  Optional.empty(),
                  Optional.of(PlayClock.Outcome.SUCCESS))));
      assertEquals(SystemRecoveryText.timeoutEndingPages(), cutscenePages.get());
      finishCutscene.get().run();
      finishCredits.get().run();
      try (MockedStatic<Game> game = mockStatic(Game.class)) {
        finishSurvey.get().run();
        game.verify(Game::complete);
      }
    }
  }

  /**
   * Runs play with the given budget left, as after loading a save.
   *
   * @param seconds remaining budget
   */
  private void playWithRemaining(int seconds) {
    playClock.configure(1);
    playClock.restore((SystemRecoveryTimeLimit.TOTAL_SECONDS - seconds) * 1000L);
    playClock.participantJoined((short) 0, player.id());
    playClock.ready();
  }

  private void reachExit() throws ReflectiveOperationException {
    setField("resolvedPoints", Map.of("timer", new Point(1, 1), "end", new Point(1, 1)));
    setField("systemCoreRiddleCompleted", true);
    invoke("setupEndTrigger");
    Entity exit =
        Game.entities()
            .filter(entity -> entity.name().equals("system-recovery-end-trigger"))
            .findFirst()
            .orElseThrow();
    exit.fetch(CollideComponent.class).orElseThrow().onEnter(exit, player, null);
  }

  private Entity timerEntity() {
    return Game.entities()
        .filter(entity -> entity.name().equals("system_recovery_timer"))
        .findFirst()
        .orElseThrow();
  }

  private static Map<String, Point> pointsWithFarAwayDialogTriggers() {
    Map<String, Point> points = new HashMap<>(Map.of("timer", new Point(1, 1)));
    SystemRecoveryDialogTriggers.ROOM_ENTRY.forEach(
        trigger -> points.put(trigger.pointName(), new Point(50, 50)));
    return points;
  }

  private void setField(String name, Object value) throws ReflectiveOperationException {
    Field field = SystemRecoveryLevel.class.getDeclaredField(name);
    field.setAccessible(true);
    field.set(level, value);
  }

  private void invoke(String name) throws ReflectiveOperationException {
    Method method = SystemRecoveryLevel.class.getDeclaredMethod(name);
    method.setAccessible(true);
    method.invoke(level);
  }
}
