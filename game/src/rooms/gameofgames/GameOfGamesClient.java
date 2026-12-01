package rooms.gameofgames;

import engine.Entity;
import engine.Game;
import engine.components.PlayerComponent;
import engine.components.PositionComponent;
import engine.game.PreRunConfiguration;
import engine.network.ConnectionListener;
import engine.network.codec.LegacyMetadata;
import engine.network.codec.ShaderComponentCodec;
import engine.network.messages.s2c.EntitySpawnEvent;
import engine.utils.components.draw.DrawComponentFactory;
import feature.components.Debugger;
import feature.entities.CharacterClass;
import feature.entities.HeroBuilder;
import feature.interaction.keypad.KeypadSync;
import feature.puzzle.PuzzleNetworkSync;
import feature.systems.AttributeBarSystem;
import feature.systems.DebugDrawSystem;
import feature.systems.LevelEditorSystem;
import feature.systems.PositionSync;
import feature.timer.WorldTimerSync;
import java.util.Objects;
import rooms.gameofgames.network.GameOfGamesSnapshotTranslator;

/** Client-side setup for Game of Games. */
public final class GameOfGamesClient {

  private GameOfGamesClient() {}

  /** Registers client-side handlers and systems for Game of Games. */
  public static void clientSetup() {
    registerEntitySpawnHandler();
    Game.remove(AttributeBarSystem.class);

    if (GameOfGames.DEBUG_MODE) {
      Game.add(new Debugger());
      Game.add(new DebugDrawSystem());
      Game.add(new LevelEditorSystem());
    }

    Game.network()
        .addConnectionListener(
            new ConnectionListener() {
              @Override
              public void onConnected() {
                Game.windowTitle("Game of Games Client - " + PreRunConfiguration.username());
              }

              @Override
              public void onDisconnected(String reason) {}
            });
  }

  private static void registerEntitySpawnHandler() {
    Game.network()
        .messageDispatcher()
        .registerHandler(
            EntitySpawnEvent.class,
            (ctx, event) -> {
              if (Game.levelEntities().anyMatch(e -> e.id() == event.entityId())) {
                return;
              }

              if (event.playerComponent() != null) {
                if (spawnPlayer(event) && ctx != null) {
                  ctx.clientState().ifPresent(state -> state.trackNetworkEntity(event.entityId()));
                }
                return;
              }

              Entity newEntity = new Entity(event.entityId());
              if (event.positionComponent() != null) {
                newEntity.add(event.positionComponent());
              }
              PuzzleNetworkSync.ensureTextures(LegacyMetadata.metadata(event));
              KeypadSync.apply(newEntity, LegacyMetadata.metadata(event));
              WorldTimerSync.apply(newEntity, LegacyMetadata.metadata(event));
              if (event.drawInfo() != null) {
                newEntity.add(DrawComponentFactory.fromDrawInfo(event.drawInfo()));
              }
              if (event.shaderComponent() != null) {
                newEntity.add(ShaderComponentCodec.fromState(event.shaderComponent()));
              }
              GameOfGamesSnapshotTranslator.applyInteractableMetadata(
                  newEntity, LegacyMetadata.metadata(event));
              GameOfGamesSnapshotTranslator.applyCollideMetadata(
                  newEntity, LegacyMetadata.metadata(event));
              Game.add(newEntity);
              if (ctx != null) {
                ctx.clientState().ifPresent(state -> state.trackNetworkEntity(event.entityId()));
              }
            });
  }

  private static boolean spawnPlayer(EntitySpawnEvent event) {
    PlayerComponent playerComponent = event.playerComponent();
    if (playerComponent == null) {
      return false;
    }

    boolean alreadyGotAHero = Game.player().isPresent();
    boolean isLocal = Objects.equals(playerComponent.playerName(), PreRunConfiguration.username());
    if (alreadyGotAHero && isLocal) {
      return false;
    }

    Entity hero =
        HeroBuilder.builder()
            .id(event.entityId())
            .characterClass(CharacterClass.fromByteId(event.characterClassId()))
            .isLocalPlayer(isLocal)
            .username(playerComponent.playerName())
            .build();
    applySpawnPosition(hero, event.positionComponent());
    if (event.shaderComponent() != null) {
      hero.add(ShaderComponentCodec.fromState(event.shaderComponent()));
    }
    GameOfGamesSnapshotTranslator.applyCollideMetadata(hero, LegacyMetadata.metadata(event));
    Game.add(hero);
    return true;
  }

  private static void applySpawnPosition(Entity entity, PositionComponent positionComponent) {
    if (positionComponent == null) {
      return;
    }

    entity
        .fetch(PositionComponent.class)
        .ifPresent(existingPosition -> {
          existingPosition.position(positionComponent.position());
          existingPosition.viewDirection(positionComponent.viewDirection());
          existingPosition.rotation(positionComponent.rotation());
          existingPosition.scale(positionComponent.scale());
          PositionSync.syncPosition(entity);
        });
  }
}
