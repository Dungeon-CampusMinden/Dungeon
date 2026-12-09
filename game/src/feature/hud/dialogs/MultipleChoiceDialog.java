package feature.hud.dialogs;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import engine.Game;
import engine.input.UiActions;
import engine.language.Translation;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.utils.BaseContainerUI;
import engine.utils.FontSpec;
import feature.hud.UIUtils;
import feature.hud.elements.RichLabel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Package-private builder for multiple choice dialogs.
 *
 * <p>Renders a {@link DialogScriptView} (parsed from a single dialog script string via {@link
 * DialogScript}) as the question content, with an optional title above and a vertical list of
 * individually styled selection boxes that appear once the script has finished playing. A script
 * with a block image ({@code [img-block ...]}) keeps the boxes inside its window, under the image
 * and the text.
 *
 * <p>Behaviour:
 *
 * <ul>
 *   <li>While the script is still revealing pages, clicks anywhere, {@link
 *       engine.input.UiActions#CLOSE} and {@link engine.input.UiActions#CONFIRM} advance the script
 *       view, exactly like a {@link DialogDialog}.
 *   <li>Once the last page's text has been fully revealed, the option rows slide in. After that,
 *       clicks outside the option rows are ignored (they do not confirm anything); option rows are
 *       hover-/click-selectable and confirm immediately on click.
 *   <li>With {@link DialogContextKeys#MULTIPLE_SELECTION}, option rows show a checkbox and toggle
 *       on click instead. An additional confirm row submits all checked option values as a {@link
 *       DialogResponseMessage.StringList}; it does nothing while no option is checked.
 *   <li>{@link engine.input.UiActions#NAV_UP} and {@code NAV_DOWN} move between options; {@code
 *       CONFIRM} activates the highlighted row while choices are active, otherwise it advances the
 *       script.
 *   <li>Once the choices are active, {@link engine.input.UiActions#CLOSE} picks the cancel option
 *       of a dialog that has one.
 * </ul>
 */
final class MultipleChoiceDialog {

  private static final String TITLE_DEFAULT = "";
  private static final String T_CANCEL = "cancel";
  private static final String T_CONFIRM = "confirm";
  private static final String CHECKBOX_OFF = "check_square_grey";
  private static final String CHECKBOX_ON = "check_square_grey_checkmark";
  private static final float CHECKBOX_SIZE = 24;
  private static final float CHECKBOX_GAP = 12;
  private static final Translation trans = new Translation("dialog.multiple_choice_dialog");
  private static final float MAIN_BOX_PAD = 20;
  private static final float OPTION_WIDTH = DialogScriptView.FULL_TEXT_WIDTH + MAIN_BOX_PAD * 2;
  private static final float OPTION_PAD = 16;
  private static final float GAP = 4;

  private static final FontSpec OPTION_FONT_NORMAL =
      FontSpec.of("fonts/Roboto-SemiBold.ttf", 18, Color.BLACK);
  private static final FontSpec OPTION_FONT_SELECTED = OPTION_FONT_NORMAL.withColor(Color.WHITE);

  /** Prefixes options with their letter, set through {@link DialogFactory#letterChoiceOptions}. */
  static boolean letterOptions;

  private static final float SLIDE_DISTANCE = 60;
  private static final float SLIDE_DURATION = 0.3f;
  private static final float SLIDE_STAGGER = 0.05f;

  private MultipleChoiceDialog() {}

  /**
   * Builds a multiple choice dialog from the given context.
   *
   * <p>On headless servers, returns a {@link HeadlessDialogGroup} placeholder.
   *
   * @param ctx The dialog context.
   * @return The created dialog Group or HeadlessDialogGroup.
   */
  static Group build(DialogContext ctx) {
    String title = ctx.find(DialogContextKeys.TITLE, String.class).orElse(TITLE_DEFAULT);
    String script = ctx.replacePlaceholders(ctx.require(DialogContextKeys.DIALOG, String.class));
    ChoiceOptions choiceOptions = ctx.require(DialogContextKeys.OPTIONS, ChoiceOptions.class);
    List<ChoiceOption> options = choiceOptions.values();
    if (ctx.find(DialogContextKeys.PLACEHOLDERS, String[].class).isPresent()) {
      options =
          options.stream()
              .map(option ->
                  ChoiceOption.of(ctx.replacePlaceholders(option.label()), option.value()))
              .toList();
    }
    if (script.isBlank()) {
      throw new DialogCreationException("MultipleChoiceDialog requires a non-blank dialog script");
    }
    boolean multipleSelection =
        ctx.find(DialogContextKeys.MULTIPLE_SELECTION, Boolean.class).orElse(false);
    boolean canCancel = ctx.find(DialogContextKeys.CAN_CANCEL, Boolean.class).orElse(false);
    String cancelLabel = trans.text(T_CANCEL);
    String confirmLabel = trans.text(T_CONFIRM);

    if (Game.isHeadless()) {
      List<DialogEntry> entries =
          DialogScript.parseNonEmpty(script, () -> "MultipleChoiceDialog script produced no pages");
      List<String> allButtons = new ArrayList<>();
      for (ChoiceOption opt : options) allButtons.add(opt.label());
      if (multipleSelection) allButtons.add(confirmLabel);
      if (canCancel) allButtons.add(cancelLabel);
      return new HeadlessDialogGroup(
          title, DialogScript.toHeadlessText(entries), allButtons.toArray(new String[0]));
    }

    return buildDialog(
        title, script, options, multipleSelection, confirmLabel, canCancel, cancelLabel, ctx);
  }

  /**
   * Builds the Scene2D UI: header (optional title + script view) + option rows.
   *
   * @param title The dialog window title (may be blank for no title).
   * @param script Dialog script string consumed by {@link DialogScriptView}.
   * @param options The list of selectable options.
   * @param multipleSelection Whether options toggle and a confirm row submits them.
   * @param confirmLabel The label for the confirm row (ignored without multiple selection).
   * @param canCancel Whether to append a cancel option.
   * @param cancelLabel The label for the cancel option (ignored if canCancel is false).
   * @param ctx The dialog context.
   * @return The configured UI wrapped in a BaseContainerUI.
   */
  private static Group buildDialog(
      String title,
      String script,
      List<ChoiceOption> options,
      boolean multipleSelection,
      String confirmLabel,
      boolean canCancel,
      String cancelLabel,
      DialogContext ctx) {

    Skin skin = UIUtils.defaultSkin();

    // Build the full list of entries (options + optional confirm + optional cancel)
    List<ChoiceOption> allEntries = new ArrayList<>(options);
    if (multipleSelection) {
      allEntries.add(ChoiceOption.of(confirmLabel));
    }
    int confirmIndex = multipleSelection ? allEntries.size() - 1 : -1;
    if (canCancel) {
      allEntries.add(ChoiceOption.of(cancelLabel));
    }
    int cancelIndex = canCancel ? allEntries.size() - 1 : -1;
    boolean[] checked = new boolean[options.size()];
    List<Image> checkboxes = new ArrayList<>();
    IntConsumer activate =
        index -> {
          if (multipleSelection && index < options.size()) {
            checked[index] = !checked[index];
            checkboxes
                .get(index)
                .setDrawable(skin.getDrawable(checked[index] ? CHECKBOX_ON : CHECKBOX_OFF));
          } else if (index == confirmIndex) {
            confirmChecked(options, checked, ctx);
          } else {
            confirmSelection(index, allEntries, cancelIndex, ctx);
          }
        };

    Drawable bgNormal = paddedDrawable(skin.getDrawable("generic-area"), OPTION_PAD);
    Drawable bgSelected = paddedDrawable(skin.getDrawable("blue_square_depth_flat"), OPTION_PAD);
    String headerDrawableName =
        title.isBlank() ? "window_background_big" : "window_background_big_blue";
    Drawable headerBg = paddedDrawable(skin.getDrawable(headerDrawableName), MAIN_BOX_PAD);

    // Root vertical table
    Table root = new Table();
    root.defaults().maxWidth(OPTION_WIDTH);

    // Header box: optional title + the script view
    Table header = new Table();
    header.setBackground(headerBg);

    if (!title.isBlank()) {
      headerBg.setTopHeight(12);
      // Dialog titles are status labels, not dialogue content; reveal them immediately.
      RichLabel titleLabel = new RichLabel(title, DialogDesign.DIALOG_FONT_SPEC_TITLE, false);
      header.add(titleLabel).center().padBottom(18).row();
    }

    DialogScriptView scriptView = new DialogScriptView(script);
    // Keep MCD's header content slightly inset when a speaker column is present.
    scriptView.setSpeakerColumnPadLeft(10f);
    // Below a block image the window is tall, so loose rows would hang over the map; the rows
    // then stay inside the window, under the image and the text. The tag is the one RichLabelParser
    // turns into a block image; the script view does not expose its parsed parts.
    boolean rowsInWindow = script.contains("[img-block");
    Table rowParent = rowsInWindow ? header : root;
    float rowWidth = rowsInWindow ? DialogScriptView.FULL_TEXT_WIDTH : OPTION_WIDTH;
    header.add(scriptView).padBottom(rowsInWindow ? OPTION_PAD : 0).row();

    root.add(header).padBottom(rowsInWindow ? 0 : GAP).row();

    // Option rows
    final int[] selectedIndex = {-1};
    final List<Table> rowTables = new ArrayList<>();
    final List<RichLabel> rowLabels = new ArrayList<>();
    final boolean[] choicesActive = {false};

    for (int i = 0; i < allEntries.size(); i++) {
      ChoiceOption entry = allEntries.get(i);

      Table row = new SlideTable();
      row.setBackground(bgNormal);
      // Disabled until choices become active so clicks during script playback don't confirm.
      row.setTouchable(Touchable.disabled);

      String text =
          letterOptions && i < options.size()
              ? DialogFactory.choiceLetter(i) + "   " + entry.label()
              : entry.label();
      RichLabel label = new RichLabel(text, OPTION_FONT_NORMAL);

      float maxLabelWidth = rowWidth - OPTION_PAD * 2;
      if (multipleSelection && i < options.size()) {
        Image checkbox = new Image(skin.getDrawable(CHECKBOX_OFF));
        checkboxes.add(checkbox);
        row.add(checkbox).size(CHECKBOX_SIZE).padRight(CHECKBOX_GAP);
        maxLabelWidth -= CHECKBOX_SIZE + CHECKBOX_GAP;
      }
      float naturalLabelWidth = label.getPrefWidth();

      if (naturalLabelWidth > maxLabelWidth) {
        label.setWrap(true);
        row.add(label).width(maxLabelWidth).left();
      } else {
        row.add(label).left();
      }

      rowTables.add(row);
      rowLabels.add(label);

      final int idx = i;

      // Click listener: confirm immediately; hover to select; exit to clear
      row.addListener(
          new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
              activate.accept(idx);
              return true;
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
              if (pointer == -1) {
                updateSelection(idx, selectedIndex, rowTables, rowLabels, bgNormal, bgSelected);
              }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
              if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(row))) {
                updateSelection(-1, selectedIndex, rowTables, rowLabels, bgNormal, bgSelected);
              }
            }
          });

      rowParent
          .add(row)
          .maxWidth(rowWidth)
          .left()
          .padBottom(i < allEntries.size() - 1 ? GAP : 0)
          .row();
    }

    // Click on the script view (or anywhere on the root that isn't an option row) advances the
    // script while it is still playing. Once choices are active, these listeners become no-ops;
    // option rows handle their own clicks via their per-row listeners.
    InputListener advanceListener =
        new InputListener() {
          @Override
          public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            if (choicesActive[0]) return false;
            scriptView.advance();
            return true;
          }
        };
    scriptView.addListener(advanceListener);
    root.addListener(advanceListener);

    root.setTouchable(Touchable.enabled);

    // Hide all option rows initially; they slide in once the script's last page is revealed.
    for (Table row : rowTables) {
      row.getColor().a = 0f;
    }

    scriptView.setOnLastPageRevealed(() -> {
      choicesActive[0] = true;
      for (Table row : rowTables) {
        row.setTouchable(Touchable.enabled);
      }
      startOptionSlideIn(rowTables);
    });

    root.pack();

    BaseContainerUI container =
        new BaseContainerUI(root) {
          @Override
          protected void setStage(Stage stage) {
            super.setStage(stage);
            if (stage == null) {
              scriptView.disposeCache();
            }
          }
        };
    UIUtils.onCloseRequest(
        container,
        () -> {
          if (!choicesActive[0]) scriptView.advance();
          else if (canCancel) activate.accept(cancelIndex);
        });
    UIUtils.onUiAction(
        container,
        UiActions.CONFIRM,
        () -> {
          if (!choicesActive[0]) scriptView.advance();
          else if (selectedIndex[0] >= 0) activate.accept(selectedIndex[0]);
        });
    int total = allEntries.size();
    UIUtils.onUiAction(
        container,
        UiActions.NAV_UP,
        () -> {
          if (!choicesActive[0] || total == 0) return;
          int next = selectedIndex[0] <= 0 ? total - 1 : selectedIndex[0] - 1;
          updateSelection(next, selectedIndex, rowTables, rowLabels, bgNormal, bgSelected);
        });
    UIUtils.onUiAction(
        container,
        UiActions.NAV_DOWN,
        () -> {
          if (!choicesActive[0] || total == 0) return;
          int next = selectedIndex[0] >= total - 1 ? 0 : selectedIndex[0] + 1;
          updateSelection(next, selectedIndex, rowTables, rowLabels, bgNormal, bgSelected);
        });
    return container;
  }

  /**
   * Updates the visual selection state to highlight the given index. Pass -1 to clear selection.
   *
   * @param newIndex The index to select, or -1 to clear.
   * @param selectedIndex Mutable array holding current selection.
   * @param rowTables All row Table actors.
   * @param rowLabels All row RichLabel actors.
   * @param bgNormal Normal background drawable.
   * @param bgSelected Selected background drawable.
   */
  private static void updateSelection(
      int newIndex,
      int[] selectedIndex,
      List<Table> rowTables,
      List<RichLabel> rowLabels,
      Drawable bgNormal,
      Drawable bgSelected) {

    // Deselect old
    if (selectedIndex[0] >= 0 && selectedIndex[0] < rowTables.size()) {
      int old = selectedIndex[0];
      rowTables.get(old).setBackground(bgNormal);
      rowLabels.get(old).setFontSpec(OPTION_FONT_NORMAL);
    }

    // Select new
    selectedIndex[0] = newIndex;
    if (newIndex >= 0 && newIndex < rowTables.size()) {
      rowTables.get(newIndex).setBackground(bgSelected);
      rowLabels.get(newIndex).setFontSpec(OPTION_FONT_SELECTED);
    }
  }

  /**
   * Starts the staggered slide-in animation for all option rows.
   *
   * @param rowTables the option row tables to animate
   */
  private static void startOptionSlideIn(List<Table> rowTables) {
    for (int i = 0; i < rowTables.size(); i++) {
      SlideTable row = (SlideTable) rowTables.get(i);
      float delay = i * SLIDE_STAGGER;
      row.slideOffsetX = SLIDE_DISTANCE;
      row.getColor().a = 0f;
      row.addAction(
          Actions.sequence(
              Actions.delay(delay),
              Actions.parallel(
                  Actions.fadeIn(SLIDE_DURATION, Interpolation.fastSlow),
                  new TemporalAction(SLIDE_DURATION, Interpolation.fastSlow) {
                    @Override
                    protected void update(float percent) {
                      row.slideOffsetX = SLIDE_DISTANCE * (1f - percent);
                    }
                  })));
    }
  }

  /**
   * Creates a copy of a drawable with custom uniform padding. This ensures that when the drawable
   * is used as a {@link Table} background, the table's padding comes from our override rather than
   * the original drawable's built-in nine-patch padding.
   *
   * @param source The original drawable.
   * @param pad The uniform padding to apply on all sides.
   * @return A new drawable with the specified padding.
   */
  private static Drawable paddedDrawable(Drawable source, float pad) {
    Drawable copy;
    if (source instanceof NinePatchDrawable npd) {
      copy = new NinePatchDrawable(npd);
    } else if (source instanceof TextureRegionDrawable trd) {
      copy = new TextureRegionDrawable(trd);
    } else {
      // Fallback: mutate the source directly (safe if skin drawables aren't reused elsewhere)
      copy = source;
    }
    copy.setLeftWidth(pad);
    copy.setRightWidth(pad);
    copy.setTopHeight(pad);
    copy.setBottomHeight(pad);
    return copy;
  }

  /**
   * Confirms the selection at the given index, invoking the appropriate callback.
   *
   * @param index The selected index.
   * @param entries All choice entries.
   * @param cancelIndex The cancel entry index, or -1.
   * @param ctx The dialog context.
   */
  private static void confirmSelection(
      int index, List<ChoiceOption> entries, int cancelIndex, DialogContext ctx) {
    if (index == cancelIndex) {
      DialogCallbackResolver.createButtonCallback(ctx.dialogId(), DialogContextKeys.ON_CANCEL)
          .accept(null);
    } else {
      DialogCallbackResolver.createButtonCallback(
              ctx.dialogId(), DialogContextKeys.ON_OPTION_SELECTED)
          .accept(new DialogResponseMessage.StringValue(entries.get(index).value()));
    }
  }

  /**
   * Submits the values of all checked options in option order. Does nothing while no option is
   * checked.
   *
   * @param options The selectable options.
   * @param checked The checked state per option.
   * @param ctx The dialog context.
   */
  private static void confirmChecked(
      List<ChoiceOption> options, boolean[] checked, DialogContext ctx) {
    List<String> values = new ArrayList<>();
    for (int i = 0; i < options.size(); i++) {
      if (checked[i]) values.add(options.get(i).value());
    }
    if (values.isEmpty()) return;
    DialogCallbackResolver.createButtonCallback(
            ctx.dialogId(), DialogContextKeys.ON_OPTION_SELECTED)
        .accept(new DialogResponseMessage.StringList(values.toArray(new String[0])));
  }

  /**
   * A Table subclass that supports a horizontal draw-time offset for slide-in animations. This
   * avoids conflicts with the parent Table's layout, which resets child positions each frame.
   */
  private static class SlideTable extends Table {
    /** Horizontal draw offset in pixels. Positive values shift the row to the right. */
    float slideOffsetX;

    @Override
    public void draw(Batch batch, float parentAlpha) {
      float origX = getX();
      setX(origX + slideOffsetX);
      super.draw(batch, parentAlpha);
      setX(origX);
    }
  }
}
