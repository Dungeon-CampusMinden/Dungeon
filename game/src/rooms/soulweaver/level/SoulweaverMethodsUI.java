package rooms.soulweaver.level;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import engine.Game;
import engine.game.ECSManagement;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.CursorUtil;
import engine.utils.Cursors;
import feature.canvas.CanvasGraphics;
import feature.canvas.CanvasLayout;
import feature.canvas.CanvasNode;
import feature.canvas.CanvasOptions;
import feature.canvas.CanvasSharing;
import feature.canvas.CanvasSnapshot;
import feature.canvas.CanvasUI;
import feature.canvas.NodeOrigin;
import feature.hud.UIUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import rooms.soulweaver.modules.methods.MethodsWorkshop;
import rooms.soulweaver.modules.methods.MethodsWorkshop.Block;
import rooms.soulweaver.modules.methods.MethodsWorkshop.Operation;
import rooms.soulweaver.modules.methods.MethodsWorkshop.RunState;
import rooms.soulweaver.modules.methods.MethodsWorkshop.State;
import rooms.soulweaver.util.SoulweaverText;
import tools.jackson.databind.json.JsonMapper;

/** A free code canvas and a world observation view share the same authoritative program. */
final class SoulweaverMethodsUI extends CanvasUI implements CursorUtil.CursorOverride {
  private static final JsonMapper JSON = JsonMapper.builder().build();
  static final float BOARD_LEFT = -2115;
  static final float BOARD_BOTTOM = -1717.5f;
  static final float BOARD_RIGHT = BOARD_LEFT + 5400;
  static final float BOARD_TOP = BOARD_BOTTOM + 3600;
  private final int viewer;
  private final Table shell = new Table();
  private final Table workspace = new Table();
  private final Table evaluation = new Table();
  private Label feedback;
  private String editFeedback = "";
  private final Label observation = SoulweaverUI.label("", 20, SoulweaverUI.TEXT);
  private final DragAndDrop dragging = immediateDragAndDrop();
  private boolean dropAllowed;
  private DragAndDrop.Target backgroundTarget;
  private SoulweaverMethodsNode.Drag activeDrag;
  private final Set<String> looseSelection = new HashSet<>();
  private final ArrayDeque<Edit> edits = new ArrayDeque<>();
  private final SoulweaverCamera camera = new SoulweaverCamera();
  private final TextButton run;
  private final TextButton watch;
  private final TextButton helpButton;
  private State state;
  private long pending = -1;
  private Edit pendingEdit;
  private float pendingSeconds;
  private boolean clearingFocus;
  private boolean observing;
  private boolean help;
  private boolean positioned;
  private boolean closing;
  private boolean simplified;
  private SoulweaverHelpUI helpView;

  private record Edit(
      Operation operation, Function<State, String> value, Consumer<State> acknowledged) {}

