package feature.entities;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.components.VelocityComponent;
import engine.utils.Direction;
import engine.utils.Point;
import engine.utils.TriConsumer;
import engine.utils.components.MissingComponentException;
import engine.utils.components.draw.DepthLayer;
import engine.utils.components.draw.animation.Animation;
import engine.utils.components.draw.state.State;
import engine.utils.components.draw.state.StateMachine;
import engine.utils.components.path.IPath;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.components.LeverComponent;
import feature.components.PressurePlateComponent;
import feature.components.ProjectileComponent;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.systems.EventScheduler;
import feature.utils.ICommand;
import feature.utils.IEntityCommand;
import java.util.Arrays;
import java.util.Map;

/** The LeverFactory class is responsible for creating lever entities. */
public class LeverFactory {

  private static final float DEFAULT_INTERACTION_RADIUS = 2.5f;
  private static final IPath LEVER_PATH = new SimpleIPath("objects/lever");
  private static final IPath TORCH_PATH = new SimpleIPath("objects/torch");

  /**
   * Creates a lever entity at a given position, with a specified behavior when interacted with. The
   * lever is initially off. The lever is interactable and can be toggled on and off.
   *
   * <p>The given `onInteract` command can be a simple {@link ICommand} or if needed an {@link
   * IEntityCommand} that takes the lever entity as context.
   *
   * @param pos The position where the lever will be created.
   * @param onInteract The behavior when the lever is interacted with. (isOn, lever, who)
   * @param texturePath defines the texture(s) to use for the lever
   * @return The created lever entity.
   * @see LeverComponent LeverComponent
   * @see feature.systems.LeverSystem LeverSystem
   */
  public static Entity createLever(Point pos, ICommand onInteract, IPath texturePath) {
    return createLever(new Entity("lever"), pos, onInteract, texturePath);
  }

  /**
   * Configures a supplied entity as a lever.
   *
   * <p>This overload is useful for callers that need to control entity identity or locality while
   * retaining the standard lever interaction and rendering behavior.
   *
   * @param lever the entity to configure
   * @param pos the position where the lever will be created
   * @param onInteract the behavior when the lever is interacted with
   * @param texturePath defines the texture(s) to use for the lever
   * @return the configured lever entity
   */
  public static Entity createLever(
      Entity lever, Point pos, ICommand onInteract, IPath texturePath) {
    return createLever(lever, pos, onInteract, texturePath, false, true, false);
  }

  /**
   * Configures a supplied entity as a lever with the default lever design.
   *
   * @param lever the entity to configure
   * @param pos the position where the lever will be created
   * @param onInteract the behavior when the lever is interacted with
   * @param toggleOnce whether the lever stops being interactable after its first toggle
   * @return the configured lever entity
   */
  public static Entity createLever(
      Entity lever, Point pos, ICommand onInteract, boolean toggleOnce) {
    return createLever(lever, pos, onInteract, LEVER_PATH, false, true, toggleOnce);
  }

  /**
   * Configures a supplied entity as a lever with the default lever design and an initial state.
   *
   * <p>A lever that starts switched on does not run its command for it.
   *
   * @param lever the entity to configure
   * @param pos the position where the lever will be created
   * @param onInteract the behavior when the lever is interacted with
   * @param initiallyOn whether the lever starts switched on
   * @param toggleOnce whether the lever stops being interactable after its first toggle
   * @return the configured lever entity
   */
  public static Entity createLever(
      Entity lever, Point pos, ICommand onInteract, boolean initiallyOn, boolean toggleOnce) {
    return createLever(lever, pos, onInteract, LEVER_PATH, initiallyOn, true, toggleOnce);
  }

  private static Entity createLever(
      Entity lever,
      Point pos,
      ICommand onInteract,
      IPath texturePath,
      boolean initiallyOn,
      boolean toggleable,
      boolean toggleOnce) {
    lever.add(new PositionComponent(pos));

    Map<String, Animation> map = Animation.loadAnimationSpritesheet(texturePath);
    State stOff = State.fromMap(map, "off");
    State stOn = State.fromMap(map, "on");
    StateMachine sm = new StateMachine(Arrays.asList(stOff, stOn), initiallyOn ? stOn : stOff);
    sm.addTransition(stOff, "on", stOn);
    sm.addTransition(stOn, "off", stOff);
    DrawComponent dc = new DrawComponent(sm);
    dc.depth(DepthLayer.Player.depth());
    lever.add(dc);

    lever.add(new LeverComponent(initiallyOn, onInteract));
    if (toggleable) {
      lever.add(
          new InteractionComponent(
              new Interaction(
                  (entity, who) -> {
                    LeverComponent lc =
                        entity
                            .fetch(LeverComponent.class)
                            .orElseThrow(() ->
                                MissingComponentException.build(entity, LeverComponent.class));
                    lc.toggle();
                    entity
                        .fetch(DrawComponent.class)
                        .ifPresent(
                            drawComponent -> drawComponent.sendSignal(lc.isOn() ? "on" : "off"));
                    if (toggleOnce) entity.remove(InteractionComponent.class);
                  },
                  DEFAULT_INTERACTION_RADIUS)));
    }
    return lever;
  }

