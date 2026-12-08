package feature.canvas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.language.Translation;
import engine.utils.BaseContainerUI;
import engine.utils.Scene2dElementFactory;
import engine.utils.logging.DungeonLogger;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogDesign;
import feature.hud.elements.RichLabel;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The dialog shell around a {@link CanvasArea}.
 *
 * <p>Renders a viewport-filling window with an optional title and canvas-overlay controls.
 *
 * <p>A shared canvas gets the changes to the server provided defaults from the server, see {@link
 * CanvasSync}. For a canvas that {@link CanvasOptions#sharing() shares nothing} the dialog owns the
 * local persistence lifecycle: on construction it merges the defaults with the changes stored in
 * the {@link CanvasStore}, and when the dialog leaves the stage it diffs the live nodes against the
 * defaults and stores the result, so the player's arrangement survives closing and reopening the
 * canvas.
 */
public class CanvasUI extends Group {

  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(CanvasUI.class);
  private static final Translation TRANSLATION = new Translation("dialog.canvas_dialog");

  /** Callback key fired when the player presses the close button. */
  public static final String EVENT_CLOSE = "canvasClose";

  private static final float VIEWPORT_MARGIN = 0f;
  private static final float TOP_MARGIN = 0f;
  private static final float CONTROL_MARGIN = 12f;
  private static final float CONTROL_SPACING = 8f;
  private static final float TITLE_TOP_PADDING = 12f;

  private final CanvasArea area;
  private final CanvasOptions options;
  private final CanvasSnapshot defaults;
  private final CanvasSnapshot loadedChanges;
  private final String dialogId;

  /**
   * Creates the canvas dialog.
   *
   * @param canvasId the canvas id; used for overlay persistence
   * @param layout the visual canvas configuration
   * @param defaults the server provided default nodes; must not be null
   * @param context the context of the dialog; it routes server events and closing and says what the
   *     canvas shares, see {@link CanvasSync#sharing(DialogContext)}
   * @param prototypes fresh local nodes carrying runtime callbacks
   */
  public CanvasUI(
      String canvasId,
      CanvasLayout layout,
      CanvasSnapshot defaults,
      DialogContext context,
      List<CanvasNode> prototypes) {
    Objects.requireNonNull(canvasId, "canvasId");
    Objects.requireNonNull(layout, "layout");
    this.options = layout.options();
    this.defaults = Objects.requireNonNull(defaults, "defaults");
    this.dialogId = context.dialogId();

    setSize(Game.windowWidth(), Game.windowHeight());

    this.area = new CanvasArea(canvasId, layout.areaWidth(), layout.areaHeight(), options);
    this.area.dialog(context);

    this.loadedChanges = area.shared() ? CanvasSnapshot.empty() : CanvasStore.load(canvasId);
    Map<String, CanvasNode> prototypesById = new LinkedHashMap<>();
    for (CanvasNode prototype : Objects.requireNonNull(prototypes, "prototypes")) {
      prototypesById.put(prototype.id(), prototype);
    }
    Set<CanvasNode> visited = Collections.newSetFromMap(new IdentityHashMap<>());
    for (CanvasNode prototype : prototypes) {
      addNestedPrototypes(prototype, prototypesById, visited);
    }
    for (NodeState state : defaults.mergeWith(loadedChanges, options).nodes()) {
      CanvasNode prototype = prototypesById.get(state.id());
      if (prototype == null || !prototype.typeId().equals(state.typeId())) {
        if (state.origin() == NodeOrigin.DEFAULT) {
          LOGGER.warn(
              "No matching prototype for node '{}' ({}) on canvas '{}'; runtime behavior is unavailable",
              state.id(),
              state.typeId(),
              canvasId);
        }
        area.addNode(CanvasNodeType.create(state, prototypesById));
      } else {
        prototype.applyState(state, prototypesById);
        area.addNode(prototype);
      }
    }
    area.prototypes(
        prototypesById, defaults.nodes().stream().map(NodeState::id).collect(Collectors.toSet()));
    area.resetView();

    BaseContainerUI container = new BaseContainerUI(null, true, true);
    container.setFillParent(true);
    container.pad(VIEWPORT_MARGIN);
    container.padTop(TOP_MARGIN);
    container.setContent(buildWindow(layout.title(), layout.showResetViewButton()));
    addActor(container);
  }

  private static void addNestedPrototypes(
      CanvasNode prototype, Map<String, CanvasNode> prototypesById, Set<CanvasNode> visited) {
    if (!visited.add(prototype)) {
      return;
    }
    prototype.forEachOwnedNode(child -> {
      prototypesById.putIfAbsent(child.id(), child);
      addNestedPrototypes(child, prototypesById, visited);
    });
  }

  private Window buildWindow(String title, boolean showResetViewButton) {
    Window window = new Window("", UIUtils.defaultSkin(), "no-title");
    window.setMovable(false);
    window.setBackground((Drawable) null);

    Stack canvas = buildCanvas(showResetViewButton);
    if (!title.isBlank()) {
      addTitle(canvas, title);
    }
    window.add(canvas).grow();
    return window;
  }

  private void addTitle(Stack canvas, String title) {
    Table titleTable = new Table();
    titleTable.setTouchable(Touchable.disabled);
    titleTable.top();

    RichLabel titleLabel =
        new RichLabel(
            Game.localization().getCurrentTranslator().translate(title),
            DialogDesign.DIALOG_FONT_SPEC_TITLE.withColor(Color.WHITE).withBorder(2f, Color.BLACK));
    titleLabel.setAlignment(Align.center);
    titleTable.add(titleLabel).growX().padTop(TITLE_TOP_PADDING).row();

    canvas.add(titleTable);
  }

  private Stack buildCanvas(boolean showResetViewButton) {
    Stack stack = new Stack();
    stack.add(area);

    Table controls = new Table();
    controls.top().left();
    controls.pad(CONTROL_MARGIN);

    if (showResetViewButton) {
      TextButton reset = Scene2dElementFactory.createButton("Reset View", "blue-outline", 18);
      reset.addListener(
          new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
              area.resetView();
            }
          });
      controls.add(reset).padRight(CONTROL_SPACING);
    }

    controls.add().growX();

    TextButton close =
        Scene2dElementFactory.createButton(TRANSLATION.text("close"), "red-outline", 18);
    close.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
            requestClose();
          }
        });
    controls.add(close);

    stack.add(controls);
    return stack;
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    setSize(Game.windowWidth(), Game.windowHeight());
    super.draw(batch, parentAlpha);
  }

  /** Persists the local changes and asks the server to close this dialog. */
  public void requestClose() {
    flush();
    if (dialogId != null) {
      area.fireServerEvent(EVENT_CLOSE);
    }
  }

  /**
   * Diffs the live nodes against the server defaults and stores the result in the {@link
   * CanvasStore}. A shared canvas has nothing to store; the server has its changes.
   */
  public void flush() {
    if (area.shared()) return;
    List<NodeState> live = area.nodes().stream().map(CanvasNode::toState).toList();
    CanvasStore.save(
        area.canvasId(), CanvasSnapshot.changesOf(defaults, live, loadedChanges, options));
  }

  /**
   * Returns the hosted canvas viewport.
   *
   * @return the canvas area
   */
  public CanvasArea area() {
    return area;
  }

  /**
   * Returns the server provided default nodes this dialog was opened with.
   *
   * @return the default node snapshot
   */
  public CanvasSnapshot defaults() {
    return defaults;
  }

  @Override
  protected void setStage(Stage stage) {
    super.setStage(stage);
    if (stage == null) {
      flush();
    }
  }
}