  SoulweaverMethodsUI(String dialogId, State initial, int viewer) {
    super(
        SoulweaverMethods.CANVAS_ID,
        new CanvasLayout(
            "",
            1,
            1,
            new CanvasOptions()
                .sharing(CanvasSharing.NONE)
                .backgroundColor(SoulweaverUI.INK)
                .grid(32, true)
                .gridColor(com.badlogic.gdx.graphics.Color.valueOf("242c2e"))
                .zoom(.5f, 1.6f)
                .selectionEnabled(false)
                .multiSelectEnabled(false)
                .rubberBandEnabled(false)
                .keyboardShortcutsEnabled(false),
            false),
        snapshot(),
        dialogId,
        nodes());
    this.viewer = viewer;
    state = initial;
    // ESC uses the shared close shortcut, so a quest log opened on top closes first.
    UIUtils.onCloseRequest(this, this::requestClose);
    // CanvasArea owns scroll focus; route window wheels before either native listener runs.
    area()
        .addCaptureListener(
            new InputListener() {
              @Override
              public boolean scrolled(
                  InputEvent event, float x, float y, float amountX, float amountY) {
                Actor target = area().hit(x, y, true);
                while (target != null && target != area()) {
                  if (target instanceof SoulweaverMethodsNode panel) {
                    panel.scroll(amountY);
                    event.stop();
                    return true;
                  }
                  target = target.getParent();
                }
                return false;
              }
            });
    clearChildren();
    setUserObject(Cursors.DEFAULT);
    shell.setFillParent(true);
    shell.top().pad(14);
    Table actions = new Table();
    helpButton =
        SoulweaverUI.referenceButton(
            SoulweaverText.text("ui.help"),
            () -> {
              if (help) {
                helpView.returnToPuzzle();
                return;
              }
              if (!help)
                SoulweaverHelp.state().ifPresent(s -> helpEvent("help.open", s.puzzleId()));
              help = !help;
              layoutBody();
            });
    helpButton.setUserObject(Cursors.HELP);
    actions.add(helpButton).width(90).height(44);
    actions
        .add(
            SoulweaverUI.button(
                SoulweaverText.text("ui.questlog"),
                false,
                () ->
                    SoulweaverHelp.state()
                        .ifPresent(s -> helpEvent("help.questlog", s.puzzleId()))))
        .width(120)
        .height(44)
        .padLeft(8);
    helpView =
        new SoulweaverHelpUI(
            SoulweaverText.text("methods.ui.controls", MethodsWorkshop.MAX_METHOD_BLOCKS),
            this::helpEvent,
            () -> {
              help = false;
              layoutBody();
            },
            () -> editable() && pending < 0 && edits.isEmpty());
    run =
        SoulweaverUI.button(
            SoulweaverText.text("methods.ui.run"),
            true,
            () -> {
              if (state.busy()) send(Operation.STOP, "");
              else {
                send(Operation.EXECUTE, "");
                observing = true;
                layoutBody();
              }
            });
    actions.add(run).width(130).height(44).padLeft(8);
    watch =
        SoulweaverUI.button(
            SoulweaverText.text("methods.ui.watch"),
            false,
            () -> {
              observing = !observing;
              layoutBody();
            });
    actions.add(watch).width(145).height(44).padLeft(8);
    Table heading = new Table();
    heading.setBackground(SoulweaverUI.background(SoulweaverUI.INK, false));
    heading
        .add(
            SoulweaverUI.header(
                SoulweaverText.text("methods.ui.title"), actions, this::requestClose))
        .growX()
        .row();
    shell.add(heading).growX().row();
    shell.add(evaluation).growX().row();
    shell.add(workspace).grow().minSize(0).padTop(10).row();
    addActor(shell);
    for (CanvasNode node : area().nodes())
      if (node instanceof SoulweaverMethodsNode panel) panel.attach(this);
    refreshPanels();
    layoutBody();
    update(initial);
  }

  /**
   * Starts dragging code blocks on the first pointer movement and accepts drops immediately.
   *
   * @return configured block drag handler
   */
  private static DragAndDrop immediateDragAndDrop() {
    DragAndDrop dragAndDrop = new DragAndDrop();
    dragAndDrop.setDragTime(0);
    dragAndDrop.setTapSquareSize(0);
    dragAndDrop.setKeepWithinStage(false);
    return dragAndDrop;
  }

  private static List<CanvasNode> nodes() {
    return List.of(
        new SoulweaverMethodsNode("main", SoulweaverText.text("methods.ui.main"), 410, 490)
            .position(0, 0),
        new SoulweaverMethodsNode("draft", SoulweaverText.text("methods.ui.draft"), 410, 490)
            .position(435, 0),
        new SoulweaverMethodsNode("palette", SoulweaverText.text("methods.ui.palette"), 300, 490)
            .position(870, 0));
  }

  private static CanvasSnapshot snapshot() {
    return new CanvasSnapshot(
        nodes().stream()
            .map(CanvasNode::toState)
            .map(s -> s.withOrigin(NodeOrigin.DEFAULT))
            .toList());
  }

