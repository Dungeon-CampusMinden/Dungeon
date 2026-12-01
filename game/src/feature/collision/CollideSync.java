package feature.collision;

import engine.Entity;
import engine.components.DrawComponent;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import feature.components.CollideComponent;
import feature.systems.PositionSync;

/**
 * Carries the geometry and solidity of colliders, so clients collide with the same walls as the
 * server. Collision callbacks stay on the server. The collider follows the entity's position on
 * both sides, so its position and scale do not travel.
 *
 * <p>Claims entities with a collider, so those without a {@link DrawComponent}, such as invisible
 * walls, reach the clients too. A room that needs colliders on its clients registers this sync
 * through its starter.
 */
public final class CollideSync implements EntityStateSync {

  /** Collider shape: {@code "hitbox"} or {@code "hitcircle"}. */
  public static final Attributes.Key<String> TYPE =
      Attributes.Key.of("collider.type", String.class);

  /** Collider width; the diameter of a hitcircle. */
  public static final Attributes.Key<Float> WIDTH =
      Attributes.Key.of("collider.width", Float.class);

  /** Collider height. */
  public static final Attributes.Key<Float> HEIGHT =
      Attributes.Key.of("collider.height", Float.class);

  /** Horizontal offset from the entity's position. */
  public static final Attributes.Key<Float> OFFSET_X =
      Attributes.Key.of("collider.offsetX", Float.class);

  /** Vertical offset from the entity's position. */
  public static final Attributes.Key<Float> OFFSET_Y =
      Attributes.Key.of("collider.offsetY", Float.class);

  /** Whether the collider blocks movement. */
  public static final Attributes.Key<Boolean> SOLID =
      Attributes.Key.of("collider.solid", Boolean.class);

  private static final String HITBOX = "hitbox";
  private static final String HITCIRCLE = "hitcircle";

  @Override
  public boolean claims(Entity entity) {
    return entity.isPresent(CollideComponent.class);
  }

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    CollideComponent component = entity.fetch(CollideComponent.class).orElse(null);
    if (component == null || component.collider() == null) return;
    Collider collider = component.collider();
    String type =
        switch (collider) {
          case Hitbox hitbox -> HITBOX;
          case Hitcircle hitcircle -> HITCIRCLE;
          default -> null;
        };
    if (type == null) return;
    state
        .put(TYPE, type)
        .put(WIDTH, collider.width())
        .put(HEIGHT, collider.height())
        .put(OFFSET_X, collider.offset().x())
        .put(OFFSET_Y, collider.offset().y())
        .put(SOLID, component.isSolid());
  }

  /** Replaces the collider geometry and solidity, keeping the entity's collision callbacks. */
  @Override
  public void apply(Entity entity, Attributes state) {
    String type = state.find(TYPE).orElse(null);
    if (type == null) return;
    float width = state.require(WIDTH);
    float offsetX = state.require(OFFSET_X);
    float offsetY = state.require(OFFSET_Y);
    Collider collider =
        switch (type) {
          case HITBOX -> new Hitbox(width, state.require(HEIGHT), offsetX, offsetY);
          case HITCIRCLE -> new Hitcircle(width / 2f, offsetX, offsetY);
          default -> throw new IllegalArgumentException("Unknown collider type " + type);
        };
    CollideComponent target =
        entity
            .fetch(CollideComponent.class)
            .orElseGet(() -> {
              CollideComponent created = new CollideComponent();
              entity.add(created);
              return created;
            });
    target.isSolid(state.require(SOLID));
    target.collider(collider);
    PositionSync.syncPosition(entity);
  }
}
