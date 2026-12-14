package rooms.morphco.level;

import engine.Component;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.Direction;
import engine.utils.Point;
import engine.utils.Rectangle;
import engine.utils.Vector2;
import engine.utils.components.draw.DepthLayer;
import engine.utils.components.draw.animation.Animation;
import engine.utils.components.draw.animation.AnimationConfig;
import engine.utils.components.draw.animation.SpritesheetConfig;
import engine.utils.components.draw.state.State;
import engine.utils.components.draw.state.StateMachine;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.emote.Emote;
import feature.emote.EmoteFactory;
import feature.hud.DialogUtils;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.utils.EntityUtils;
import java.util.List;
import java.util.function.BiConsumer;
import rooms.morphco.util.MorphCoText;

/** Building blocks for the room's objects: their entities, interactions and popups. */
final class MorphCoProps {

  /** Folder of the room's own pixel art. */
  static final String ART = "rooms/morphCo/art/";

  /** Default reach of an interaction in tiles. */
  static final float REACH = 2.1f;

  /** State of a switchable object before {@link #switchOn(Entity)}, e.g. an error display. */
  static final String OFF = "off";

  /** State of a switchable object after {@link #switchOn(Entity)}. */
  static final String ON = "on";

  private static final int EMOTE_DURATION_MS = 3000;

  // A quarter of a second per texture of a blinking object, in frames at 60 frames a second.
  static final int BLINK_FRAMES = 15;

  // Frames per picture of a machine's loop, see buildMachine.
  private static final int MACHINE_FRAMES = 8;

  // Pictures in a machine's loop.
  private static final int MACHINE_PICTURES = 8;

  /**
   * Marks an object that hangs on a wall; its interaction faces down, into the room in front of the
   * wall, see {@link #interact(Entity, BiConsumer, float)}.
   */
  record OnWall() implements Component {}

  private MorphCoProps() {}

  /**
   * Prepares an object that lies on a table or hangs in front of a machine, before it is added to
   * the game.
   *
   * <p>The object has no collider of its own (the table or machine blocks the way). It is drawn in
   * the same layer as the furniture and the players, but sorted as if it stood at the given front
   * edge: it lies on the table or hangs on the machine, and a player in front still covers it.
   *
   * @param entity the object, positioned on the table top or on the machine
   * @param tableFront front edge to sort by, e.g. the table's bottom-left corner
   * @return the same object
   */
  static Entity onTable(Entity entity, Point tableFront) {
    entity.remove(CollideComponent.class);
    // The draw order uses the sprite center of an object without a collider.
    float sortY = EntityUtils.getPosition(entity).y();
    entity
        .fetch(DrawComponent.class)
        .ifPresent(draw -> {
          draw.depth(DepthLayer.Player.depth());
          draw.sortOffset(tableFront.y() - 0.01f - sortY);
        });
    return entity;
  }