  private void helpEvent(String action, String puzzleId) {
    flushFields();
    area().fireServerEvent(action, new DialogResponseMessage.StringValue(puzzleId));
  }

  boolean simplified() {
    return simplified;
  }

  State state() {
    return state;
  }

  DragAndDrop dragging() {
    return dragging;
  }

  void dragStarted(SoulweaverMethodsNode.Drag drag) {
    activeDrag = drag;
    dropAllowed = false;
  }

  void dropAllowed(boolean allowed) {
    dropAllowed = allowed;
  }

  /**
   * Loose groups share one selection, so a multi-selection can span groups. Only scrap IDs stay in
   * it, and a new editor starts with an empty selection.
   *
   * @return mutable selection of scrap block IDs
   */
  Set<String> looseSelection() {
    return looseSelection;
  }

  /** Repaints the shared selection in every loose group after it changed. */
  void paintLooseSelection() {
    for (CanvasNode node : area().nodes())
      if (node instanceof SoulweaverMethodsNode panel && panel.loose()) panel.paintSelection();
  }

  @Override
  public Optional<Cursors> cursorOverride() {
    for (CanvasNode node : area().nodes()) {
      if (node instanceof SoulweaverMethodsNode panel) {
        var cursor = panel.manipulationCursor();
        if (cursor.isPresent()) return cursor;
      }
    }
    if (!dragging.isDragging()) return Optional.empty();
    return Optional.of(
        dropAllowed && activeDrag != null && activeDrag.source().validDrag(activeDrag)
            ? activeDrag.copy() ? Cursors.COPY : Cursors.GRABBING
            : Cursors.DISABLED);
  }

  /**
   * A completed workshop stays read-only; the server no longer accepts its intents.
   *
   * @return whether this viewer may edit the program now
   */
  boolean editable() {
    return state.editorId() == viewer && !state.busy() && !state.completed();
  }

  void send(Operation operation, String value) {
    send(operation, ignored -> value, ignored -> {});
  }

  void send(Operation operation, Function<State, String> value, Consumer<State> acknowledged) {
    if (state.editorId() != viewer
        || state.completed()
        || (state.busy() && operation != Operation.STOP)) return;
    flushFields();
    edits.add(new Edit(operation, value, acknowledged));
  }

  /** Commits the active text field before a local action removes or replaces its actor. */
  void flushFields() {
    if (clearingFocus || getStage() == null) return;
    clearingFocus = true;
    try {
      getStage().setKeyboardFocus(null);
    } finally {
      clearingFocus = false;
    }
  }

  void switchMethod(Operation operation, String value) {
    send(operation, value);
    for (CanvasNode node : area().nodes())
      if (node instanceof SoulweaverMethodsNode panel) panel.forgetMethodFields();
  }

  private void update(State next) {
    boolean changed = state == null || next.revision() != state.revision();
    State previous = state;
    state = next;
    if (changed) {
      if (pendingEdit != null && state.editorId() == viewer) {
        pendingEdit.acknowledged().accept(state);
        if (pendingEdit.operation() == Operation.EXECUTE
            || pendingEdit.operation() == Operation.STOP) editFeedback = "";
        else editFeedback = state.feedback();
      } else editFeedback = "";
      pendingEdit = null;
      pending = -1;
      if (state.editorId() != viewer) {
        edits.clear();
        closing = false;
      }
      if (previous != null && previous.editorId() != state.editorId()) looseSelection.clear();
      if (!dragging.isDragging()) refreshPanels(false);
      if (previous == null
          || previous.runState() != state.runState()
          || previous.completed() != state.completed()
          || !previous.checks().equals(state.checks())
          || !previous.blockErrors().equals(state.blockErrors())) refreshEvaluation();
    }
    run.setText(SoulweaverText.text(state.busy() ? "methods.ui.stop" : "methods.ui.run"));
    run.setDisabled(state.editorId() != viewer || state.completed());
    feedback.setText(
        SoulweaverText.translate(
                editFeedback.isEmpty() || state.busy() ? state.resultTitle() : editFeedback)
            + (state.editorId() != viewer
                ? " · " + SoulweaverText.text("methods.ui.other-editor")
                : ""));
    observation.setText(observationText());
    observation.setColor(resultColor());
  }

