package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Direction;
import engine.utils.Point;
import engine.utils.Vector2;
import feature.components.CollideComponent;
import feature.entities.NPCFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.List;
import java.util.Locale;

/**
 * Server-side child of the Kita that raises {@link #INTERACTED} when a player talks to it; what it
 * says is wired up in the editor, e.g. to a play scene.
 *
 * <p>Every child has its own sprite. A child busy with something (crafting, building, playing tag,
 * waving) shows that as its idle animation in the direction it looks at when it spawns.
 */
public final class KitaChildPrefab extends Prefab {

  static final String TYPE = "kita-child";
  private static final String DISPLAY_NAME = "Kita-Kind";
  private static final float INTERACTION_RADIUS = 1.5f;

  /** Raised when a player talked to the child, with the player as payload. */
  public static final PrefabEvent<Entity> INTERACTED =
      PrefabEvent.withPlayer("interacted", "Angesprochen");

  /** Bottom-left position of the child. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Which child it is; Fridolin is the Kita elf, as small as a child. */
  public static final PrefabProperty<String> CHARACTER =
      PrefabProperty.selection(
          "character",
          "Kind",
          "Ben",
          List.of(
              "Ben",
              "Elin",
              "Femi",
              "Finn",
              "Ida",
              "Jonas",
              "Karla",
              "Lotta",
              "Mira",
              "Noah",
              "Ole",
              "Pia",
              "Theo",
              "Fridolin"));

  /** Direction the child looks at when it spawns. */
  public static final PrefabProperty<String> VIEW_DIRECTION =
      PrefabProperty.selection(
          "view-direction", "Blickrichtung", "Down", List.of("Down", "Up", "Left", "Right"));

  /** Whether the child turns to whoever talks to it. */
  public static final PrefabProperty<Boolean> FACE_INTERACTOR =
      PrefabProperty.bool("face-interactor", "Zum Gegenüber drehen", true);

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, CHARACTER, VIEW_DIRECTION, FACE_INTERACTOR);

  /** Creates the child definition. */
  public KitaChildPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored child.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public KitaChildPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Kind der Kita. Spricht man es an, löst es 'Angesprochen' aus; was es sagt,"
        + " verdrahtest du selbst, z. B. mit einer Spielszene.";
  }

  @Override
  public List<String> aliases() {
    return List.of("npc", "kind", "child", "kita");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(INTERACTED);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity child = context.createEntity(instance.name());
    String sprite = "character/kita_" + value(instance, CHARACTER).toLowerCase(Locale.ROOT);
    NPCFactory.createNPC(child, value(instance, POSITION), sprite);
    // The child stands in the middle of a 1.6 tiles wide sprite.
    child.remove(CollideComponent.class);
    child.add(new CollideComponent(Vector2.of(0.45f, 0.1f), Vector2.of(0.7f, 0.7f)).isSolid(true));
    KitaPrefabs.face(child, Direction.fromString(value(instance, VIEW_DIRECTION)));
    child.add(
        new InteractionComponent(
            new Interaction(
                (self, who) -> {
                  if (instance.get(FACE_INTERACTOR))
                    KitaPrefabs.face(self, KitaPrefabs.directionTo(self, who));
                  fire(context, instance, INTERACTED, who);
                },
                INTERACTION_RADIUS)));
    return List.of(child);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }
}
