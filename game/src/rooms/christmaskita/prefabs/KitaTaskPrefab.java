package rooms.christmaskita.prefabs;

import engine.Entity;
import engine.Game;
import engine.level.elements.ILevel;
import feature.prefabs.GameFlags;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabCreationContext;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabSide;
import feature.questlog.QuestLogEntry;
import feature.questlog.QuestLogUtil;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Server-side task in the quest log, e.g. "Open group room I" on Frau Tannberg's list.
 *
 * <p>The entry appears once its visible flag is set and gets a ticked box once its done flag is
 * set. Because it follows the flags, a loaded savegame rebuilds the same entries. The order of the
 * tasks in the level file fixes their order in the tab; the quest log shows the last task on top.
 */
public final class KitaTaskPrefab extends Prefab {

  static final String TYPE = "kita-task";
  private static final String DISPLAY_NAME = "Kita-Aufgabe";
  private static final InstanceState<Task> TASKS = new InstanceState<>();

  /** Tab of the quest log. */
  public static final PrefabProperty<String> TAB =
      PrefabProperty.string("tab", "Tab", "Aufgaben", value -> !value.isBlank());

  /** Text of the entry. */
  public static final PrefabProperty<String> TEXT =
      PrefabProperty.string("text", "Text", "Eine Aufgabe.", value -> !value.isBlank());

  /** Game flag that shows the entry; empty shows it right away. */
  public static final PrefabProperty<String> VISIBLE_FLAG =
      PrefabProperty.string("visible-flag", "Sichtbar ab Flag", "", value -> true);

  /** Game flag that ticks the entry; it also shows the entry. */
  public static final PrefabProperty<String> DONE_FLAG =
      PrefabProperty.string("done-flag", "Erledigt ab Flag", "", value -> true);

  /** Box in front of an open entry. */
  public static final PrefabProperty<String> OPEN_ICON =
      PrefabProperty.string(
          "open-icon",
          "Icon offen",
          "rooms/christmasKita/menu/task_open.png",
          value -> !value.isBlank());

  /** Box in front of a done entry, e.g. the motif of a stamp. */
  public static final PrefabProperty<String> DONE_ICON =
      PrefabProperty.string(
          "done-icon",
          "Icon erledigt",
          "rooms/christmasKita/menu/task_done.png",
          value -> !value.isBlank());

  private static final List<PrefabProperty<?>> PROPERTIES =
      List.of(TAB, TEXT, VISIBLE_FLAG, DONE_FLAG, OPEN_ICON, DONE_ICON);

  /** Creates the task definition. */
  public KitaTaskPrefab() {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES);
  }

  /**
   * Creates a bound view for one authored task.
   *
   * @param level owning level
   * @param name authored instance name
   */
  public KitaTaskPrefab(ILevel level, String name) {
    super(TYPE, DISPLAY_NAME, PrefabSide.SERVER, PROPERTIES, level, name);
  }

  @Override
  public String description() {
    return "Ein Eintrag im Questlog. Er erscheint ab einem Flag und wird abgehakt, sobald ein"
        + " zweites Flag gesetzt ist.";
  }

  @Override
  public List<String> aliases() {
    return List.of("task", "aufgabe", "questlog", "quest");
  }

  @Override
  public List<Entity> create(PrefabCreationContext context, PrefabInstance instance) {
    // The quest log entity of an earlier level stays referenced but is no longer in the game.
    if (QuestLogUtil.getQuestLog().filter(Game::existInGame).isEmpty()) {
      Game.add(QuestLogUtil.initServerQuestLog());
    }
    int order =
        context.level().prefabs().stream()
            .map(PrefabInstance::name)
            .toList()
            .indexOf(instance.name());
    Task task = TASKS.start(context.level(), instance.name(), new Task(instance, order));
    List<String> flags =
        Stream.of(instance.get(VISIBLE_FLAG), instance.get(DONE_FLAG))
            .filter(flag -> !flag.isBlank())
            .toList();
    task.unsubscribe = GameFlags.listen(flags, change -> task.sync(change.restored()));
    task.sync(true);
    return List.of();
  }

  @Override
  public void onDespawn(PrefabCreationContext context, PrefabInstance instance) {
    TASKS
        .end(context.level(), instance.name())
        .ifPresent(task -> {
          task.unsubscribe.run();
          task.remove();
        });
  }

  @Override
  public Optional<String> editorSummary(PrefabInstance instance) {
    return Optional.of(instance.get(TEXT));
  }

  /** The entry of one spawned task. */
  private static final class Task {
    private final PrefabInstance instance;
    private final int order;
    private Runnable unsubscribe = () -> {};
    private QuestLogEntry entry;

    private Task(PrefabInstance instance, int order) {
      this.instance = instance;
      this.order = order;
    }

    /**
     * Shows, ticks or removes the entry to match the flags.
     *
     * @param quiet {@code true} suppresses the new-entry sound, e.g. while a savegame is restored
     */
    private void sync(boolean quiet) {
      String doneFlag = instance.get(DONE_FLAG);
      String visibleFlag = instance.get(VISIBLE_FLAG);
      boolean done = !doneFlag.isBlank() && GameFlags.isSet(doneFlag);
      if (!done && !visibleFlag.isBlank() && !GameFlags.isSet(visibleFlag)) {
        remove();
        return;
      }
      String icon = instance.get(done ? DONE_ICON : OPEN_ICON);
      String text = "[img=" + icon + "] " + instance.get(TEXT);
      if (entry != null && entry.text().equals(text)) return;
      boolean appears = entry == null && !done && !quiet;
      remove();
      QuestLogEntry next =
          new QuestLogEntry(
              text, order, false, QuestLogEntry.DEFAULT_OWNER, false, Optional.empty());
      boolean added =
          appears
              ? QuestLogUtil.add(instance.get(TAB), next)
              : QuestLogUtil.getQuestLogComponent()
                  .map(log -> log.add(instance.get(TAB), next))
                  .orElse(false);
      if (added) entry = next;
    }

    private void remove() {
      if (entry == null) return;
      QuestLogEntry old = entry;
      QuestLogUtil.getQuestLogComponent().ifPresent(log -> log.remove(instance.get(TAB), old));
      entry = null;
    }
  }
}