  private Color resultColor() {
    if (state.completed()) return SoulweaverUI.SUCCESS;
    if (state.runState() == RunState.FAILED) return SoulweaverUI.ERROR;
    return state.runState() == RunState.FINISHED ? SoulweaverUI.GOLD : SoulweaverUI.TEXT;
  }

  private String failureLocation() {
    for (int i = 0; i < state.main().size(); i++) {
      String error = state.blockErrors().get(state.main().get(i).id());
      if (error != null)
        return SoulweaverText.text(
            "methods.ui.failure-location", i + 1, SoulweaverText.translate(error));
    }
    return SoulweaverText.translate(state.feedback());
  }

  private String observationText() {
    String title = SoulweaverText.translate(state.resultTitle());
    return switch (state.runState()) {
      case FINISHED ->
          state.completed()
              ? title
              : title + "\n\n" + SoulweaverText.translate(state.resultFeedback());
      case FAILED ->
          title
              + "\n\n"
              + failureLocation()
              + "\n\n"
              + SoulweaverText.text("methods.ui.back-to-error");
      case STOPPED -> title + "\n\n" + SoulweaverText.text("methods.ui.stopped-info");
      case NOT_RUN, CHANGED -> title + "\n\n" + SoulweaverText.text("methods.ui.run-info");
      case RUNNING ->
          title
              + (state.currentInstruction().isEmpty()
                  ? ""
                  : "\n"
                      + SoulweaverText.text(
                          "methods.ui.current",
                          SoulweaverText.translate(state.currentInstruction())))
              + "\n\n"
              + SoulweaverText.text("methods.ui.variables")
              + "\n"
              + state.variables().entrySet().stream()
                  .map(entry ->
                      MethodsWorkshop.localized(
                          entry.getKey() + " = " + entry.getValue(), SoulweaverText::text))
                  .collect(java.util.stream.Collectors.joining("\n"));
    };
  }

  /** Keep the result visible above the canvas, independently of its pan and zoom. */
  private void refreshEvaluation() {
    evaluation.clearChildren();
    if (observing || help) {
      evaluation.pad(0);
      return;
    }
    evaluation.top().left().pad(12);
    evaluation.setBackground(SoulweaverUI.background(SoulweaverUI.SURFACE, false));
    feedback = SoulweaverUI.label(SoulweaverText.translate(state.resultTitle()), 21, resultColor());
    evaluation.add(feedback).colspan(2).growX().padBottom(8).row();
    if (state.runState() == RunState.FAILED)
      evaluation
          .add(SoulweaverUI.label(failureLocation(), 17, SoulweaverUI.ERROR))
          .colspan(2)
          .growX()
          .padBottom(8)
          .row();
    int index = 0;
    for (var check : state.checks()) {
      Color color =
          switch (check.status()) {
            case PASSED -> SoulweaverUI.SUCCESS;
            case FAILED -> SoulweaverUI.GOLD;
            case PENDING -> SoulweaverUI.MUTED;
          };
      String status =
          SoulweaverText.text("methods.ui.check." + check.status().name().toLowerCase(Locale.ROOT));
      Table item = new Table();
      item.top().left();
      item.add(SoulweaverUI.label(status, 16, color)).width(88).top().padRight(8);
      item.add(SoulweaverUI.label(SoulweaverText.translate(check.message()), 16, SoulweaverUI.TEXT))
          .growX()
          .minWidth(0);
      evaluation
          .add(item)
          .uniformX()
          .growX()
          .minWidth(0)
          .top()
          .padRight(index % 2 == 0 ? 24 : 0)
          .padBottom(5);
      if (++index % 2 == 0) evaluation.row();
    }
  }

