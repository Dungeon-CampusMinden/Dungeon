package engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.level.elements.ILevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/** Tests for the {@link Game} class. */
public class GameTest {
  /** WTF? . */
  @AfterEach
  public void cleanup() {
    Game.removeAllEntities();
    Game.removeAllSystems();
    Game.currentLevel(null);
  }

  /** WTF? . */
  @Test
  public void allEntites() {
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    ILevel level = Mockito.mock(ILevel.class);
    Game.currentLevel(level);
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    assertEquals(8, Game.levelEntities().count());
  }

  /** WTF? . */
  @Test
  public void removeAllEntites() {
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    ILevel level = Mockito.mock(ILevel.class);
    Game.currentLevel(level);
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    Game.add(new Entity());
    assertEquals(8, Game.levelEntities().count());
    Game.removeAllEntities();
    assertEquals(0, Game.levelEntities().count());
  }

  /** WTF? . */
  @Test
  public void find_exisiting() {
    Entity e = new Entity();
    DummyComponent dc = new DummyComponent();
    e.add(dc);
    Game.add(e);
    assertEquals(e, Game.findInAll(dc).get());
    // load ne level to check if it still works
    ILevel level = Mockito.mock(ILevel.class);
    assertEquals(e, Game.findInAll(dc).get());
  }

  /** WTF? . */
  @Test
  public void find_nonExisting() {
    DummyComponent dc = new DummyComponent();
    assertTrue(Game.findInAll(dc).isEmpty());
  }

  /** Systems may query a new filter while they get a new entity; the filter knows that entity. */
  @Test
  public void newFilterWhileAddingEntity() {
    List<Entity> seen = addSystemsQueryingNewFilter(QueriedOnEntityAdd.class);
    Entity entity = new Entity();
    entity.add(new DummyComponent());
    entity.add(new QueriedOnEntityAdd());
    Game.add(entity);
    assertEquals(List.of(entity, entity), seen);
    assertEquals(List.of(entity), Game.entities(Set.of(QueriedOnEntityAdd.class)).toList());
  }

  /** Systems may query a new filter while an entity in the game gets a component they need. */
  @Test
  public void newFilterWhileAddingComponent() {
    List<Entity> seen = addSystemsQueryingNewFilter(QueriedOnComponentAdd.class);
    Entity entity = new Entity();
    entity.add(new QueriedOnComponentAdd());
    Game.add(entity);
    entity.add(new DummyComponent());
    assertEquals(List.of(entity, entity), seen);
    assertEquals(List.of(entity), Game.entities(Set.of(QueriedOnComponentAdd.class)).toList());
  }

  /**
   * Adds two systems with different filters that both take entities with a {@link DummyComponent}
   * and the queried component. Both query the queried component as a filter of its own when they
   * get an entity. Both react to the same change, so the mapper informed first is never the last.
   *
   * @param queried component class no filter has asked for yet
   * @return the entities the systems found with the new filter
   */
  private static List<Entity> addSystemsQueryingNewFilter(Class<? extends Component> queried) {
    List<Entity> seen = new ArrayList<>();
    System dummies =
        new System(DummyComponent.class) {
          @Override
          public void execute() {}
        };
    System both =
        new System(DummyComponent.class, queried) {
          @Override
          public void execute() {}
        };
    dummies.onEntityAdd = entity -> seen.addAll(Game.entities(Set.of(queried)).toList());
    both.onEntityAdd = dummies.onEntityAdd;
    Game.add(dummies);
    Game.add(both);
    return seen;
  }

  private static class DummyComponent implements Component {}

  private static class QueriedOnEntityAdd implements Component {}

  private static class QueriedOnComponentAdd implements Component {}
}
