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
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.stream.Stream;

/**
 * Server-side task in the quest log, e.g. "Open group room I" on Frau Tannberg's list.
 *
 * <p>The entry appears once its visible flag is set and gets a ticked box once its done flag is
 * set. Because it follows the flags, a loaded savegame rebuilds the same entries. Each level gets a
 * fresh quest log the first time one of its tasks spawns.
 */
public final class KitaTaskPrefab extends Prefab {

  static final String TYPE = "kita-task";
  private static final String DISPLAY_NAME = "Kita-Aufgabe";
  private static final InstanceState<Task> TASKS = new InstanceState<>();
  private static final Map<ILevel, Entity> QUEST_LOGS = new WeakHashMap<>();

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
    QUEST_LOGS.compute(
        context.level(),
        (level, log) -> {
          if (log != null && QuestLogUtil.getQuestLog().orElse(null) == log) return log;
          Entity fresh = QuestLogUtil.initServerQuestLog();
          Game.add(fresh);
          return fresh;
        });
    Task task = TASKS.start(context.level(), instance.name(), new Task(instance));
    List<String> flags =
        Stream.of(instance.get(VISIBLE_FLAG), instance.get(DONE_FLAG))
            .filter(flag -> !flag.isBlank())
            .toList();
    task.unsubscribe = GameFlags.listen(flags, change -> task.sync());
    task.sync();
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
    private Runnable unsubscribe = () -> {};
    private QuestLogEntry entry;

    private Task(PrefabInstance instance) {
      this.instance = instance;
    }

    private void sync() {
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
      // A replaced entry keeps its place in the tab.
      int timestamp = entry != null ? entry.timestamp() : Game.currentTick();
      remove();
      QuestLogEntry next =
          new QuestLogEntry(
              text, timestamp, false, QuestLogEntry.DEFAULT_OWNER, false, Optional.empty());
      if (QuestLogUtil.add(instance.get(TAB), next)) entry = next;
    }

    private void remove() {
      if (entry == null) return;
      QuestLogEntry old = entry;
      QuestLogUtil.getQuestLogComponent().ifPresent(log -> log.remove(instance.get(TAB), old));
      entry = null;
    }
  }
}