  /**
   * Configures a supplied entity as a lever with the default lever design.
   *
   * @param lever the entity to configure
   * @param pos the position where the lever will be created
   * @param onInteract the behavior when the lever is interacted with
   * @return the configured lever entity
   */
  public static Entity createLever(Entity lever, Point pos, ICommand onInteract) {
    return createLever(lever, pos, onInteract, LEVER_PATH);
  }

  /**
   * Creates a lever entity at a given position, with a specified behavior when interacted with. The
   * lever is initially off. The lever is interactable and can be toggled on and off.
   *
   * <p>The given `onInteract` command can be a simple {@link ICommand} or if needed an {@link
   * IEntityCommand} that takes the lever entity as context.
   *
   * <p>The lever will use the default leaver design.
   *
   * @param pos The position where the lever will be created.
   * @param onInteract The behavior when the lever is interacted with.
   * @return The created lever entity.
   * @see LeverComponent LeverComponent
   * @see feature.systems.LeverSystem LeverSystem
   */
  public static Entity createLever(Point pos, ICommand onInteract) {
    return createLever(pos, onInteract, LEVER_PATH);
  }

  /**
   * Creates a timed lever entity at the specified position.
   *
   * <p>Once activated, the lever will automatically reset to the "off" state after the specified
   * time duration.
   *
   * <p><strong>Note:</strong> Requires a properly functioning {@code EventScheduler} and {@link
   * engine.systems.LevelSystem} to work.
   *
   * @param pos the position at which to place the lever
   * @param time the duration after which the lever resets itself to "off"
   * @return the configured lever entity with a timed reset behavior
   */
  public static Entity createTimedLever(Point pos, int time) {
    return createLever(pos, leverTimer(time));
  }

  /**
   * Creates a lever entity at a given position, with a specified behavior when interacted with. The
   * lever is initially off. The lever is interactable and can be toggled on and off.
   *
   * <p>The lever will use the torch design.
   *
   * @param pos The position where the lever will be created.
   * @param onInteract The behavior when the lever is interacted with.
   * @return The created lever entity.
   * @see LeverComponent LeverComponent
   * @see feature.systems.LeverSystem LeverSystem
   */
  public static Entity createTorch(Point pos, ICommand onInteract) {
    return createLever(pos, onInteract, TORCH_PATH);
  }

  /**
   * Configures a supplied entity as a torch with an authored initial state.
   *
   * @param torch entity to configure
   * @param pos torch position
   * @param onInteract command to execute when the torch is toggled
   * @param initiallyOn whether the torch starts lit
   * @param toggleable whether the torch can be interacted with
   * @return the configured torch entity
   */
  public static Entity createTorch(
      Entity torch, Point pos, ICommand onInteract, boolean initiallyOn, boolean toggleable) {
    return createLever(torch, pos, onInteract, TORCH_PATH, initiallyOn, toggleable, false);
  }

  /**
   * Configures a supplied entity as a torch that runs a command when it is lit or extinguished.
   *
   * @param torch the entity to configure
   * @param pos the position where the torch will be created
   * @param onToggle executed when the torch is lit, undone when it is extinguished
   * @param initiallyOn whether the torch starts lit
   * @param toggleable whether players can toggle the torch
   * @param toggleOnce whether players can toggle the torch only once
   * @return the configured torch entity
   */
  public static Entity createTorch(
      Entity torch,
      Point pos,
      ICommand onToggle,
      boolean initiallyOn,
      boolean toggleable,
      boolean toggleOnce) {
    return createTorch(torch, pos, onToggle, initiallyOn, toggleable, toggleOnce, TORCH_PATH);
  }

