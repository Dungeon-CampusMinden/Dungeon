package rooms.systemRecovery.network;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.draw.shader.OutlineShader;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import rooms.systemRecovery.entities.TransportEntityFactory;
import rooms.systemRecovery.level.SystemRecoveryLevel;

/** Reconstructs conveyor value fills and the active scanner comparison on each client. */
public final class ConveyorSortVisualSync implements EntityStateSync {

  static final Attributes.Key<Integer> LEFT_PACKAGE =
      Attributes.Key.of("systemRecovery.belt.leftPackage", Integer.class);
  static final Attributes.Key<Integer> RIGHT_PACKAGE =
      Attributes.Key.of("systemRecovery.belt.rightPackage", Integer.class);
  static final Attributes.Key<Integer> SCANNER =
      Attributes.Key.of("systemRecovery.belt.scanner", Integer.class);
  // Package IDs on the belt and their weights, in the same order.
  static final Attributes.Key<List<Integer>> PACKAGE_IDS =
      Attributes.Key.ints("systemRecovery.belt.packageIds");
  static final Attributes.Key<List<Integer>> PACKAGE_WEIGHTS =
      Attributes.Key.ints("systemRecovery.belt.packageWeights");

  private int lastLeftPackage = -1;
  private int lastRightPackage = -1;
  private int lastScanner = -1;
  private Map<Integer, Integer> lastPackages;
  private final Set<Integer> lastColoredPackageIds = new HashSet<>();

  /** Writes the compared packages, the scanner and the package weights on the sort machine. */
  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (!"bubble_sort_machine".equals(entity.name())) return;
    int[] belt = SystemRecoveryLevel.currentBeltSortEntityIds();
    Map<Integer, Integer> packages = SystemRecoveryLevel.currentBeltPackages();
    state
        .put(LEFT_PACKAGE, belt[0])
        .put(RIGHT_PACKAGE, belt[1])
        .put(SCANNER, belt[2])
        .put(PACKAGE_IDS, List.copyOf(packages.keySet()))
        .put(PACKAGE_WEIGHTS, List.copyOf(packages.values()));
  }

  /** Applies the server-selected package pair, scanner and package colors. */
  @Override
  public void apply(Entity entity, Attributes state) {
    Integer leftPackageId = state.find(LEFT_PACKAGE).orElse(null);
    if (leftPackageId == null) return;
    int rightPackageId = state.require(RIGHT_PACKAGE);
    int scannerId = state.require(SCANNER);
    List<Integer> ids = state.require(PACKAGE_IDS);
    List<Integer> weights = state.require(PACKAGE_WEIGHTS);
    Map<Integer, Integer> packages = new LinkedHashMap<>();
    for (int index = 0; index < Math.min(ids.size(), weights.size()); index++) {
      packages.put(ids.get(index), weights.get(index));
    }
    if (leftPackageId == lastLeftPackage
        && rightPackageId == lastRightPackage
        && scannerId == lastScanner
        && packages.equals(lastPackages)) {
      return;
    }

    lastColoredPackageIds.forEach(ConveyorSortVisualSync::resetTint);
    lastColoredPackageIds.clear();
    clear();
    packages.forEach(this::addPackageColor);
    lastColoredPackageIds.addAll(packages.keySet());

    if (leftPackageId >= 0 && rightPackageId >= 0) {
      addHighlight(leftPackageId, "beltSortLeft", Color.YELLOW);
      addHighlight(rightPackageId, "beltSortRight", Color.CYAN);
      addHighlight(scannerId, "beltSortScanner", Color.WHITE);
    }
    lastLeftPackage = leftPackageId;
    lastRightPackage = rightPackageId;
    lastScanner = scannerId;
    // A state that names entities the client does not have yet is not remembered, so the machine's
    // next state applies again: on its next change or the next full snapshot.
    boolean resolved =
        Stream.concat(
                packages.keySet().stream(), Stream.of(leftPackageId, rightPackageId, scannerId))
            .filter(id -> id >= 0)
            .allMatch(id -> Game.findEntityById(id).isPresent());
    lastPackages = resolved ? packages : null;
  }

  private void clear() {
    Game.levelEntities()
        .forEach(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw -> {
                  draw.shaders().remove("beltSortLeft");
                  draw.shaders().remove("beltSortRight");
                  draw.shaders().remove("beltSortScanner");
                  draw.shaders().remove("beltPackageColor");
                  draw.shaders().remove("beltPackageFill");
                }));
  }

  private void addPackageColor(int entityId, int value) {
    Game.findEntityById(entityId)
        .ifPresent(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw -> {
                  draw.tintColor(0xFFFFFFFF);
                  draw.shaders()
                      .add("beltPackageFill", TransportEntityFactory.packageFillShader(value));
                }));
  }

  private static void addHighlight(int entityId, String shaderName, Color color) {
    if (entityId < 0) return;
    Game.findEntityById(entityId)
        .ifPresent(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw -> draw.shaders().add(shaderName, new OutlineShader(1, color))));
  }

  private static void resetTint(int entityId) {
    if (entityId < 0) return;
    Game.findEntityById(entityId)
        .flatMap(entity -> entity.fetch(DrawComponent.class))
        .ifPresent(draw -> draw.tintColor(0xFFFFFFFF));
  }
}
