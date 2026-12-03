package engine.network;

import engine.Game;
import engine.game.PreRunConfiguration;
import engine.network.handler.NettyNetworkHandler;
import engine.network.server.ClientState;
import engine.network.server.ServerRuntime;
import engine.network.server.ServerTransport;
import engine.network.server.Session;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Utility methods for network operations, particularly for translating between entity IDs and
 * client IDs.
 *
 * @see engine.network.server.ClientState
 * @see engine.network.server.Session
 */
public final class NetworkUtils {

  private NetworkUtils() {}

  /**
   * Translates entity IDs to the client IDs that control those entities.
   *
   * <p>Uses {@link ClientState#playerEntity()} to find which clients control the specified
   * entities.
   *
   * @param entityIds array of entity IDs to translate
   * @return set of client IDs controlling those entities (or the single client ID in
   *     single-player/client mode)
   */
  public static Set<Short> entityIdsToClientIds(int[] entityIds) {
    if (!Game.network().isServer() || !PreRunConfiguration.multiplayerEnabled()) {
      return Game.network().session().map(session -> Set.of(session.clientId())).orElseGet(Set::of);
    }

    Set<Short> clientIds = new HashSet<>();
    Map<Short, Session> sessions = getServerSessions();
    for (int entityId : entityIds) {
      sessions
          .values()
          .forEach(session ->
              session
                  .clientState()
                  .flatMap(ClientState::playerEntity)
                  .ifPresent(entity -> {
                    if (entity.id() == entityId) {
                      clientIds.add(session.clientId());
                    }
                  }));
    }
    return clientIds;
  }

  /**
   * Returns all currently connected client IDs.
   *
   * @return set of all connected client IDs (may be empty)
   * @throws IllegalStateException if called when not in server mode
   */
  public static Set<Short> getAllConnectedClientIds() {
    if (!Game.network().isServer()) {
      throw new IllegalStateException(
          "getAllConnectedClientIds() can only be called in server mode");
    }

    return getServerSessions().keySet();
  }

  /**
   * Returns connected clients that have finished applying the initial world.
   *
   * @return client IDs eligible to receive live world presentation
   */
  public static Set<Short> readyClientIds() {
    return readyClients().stream().map(ClientState::clientId).collect(Collectors.toSet());
  }

  /**
   * Returns the states of connected clients that have finished applying the initial world.
   *
   * @return client states eligible to receive live world presentation
   */
  public static List<ClientState> readyClients() {
    return getServerSessions().values().stream()
        .filter(session -> !session.isClosed())
        .flatMap(session -> session.clientState().stream())
        .filter(ClientState::initialWorldReady)
        .toList();
  }

  /**
   * Returns the state of a client on the server.
   *
   * @param clientId the client
   * @return its state, or empty if the client is unknown
   */
  public static Optional<ClientState> clientState(short clientId) {
    return Optional.ofNullable(getServerSessions().get(clientId)).flatMap(Session::clientState);
  }

  /**
   * Gets all server sessions by accessing ServerRuntime through NettyNetworkHandler.
   *
   * @return map of client IDs to sessions or an empty map if server not initialized
   * @throws IllegalStateException if the network handler is not a {@link NettyNetworkHandler}
   */
  private static Map<Short, Session> getServerSessions() {
    if (!(Game.network() instanceof NettyNetworkHandler handler)) {
      throw new IllegalStateException("Network handler is not NettyNetworkHandler");
    }
    return handler
        .serverRuntime()
        .flatMap(ServerRuntime::transport)
        .map(ServerTransport::clientIdToSessionMap)
        .orElse(Map.of());
  }

  /**
   * Checks if the current instance is a network client that should use network callbacks.
   *
   * @return true if we're a client connected to a server
   */
  public static boolean isNetworkClient() {
    return !Game.network().isServer() && Game.network().isConnected();
  }
}