  /** Rebuild targets together so the background remains behind every instruction target. */
  void refreshPanels() {
    refreshPanels(true);
  }

  private void refreshPanels(boolean force) {
    reconcileLooseGroups();
    for (CanvasNode node : area().nodes())
      if (node instanceof SoulweaverMethodsNode panel) {
        if (force) panel.refresh();
        else panel.update();
      }
    if (backgroundTarget != null) dragging.removeTarget(backgroundTarget);
    if (backgroundTarget == null)
      backgroundTarget =
          new DragAndDrop.Target(area()) {
            @Override
            public boolean drag(
                DragAndDrop.Source source,
                DragAndDrop.Payload payload,
                float x,
                float y,
                int pointer) {
              boolean valid =
                  payload.getObject() instanceof SoulweaverMethodsNode.Drag drag
                      && drag.source().validDrag(drag)
                      && freeCanvas(x, y);
              dropAllowed(valid);
              return valid;
            }

            @Override
            public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
              dropAllowed(false);
            }

            @Override
            public void drop(
                DragAndDrop.Source source,
                DragAndDrop.Payload payload,
                float x,
                float y,
                int pointer) {
              if (payload.getObject() instanceof SoulweaverMethodsNode.Drag drag
                  && drag.source().validDrag(drag)
                  && freeCanvas(x, y)) dropLoose(drag, area().areaToWorld(x, y));
            }
          };
    dragging.addTarget(backgroundTarget);
  }

  private boolean freeCanvas(float x, float y) {
    if (help || observing || x < 0 || y < 0 || x >= area().getWidth() || y >= area().getHeight())
      return false;
    Actor hit = area().hit(x, y, true);
    while (hit != null && hit != area()) {
      if (hit instanceof CanvasNode) return false;
      hit = hit.getParent();
    }
    return hit == area();
  }

  private void reconcileLooseGroups() {
    Set<String> available = new HashSet<>(state.scrap().stream().map(Block::id).toList());
    looseSelection.retainAll(available);
    for (CanvasNode node : List.copyOf(area().nodes())) {
      if (!(node instanceof SoulweaverMethodsNode panel) || !panel.loose()) continue;
      List<String> ids = panel.looseIds().stream().filter(available::remove).toList();
      if (ids.isEmpty()) {
        panel.releaseDragTargets();
        area().removeNode(panel);
      } else panel.looseIds(ids);
    }
    int index =
        (int)
            area().nodes().stream()
                .filter(node -> node instanceof SoulweaverMethodsNode panel && panel.loose())
                .count();
    for (Block block : state.scrap()) {
      if (!available.contains(block.id())) continue;
      SoulweaverMethodsNode group =
          newLooseGroup(
              "loose-" + UUID.randomUUID(),
              BOARD_LEFT + 24 + (index % 13) * 400,
              -35 - (index / 13) * 65);
      index++;
      group.looseIds(List.of(block.id()));
      group.attach(this);
    }
  }

  private SoulweaverMethodsNode newLooseGroup(String id, float x, float top) {
    SoulweaverMethodsNode group = new SoulweaverMethodsNode(id, "", 362, 42);
    group.position(x, top - group.height());
    area().addNode(group);
    return group;
  }

  private void placeLoose(String groupId, String blockId, Vector2 position) {
    if (state.scrap().stream().noneMatch(block -> block.id().equals(blockId))) return;
    SoulweaverMethodsNode destination = null;
    for (CanvasNode node : area().nodes()) {
      if (!(node instanceof SoulweaverMethodsNode panel) || !panel.loose()) continue;
      if (panel.id().equals("methods-blocks-" + groupId)) destination = panel;
      else panel.looseIds(panel.looseIds().stream().filter(id -> !id.equals(blockId)).toList());
    }
    if (destination == null) destination = newLooseGroup(groupId, position.x, position.y);
    List<String> ids = new ArrayList<>(destination.looseIds());
    if (!ids.contains(blockId)) ids.add(blockId);
    destination.looseIds(ids);
    destination.attach(this);
  }

  private void dropLoose(SoulweaverMethodsNode.Drag drag, Vector2 position) {
    position.add(-drag.grabX(), drag.grabFromTop());
    if (!drag.copy() && drag.source().loose() && drag.ids().equals(drag.source().looseIds())) {
      drag.source().position(position.x, position.y - drag.source().height());
      return;
    }
    String group = "loose-" + UUID.randomUUID();
    if (drag.copy()) {
      Set<String> previous = new HashSet<>();
      send(
          Operation.ADD_BLOCK,
          current -> {
            previous.addAll(current.scrap().stream().map(Block::id).toList());
            return JSON.writeValueAsString(
                Map.of(
                    "container", "scrap", "index", current.scrap().size(), "block", drag.block()));
          },
          next ->
              next.scrap().stream()
                  .filter(block -> !previous.contains(block.id()))
                  .findFirst()
                  .ifPresent(block -> placeLoose(group, block.id(), position)));
    } else if (drag.container().equals("scrap")) {
      for (String id : drag.ids()) placeLoose(group, id, position);
    } else {
      send(
          Operation.MOVE_BLOCKS,
          ignored -> JSON.writeValueAsString(new MethodsWorkshop.Move(drag.ids(), "scrap", "")),
          next -> drag.ids().forEach(id -> placeLoose(group, id, position)));
    }
  }

  private void layoutBody() {
    flushFields();
    workspace.clearChildren();
    workspace.top().left();
    helpButton.setChecked(help);
    shell.setBackground(observing ? null : SoulweaverUI.background(SoulweaverUI.INK, false));
    watch.setText(SoulweaverText.text(observing ? "methods.ui.to-code" : "methods.ui.watch"));
    refreshEvaluation();
    if (help) {
      workspace.add(helpView).grow().minSize(0);
      if (getStage() != null) getStage().setScrollFocus(null);
    } else if (observing) {
      workspace.bottom().left();
      Table box = new Table();
      box.pad(18).setBackground(SoulweaverUI.background(SoulweaverUI.INK, true));
      box.add(observation).width(440);
      workspace.add(box).left().bottom();
    } else {
      // CanvasArea is a Group, so a Stack supplies its viewport bounds through layout.
      Actor edge =
          new Actor() {
            @Override
            public void draw(Batch batch, float alpha) {
              Vector2 lower = area().worldToArea(BOARD_LEFT, BOARD_BOTTOM);
              Vector2 upper = area().worldToArea(BOARD_RIGHT, BOARD_TOP);
              float left = Math.max(0, lower.x), right = Math.min(getWidth(), upper.x);
              float bottom = Math.max(0, lower.y), top = Math.min(getHeight(), upper.y);
              if (left > 0)
                CanvasGraphics.fill(
                    batch, SoulweaverUI.INK, alpha, getX(), getY(), left, getHeight());
              if (right < getWidth())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.INK,
                    alpha,
                    getX() + right,
                    getY(),
                    getWidth() - right,
                    getHeight());
              if (bottom > 0)
                CanvasGraphics.fill(
                    batch, SoulweaverUI.INK, alpha, getX() + left, getY(), right - left, bottom);
              if (top < getHeight())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.INK,
                    alpha,
                    getX() + left,
                    getY() + top,
                    right - left,
                    getHeight() - top);
              if (lower.x >= 0 && lower.x < getWidth())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.GOLD,
                    alpha * .55f,
                    getX() + lower.x,
                    getY() + bottom,
                    1,
                    top - bottom);
              if (upper.x > 0 && upper.x <= getWidth())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.GOLD,
                    alpha * .55f,
                    getX() + upper.x - 1,
                    getY() + bottom,
                    1,
                    top - bottom);
              if (lower.y >= 0 && lower.y < getHeight())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.GOLD,
                    alpha * .55f,
                    getX() + left,
                    getY() + lower.y,
                    right - left,
                    1);
              if (upper.y > 0 && upper.y <= getHeight())
                CanvasGraphics.fill(
                    batch,
                    SoulweaverUI.GOLD,
                    alpha * .55f,
                    getX() + left,
                    getY() + upper.y - 1,
                    right - left,
                    1);
            }
          };
      edge.setTouchable(Touchable.disabled);
      workspace.add(new Stack(area(), edge)).grow().minSize(0);
      if (getStage() != null) getStage().setScrollFocus(area());
    }
    if (!observing) restoreCamera();
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    if (!ancestorsVisible()) {
      restoreCamera();
      return;
    }
    SoulweaverMethods.state().ifPresent(this::update);
    boolean aid = SoulweaverHelpUI.simplified("methods");
    if (aid != simplified && !dragging.isDragging()) {
      flushFields();
      simplified = aid;
      refreshPanels();
    }
    if (pending >= 0 && (pendingSeconds += delta) > 2) {
      String waiting = SoulweaverText.text("methods.ui.waiting");
      feedback.setText(waiting);
      if (observing) observation.setText(waiting + "\n\n" + observationText());
    }
    // A queued control may be obsolete after the preceding control or the run finishes.
    while (pending < 0
        && !edits.isEmpty()
        && ((edits.peekFirst().operation() == Operation.STOP && !state.busy())
            || (edits.peekFirst().operation() == Operation.EXECUTE && state.busy()))) {
      edits.removeFirst();
    }
    if (closing && pending < 0 && edits.isEmpty()) {
      closing = false;
      super.requestClose();
    }
    if (pending < 0 && !edits.isEmpty()) {
      Edit edit = edits.removeFirst();
      pendingEdit = edit;
      pending = state.revision();
      pendingSeconds = 0;
      area()
          .fireServerEvent(
              "intent",
              new DialogResponseMessage.StringValue(
                  SoulweaverMethods.encodeIntent(
                      new MethodsWorkshop.Intent(
                          state.revision(), edit.operation(), edit.value().apply(state)))));
    }
    if (observing) followNox();
    else restoreCamera();
  }

  @Override
  public void draw(Batch batch, float alpha) {
    setSize(Game.windowWidth(), Game.windowHeight());
    shell.validate();
    workspace.validate();
    if (!positioned && area().getWidth() > 10) {
      float left = Float.POSITIVE_INFINITY, bottom = Float.POSITIVE_INFINITY;
      float right = Float.NEGATIVE_INFINITY, top = Float.NEGATIVE_INFINITY;
      for (CanvasNode node : area().nodes()) {
        left = Math.min(left, node.x());
        bottom = Math.min(bottom, node.y());
        right = Math.max(right, node.x() + node.width());
        top = Math.max(top, node.y() + node.height());
      }
      area()
          .zoom(
              Math.min(
                  1,
                  Math.min(
                      (area().getWidth() - 48) / (right - left),
                      (area().getHeight() - 48) / (top - bottom))));
      float zoom = area().zoom();
      area()
          .pan(
              (area().getWidth() - (left + right) * zoom) / 2,
              (area().getHeight() - (bottom + top) * zoom) / 2);
      positioned = true;
    }
    super.draw(batch, alpha);
  }

  @Override
  public void requestClose() {
    if (helpView != null) helpView.dismissConfirmation();
    flushFields();
    closing = true;
    if (pending < 0 && edits.isEmpty()) {
      closing = false;
      super.requestClose();
    }
  }

  private void followNox() {
    if (camera.target().isPresent() || getStage() == null) return;
    SoulweaverTerminal.state()
        .flatMap(t -> Game.findEntityById(t.golemId()))
        .ifPresent(golem -> camera.follow(golem, ECSManagement.entities()));
  }

  private void restoreCamera() {
    camera.restore();
  }

  @Override
  public void setVisible(boolean visible) {
    if (!visible) restoreCamera();
    super.setVisible(visible);
  }

  @Override
  protected void setStage(Stage stage) {
    if (stage == null) restoreCamera();
    super.setStage(stage);
  }
}