  /**
   * Configures a supplied entity as a torch with its own look that runs a command when it is lit or
   * extinguished.
   *
   * @param torch the entity to configure
   * @param pos the position where the torch will be created
   * @param onToggle executed when the torch is lit, undone when it is extinguished
   * @param initiallyOn whether the torch starts lit
   * @param toggleable whether players can toggle the torch
   * @param toggleOnce whether players can toggle the torch only once
   * @param texturePath spritesheet with an "off" and an "on" animation
   * @return the configured torch entity
   */
  public static Entity createTorch(
      Entity torch,
      Point pos,
      ICommand onToggle,
      boolean initiallyOn,
      boolean toggleable,
      boolean toggleOnce,
      IPath texturePath) {
    return createLever(torch, pos, onToggle, texturePath, initiallyOn, toggleable, toggleOnce);
  }

  /**
   * Configures a supplied entity as a torch with an authored initial state and no-op command.
   *
   * @param torch entity to configure
   * @param pos torch position
   * @param initiallyOn whether the torch starts lit
   * @param toggleable whether the torch can be interacted with
   * @param toggleOnce whether the torch stops being interactable after its first toggle
   * @return the configured torch entity
   */
  public static Entity createTorch(
      Entity torch, Point pos, boolean initiallyOn, boolean toggleable, boolean toggleOnce) {
    return createLever(torch, pos, ICommand.NOOP, TORCH_PATH, initiallyOn, toggleable, toggleOnce);
  }

  /**
   * Configures a supplied entity as a torch with an authored initial state and no-op command.
   *
   * @param torch entity to configure
   * @param pos torch position
   * @param initiallyOn whether the torch starts lit
   * @param toggleable whether the torch can be interacted with
   * @return the configured torch entity
   */
  public static Entity createTorch(
      Entity torch, Point pos, boolean initiallyOn, boolean toggleable) {
    return createTorch(torch, pos, ICommand.NOOP, initiallyOn, toggleable);
  }

  /**
   * Creates a lever entity at a given position, with a specified behavior when interacted with. The
   * lever is initially off. The lever is interactable and can be toggled on and off.
   *
   * <p>The level will trigger no event on interaction, it only toggles the {@link
   * LeverComponent#isOn()} value.
   *
   * <p>The lever will use the default design.
   *
   * @param pos The position where the lever will be created.
   * @return The created lever entity.
   * @see LeverComponent LeverComponent
   * @see feature.systems.LeverSystem LeverSystem
   */
  public static Entity createLever(Point pos) {
    return createLever(pos, ICommand.NOOP);
  }

  /**
   * Creates a lever entity at a given position, with a specified behavior when interacted with. The
   * lever is initially off. The lever is interactable and can be toggled on and off.
   *
   * <p>The level will trigger no event on interaction, it only toggles the {@link
   * LeverComponent#isOn()} value.
   *
   * <p>The lever will use the def torch.
   *
   * @param pos The position where the lever will be created.
   * @return The created lever entity.
   * @see LeverComponent LeverComponent
   * @see feature.systems.LeverSystem LeverSystem
   */
  public static Entity createTorch(Point pos) {
    return createTorch(pos, ICommand.NOOP);
  }

  /**
   * Creates a pressure plate entity at the specified position.
   *
   * <p>The pressure plate acts as a switch that becomes active (i.e., {@code true}) if the total
   * mass of entities with a {@code CollideComponent} standing on it reaches or exceeds the
   * specified mass trigger threshold.
   *
   * <p>Entities that have a {@code ProjectileComponent} are excluded and do not trigger the plate.
   *
   * <p>This pressure plate does not emit any events on interaction; it solely toggles the {@link
   * LeverComponent#isOn()} state based on the mass currently on the plate.
   *
   * @param position the position where the pressure plate entity should be created
   * @param massTrigger the mass threshold at which the pressure plate becomes triggered
   * @param command the command to execute when the pressure plate is triggered
   * @return the newly created pressure plate entity
   */
  public static Entity pressurePlate(Point position, float massTrigger, ICommand command) {
    return pressurePlate(new Entity("pressureplate"), position, massTrigger, command);
  }

