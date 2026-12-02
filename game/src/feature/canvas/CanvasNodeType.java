package feature.canvas;

import engine.utils.logging.DungeonLogger;
import feature.canvas.nodes.ActionNode;
import feature.canvas.nodes.ImageNode;
import feature.canvas.nodes.LabelNode;
import feature.canvas.nodes.SocketNode;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Registry that maps a stable node type id to a factory able to rebuild a {@link CanvasNode} from a
 * {@link NodeState}.
 *
 * <p>Every node type that should survive being sent over the network or being stored as a local
 * change must be registered here exactly once, ideally from a static initializer of the node class
 * itself or from the feature that introduces it:
 *
 * <pre>{@code
 * CanvasNodeType.register("myPuzzle.slot", SlotNode::new);
 * }</pre>
 *
 * <p>Unknown type ids are not fatal: {@link #create(NodeState)} falls back to a plain {@link
 * CanvasNode} that renders as a bordered box with the node id and logs a warning, so a client that
 * receives node types from a newer server degrades gracefully instead of crashing.
 */
public final class CanvasNodeType {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasNodeType.class);

  private static final Map<String, Function<NodeState, CanvasNode>> FACTORIES =
      new ConcurrentHashMap<>();
  private static final Map<String, Predicate<NodeState>> CHECKS = new ConcurrentHashMap<>();

  // What a node state from a client holds at most.
  private static final int MAX_NAME_LENGTH = 128;
  // A socket node with all its 64 sockets writes three props and two per socket.
  private static final int MAX_PROPS = 160;
  private static final int MAX_PROP_LENGTH = 8192;
  private static final float MAX_COORDINATE = 100_000f;

  static {
    register(CanvasNode.TYPE_ID, state -> new CanvasNode(state.id()));
    LabelNode.registerType();
    ActionNode.registerType();
    ImageNode.registerType();
    SocketNode.registerType();
  }

  private CanvasNodeType() {}

  /**
   * Registers a node type.
   *
   * <p>Re-registering the same type id with the same factory instance is a no-op; registering a
   * different factory for an already known type id is an error, because it would make snapshots
   * ambiguous.
   *
   * @param typeId the stable type identifier; must not be null or blank
   * @param factory creates a node from a state; must not be null
   * @throws IllegalStateException if a different factory is already registered for the type id
   */
  public static void register(String typeId, Function<NodeState, CanvasNode> factory) {
    Objects.requireNonNull(typeId, "typeId");
    Objects.requireNonNull(factory, "factory");
    if (typeId.isBlank()) {
      throw new IllegalArgumentException("typeId must not be blank");
    }
    Function<NodeState, CanvasNode> existing = FACTORIES.putIfAbsent(typeId, factory);
    if (existing != null && existing != factory) {
      throw new IllegalStateException("Duplicate CanvasNodeType registration for '" + typeId + "'");
    }
  }

  /**
   * Registers a node type whose states a client may send only within further rules, see {@link
   * #valid(NodeState)}.
   *
   * @param typeId the stable type identifier; must not be null or blank
   * @param factory creates a node from a state; must not be null
   * @param check whether a node of the type can take a state a client sent, beyond the rules for
   *     every node
   * @throws IllegalStateException if a different factory is already registered for the type id
   */
  public static void register(
      String typeId, Function<NodeState, CanvasNode> factory, Predicate<NodeState> check) {
    register(typeId, factory);
    CHECKS.put(typeId, Objects.requireNonNull(check, "check"));
  }

  /**
   * Checks a node state a client sent for a shared canvas. The server keeps only states that every
   * player's canvas can take: names and props of bounded length, finite coordinates within the
   * canvas range, and what the rules of the node type demand.
   *
   * @param state the state from the client
   * @return true if the state may go to the other players
   */
  public static boolean valid(NodeState state) {
    if (!name(state.id())) return false;
    // A removed node is its id, nothing more: no node reads the rest.
    if (state.deleted()) return state.props().isEmpty();
    if (!name(state.typeId())) return false;
    if (!coordinate(state.x()) || !coordinate(state.y())) return false;
    if (!size(state.width()) || !size(state.height())) return false;
    if (state.props().size() > MAX_PROPS) return false;
    for (Map.Entry<String, String> prop : state.props().entrySet()) {
      if (!name(prop.getKey())) return false;
      if (prop.getValue().length() > MAX_PROP_LENGTH) return false;
    }
    return CHECKS.getOrDefault(state.typeId(), any -> true).test(state);
  }

  // Whether a node id or a prop name is one a canvas can have; the server also checks held ids.
  static boolean name(String value) {
    return !value.isBlank() && value.length() <= MAX_NAME_LENGTH;
  }

  // Whether a value is a coordinate a canvas can have; the server also checks cursors.
  static boolean coordinate(float value) {
    return Float.isFinite(value) && Math.abs(value) <= MAX_COORDINATE;
  }

  private static boolean size(float value) {
    return coordinate(value) && value >= 0;
  }

  /**
   * Checks whether a type id is known.
   *
   * @param typeId the type identifier to look up
   * @return true if a factory is registered for the type id
   */
  public static boolean isRegistered(String typeId) {
    return typeId != null && FACTORIES.containsKey(typeId);
  }

  /**
   * Looks up the factory for a type id.
   *
   * @param typeId the type identifier to look up
   * @return the factory, if one is registered
   */
  public static Optional<Function<NodeState, CanvasNode>> factory(String typeId) {
    return typeId == null ? Optional.empty() : Optional.ofNullable(FACTORIES.get(typeId));
  }

  /**
   * Rebuilds a node from its state.
   *
   * <p>The returned node always has the common state of {@code state} applied, even when the type
   * id is unknown and the generic fallback node is used.
   *
   * @param state the state to materialize; must not be null
   * @return the created node
   */
  public static CanvasNode create(NodeState state) {
    return create(state, Map.of());
  }

  /**
   * Rebuilds a node from its state using callback-bearing prototypes from the complete canvas
   * definition when a container node restores nested children.
   *
   * @param state the state to materialize; must not be null
   * @param prototypesById callback-bearing prototypes indexed by node id; must not be null
   * @return the created node
   */
  public static CanvasNode create(NodeState state, Map<String, CanvasNode> prototypesById) {
    Objects.requireNonNull(state, "state");
    Objects.requireNonNull(prototypesById, "prototypesById");
    Function<NodeState, CanvasNode> factory = FACTORIES.get(state.typeId());
    if (factory == null) {
      LOGGER.warn(
          "Unknown canvas node type '{}' for node '{}', falling back to a generic node",
          state.typeId(),
          state.id());
      return new FallbackNode(state);
    }
    CanvasNode node = factory.apply(state);
    node.applyState(state, prototypesById);
    return node;
  }

  /**
   * Generic node used when a {@link NodeState} references an unregistered type id.
   *
   * <p>It keeps the original type id and all props so that re-serializing the node does not lose
   * information the client could not interpret.
   */
  private static final class FallbackNode extends CanvasNode {
    private final String originalTypeId;
    private final Map<String, String> originalProps;

    private FallbackNode(NodeState state) {
      super(state.id());
      this.originalTypeId = state.typeId();
      this.originalProps = state.props();
      applyState(state);
    }

    @Override
    public String typeId() {
      return originalTypeId;
    }

    @Override
    protected void writeProps(NodeState.Props props) {
      originalProps.forEach(props::put);
    }
  }
}