  /**
   * Builds an object from a texture, not added to the game yet.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param texture texture path inside the assets
   * @param size length of the texture's shorter side in tiles (the engine scales the shorter side);
   *     the room's own art uses 16 pixels per tile, so a 26x16 display takes {@code 1}
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity buildTexture(
      String name, Point position, String texture, float size, Rectangle collider) {
    return buildTexture(name, position, texture, Vector2.of(size, size), collider);
  }

  /**
   * Builds an object from a texture with its own width and height, not added to the game yet.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param texture texture path inside the assets
   * @param scale factors for width and height of the texture, whose shorter side counts as one tile
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity buildTexture(
      String name, Point position, String texture, Vector2 scale, Rectangle collider) {
    Entity entity = new Entity(name);
    entity.add(new PositionComponent(position));
    DrawComponent draw =
        new DrawComponent(
            new Animation(
                new SimpleIPath(texture),
                new AnimationConfig().scaleX(scale.x()).scaleY(scale.y())));
    draw.depth(collider == null ? DepthLayer.BackgroundDeco.depth() : DepthLayer.Player.depth());
    entity.add(draw);
    if (collider != null) entity.add(new CollideComponent(collider));
    return entity;
  }

  /**
   * Builds an object with an "off" and an "on" texture, not added to the game yet.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param off texture while off
   * @param on texture after {@link #switchOn(Entity)}
   * @param size length of the textures' shorter side in tiles
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity buildSwitchable(
      String name, Point position, String off, String on, float size, Rectangle collider) {
    AnimationConfig config = new AnimationConfig().scaleX(size);
    return switchable(
        name,
        position,
        new State(OFF, new SimpleIPath(off), config),
        new State(ON, new SimpleIPath(on), config),
        collider);
  }

  /**
   * Builds an object like {@link #buildSwitchable} that blinks while off, e.g. an error light.
   *
   * <p>The "off" texture holds two frames side by side that take turns. It is one spritesheet, so
   * the clients receive both frames.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param off two frames side by side, shown while off
   * @param frameWidth width of one frame in pixels
   * @param frameHeight height of one frame in pixels
   * @param on texture after {@link #switchOn(Entity)}
   * @param size length of the frames' shorter side in tiles
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity buildBlinking(
      String name,
      Point position,
      String off,
      int frameWidth,
      int frameHeight,
      String on,
      float size,
      Rectangle collider) {
    AnimationConfig blink =
        new AnimationConfig(new SpritesheetConfig(0, 0, 1, 2, frameWidth, frameHeight))
            .scaleX(size)
            .framesPerSprite(BLINK_FRAMES);
    return switchable(
        name,
        position,
        new State(OFF, new SimpleIPath(off), blink),
        new State(ON, new SimpleIPath(on), new AnimationConfig().scaleX(size)),
        collider);
  }

  /**
   * Builds a machine that bobs, not added to the game yet: jerky while broken, evenly after {@link
   * #switchOn(Entity)}.
   *
   * <p>Both textures hold a loop of eight pictures side by side, in which the machine squashes and
   * stretches by a pixel. The collider stays where it is.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param broken loop while broken
   * @param repaired loop after {@link #switchOn(Entity)}
   * @param frameWidth width of one picture in pixels
   * @param frameHeight height of one picture in pixels
   * @param size length of the pictures' shorter side in tiles
   * @param collider solid collider
   * @return the entity
   */
  static Entity buildMachine(
      String name,
      Point position,
      String broken,
      String repaired,
      int frameWidth,
      int frameHeight,
      float size,
      Rectangle collider) {
    AnimationConfig loop =
        new AnimationConfig(
                new SpritesheetConfig(0, 0, 1, MACHINE_PICTURES, frameWidth, frameHeight))
            .scaleX(size)
            .framesPerSprite(MACHINE_FRAMES);
    return switchable(
        name,
        position,
        new State(OFF, new SimpleIPath(broken), loop),
        new State(ON, new SimpleIPath(repaired), loop),
        collider);
  }

  /**
   * Builds an object that plays a loop of pictures for as long as it exists, not added to the game
   * yet, e.g. the lights of a server or a swaying plant.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param sheet pictures side by side
   * @param pictures number of pictures in the sheet
   * @param frameWidth width of one picture in pixels
   * @param frameHeight height of one picture in pixels
   * @param size length of the pictures' shorter side in tiles
   * @param framesPerPicture frames each picture stays
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity buildLoop(
      String name,
      Point position,
      String sheet,
      int pictures,
      int frameWidth,
      int frameHeight,
      float size,
      int framesPerPicture,
      Rectangle collider) {
    Entity entity = new Entity(name);
    entity.add(new PositionComponent(position));
    DrawComponent draw =
        new DrawComponent(
            new Animation(
                new SimpleIPath(sheet),
                new AnimationConfig(
                        new SpritesheetConfig(0, 0, 1, pictures, frameWidth, frameHeight))
                    .scaleX(size)
                    .framesPerSprite(framesPerPicture)));
    draw.depth(collider == null ? DepthLayer.BackgroundDeco.depth() : DepthLayer.Player.depth());
    entity.add(draw);
    if (collider != null) entity.add(new CollideComponent(collider));
    return entity;
  }

  /**
   * Builds an object with an "off" and an "on" state, not added to the game yet. It starts off.
   *
   * @param name entity name
   * @param position bottom-left corner
   * @param offState look while off
   * @param onState look after {@link #switchOn(Entity)}
   * @param collider solid collider, or {@code null} for a walkable object
   * @return the entity
   */
  static Entity switchable(
      String name, Point position, State offState, State onState, Rectangle collider) {
    Entity entity = new Entity(name);
    entity.add(new PositionComponent(position));
    StateMachine machine = new StateMachine(List.of(offState, onState));
    machine.addTransition(offState, ON, onState);
    machine.addTransition(onState, OFF, offState);
    DrawComponent draw = new DrawComponent(machine);
    draw.depth(collider == null ? DepthLayer.BackgroundDeco.depth() : DepthLayer.Player.depth());
    entity.add(draw);
    if (collider != null) entity.add(new CollideComponent(collider));
    return entity;
  }

  /**
   * Makes an object interactable, replacing a previous interaction.
   *
   * @param entity the object
   * @param onInteract called with the object and the acting player
   */
  static void interact(Entity entity, BiConsumer<Entity, Entity> onInteract) {
    interact(entity, onInteract, REACH);
  }