  /**
   * Configures a supplied entity as a pressure plate.
   *
   * @param pressurePlate entity to configure
   * @param position pressure plate position
   * @param massTrigger mass threshold at which the plate becomes triggered
   * @param command command to execute when the plate is triggered or released
   * @return the configured pressure plate entity
   */
  public static Entity pressurePlate(
      Entity pressurePlate, Point position, float massTrigger, ICommand command) {
    pressurePlate.add(new PositionComponent(position));

    Map<String, Animation> map =
        Animation.loadAnimationSpritesheet(new SimpleIPath("objects/pressureplate"));
    State stOff = State.fromMap(map, "off");
    State stOn = State.fromMap(map, "on");
    StateMachine sm = new StateMachine(Arrays.asList(stOff, stOn));
    sm.addTransition(stOff, "on", stOn);
    sm.addTransition(stOn, "off", stOff);
    DrawComponent dc = new DrawComponent(sm, DepthLayer.Ground);
    pressurePlate.add(dc);

    LeverComponent leverComponent = new LeverComponent(false, command);
    pressurePlate.add(leverComponent);
    PressurePlateComponent pressurePlateComponent = new PressurePlateComponent(massTrigger);
    pressurePlate.add(pressurePlateComponent);
    TriConsumer<Entity, Entity, Direction> onCollideEnter =
        (self, other, dir) -> {
          if (other.isPresent(ProjectileComponent.class)) return;

          other
              .fetch(VelocityComponent.class)
              .ifPresent(vc -> pressurePlateComponent.increase(vc.mass()));
        };

    TriConsumer<Entity, Entity, Direction> onCollideLeave =
        (self, other, dir) -> {
          if (other.isPresent(ProjectileComponent.class)) return;

          other
              .fetch(VelocityComponent.class)
              .ifPresent(vc -> pressurePlateComponent.decrease(vc.mass()));
        };

    pressurePlate.add(new CollideComponent(onCollideEnter, onCollideLeave).isSolid(false));
    return pressurePlate;
  }

  /**
   * Creates a pressure plate entity at the specified position.
   *
   * <p>The pressure plate acts as a switch that becomes active (i.e., {@code true}) if the total
   * mass of entities with a {@code CollideComponent} standing on it reaches or exceeds the
   * specified mass trigger threshold.
   *
   * <p>Entities that have a {@code ProjectileComponent} are excluded and do not trigger the plate.
   *
   * <p>This pressure plate does not emit any events on interaction; it solely toggles the {@link
   * LeverComponent#isOn()} state based on the mass currently on the plate.
   *
   * @param position the position where the pressure plate entity should be created
   * @param massTrigger the mass threshold at which the pressure plate becomes triggered
   * @return the newly created pressure plate entity
   */
  public static Entity pressurePlate(Point position, float massTrigger) {
    return pressurePlate(position, massTrigger, ICommand.NOOP);
  }

  /**
   * Creates a pressure plate entity at the specified position.
   *
   * <p>The pressure plate acts as a switch that becomes active (i.e., {@code true}) if at least one
   * entity with a {@code CollideComponent} stands on it, triggering at the default mass threshold.
   *
   * <p>Entities with a {@code ProjectileComponent} do not trigger the pressure plate.
   *
   * <p>The plate does not emit events on interaction; it only toggles the {@link
   * LeverComponent#isOn()} state.
   *
   * <p>The plate triggers at the default mass threshold defined by {@link
   * PressurePlateComponent#DEFAULT_MASS_TRIGGER}.
   *
   * @param position the position where the pressure plate entity should be created
   * @return the newly created pressure plate entity
   */
  public static Entity pressurePlate(Point position) {
    return pressurePlate(position, PressurePlateComponent.DEFAULT_MASS_TRIGGER);
  }

  /**
   * Creates a command that automatically turns off a lever after a specified delay.
   *
   * <p>This command is intended to be attached to a {@link LeverComponent}. When the lever is
   * activated, it schedules an action via the {@link EventScheduler} to toggle the lever off after
   * the given time delay. If the command is executed again while a previous action is still
   * pending, no new action will be scheduled.
   *
   * <p>The {@code undo} method cancels the scheduled toggle action if it hasn't executed yet.
   *
   * <p><strong>Note:</strong> Requires a properly functioning {@code EventScheduler} and {@link
   * engine.systems.LevelSystem} to work.
   *
   * @param timeInMs the time in milliseconds after which the lever should automatically toggle off
   * @return an {@link IEntityCommand} that schedules a timed lever reset
   */
  private static IEntityCommand leverTimer(int timeInMs) {
    return new IEntityCommand() {
      private EventScheduler.ScheduledAction scheduledAction;

      @Override
      public void execute(Entity lever) {
        // prevent recursive calling
        if (scheduledAction == null || !EventScheduler.isScheduled(scheduledAction)) {
          scheduledAction =
              EventScheduler.scheduleAction(
                  () ->
                      lever
                          .fetch(LeverComponent.class)
                          .filter(LeverComponent::isOn)
                          .ifPresent(LeverComponent::toggle),
                  timeInMs);
        }
      }

      @Override
      public void undo(Entity lever) {
        if (scheduledAction != null) {
          EventScheduler.cancelAction(scheduledAction);
          scheduledAction = null;
        }
      }
    };
  }
}
