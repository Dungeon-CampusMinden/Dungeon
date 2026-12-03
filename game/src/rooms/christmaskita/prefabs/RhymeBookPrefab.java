package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.level.elements.ILevel;
import engine.utils.Point;
import feature.canvas.CanvasNode;
import feature.components.UIComponent;
import feature.entities.deco.Deco;
import feature.entities.deco.DecoFactory;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.Interaction;
import feature.interaction.InteractionComponent;
import feature.prefabs.GameFlags;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabEditorFeedback;
import feature.prefabs.PrefabEvent;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabPort;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import rooms.christmaskita.canvas.KitaCanvasNodes;
import rooms.christmaskita.canvas.KitaCanvases;
import rooms.christmaskita.canvas.KitaPuzzleNodes.LineNode;
import rooms.christmaskita.canvas.KitaPuzzleNodes.PageNode;

/**
 * Server-side rhyme book of Fridolin with torn-out pages. Players lay the lines they found, see
 * {@link RhymeLinePrefab}, onto its four pages, two rhyming lines per page.
 *
 * <p>Once all eight lines are on their pages, the book sets a game flag and raises {@link
 * #COMPLETED}, e.g. to let Fridolin ask for the meaning of his rhymes.
 */
public final class RhymeBookPrefab extends Prefab {

  static final String TYPE = "rhyme-book";
  private static final String DISPLAY_NAME = "Reimbuch";
  private static final float INTERACTION_RADIUS = 1.5f;
  private static final float PAGE_W = 260f;
  private static final float PAGE_H = 130f;
  private static final float LINE_W = 240f;
  private static final float LINE_H = 48f;

  /** Position of the book. */
  public static final PrefabProperty<Point> POSITION =
      PrefabProperty.point("position", "Position", new Point(0, 0));

  /** Look of the book. */
  public static final PrefabProperty<String> DECO =
      PrefabProperty.decoration("deco", "Decoration", Deco.BookShelf);

  /** Game flag set once every rhyme is complete. */
  public static final PrefabProperty<String> FLAG =
      PrefabProperty.string("flag", "Flag wenn vollständig", "reime-komplett", v -> !v.isBlank());

  /** Text while no line was found yet. */
  public static final PrefabProperty<String> EMPTY_TEXT =
      PrefabProperty.string(
          "empty-text", "Text ohne Zeilen", "Die Seiten sind herausgerissen.", v -> !v.isBlank());

  /** Raised when a player completed every rhyme. */
  public static final PrefabEvent<Entity> COMPLETED =
      PrefabEvent.withPlayer("completed", "Vollständig");

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(POSITION, DECO, FLAG, EMPTY_TEXT);

  /** Creates the rhyme book definition. */
  public RhymeBookPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored rhyme book.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public RhymeBookPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Fridolins Reimbuch: Die gefundenen Reimzeilen werden zu vier Reimen gepaart. Sind alle"
        + " acht Zeilen auf ihren Seiten, wird ein Flag gesetzt.";
  }

  @Override
  public List<String> aliases() {
    return List.of("rhyme", "reimbuch", "buch", "verse", "minigame");
  }

  @Override
  protected List<PrefabPort> declaredPorts() {
    return List.of(COMPLETED);
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    Entity book = context.createEntity(instance.name());
    DecoFactory.applyProp(book, value(instance, POSITION), Deco.valueOf(value(instance, DECO)));
    book.add(
        new InteractionComponent(
            new Interaction((self, who) -> open(context, instance, who), INTERACTION_RADIUS)));
    return List.of(book);
  }

  @Override
  public void renderEditorFeedback(
      ILevel level, PrefabInstance instance, PrefabEditorFeedback feedback, boolean selected) {
    feedback.point(value(instance, POSITION), instance.name());
  }

  /**
   * A line of a rhyme as authored in the level.
   *
   * @param rhyme number of the rhyme
   * @param line number of the line within the rhyme
   * @param text text of the line
   */
  private record Line(int rhyme, int line, String text) {}

  private static List<Line> lines(PrefabCreationContext context) {
    List<Line> lines = new ArrayList<>();
    for (PrefabInstance candidate : context.level().activePrefabs()) {
      if (!candidate.type().equals(RhymeLinePrefab.TYPE)) continue;
      lines.add(
          new Line(
              candidate.get(RhymeLinePrefab.RHYME),
              candidate.get(RhymeLinePrefab.LINE),
              candidate.get(RhymeLinePrefab.TEXT)));
    }
    return lines;
  }

  private void open(PrefabCreationContext context, PrefabInstance instance, Entity who) {
    String flag = value(instance, FLAG);
    boolean complete = GameFlags.isSet(flag);
    List<Line> all = lines(context);
    List<Line> found =
        new ArrayList<>(
            all.stream()
                .filter(line -> GameFlags.isSet(RhymeLinePrefab.flag(line.rhyme(), line.line())))
                .toList());
    if (found.isEmpty() && !complete) {
      DialogFactory.showDialogDialog(value(instance, EMPTY_TEXT), () -> {}, who.id());
      return;
    }
    List<CanvasNode> nodes = new ArrayList<>();
    String help =
        complete
            ? "Alle vier Reime sind wieder ganz."
            : "Leg zwei Zeilen, die sich reimen, auf eine Seite. Gefunden: "
                + found.size()
                + " von "
                + all.size()
                + " Zeilen.";
    nodes.add(
        KitaCanvasNodes.BoardNode.of(
            KitaCanvasNodes.Style.ROOM, help, "Welche Zeilen gehören zusammen?"));
    for (int page = 0; page < KitaCanvases.LINES / 2; page++) {
      nodes.add(
          PageNode.of(page, complete)
              .size(PAGE_W, PAGE_H)
              .position(30f + (page % 2) * (PAGE_W + 20f), 330f - (page / 2) * (PAGE_H + 20f)));
    }
    if (!complete) {
      Collections.shuffle(found, new Random());
      for (int i = 0; i < found.size(); i++) {
        Line line = found.get(i);
        nodes.add(
            LineNode.of(i, line.rhyme(), line.text())
                .size(LINE_W, LINE_H)
                .position(590f, 440f - i * 51f));
      }
    }
    UIComponent ui = KitaCanvases.open(KitaCanvases.RHYME_BOOK, nodes, who);
    ui.registerCallback(
        KitaCanvasNodes.EVENT_DONE,
        payload -> {
          // Only lines that were really found can complete the book.
          boolean allFound =
              lines(context).stream()
                  .allMatch(l -> GameFlags.isSet(RhymeLinePrefab.flag(l.rhyme(), l.line())));
          if (!allFound || GameFlags.isSet(flag)) return;
          GameFlags.set(flag, Optional.of(who));
          UIUtils.closeDialog(ui, true);
          fire(context, instance, COMPLETED, who);
        });
  }
}