  /**
   * Makes an object interactable with its own reach, replacing a previous interaction.
   *
   * <p>An object {@link OnWall} can only be used from the room in front of its wall, not through
   * the wall from the room behind it.
   *
   * @param entity the object
   * @param onInteract called with the object and the acting player
   * @param reach reach in tiles, measured from the object's center
   */
  static void interact(Entity entity, BiConsumer<Entity, Entity> onInteract, float reach) {
    Direction facing = entity.isPresent(OnWall.class) ? Direction.DOWN : Direction.NONE;
    entity.remove(InteractionComponent.class);
    entity.add(new InteractionComponent(new Interaction(onInteract, reach, true, facing)));
  }

  /**
   * Switches an object created by {@link #switchable} on.
   *
   * @param entity switchable object
   */
  static void switchOn(Entity entity) {
    if (entity == null) return;
    entity.fetch(DrawComponent.class).ifPresent(draw -> draw.stateMachine().setState(ON, null));
  }

  /**
   * Shows an emote above a character for a few seconds, e.g. a reaction instead of a sentence.
   *
   * <p>The emote is a level entity of the server, so every player sees it. Dialogs cover the middle
   * of the screen, where the characters stand, so an emote belongs after a dialog.
   *
   * @param target character or object the emote belongs to
   * @param emote emote to show
   * @return the emote entity
   */
  static Entity emote(Entity target, Emote emote) {
    return emote(target, emote, EMOTE_DURATION_MS);
  }

  /**
   * Shows an emote above a character or object. The emote follows it, e.g. when the character walks
   * on.
   *
   * @param target character or object the emote belongs to
   * @param emote emote to show
   * @param durationMs how long the emote stays
   * @return the emote entity, e.g. to remove it earlier
   */
  static Entity emote(Entity target, Emote emote, int durationMs) {
    Entity entity = EmoteFactory.createEmote(target, Vector2.of(0f, 0.7f), emote, durationMs);
    Game.add(entity);
    return entity;
  }

  /**
   * Shows a picture from the wall large, then its text as a {@link #note}.
   *
   * @param player acting player
   * @param art picture in the room's art folder, without extension; its {@code _large} version is
   *     shown
   * @param textKey key of the text
   */
  static void picture(Entity player, String art, String textKey) {
    DialogUtils.showImagePopUp(ART + art + "_large.png", () -> note(player, textKey), player.id());
  }

  /**
   * Shows a short text without a title to one player, e.g. for a poster or a piece of furniture.
   * Popups of puzzles and machines keep their title, see {@link #popup}.
   *
   * @param player acting player
   * @param textKey text key below {@code morphCo}
   * @param values optional arguments of the text
   */
  static void note(Entity player, String textKey, Object... values) {
    DialogUtils.showTextPopup(MorphCoText.key(textKey, values), "", player.id());
  }

  /**
   * Shows a {@link #note} and, once it has been closed, the player's reaction as an emote.
   *
   * @param player acting player
   * @param reaction emote above the player
   * @param textKey text key below {@code morphCo}
   */
  static void noteReaction(Entity player, Emote reaction, String textKey) {
    DialogUtils.showTextPopup(
        MorphCoText.key(textKey), "", () -> emote(player, reaction), player.id());
  }

  /**
   * Shows a short text popup to one player.
   *
   * @param player acting player
   * @param titleKey title key below {@code morphCo}
   * @param textKey text key below {@code morphCo}
   * @param values optional arguments of the text
   */
  static void popup(Entity player, String titleKey, String textKey, Object... values) {
    DialogUtils.showTextPopup(
        MorphCoText.key(textKey, values), MorphCoText.key(titleKey), player.id());
  }

  /**
   * Shows a short text popup and, once it has been closed, the player's reaction as an emote.
   *
   * @param player acting player
   * @param reaction emote above the player
   * @param titleKey title key below {@code morphCo}
   * @param textKey text key below {@code morphCo}
   */
  static void popupReaction(Entity player, Emote reaction, String titleKey, String textKey) {
    popupThen(player, titleKey, textKey, () -> emote(player, reaction));
  }

  /**
   * Shows a short text popup and runs an action after it has been closed.
   *
   * @param player acting player
   * @param titleKey title key below {@code morphCo}
   * @param textKey text key below {@code morphCo}
   * @param then action after the popup
   * @param values optional arguments of the text
   */
  static void popupThen(
      Entity player, String titleKey, String textKey, Runnable then, Object... values) {
    DialogUtils.showTextPopup(
        MorphCoText.key(textKey, values), MorphCoText.key(titleKey), then::run, player.id());
  }
}
