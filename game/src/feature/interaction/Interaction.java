package feature.interaction;

import engine.Entity;
import engine.utils.Direction;
import engine.utils.Vector2;
import feature.hud.DialogUtils;
import feature.utils.EntityUtils;
import java.util.function.BiConsumer;

/**
 * Represents an interaction that can be triggered via an {@link InteractionComponent}.
 *
 * <p>An {@code Interaction} consists of a callback that is executed when two entities interact, as
 * well as metadata such as interaction range and whether the interaction can be triggered multiple
 * times.
 *
 * <p>An interaction can face a {@link Direction}, e.g. an object on a wall faces away from the
 * wall. It can then only be triggered from the sector in front of the object that its opening angle
 * spans, see {@link #inReach(Entity, Entity)}.
 */
public class Interaction {
  /** The default interaction radius. */
  public static final int DEFAULT_INTERACTION_RADIUS = 2;

  /** If it is repeatable by default. */
  public static final boolean DEFAULT_REPEATABLE = true;

  /** The default opening angle of an interaction with a direction: the whole half in front. */
  public static final float DEFAULT_ANGLE = 180;

  private static final float FULL_CIRCLE = 360;

  private final BiConsumer<Entity, Entity> onInteract;
  private final float range;
  private final boolean repeatable;
  private final Direction direction;
  private final float angle;
  private boolean active = true;

  /**
   * Creates a new {@code Interaction} with a custom callback, range, and repeatability.
   *
   * @param onInteract the action to execute when the interaction is triggered; receives the target
   *     entity and the interacting entity. The first entity is the one being interacted with, and
   *     the second entity is the one performing the interaction.
   * @param range the maximum distance (in game units) at which the interaction can occur
   * @param repeatable whether this interaction can be triggered more than once
   */
  public Interaction(BiConsumer<Entity, Entity> onInteract, float range, boolean repeatable) {
    this(onInteract, range, repeatable, Direction.NONE);
  }

  /**
   * Creates a new {@code Interaction} that faces a direction, with the default opening angle.
   *
   * @param onInteract the action to execute when the interaction is triggered. The first entity is
   *     the one being interacted with, and the second entity is the one performing the interaction.
   * @param range the maximum distance (in game units) at which the interaction can occur
   * @param repeatable whether this interaction can be triggered more than once
   * @param direction the direction the object faces, or {@link Direction#NONE} to reach all around
   */
  public Interaction(
      BiConsumer<Entity, Entity> onInteract, float range, boolean repeatable, Direction direction) {
    this(onInteract, range, repeatable, direction, DEFAULT_ANGLE);
  }

  /**
   * Creates a new {@code Interaction} that faces a direction, with its own opening angle.
   *
   * @param onInteract the action to execute when the interaction is triggered. The first entity is
   *     the one being interacted with, and the second entity is the one performing the interaction.
   * @param range the maximum distance (in game units) at which the interaction can occur
   * @param repeatable whether this interaction can be triggered more than once
   * @param direction the direction the object faces, or {@link Direction#NONE} to reach all around
   * @param angle the opening angle in degrees, centered on the direction; 360 reaches all around
   * @throws IllegalArgumentException if the angle is not greater than 0 and at most 360
   */
  public Interaction(
      BiConsumer<Entity, Entity> onInteract,
      float range,
      boolean repeatable,
      Direction direction,
      float angle) {
    if (!(angle > 0 && angle <= FULL_CIRCLE)) {
      throw new IllegalArgumentException(
          "The opening angle must be greater than 0 and at most 360 degrees: " + angle);
    }
    this.onInteract = onInteract;
    this.range = range;
    this.repeatable = repeatable;
    this.direction = direction;
    this.angle = angle;
  }

  /**
   * Creates a new {@code Interaction} with a custom callback and default range and repeatability.
   *
   * @param onInteract the action to execute when the interaction is triggered. The first entity is
   *     the one being interacted with, and the second entity is the one performing the interaction.
   */
  public Interaction(BiConsumer<Entity, Entity> onInteract) {
    this(onInteract, DEFAULT_INTERACTION_RADIUS, DEFAULT_REPEATABLE);
  }

  /**
   * Creates a new {@code Interaction} with a custom callback and range, using default
   * repeatability.
   *
   * @param onInteract the action to execute when the interaction is triggered. The first entity is
   *     the one being interacted with, and the second entity is the one performing the interaction.
   * @param range the maximum interaction distance
   */
  public Interaction(BiConsumer<Entity, Entity> onInteract, float range) {
    this(onInteract, range, DEFAULT_REPEATABLE);
  }

  /**
   * Creates a new {@code Interaction} with a custom callback and repeatability, using the default
   * interaction range.
   *
   * @param onInteract the action to execute when the interaction is triggered. The first entity is
   *     the one being interacted with, and the second entity is the one performing the interaction.
   * @param repeatable whether this interaction can be triggered more than once
   */
  public Interaction(BiConsumer<Entity, Entity> onInteract, boolean repeatable) {
    this(onInteract, DEFAULT_INTERACTION_RADIUS, repeatable);
  }

  /**
   * Triggers the interaction if the interacting entity is in reach (see {@link #inReach(Entity,
   * Entity)}) and the interaction is still active.
   *
   * <p>If the interaction is not repeatable, it becomes inactive after the first trigger. If an
   * inactive interaction is triggered an informative popup message is shown instead. If the
   * interaction is already completed or the interacting entity is out of reach, an informative
   * popup message is shown instead.
   *
   * @param entity the entity being interacted with
   * @param who the entity performing the interaction
   */
  public void interact(Entity entity, Entity who) {
    if (inReach(entity, who)) {
      if (active) {
        onInteract.accept(entity, who);
        if (!repeatable) active = false;
      } else {
        DialogUtils.showTextPopup("Das habe ich schon erledigt", "Erledigt", who.id());
      }
    } else {
      DialogUtils.showTextPopup("Dafür bin ich zu weit weg.", "Zu weit weg.", who.id());
    }
  }

  /**
   * Checks whether an entity can trigger this interaction from where it stands: within the range
   * and, if the interaction faces a direction, in front of the entity being interacted with.
   *
   * <p>In front means strictly within the opening angle around the direction, as seen from the
   * entity being interacted with; an entity exactly on the edge of the angle or on the center is
   * not in front. Both entities count with their position from {@link EntityUtils#getPosition}.
   *
   * @param entity the entity being interacted with
   * @param who the entity performing the interaction
   * @return true if {@code who} can trigger the interaction
   */
  public boolean inReach(Entity entity, Entity who) {
    Vector2 offset = EntityUtils.getPosition(entity).vectorTo(EntityUtils.getPosition(who));
    double distance = offset.length();
    if (distance > range) return false;
    if (direction == Direction.NONE || angle == FULL_CIRCLE) return true;
    return distance > 0 && offset.dot(direction) / distance > Math.cos(Math.toRadians(angle / 2));
  }

  /**
   * Returns the maximum distance at which this interaction can be triggered.
   *
   * @return the interaction range
   */
  public float range() {
    return this.range;
  }

  /**
   * Returns the direction the object faces.
   *
   * @return the direction, {@link Direction#NONE} if the interaction reaches all around
   */
  public Direction direction() {
    return this.direction;
  }

  /**
   * Returns the opening angle around the {@link #direction()}.
   *
   * @return the opening angle in degrees
   */
  public float angle() {
    return this.angle;
  }
}
