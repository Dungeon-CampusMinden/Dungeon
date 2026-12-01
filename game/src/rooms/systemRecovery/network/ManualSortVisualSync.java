package rooms.systemRecovery.network;

import com.badlogic.gdx.graphics.Color;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.draw.shader.EnergyFillShader;
import engine.utils.components.draw.shader.OutlineShader;
import java.util.List;
import java.util.stream.Stream;
import rooms.systemRecovery.entities.EnergyEntityFactory;
import rooms.systemRecovery.level.SystemRecoveryLevel;

/** Reconstructs the current manual-sort comparison visuals from the server state. */
public final class ManualSortVisualSync implements EntityStateSync {

  private static final Attributes.Key<Integer> LEFT =
      Attributes.Key.of("systemRecovery.sort.leftEntity", Integer.class);
  private static final Attributes.Key<Integer> RIGHT =
      Attributes.Key.of("systemRecovery.sort.rightEntity", Integer.class);

  private int lastLeftEntity = Integer.MIN_VALUE;
  private int lastRightEntity = Integer.MIN_VALUE;
  private int lastDisplayEntity = Integer.MIN_VALUE;
  private boolean initialized;

  /** Writes the compared pair on the sort display. */
  @Override
  public void write(Entity entity, Attributes.Builder state) {
    if (!"sort_compare_display".equals(entity.name())) return;
    int[] comparison = SystemRecoveryLevel.currentSortComparisonEntityIds();
    state.put(LEFT, comparison[0]).put(RIGHT, comparison[1]);
  }

  /** Applies one authoritative comparison pair to the local sort entities. */
  @Override
  public void apply(Entity display, Attributes state) {
    Integer leftEntityId = state.find(LEFT).orElse(null);
    Integer rightEntityId = state.find(RIGHT).orElse(null);
    if (leftEntityId == null || rightEntityId == null) return;
    if (initialized
        && display.id() == lastDisplayEntity
        && leftEntityId == lastLeftEntity
        && rightEntityId == lastRightEntity) {
      return;
    }

    clear();
    List<Entity> crystals =
        Game.levelEntities()
            .filter(entity -> entity.name() != null && entity.name().startsWith("sort_data_"))
            .toList();
    crystals.forEach(this::addSortFill);
    addComparisonHighlight(leftEntityId);
    addComparisonHighlight(rightEntityId);
    lastLeftEntity = leftEntityId;
    lastRightEntity = rightEntityId;
    lastDisplayEntity = display.id();
    // A state that names entities the client does not have yet is not remembered, so the display's
    // next state applies again: on its next change or the next full snapshot.
    initialized =
        !crystals.isEmpty()
            && Stream.of(leftEntityId, rightEntityId)
                .filter(id -> id >= 0)
                .allMatch(id -> Game.findEntityById(id).isPresent());
  }

  private void clear() {
    Game.levelEntities()
        .forEach(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw -> {
                  draw.shaders().remove("sortComparison");
                  draw.shaders().remove("sortComparisonFill");
                }));
  }

  private void addComparisonHighlight(int entityId) {
    if (entityId < 0) return;
    Game.findEntityById(entityId)
        .ifPresent(entity ->
            entity
                .fetch(DrawComponent.class)
                .ifPresent(draw ->
                    draw.shaders().add("sortComparison", new OutlineShader(2, Color.CYAN))));
  }

  private void addSortFill(Entity entity) {
    entity
        .fetch(DrawComponent.class)
        .ifPresent(draw -> {
          draw.shaders()
              .add(
                  "sortComparisonFill",
                  new EnergyFillShader(
                          sortValue(entity) / 100f,
                          Color.CYAN,
                          EnergyEntityFactory.ENERGY_CRATE_FILL_TEXTURE)
                      .animMagnitude(0));
        });
  }

  private static int sortValue(Entity entity) {
    String name = entity.name();
    int separator = name.lastIndexOf('_');
    if (separator < 0) return 0;
    try {
      return Integer.parseInt(name.substring(separator + 1));
    } catch (NumberFormatException ignored) {
      return 0;
    }
  }
}
