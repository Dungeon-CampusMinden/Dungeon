package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.Point;
import feature.canvas.CanvasNode;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import rooms.christmaskita.KitaText;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;

/**
 * Server-side bookshelf: a decoration that opens a canvas with up to {@link #MAX_BOOKS} books.
 * Clicking a book shows its text, e.g. an old book that hides a password between other books.
 */
public final class BookshelfPrefab extends Prefab {

  /** Highest number of books. */
  public static final int MAX_BOOKS = KitaCanvases.MAX_BOOKS;

  static final String TYPE = "bookshelf";
  private static final String DISPLAY_NAME = "Bücherregal";
  private static final float INTERACTION_RADIUS = 1.5f;

  /** Position of the shelf. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the shelf. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.BookShelf);

  /** Number of books. */
  public static final PrefabProperty<Integer> BOOKS =
      PrefabProperty.integer("books", "Anzahl Bücher", 3, 1, MAX_BOOKS);

  /** Title of every book. */
  public static final List<PrefabProperty<String>> TITLES =
      KitaPrefabs.texts(BOOKS, MAX_BOOKS, "title", "Titel", index -> "Buch " + (index + 1));

  /** Text of every book. */
  public static final List<PrefabProperty<String>> TEXTS =
      KitaPrefabs.texts(BOOKS, MAX_BOOKS, "text", "Text", index -> "Leere Seiten.");

  /** Raised when a player read a book, e.g. to react to the one with the password. */
  public static final List<PrefabEvent<Entity>> BOOK_READ =
      IntStream.rangeClosed(1, MAX_BOOKS)
          .mapToObj(
              number -> PrefabEvent.withPlayer("read-" + number, "Buch " + number + " gelesen"))
          .toList();

  private static final List<PrefabProperty<?>> PROPERTIES = propertyList();

  /** Creates the bookshelf definition. */
  public BookshelfPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored bookshelf.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public BookshelfPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Bücherregal als Minigame: Bücher anklicken und lesen, z. B. ein altes Buch, in dem"
        + " zwischen anderen Büchern ein Passwort steht.";
  }

  @Override
  public List<String> aliases() {
    return List.of("books", "bücher", "regal", "library", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.copyOf(BOOK_READ);
  }

  @Override
  protected boolean isPortAvailable(PrefabInstance instance, PrefabPort port) {
    int index = BOOK_READ.indexOf(port);
    return index < 0 || index < instance.get(BOOKS);
  }

  @Override
  public String portDisplayName(PrefabInstance instance, PrefabPort port) {
    int index = BOOK_READ.indexOf(port);
    if (index < 0) return super.portDisplayName(instance, port);
    return "'" + instance.get(TITLES.get(index)) + "' gelesen";
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity shelf = context.createEntity(instance.name());
    DecoFactory.applyProp(shelf, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    shelf.add(
        new InteractionComponent(
            new Interaction(
                (self, who) ->
                    KitaCanvases.open(KitaCanvases.BOOKSHELF, nodes(instance), who)
                        .registerCallback(
                            KitaCanvasNodes.EVENT_BOOK,
                            payload -> {
                              if (payload instanceof DialogResponseMessage.IntValue(int index)
                                  && index >= 0
                                  && index < instance.get(BOOKS)) {
                                fire(context, instance, BOOK_READ.get(index), who);
                              }
                            }),
                INTERACTION_RADIUS)));
    return List.of(shelf);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  private List<CanvasNode> nodes(PrefabInstance instance) {
    List<CanvasNode> nodes = new ArrayList<>();
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.SHELF,
            KitaText.key("bookshelf.help"),
            KitaText.key("bookshelf.message")));
    for (int index = 0; index < value(instance, BOOKS); index++) {
      nodes.add(
          KitaCanvasNodes.BookNode.of(
                  index, value(instance, TITLES.get(index)), value(instance, TEXTS.get(index)))
              .position(40f + (index % 4) * 116f, 254f - (index / 4) * 212f));
    }
    return nodes;
  }

  private static List<PrefabProperty<?>> propertyList() {
    List<PrefabProperty<?>> properties = new ArrayList<>(List.of(POSITION, DECO, BOOKS));
    for (int index = 0; index < MAX_BOOKS; index++) {
      properties.add(TITLES.get(index));
      properties.add(TEXTS.get(index));
    }
    return List.copyOf(properties);
  }
}
