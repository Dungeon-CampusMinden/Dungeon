package engine.network.handler;

import engine.game.PreRunConfiguration;
import engine.network.ConnectionListener;
import engine.network.MessageDispatcher;
import engine.network.NetworkException;
import engine.network.SnapshotTranslator;
import engine.network.client.ClientNetwork;
import engine.network.messages.NetworkMessage;
import engine.network.messages.c2s.InputMessage;
import engine.network.server.ServerRuntime;
import engine.network.server.Session;
import engine.utils.logging.DungeonLogger;
import feature.entities.CharacterClass;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Unified network handler implementing dual-mode (server/client) networking capabilities via
 * Netty-based communication.
 *
 * <p>Operates in either server or client mode, determined at initialization. Server mode manages
 * multiple client connections through {@link ServerRuntime}; client mode manages a single
 * connection to a remote server through {@link ClientNetwork}. A common interface abstracts
 * mode-specific behavior, with unsupported operations throwing {@link
 * UnsupportedOperationException}.
 *
 * <p>Responsibilities:
 *
 * <ul>
 *   <li>Lifecycle management: initialization, start, shutdown
 *   <li>Message routing: send, broadcast, input dispatch
 *   <li>Connection state: connectivity checks, client ID assignment
 *   <li>Message processing: dispatch coordination and snapshot translation
 *   <li>Event handling: connection listeners and raw message consumers
 * </ul>
 *
 * @see INetworkHandler
 * @see ClientNetwork
 * @see ServerRuntime
 */
public class NettyNetworkHandler implements INetworkHandler {
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(NettyNetworkHandler.class);

  private boolean serverMode;
  private int port;

  private final ClientNetwork client = new ClientNetwork();
  private ServerRuntime server;
  private SnapshotTranslator translator;

  @Override
  public void initialize(
      boolean isServer,
      String serverAddress,
      int port,
      String username,
      Optional<CharacterClass> characterClass)
      throws NetworkException {
    Objects.requireNonNull(characterClass, "characterClass");
    this.serverMode = isServer;
    this.port = port;
    if (!serverMode) {
      client.initialize(serverAddress, port, username, characterClass);
    }
  }

  @Override
  public CompletableFuture<Boolean> send(short clientId, NetworkMessage message, boolean reliable) {
    if (serverMode) {
      return server.sendMessage(clientId, message, reliable);
    } else {
      return client.send(message, reliable);
    }
  }

  @Override
  public CompletableFuture<Boolean> broadcast(NetworkMessage message, boolean reliable) {
    Objects.requireNonNull(message, "message");
    if (serverMode) {
      // Before the server runs there is no client to reach, e.g. for entities added during setup.
      if (server == null) return CompletableFuture.completedFuture(false);
      return server.broadcastMessage(message, reliable);
    } else {
      throw new UnsupportedOperationException("Broadcast is not supported in client mode.");
    }
  }

  @Override
  public void start() {
    if (serverMode) {
      server = new ServerRuntime(port, PreRunConfiguration.networkServerMaximumPlayers());
      server.start();
    } else {
      client.start();
    }
  }

  @Override
  public void shutdown(String reason) {
    if (serverMode) {
      if (server != null) server.stop();
    } else {
      client.shutdown(reason);
    }
  }

  @Override
  public boolean isConnected() {
    return serverMode || client.isConnected();
  }

  @Override
  public boolean isServer() {
    return serverMode;
  }

  @Override
  public int assignedClientId() {
    return serverMode ? 0 : clientIdSafe();
  }

  private int clientIdSafe() {
    try {
      return client.clientId();
    } catch (Exception e) {
      LOGGER.debug("clientId not available yet", e);
      return 0;
    }
  }

  @Override
  public MessageDispatcher messageDispatcher() {
    return client.dispatcher();
  }

  @Override
  public SnapshotTranslator snapshotTranslator() {
    if (translator == null) {
      throw new IllegalStateException("SnapshotTranslator has not been set.");
    }
    return translator;
  }

  @Override
  public void snapshotTranslator(SnapshotTranslator translator) {
    if (translator == null) {
      throw new IllegalArgumentException("translator cannot be null");
    }
    this.translator = translator;
  }

  @Override
  public void sendInput(InputMessage input) {
    if (serverMode) return;
    client.sendUnreliableInput(input);
  }

  @Override
  public void acknowledgeSnapshot(int serverTick) {
    acknowledgeSnapshot(serverTick, false);
  }

  @Override
  public void acknowledgeSnapshot(int serverTick, boolean immediateReliable) {
    if (serverMode) return;
    client.acknowledgeSnapshot(serverTick, immediateReliable);
  }

  @Override
  public void requestSnapshotResync(int missingBaseTick, int deltaTick) {
    if (serverMode) return;
    client.requestSnapshotResync(missingBaseTick, deltaTick);
  }

  @Override
  public void markInitialWorldReady() {
    if (!serverMode) client.markInitialWorldReady();
  }

  @Override
  public void completeServerBootstrap() {
    if (serverMode && server != null) server.completeBootstrap();
  }

  @Override
  public void addConnectionListener(ConnectionListener listener) {
    if (!serverMode) client.addConnectionListener(listener);
  }

  @Override
  public void removeConnectionListener(ConnectionListener listener) {
    if (!serverMode) client.removeConnectionListener(listener);
  }

  @Override
  public Optional<Session> session() {
    if (serverMode) return Optional.empty();
    return client.session();
  }

  @Override
  public void pollAndDispatch() {
    if (!serverMode) client.pollAndDispatch();
    else server.pollAndDispatch();
  }

  /**
   * Returns the ServerRuntime instance (server mode only).
   *
   * @return an {@link Optional} containing the {@link ServerRuntime} if in server mode, otherwise
   *     an empty {@link Optional}
   */
  public Optional<ServerRuntime> serverRuntime() {
    return serverMode ? Optional.ofNullable(server) : Optional.empty();
  }
}
