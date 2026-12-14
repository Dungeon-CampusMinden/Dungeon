package engine.game;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.backends.headless.HeadlessFiles;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import engine.Component;
import engine.Entity;
import engine.Game;
import engine.System;
import engine.components.DrawComponent;
import engine.components.PlayerComponent;
import engine.components.PositionComponent;
import engine.components.SoundComponent;
import engine.input.CoreActions;
import engine.input.GameInput;
import engine.language.Translation;
import engine.level.loader.DungeonLoader;
import engine.level.loader.LevelParser;
import engine.level.utils.Coordinate;
import engine.network.ConnectionListener;
import engine.network.EntityStateSyncs;
import engine.network.MessageDispatcher;
import engine.network.NetworkTelemetry;
import engine.network.client.ClientNetwork;
import engine.network.codec.ShaderComponentCodec;
import engine.network.delta.SnapshotDeltaCompressor;
import engine.network.messages.c2s.InitialWorldReady;
import engine.network.messages.c2s.InputMessage;
import engine.network.messages.s2c.DebugPong;
import engine.network.messages.s2c.DebugTelemetrySnapshot;
import engine.network.messages.s2c.DeltaSnapshotMessage;
import engine.network.messages.s2c.DialogCloseMessage;
import engine.network.messages.s2c.DialogFeedbackMessage;
import engine.network.messages.s2c.DialogShowMessage;
import engine.network.messages.s2c.DialogStateMessage;
import engine.network.messages.s2c.DoorTileState;
import engine.network.messages.s2c.EntityDelta;
import engine.network.messages.s2c.EntityDespawnEvent;
import engine.network.messages.s2c.EntitySpawnBatch;
import engine.network.messages.s2c.EntitySpawnEvent;
import engine.network.messages.s2c.EntityState;
import engine.network.messages.s2c.GameOverEvent;
import engine.network.messages.s2c.InitialPresentationReady;
import engine.network.messages.s2c.InitialWorldComplete;
import engine.network.messages.s2c.LevelChangeEvent;
import engine.network.messages.s2c.LevelState;
import engine.network.messages.s2c.PlayClockMessage;
import engine.network.messages.s2c.PrefabChangeMessage;
import engine.network.messages.s2c.QuestLogStateMessage;
import engine.network.messages.s2c.ShaderTargetStateMessage;
import engine.network.messages.s2c.SnapshotMessage;
import engine.network.messages.s2c.SoundPlayMessage;
import engine.network.messages.s2c.SoundStopMessage;
import engine.network.server.ClientState;
import engine.network.server.Session;
import engine.network.server.SoundTracker;
import engine.sound.Sounds;
import engine.sound.player.GdxSoundPlayer;
import engine.sound.player.ISoundPlayer;
import engine.sound.player.NoSoundPlayer;
import engine.systems.CameraSystem;
import engine.systems.DrawSystem;
import engine.systems.LevelSystem;
import engine.systems.SnapshotInterpolationSystem;
import engine.time.PlayClockRuntime;
import engine.tracking.TrackingRuntime;
import engine.utils.CustomAssets;
import engine.utils.Direction;
import engine.utils.IVoidFunction;
import engine.utils.components.MissingComponentException;
import engine.utils.components.draw.DrawComponentFactory;
import engine.utils.logging.DungeonLogger;
import engine.utils.settings.FrameLimitSetting;
import feature.components.UIComponent;
import feature.entities.CharacterClass;
import feature.entities.HeroBuilder;
import feature.entities.HeroController;
import feature.entities.deco.DecoFactory;
import feature.hud.PauseMenuHudSystem;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogFeedbackRouter;
import feature.hud.dialogs.DialogState;
import feature.hud.dialogs.DialogStateReceiver;
import feature.input.systems.GameplayInputSystem;
import feature.prefabs.PrefabRuntime;
import feature.prefabs.PrefabSide;
import feature.prefabs.PrefabSpawner;
import feature.questlog.QuestLogHudSystem;
import feature.questlog.QuestLogUtil;
import feature.save.GameSaves;
import feature.shader.ShaderSyncSystem;
import feature.shader.ShaderSystem;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.utils.CheckPatternPainter;
import feature.utils.EntityUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The Dungeon-GameLoop.
 *
 * <p>This class contains the game loop method that is connected with libGDX. It controls the system
 * flow, will execute the Systems, and triggers the event callbacks configured in the {@link
 * PreRunConfiguration}.
 *
 * <p>Use {@link #run()} to start the game.
 *
 * <p>All API methods can also be accessed via the {@link engine.Game} class.
 */
public final class GameLoop extends ScreenAdapter {
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(GameLoop.class);
  // Longest time a joining client hides the world while it waits for the server.
  private static final long WORLD_CURTAIN_TIMEOUT_MS = 5_000;
  private static final String T_DISCONNECTED_FROM_SERVER = "disconnected_from_server";
  private static final String T_DISCONNECTED_FROM_SERVER_REASON = "disconnected_from_server_reason";
  private static final Translation trans = new Translation("game_loop");
  private static final Set<Class<? extends Component>> POSITIONED = Set.of(PositionComponent.class);
  private static ISoundPlayer soundPlayer = new NoSoundPlayer();
  private static Stage stage;
  private final TickAccumulator tickAccumulator = new TickAccumulator();
  private boolean doSetup = true;
  private int displayModeTransitionFrames = 0;
  private volatile boolean initialWorldCompleteReceived = false;
  // Hides the world on a joining client until the server sent what the player should see first.
  private volatile boolean worldCurtain = false;
  private volatile long worldCurtainRaisedAt;
  private volatile boolean initialWorldReadySent = false;
  private volatile boolean initialWorldClientReady = false;
  private static final Set<IResizable> resizables = new HashSet<>();
  private static String windowTitle = "Dungeon";
  private static Supplier<? extends Screen> initialScreenSupplier;
  private static com.badlogic.gdx.Game application;
  private static GameLoop preparedMenuGameLoop;
  private static GameLoop preparedStandaloneGameLoop;
  private static boolean standaloneSelectionSkipped;
  private boolean showStandaloneCharacterSelection;

  /**
   * Initializes the runtime entities and shaders for the newly loaded level.
   *
   * <p>On the server, removes the old level entities and re-adds the players at the level start. On
   * clients, removes local entities while preserving server-owned entities for network
   * reconciliation, then spawns the new client-side prefabs.
   */
  public static final IVoidFunction onLevelLoad =
      () -> {
        if (Game.isCheckPatternEnabled())
          Game.currentLevel()
              .ifPresent(level -> CheckPatternPainter.paintCheckerPattern(level.layout()));

        boolean serverAuthority = PreRunConfiguration.isNetworkServer();

        if (PreRunConfiguration.multiplayerEnabled() && serverAuthority) {
          Game.network().broadcast(LevelChangeEvent.currentLevel(), true);
        }

        if (serverAuthority) {
          SoundTracker.instance().clear();
          DialogState.clear();
          Game.system(ShaderSystem.class, ShaderSystem::clear);
        } else if (!PreRunConfiguration.multiplayerEnabled()) {
          Game.system(ShaderSystem.class, ShaderSystem::clear);
        } else {
          Game.system(ShaderSyncSystem.class, ShaderSyncSystem::clearTargetShaders);
        }

        List<Entity> allPlayers = serverAuthority ? ECSManagement.allPlayers().toList() : List.of();
        if (serverAuthority) {
          PrefabSpawner.clear(PrefabSide.SERVER);
          allPlayers.forEach(ECSManagement::remove);
          if (Game.isSingleplayer()) {
            PrefabSpawner.clear(PrefabSide.CLIENT);
          }
        }

        if (!serverAuthority) { // no authority
          PrefabSpawner.clear(PrefabSide.CLIENT);
          Game.entities().filter(Entity::isLocal).toList().forEach(Game::remove);
          Game.currentLevel().ifPresent(level -> PrefabSpawner.spawn(level, PrefabSide.CLIENT));
          return;
        }

        try {
          Game.entities().filter(entity -> !allPlayers.contains(entity)).forEach(Game::remove);
          allPlayers.forEach(entity -> {
            placeOnLevelStart(entity);
            ECSManagement.add(entity);
          });
        } catch (MissingComponentException e) {
          LOGGER.warn(e.getMessage());
        }

        Game.currentLevel()
            .ifPresent(level -> {
              GameSaves.beforePrefabSpawn(level);
              PrefabSpawner.spawn(level, PrefabSide.SERVER);
              level
                  .decorations()
                  .forEach(tuple -> Game.add(DecoFactory.createDeco(tuple.b(), tuple.a())));
              if (Game.isSingleplayer()) {
                PrefabSpawner.spawn(level, PrefabSide.CLIENT);
              }
              GameSaves.afterPrefabSpawn(level);
              allPlayers.forEach(player -> PrefabRuntime.playerReady(level, player));
            });

        PreRunConfiguration.userOnLevelLoad().accept(true);
      };

  // for singleton
  private GameLoop() {}

  /**
   * Starts the dungeon.
   *
   * <p>If multiplayer is enabled and this is a network server, no window will be created, instead
   * the server will run headless.
   *
   * @see PreRunConfiguration
   */
  public static void run() {
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setWindowSizeLimits(0, 0, 9999, 9999);
    config.setForegroundFPS(FrameLimitSetting.DEFAULT);
    config.setResizable(PreRunConfiguration.resizeable());
    config.setTitle(Game.windowTitle());
    config.setWindowIcon(PreRunConfiguration.logoPath().pathString());
    config.disableAudio(PreRunConfiguration.disableAudio());
    config.setWindowListener(WindowEventManager.windowListener());
    config.useGlfwAsync();
    if (PreRunConfiguration.fullScreen()) {
      config.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
    } else {
      config.setWindowedMode(PreRunConfiguration.windowWidth(), PreRunConfiguration.windowHeight());
    }

    if (!PreRunConfiguration.multiplayerEnabled() || Game.isMultiplayerClient()) {
      application =
          new com.badlogic.gdx.Game() {
            @Override
            public void create() {
              CustomAssets.install();
              GameInput.install();
              if (Gdx.audio != null && !PreRunConfiguration.disableAudio()) {
                soundPlayer = new GdxSoundPlayer(new AssetManager());
              }
              setScreen(
                  initialScreenSupplier != null ? initialScreenSupplier.get() : new GameLoop());
            }

            @Override
            public void render() {
              GameInput.update(Gdx.graphics.getDeltaTime());
              soundPlayer.update(Gdx.graphics.getDeltaTime());
              super.render();
            }

            @Override
            public void pause() {
              GameInput.applicationPaused();
              super.pause();
            }

            @Override
            public void dispose() {
              try {
                super.dispose();
              } finally {
                soundPlayer.dispose();
                soundPlayer = new NoSoundPlayer();
              }
            }
          };
      try {
        new Lwjgl3Application(application, config);
      } finally {
        HostSession.stopHosting();
      }
    } else {
      // Server mode does not create a window.
      new GameLoop().setup();
    }
  }

  /**
   * Sets the supplier for the initial {@link Screen} shown when the application starts.
   *
   * <p>By default the application starts directly in the {@link GameLoop}. Setting a supplier (for
   * example a {@link MainMenuScreen}) shows that screen first; use {@link #startGame()} to
   * transition to the actual game later. Has no effect in headless server mode.
   *
   * <p>The supplier is invoked after the libGDX application (and therefore the GL context) has been
   * created.
   *
   * @param supplier factory for the initial screen, or {@code null} to start in the game loop
   */
  public static void initialScreen(final Supplier<? extends Screen> supplier) {
    initialScreenSupplier = supplier;
  }

  /**
   * Switches the active screen to a fresh {@link GameLoop}, starting the engine game.
   *
   * <p>Intended to be called from the initial screen (e.g. the {@link MainMenuScreen}) to leave the
   * menu and enter the game. The game-specific setup configured via {@link
   * PreRunConfiguration#userOnSetup(IVoidFunction)} runs on the first frame of the new game loop.
   */
  public static void startGame() {
    if (application != null) {
      GameLoop prepared = preparedMenuGameLoop;
      preparedMenuGameLoop = null;
      if (prepared == null) {
        prepared = preparedStandaloneGameLoop;
        preparedStandaloneGameLoop = null;
      }
      application.setScreen(prepared == null ? new GameLoop() : prepared);
    } else {
      LOGGER.warn("Cannot start the game screen: no active libGDX application.");
    }
  }

  /** Skips the standalone character prompt for special local modes such as the level editor. */
  public static void skipStandaloneCharacterSelection() {
    standaloneSelectionSkipped = true;
  }

  /** Starts the local runtime after the standalone player has committed a character choice. */
  public static void finishStandaloneCharacterSelection() {
    if (!Game.isSingleplayer() || preparedStandaloneGameLoop == null) {
      return;
    }
    Game.network().start();
    Game.player()
        .ifPresent(player -> {
          TrackingRuntime.startSingleplayerSession(player.id());
          Game.playClock().participantJoined((short) 0, player.id());
        });
    startGame();
  }

  /**
   * Prepares gameplay handlers and project setup after a menu-owned connection is accepted.
   *
   * <p>The menu polls the client transport until {@code ConnectAck}. This method is called from
   * that render-thread lifecycle callback, before {@link ClientNetwork#pollAndDispatch()} drains
   * queued initial-world messages. It deliberately does not initialize or start networking again.
   */
  public static void prepareForMenuConnection() {
    if (!Game.isMultiplayerClient()) {
      throw new IllegalStateException("Menu connection setup requires a multiplayer client.");
    }
    if (preparedMenuGameLoop != null) {
      return;
    }
    GameLoop loop = new GameLoop();
    loop.setup(false);
    preparedMenuGameLoop = loop;
  }

  /**
   * Get the {@link Stage} that can be used to draw HUD elements.
   *
   * @return The configured stage, can be empty.
   */
  public static Optional<Stage> stage() {
    return Optional.ofNullable(stage);
  }

  private static void updateStage(final Stage stage) {
    stage.act(Gdx.graphics.getDeltaTime());
    stage.draw();
    GameInput.draw(stage);
  }

  @Override
  public void show() {
    if (stage != null) GameInput.stage(stage);
  }

  private static void setupStage() {
    int width = currentWindowWidth();
    int height = currentWindowHeight();
    stage = new Stage(new ScalingViewport(Scaling.stretch, width, height), new SpriteBatch());
    GameInput.stage(stage);
    Sounds.playButtonSounds(stage.getRoot());
  }

  private static int currentWindowWidth() {
    int width = Game.windowWidth();
    return width > 0 ? width : PreRunConfiguration.windowWidth();
  }

  private static int currentWindowHeight() {
    int height = Game.windowHeight();
    return height > 0 ? height : PreRunConfiguration.windowHeight();
  }

  /**
   * Get the current tick of the game.
   *
   * <p>The tick is incremented every world tick, starting from 0 at the beginning of the game.
   *
   * @return the current tick
   */
  public static int currentTick() {
    return ECSManagement.currentTick();
  }

  /**
   * Main game loop, called once per rendered frame.
   *
   * <p>The world advances in fixed ticks of {@link Game#TICKS_PER_SECOND}: each frame runs as many
   * ticks as its time covers (see {@link TickAccumulator}), then the systems that run per frame,
   * then it renders. A tick triggers {@link PreRunConfiguration#userOnFrame()} and the systems that
   * run per tick; on a multiplayer client these are only the systems of both sides, since the
   * server simulates.
   *
   * <p>On the first frame, {@link #setup()} and {@link PreRunConfiguration#userOnSetup()} are
   * triggered.
   *
   * @param delta The time since the last loop.
   */
  @Override
  public void render(float delta) {
    if (doSetup) {
      setup();
      if (showStandaloneCharacterSelection) {
        showStandaloneCharacterSelection = false;
        preparedStandaloneGameLoop = this;
        application.setScreen(new StandaloneCharacterSelectionScreen());
        return;
      }
    }
    ECSManagement.system(
        DrawSystem.class,
        drawSystem -> DrawSystem.batch().setProjectionMatrix(CameraSystem.camera().combined));
    // Drain any inbound network messages on the game thread before running systems
    NetworkTelemetry.recordFrameDelta(delta);
    long networkDispatchStartNanos = java.lang.System.nanoTime();
    try {
      Game.network().pollAndDispatch();
    } catch (Exception e) {
      LOGGER.warn("Error while polling network messages: {}", e.getMessage(), e);
    } finally {
      NetworkTelemetry.recordNetworkDispatchBatch(
          java.lang.System.nanoTime() - networkDispatchStartNanos);
    }
    tryCompleteInitialWorldHandshake();
    PlayClockRuntime.updateLocalPause();
    frame();
    clearScreen();

    System.AuthoritativeSide side =
        Game.isMultiplayerClient()
            ? System.AuthoritativeSide.CLIENT
            : System.AuthoritativeSide.BOTH;
    tickAccumulator.beginFrame(delta);
    while (!Game.isExiting() && tickAccumulator.nextTick()) {
      tick(side);
    }
    if (Game.isSingleplayer()) {
      // Frames fall between world ticks, so entities are drawn between their last two positions.
      float alpha = tickAccumulator.alpha();
      forEachPosition(position -> position.blendTick(alpha));
    }
    ECSManagement.executeFrame(side);

    CameraSystem.camera().update();
    if (worldCurtainUp()) clearScreen();
    // stage logic
    stage().ifPresent(GameLoop::updateStage);
  }

  /**
   * Set up the client side of the game.
   *
   * <p>This method should be called only if in single player mode or multiplayer client mode.
   *
   * <p>It will:
   *
   * <ul>
   *   <li>Create all client relevant systems.
   *   <li>Set up the message handlers for network messages. (If multiplayer is enabled)
   *   <li>Set up connection listeners to reset input sequence on disconnect. (If multiplayer is
   *       enabled)
   *   <li>Set up the stage for HUD rendering.
   * </ul>
   *
   * <p>Will perform some setup.
   */
  private void setupClient() {
    LOGGER.info("Setting up client...");
    doSetup = false;
    createSystems();

    if (PreRunConfiguration.multiplayerEnabled()) {
      DungeonLoader.afterAllLevels(() -> {}); // server controls this
      setupMessageHandlers();
      Game.network()
          .addConnectionListener(
              new ConnectionListener() {
                @Override
                public void onConnected() {
                  resetInitialWorldHandshake();
                }

                @Override
                public void onInitialWorldReady() {
                  PlayClockRuntime.resetClient();
                }

                @Override
                public void onDisconnected(String reason) {
                  worldCurtain = false;
                  PlayClockRuntime.resetClient();
                  boolean wasInGameplay = initialWorldClientReady;
                  resetInitialWorldHandshake();
                  InputMessage.resetSequence();
                  if (Game.isMultiplayerClient() && wasInGameplay) {
                    String exitReason = multiplayerDisconnectReason(reason);
                    if (MainMenu.canReopen()) MainMenu.reopenDisconnected(exitReason);
                    else Game.exit(exitReason);
                  }
                }
              });
    }
    setupStage();
  }

  /**
   * Called once at the beginning of the game.
   *
   * <p>It will:
   *
   * <ul>
   *   <li>Set up the client if not in server mode.
   *   <li>Execute the user-defined setup callback.
   *   <li>Execute the LevelSystem to load the initial level.
   *   <li>Start the network handler.
   * </ul>
   *
   * @see PreRunConfiguration#userOnSetup()
   */
  private void setup() {
    setup(true);
  }

  private void setup(boolean startNetwork) {
    LOGGER.info("Setting up game...");
    doSetup = false;
    // Only multiplayer servers skip client setup and run headless.
    if (!PreRunConfiguration.multiplayerEnabled() || Game.isMultiplayerClient()) {
      setupClient();
    } else {
      Gdx.files = new HeadlessFiles();
    }

    ECSManagement.system(LevelSystem.class, ls -> ls.onLevelLoad(onLevelLoad));
    if (Game.isSingleplayer() && !standaloneSelectionSkipped && initialScreenSupplier == null) {
      showStandaloneCharacterSelection = true;
    }
    PreRunConfiguration.userOnSetup().execute();
    GameSaves.onSetup();
    if (startNetwork && !showStandaloneCharacterSelection) {
      // Clients without a configured address wait for the connection dialog to start networking.
      if (!Game.isMultiplayerClient()) {
        Game.network().start();
      } else if (PreRunConfiguration.hasNetworkServerAddress()) {
        Game.initializeNetwork();
        Game.network().start();
      } else {
        DialogFactory.showClientConnectionDialog();
      }
    }

    // Multiplayer clients receive level state from the server instead of loading it locally.
    if (!Game.isMultiplayerClient()) {
      if (!DungeonLoader.levelOrder().isEmpty()) {
        // Continue from a save where it left off, otherwise start at the first level.
        if (Game.currentLevel().isEmpty() && !GameSaves.loadSavedLevel()) {
          DungeonLoader.loadLevel(0);
        }
      } else {
        LOGGER.warn("No levels found to load!");
      }
      if (PreRunConfiguration.isNetworkServer()) {
        Game.network().completeServerBootstrap();
      }
    }

    if (Game.isSingleplayer()
        && !showStandaloneCharacterSelection
        && Game.currentLevel().isPresent()) {
      Game.player()
          .ifPresent(player -> {
            TrackingRuntime.startSingleplayerSession(player.id());
            Game.playClock().participantJoined((short) 0, player.id());
          });
    }
  }

  // Completes a spawned entity once its position and draw component are set: shader and
  // synchronized state, then adds and tracks it.
  private static void addSpawned(Session ctx, Entity entity, EntitySpawnEvent event) {
    if (event.shaderComponent() != null) {
      entity.add(ShaderComponentCodec.fromState(event.shaderComponent()));
    }
    EntityStateSyncs.apply(entity, event.attributes());
    Game.add(entity);
    trackNetworkEntity(ctx, entity.id());
    applyLastSnapshotState(ctx, entity);
  }

  // A snapshot applied before the spawn arrived may already name the entity; the next deltas
  // apply only what differs from that snapshot, so the entity takes its state from there.
  private static void applyLastSnapshotState(Session ctx, Entity entity) {
    Optional<SnapshotMessage> applied =
        clientState(ctx).flatMap(ClientState::latestAppliedSnapshot);
    if (applied.isEmpty()) return;
    SnapshotMessage snapshot = applied.orElseThrow();
    snapshot.entities().stream()
        .filter(state -> state.entityId() == entity.id())
        .findFirst()
        .map(state ->
            new SnapshotMessage(snapshot.serverTick(), List.of(state), new LevelState(Set.of())))
        .ifPresent(entityState ->
            Game.network()
                .snapshotTranslator()
                .applySnapshot(entityState, Game.network().messageDispatcher()));
  }

  private static Optional<ClientState> clientState(Session ctx) {
    return ctx == null ? Optional.empty() : ctx.clientState();
  }

  private static void trackNetworkEntity(Session ctx, int entityId) {
    clientState(ctx).ifPresent(state -> state.trackNetworkEntity(entityId));
  }

  private static void untrackNetworkEntity(Session ctx, int entityId) {
    clientState(ctx).ifPresent(state -> state.untrackNetworkEntity(entityId));
  }

  /**
   * Removes tracked network entities that are no longer present in an authoritative full snapshot.
   *
   * @param state the client state that tracks local network entities
   * @param snapshot the authoritative full snapshot that was just applied
   */
  static void reconcileNetworkEntities(ClientState state, SnapshotMessage snapshot) {
    Set<Integer> snapshotEntityIds = new HashSet<>();
    snapshot.entities().forEach(entityState -> snapshotEntityIds.add(entityState.entityId()));

    for (Integer entityId : state.networkSyncedEntityIds()) {
      if (snapshotEntityIds.contains(entityId)) {
        continue;
      }
      Game.findEntityById(entityId).ifPresent(Game::remove);
      state.untrackNetworkEntity(entityId);
    }
  }

  private void setupMessageHandlers() {
    MessageDispatcher dispatcher = Game.network().messageDispatcher();
    dispatcher.registerHandler(
        PlayClockMessage.class,
        (ctx, message) -> Game.playClock().synchronize(message.activeMs(), message.running()));

    dispatcher.registerHandler(
        EntitySpawnEvent.class,
        (ctx, event) -> {
          LOGGER.info("Received EntitySpawnEvent event: " + event.entityId());

          // check if the entity already exists
          if (Game.levelEntities().anyMatch(e -> e.id() == event.entityId())) {
            LOGGER.warn(
                "Received spawn event for already existing entity with ID: " + event.entityId());
            return;
          }

          // is hero?
          if (event.playerComponent() != null) {
            PlayerComponent pc = event.playerComponent();
            boolean alreadyGotAHero = Game.player().isPresent();
            boolean isLocal = Objects.equals(pc.playerName(), PreRunConfiguration.username());

            if (alreadyGotAHero) {
              LOGGER.info("Already got a hero, checking if local player...");
              if (isLocal) {
                LOGGER.warn(
                    "Received spawn event for local player, but we already have a local player! ID: {} ",
                    event.entityId());
                return;
              }
            }

            EntityStateSyncs.prepare(event.attributes());
            Entity hero =
                HeroBuilder.builder()
                    .id(event.entityId())
                    .characterClass(CharacterClass.fromByteId(event.characterClassId()))
                    .isLocalPlayer(isLocal)
                    .username(pc.playerName())
                    .build();
            if (event.positionComponent() != null) {
              hero.fetch(PositionComponent.class)
                  .ifPresent(position -> {
                    position.position(event.positionComponent().position());
                    position.viewDirection(event.positionComponent().viewDirection());
                    position.rotation(event.positionComponent().rotation());
                    position.scale(event.positionComponent().scale());
                  });
            }
            addSpawned(ctx, hero, event);
            return;
          }

          Entity newEntity = new Entity(event.entityId());
          event.entityName().ifPresent(newEntity::name);
          if (event.positionComponent() != null) {
            newEntity.add(event.positionComponent());
          }
          EntityStateSyncs.prepare(event.attributes());
          if (event.drawInfo() != null) {
            newEntity.add(DrawComponentFactory.fromDrawInfo(event.drawInfo()));
          }
          addSpawned(ctx, newEntity, event);
        });

    dispatcher.registerHandler(
        EntitySpawnBatch.class,
        (ctx, batch) -> batch.entities().forEach(event -> dispatcher.dispatch(ctx, event)));

    dispatcher.registerHandler(
        InitialWorldComplete.class,
        (ctx, event) -> {
          initialWorldCompleteReceived = true;
          tryCompleteInitialWorldHandshake();
        });

    dispatcher.registerHandler(
        InitialPresentationReady.class, (ctx, event) -> worldCurtain = false);

    dispatcher.registerHandler(
        EntityDespawnEvent.class,
        (ctx, event) -> {
          LOGGER.info(
              "Received EntityDespawnEvent event: "
                  + event.entityId()
                  + ", reason: "
                  + event.reason());
          untrackNetworkEntity(ctx, event.entityId());
          Entity entity =
              Game.levelEntities().filter(e -> e.id() == event.entityId()).findFirst().orElse(null);
          if (entity == null) {
            LOGGER.warn("Received despawn event for unknown entity with ID: " + event.entityId());
            return;
          }
          Game.remove(entity);
        });

    dispatcher.registerHandler(
        LevelChangeEvent.class,
        (ctx, event) -> {
          LOGGER.info("Received LevelChangeEvent event: {}", event.levelName());
          // The first level of a connection stays hidden until the server sent what the player
          // should see first, see InitialPresentationReady.
          if (!initialWorldClientReady) {
            worldCurtainRaisedAt = TimeUtils.millis();
            worldCurtain = true;
          }
          if (ctx != null) {
            ctx.clientState()
                .ifPresent(state -> {
                  state.clearSnapshotBaseline();
                  state.clearNetworkEntities();
                });
          }
          try {
            Game.currentLevel(LevelParser.parseLevel(event.levelData(), event.levelName()));
            Game.player().ifPresent(GameLoop::placeOnLevelStart);
          } catch (Exception e) {
            LOGGER.error("Failed to handle LevelChangeEvent: {}", e.getMessage(), e);
          }
          // Snapshots of the old level do not describe where the entities are in this one.
          Game.system(SnapshotInterpolationSystem.class, SnapshotInterpolationSystem::clear);
        });
    dispatcher.registerHandler(
        GameOverEvent.class,
        (ctx, event) -> {
          LOGGER.info("Received GameOverEvent event (reason: {})", event.reason());
          ClientNetwork.invalidateLastSessionFile();
          Game.exit(event.reason());
        });
    dispatcher.registerHandler(
        DebugTelemetrySnapshot.class,
        (ctx, event) -> {
          NetworkTelemetry.recordServerSnapshot(event);
        });
    dispatcher.registerHandler(
        DebugPong.class,
        (ctx, event) -> {
          NetworkTelemetry.recordDebugPong(event);
        });
    dispatcher.registerHandler(
        SnapshotMessage.class,
        (ctx, event) -> {
          long staleCheckNanos = 0L;
          long fullApplyNanos = 0L;
          long reconcileNanos = 0L;
          long ackNanos = 0L;
          try {
            long applyStartNanos = java.lang.System.nanoTime();
            Optional<ClientState> clientState = clientState(ctx);
            if (clientState.isPresent()) {
              ClientState state = clientState.orElseThrow();
              long staleCheckStartNanos = java.lang.System.nanoTime();
              if (event.serverTick() <= state.latestAppliedSnapshotTick()) {
                staleCheckNanos = java.lang.System.nanoTime() - staleCheckStartNanos;
                NetworkTelemetry.recordHandlerStaleSnapshot(false, event.serverTick());
                NetworkTelemetry.recordSnapshotHandlerTiming(
                    false, event.serverTick(), staleCheckNanos, 0L, 0L, 0L, 0L, true);
                LOGGER.debug("Skipped stale full snapshot at tick {}.", event.serverTick());
                return;
              }
              staleCheckNanos = java.lang.System.nanoTime() - staleCheckStartNanos;
            }
            long fullApplyStartNanos = java.lang.System.nanoTime();
            Game.network().snapshotTranslator().applySnapshot(event, dispatcher);
            fullApplyNanos = java.lang.System.nanoTime() - fullApplyStartNanos;
            if (clientState.isPresent()) {
              ClientState state = clientState.orElseThrow();
              long reconcileStartNanos = java.lang.System.nanoTime();
              drawFrom(event, state);
              state.rememberAppliedSnapshot(event);
              reconcileNetworkEntities(state, event);
              long reconcileEndNanos = java.lang.System.nanoTime();
              long ackStartNanos = java.lang.System.nanoTime();
              Game.network().acknowledgeSnapshot(event.serverTick(), true);
              reconcileNanos = reconcileEndNanos - reconcileStartNanos;
              ackNanos = java.lang.System.nanoTime() - ackStartNanos;
            }
            NetworkTelemetry.recordSnapshotApplied(
                false,
                event.serverTick(),
                event.entities().size(),
                0,
                java.lang.System.nanoTime() - applyStartNanos);
            NetworkTelemetry.recordSnapshotHandlerTiming(
                false,
                event.serverTick(),
                staleCheckNanos,
                fullApplyNanos,
                0L,
                reconcileNanos,
                ackNanos,
                false);
          } catch (Exception e) {
            LOGGER.warn("Error while applying snapshot message: {}", e.getMessage(), e);
          }
        });
    dispatcher.registerHandler(
        DeltaSnapshotMessage.class,
        (ctx, event) -> {
          long staleCheckNanos = 0L;
          long deltaMaterializeNanos = 0L;
          long fullApplyNanos = 0L;
          long reconcileNanos = 0L;
          long ackNanos = 0L;
          try {
            long applyStartNanos = java.lang.System.nanoTime();
            Optional<ClientState> clientState = clientState(ctx);
            if (clientState.isEmpty()) {
              LOGGER.debug("Ignoring delta snapshot without client state.");
              return;
            }
            ClientState state = clientState.orElseThrow();
            long staleCheckStartNanos = java.lang.System.nanoTime();
            if (event.serverTick() <= state.latestAppliedSnapshotTick()) {
              staleCheckNanos = java.lang.System.nanoTime() - staleCheckStartNanos;
              NetworkTelemetry.recordHandlerStaleSnapshot(true, event.serverTick());
              NetworkTelemetry.recordSnapshotHandlerTiming(
                  true, event.serverTick(), staleCheckNanos, 0L, 0L, 0L, 0L, true);
              LOGGER.debug("Ignoring stale delta snapshot at tick {}.", event.serverTick());
              return;
            }

            Optional<SnapshotMessage> baseline = state.appliedSnapshot(event.baseTick());
            if (baseline.isEmpty()) {
              staleCheckNanos = java.lang.System.nanoTime() - staleCheckStartNanos;
              NetworkTelemetry.recordMissingLocalDeltaBaseline(
                  event.baseTick(), event.serverTick());
              Game.network().requestSnapshotResync(event.baseTick(), event.serverTick());
              NetworkTelemetry.recordSnapshotHandlerTiming(
                  true, event.serverTick(), staleCheckNanos, 0L, 0L, 0L, 0L, true);
              LOGGER.debug(
                  "Ignoring delta snapshot for base tick {}; no matching local baseline.",
                  event.baseTick());
              return;
            }
            staleCheckNanos = java.lang.System.nanoTime() - staleCheckStartNanos;

            long materializeStartNanos = java.lang.System.nanoTime();
            SnapshotMessage materializedSnapshot =
                SnapshotDeltaCompressor.materializeSnapshot(baseline.orElseThrow(), event);
            SnapshotMessage changedSnapshot =
                changedSnapshotForDelta(event, materializedSnapshot, state.latestAppliedSnapshot());
            deltaMaterializeNanos = java.lang.System.nanoTime() - materializeStartNanos;
            long removalReconcileStartNanos = java.lang.System.nanoTime();
            event
                .removedEntityIds()
                .forEach(entityId -> {
                  Game.findEntityById(entityId).ifPresent(Game::remove);
                  state.untrackNetworkEntity(entityId);
                });
            reconcileNanos += java.lang.System.nanoTime() - removalReconcileStartNanos;
            long fullApplyStartNanos = java.lang.System.nanoTime();
            Game.network().snapshotTranslator().applySnapshot(changedSnapshot, dispatcher);
            fullApplyNanos = java.lang.System.nanoTime() - fullApplyStartNanos;
            long reconcileStartNanos = java.lang.System.nanoTime();
            drawFrom(materializedSnapshot, state);
            // A delta names the entities that left. It can arrive after the spawn of an entity
            // newer than its tick, so the entities it does not hold stay.
            state.rememberAppliedSnapshot(materializedSnapshot, List.of(event.baseTick()));
            reconcileNanos += java.lang.System.nanoTime() - reconcileStartNanos;
            long ackStartNanos = java.lang.System.nanoTime();
            Game.network().acknowledgeSnapshot(event.serverTick());
            ackNanos = java.lang.System.nanoTime() - ackStartNanos;
            NetworkTelemetry.recordSnapshotApplied(
                true,
                event.serverTick(),
                changedSnapshot.entities().size(),
                event.removedEntityIds().size(),
                java.lang.System.nanoTime() - applyStartNanos);
            NetworkTelemetry.recordSnapshotHandlerTiming(
                true,
                event.serverTick(),
                staleCheckNanos,
                fullApplyNanos,
                deltaMaterializeNanos,
                reconcileNanos,
                ackNanos,
                false);
          } catch (Exception e) {
            LOGGER.warn("Error while applying delta snapshot message: {}", e.getMessage(), e);
          }
        });

    dispatcher.registerHandler(
        PrefabChangeMessage.class,
        (ctx, msg) -> {
          try {
            PrefabRuntime.apply(msg);
          } catch (RuntimeException e) {
            LOGGER.error(
                "Failed to apply {} of prefab '{}': {}",
                msg.action(),
                msg.name(),
                e.getMessage(),
                e);
          }
        });

    dispatcher.registerHandler(
        ShaderTargetStateMessage.class,
        (ctx, msg) ->
            Game.system(ShaderSyncSystem.class, shaderSync -> shaderSync.applyTargetState(msg)));

    dispatcher.registerHandler(
        QuestLogStateMessage.class, (ctx, msg) -> QuestLogUtil.applyClientState(msg));

    dispatcher.registerHandler(
        SoundPlayMessage.class,
        (ctx, msg) -> {
          LOGGER.debug(
              "Received SoundPlayMessage: {} (instance={})",
              msg.soundSpec().soundName(),
              msg.soundSpec().instanceId());

          Optional<Entity> entity = Game.findEntityById(msg.entityId());
          if (entity.isEmpty() && msg.soundSpec().maxDistance() > 0f) {
            LOGGER.warn(
                "Entity {} not found for positional sound {}",
                msg.entityId(),
                msg.soundSpec().soundName());
            return;
          }

          Entity targetEntity = entity.orElseGet(() -> Game.audio().ensureSoundHub());
          SoundComponent sc =
              targetEntity
                  .fetch(SoundComponent.class)
                  .orElseGet(() -> {
                    SoundComponent newSc = new SoundComponent();
                    targetEntity.add(newSc);
                    return newSc;
                  });
          sc.add(msg.soundSpec());
        });

    dispatcher.registerHandler(
        SoundStopMessage.class,
        (ctx, msg) -> {
          LOGGER.debug("Received SoundStopMessage: {}", msg.soundInstanceId());
          Game.audio().stopInstance(msg.soundInstanceId());
        });

    dispatcher.registerHandler(
        DialogShowMessage.class,
        (ctx, msg) -> {
          LOGGER.debug("Received DialogShowMessage for dialog: {}", msg.context().dialogId());

          // Synchronization describes an open dialog, not a request to restart its presentation.
          if (Game.levelEntities()
              .flatMap(entity -> entity.fetch(UIComponent.class).stream())
              .anyMatch(ui -> msg.context().dialogId().equals(ui.dialogContext().dialogId()))) {
            return;
          }
          DialogFactory.show(msg.context(), false, msg.canBeClosed());
        });

    dispatcher.registerHandler(
        DialogCloseMessage.class,
        (ctx, msg) -> {
          LOGGER.debug("Received DialogCloseMessage for dialog: {}", msg.dialogId());
          // Find and remove the UiComponent with the given dialogId
          Game.levelEntities()
              .filter(e ->
                  e.fetch(UIComponent.class)
                      .map(comp ->
                          comp.dialogContext() != null
                              && msg.dialogId().equals(comp.dialogContext().dialogId()))
                      .orElse(false))
              .findFirst()
              .flatMap(e -> e.fetch(UIComponent.class))
              .ifPresent(component -> UIUtils.closeDialog(component, true));
        });

    dispatcher.registerHandler(
        DialogFeedbackMessage.class,
        (ctx, msg) -> {
          LOGGER.debug("Received dialog feedback for dialog: {}", msg.dialogId());
          DialogFeedbackRouter.deliver(msg);
        });

    dispatcher.registerHandler(
        DialogStateMessage.class, (ctx, msg) -> DialogStateReceiver.deliver(msg));
  }

  /**
   * Returns whether the world is hidden while a client joins, see {@link InitialPresentationReady}.
   * Dialogs on the stage stay visible. A server that never sends the message only delays the world
   * by {@link #WORLD_CURTAIN_TIMEOUT_MS}.
   *
   * @return true while the world has to stay hidden
   */
  private boolean worldCurtainUp() {
    if (worldCurtain && TimeUtils.millis() - worldCurtainRaisedAt > WORLD_CURTAIN_TIMEOUT_MS) {
      worldCurtain = false;
    }
    return worldCurtain;
  }

  private void resetInitialWorldHandshake() {
    initialWorldCompleteReceived = false;
    initialWorldReadySent = false;
    initialWorldClientReady = false;
  }

  private String multiplayerDisconnectReason(String reason) {
    if (reason == null || reason.isBlank()) {
      return trans.text(T_DISCONNECTED_FROM_SERVER);
    }
    return trans.text(T_DISCONNECTED_FROM_SERVER_REASON, reason);
  }

  private void tryCompleteInitialWorldHandshake() {
    if (!Game.isMultiplayerClient()
        || initialWorldClientReady
        || !initialWorldCompleteReceived
        || Game.player().isEmpty()) {
      return;
    }

    if (initialWorldReadySent) {
      return;
    }
    initialWorldReadySent = true;
    Game.network()
        .send(
            (short) 0,
            new InitialWorldReady(
                TrackingRuntime.clientRoomPlayedBefore(), TrackingRuntime.localTrackingConsent()),
            true)
        .whenComplete((success, error) -> {
          if (error == null && Boolean.TRUE.equals(success)) {
            TrackingRuntime.markClientRoomPlayed();
            initialWorldClientReady = true;
            Game.network().markInitialWorldReady();
            return;
          }
          initialWorldReadySent = false;
        });
  }

  /**
   * Called at the beginning of each frame, before the world ticks and the systems are executed.
   *
   * <p>This is the place to add basic per-frame logic that isn't part of any system.
   */
  private void frame() {
    fullscreenKey();
    if (displayModeTransitionFrames > 0) {
      synchronizeWindowSize();
      displayModeTransitionFrames--;
    }
  }

  /**
   * Advances the world by one tick.
   *
   * <p>In singleplayer, the input the local player sent since the last tick is applied first, as a
   * server does for its clients. Input from a frame without a tick waits for the next tick, and of
   * several ticks in one frame only the first one sees it.
   *
   * @param side the authoritative side whose systems run
   */
  private static void tick(System.AuthoritativeSide side) {
    if (Game.isSingleplayer()) {
      forEachPosition(PositionComponent::startTick);
      HeroController.drainAndApplyInputs();
    }
    PreRunConfiguration.userOnFrame().execute();
    PlayClockRuntime.tick();
    ECSManagement.executeTick(side);
  }

  // Hands the complete state of a server tick to the system that draws the client's world.
  private static void drawFrom(SnapshotMessage snapshot, ClientState state) {
    Game.system(
        SnapshotInterpolationSystem.class,
        system -> system.snapshot(snapshot, state.receivedAtNanos()));
  }

  private static void forEachPosition(Consumer<PositionComponent> action) {
    ECSManagement.entities(POSITIONED)
        .forEach(entity -> entity.fetch(PositionComponent.class).ifPresent(action));
  }

  /**
   * Selects what a delta changes on this client, with the state of the materialized snapshot.
   *
   * <p>These are the entities and doors that differ from the last applied snapshot; before the
   * first one, those the delta names. A delta describes the change from its baseline, the snapshot
   * the client acknowledged; state that returned to the baseline after the client applied a
   * snapshot in between is not named in it.
   *
   * @param delta the received delta
   * @param materializedSnapshot the full snapshot the delta leads to
   * @param lastApplied the snapshot this client applied last, if any
   * @return the changed entities and doors
   */
  static SnapshotMessage changedSnapshotForDelta(
      DeltaSnapshotMessage delta,
      SnapshotMessage materializedSnapshot,
      Optional<SnapshotMessage> lastApplied) {
    DeltaSnapshotMessage changes =
        lastApplied
            .map(applied -> SnapshotDeltaCompressor.compress(applied, materializedSnapshot))
            .orElse(delta);
    Set<Integer> changedEntityIds =
        changes.entityDeltas().stream().map(EntityDelta::entityId).collect(Collectors.toSet());
    Set<Coordinate> changedDoors =
        changes
            .levelStateDeltaOptional()
            .map(level -> level.doorStates().stream().map(DoorTileState::coordinate))
            .orElseGet(Stream::empty)
            .collect(Collectors.toSet());

    List<EntityState> changedEntities =
        materializedSnapshot.entities().stream()
            .filter(entityState -> changedEntityIds.contains(entityState.entityId()))
            .toList();
    Set<DoorTileState> changedDoorStates =
        materializedSnapshot.levelState().doorStates().stream()
            .filter(door -> changedDoors.contains(door.coordinate()))
            .collect(Collectors.toSet());
    return new SnapshotMessage(
        delta.serverTick(), changedEntities, new LevelState(changedDoorStates));
  }

  private void fullscreenKey() {
    if (GameInput.justPressed(CoreActions.FULLSCREEN)) {
      boolean modeChanged;
      if (!Gdx.graphics.isFullscreen()) {
        modeChanged = Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
      } else {
        modeChanged =
            Gdx.graphics.setWindowedMode(
                PreRunConfiguration.windowWidth(), PreRunConfiguration.windowHeight());
      }
      if (modeChanged) {
        displayModeTransitionFrames = 8;
        synchronizeWindowSize();
        Gdx.graphics.requestRendering();
      }
    }
  }

  /**
   * Set the position of the given entity to the position of the level-start.
   *
   * <p>A {@link PositionComponent} is needed.
   *
   * @param entity entity to set on the start of the level, normally this is the player.
   */
  private static void placeOnLevelStart(final Entity entity) {
    entity
        .fetch(PositionComponent.class)
        .ifPresent(pc -> {
          Game.startTile()
              .ifPresentOrElse(
                  tile -> EntityUtils.setPosition(entity, tile.position().toCenteredPoint()),
                  () -> LOGGER.warn("No start tile found for the current level"));
          pc.viewDirection(Direction.DOWN); // look down by default
        });

    // reset animations
    entity.fetch(DrawComponent.class).ifPresent(DrawComponent::resetState);
  }

  /**
   * Clear the screen. Removes all.
   *
   * <p>Needs to be called before redraw something.
   */
  private void clearScreen() {
    Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
    Gdx.gl.glClearColor(0, 0, 0, 1);
    Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
  }

  @Override
  public void resize(int width, int height) {
    super.resize(width, height);
    if (width <= 0 || height <= 0) return;
    resizeStageAndListeners(width, height);
  }

  private static void synchronizeWindowSize() {
    int width = Game.windowWidth();
    int height = Game.windowHeight();
    if (width <= 0 || height <= 0) return;
    resizeStageAndListeners(width, height);
    DrawSystem.getInstance().useCurrentWindowSizeImmediately();
  }

  private static void resizeStageAndListeners(int width, int height) {
    stage()
        .ifPresent(x -> {
          x.getViewport().setWorldSize(width, height);
          x.getViewport().update(width, height, true);
        });
    resizables.forEach(r -> r.onResize(width, height));
  }

  /**
   * Register an {@link IResizable} to be notified when the window is resized.
   *
   * @param resizable the resizable to register
   */
  public static void registerResizable(IResizable resizable) {
    resizables.add(resizable);
  }

  /**
   * Unregister an {@link IResizable} to stop being notified when the window is resized.
   *
   * @param resizable the resizable to unregister
   * @return true if the resizable was registered and removed, false otherwise
   */
  public static boolean removeResizable(IResizable resizable) {
    return resizables.remove(resizable);
  }

  /**
   * Sets the configured game window title.
   *
   * <p>If a window already exists, the title is updated immediately. Otherwise, the configured
   * title is applied when the window is initialized.
   *
   * @param newTitle the new window title
   */
  public static void windowTitle(final String newTitle) {
    windowTitle = newTitle;
    if (Gdx.graphics != null) {
      Gdx.graphics.setTitle(newTitle);
    }
  }

  /**
   * Returns the configured game window title.
   *
   * @return the configured window title
   */
  public static String windowTitle() {
    return windowTitle;
  }

  /**
   * Get the sound player used by the game.
   *
   * @return The sound player.
   */
  public static ISoundPlayer soundPlayer() {
    return soundPlayer;
  }

  /** Adds the systems that need a window; {@link SystemOrder} decides when each executes. */
  private void createSystems() {
    ECSManagement.add(new SnapshotInterpolationSystem(java.lang.System::nanoTime));
    ECSManagement.add(new CameraSystem());
    ECSManagement.add(new GameplayInputSystem());
    ECSManagement.add(new DebugDrawSystem());
    ECSManagement.add(new AttributeBarSystem());
    ECSManagement.add(new QuestLogHudSystem());
    ECSManagement.add(new PauseMenuHudSystem());
  }
}
