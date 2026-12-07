package feature.hud.dialogs;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import engine.Game;
import engine.input.UiActions;
import engine.utils.BaseContainerUI;
import engine.utils.Cursors;
import engine.utils.FontHelper;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import engine.utils.Tuple;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import java.util.List;
import java.util.Objects;

/**
 * A UI component that displays a black background with text messages in sequence. Messages advance
 * on click, {@link UiActions#CONFIRM} and the close key, and can fade in/out on show and hide.
 *
 * <p>With {@link #showAndHold}, the screen stays black after the last message until the dialog is
 * closed by code, e.g. while the game quits.
 */
public final class BlackFadeCutscene extends Table {

  private static final String FONT_SIZES_KEY = "font_sizes";
  private static final String FADE_IN_KEY = "fadeIn";
  private static final String FADE_OUT_KEY = "fadeOut";
  private static final String HOLD_KEY = "holdBlack";

  private static final float FADE_DURATION = 1.5f;
  private static final float TEXT_FADE_DURATION = 0.7f;
  private static final int FONT_SIZE = 32;

  private final String[] messages;
  private final int[] fontSizes;
  private final boolean fadeIn;
  private final boolean fadeOut;
  private final boolean hold;

  private int currentMessageIndex = 0;
  private Label messageLabel;
  private boolean isAnimating = false;

  private DialogContext ctx;

  /**
   * Creates a new BlackFadeCutscene.
   *
   * @param messages The list of text messages to display in sequence
   * @param fontSizes The list of font sizes corresponding to each message
   * @param fadeIn Whether to fade in when showing
   * @param fadeOut Whether to fade out when hiding
   * @param hold Whether the screen stays black after the last message
   * @param ctx The dialog context containing configuration for the cutscene
   */
  private BlackFadeCutscene(
      String[] messages,
      int[] fontSizes,
      boolean fadeIn,
      boolean fadeOut,
      boolean hold,
      DialogContext ctx) {
    this.messages = messages;
    this.fontSizes = fontSizes;
    this.fadeIn = fadeIn;
    this.fadeOut = fadeOut;
    this.hold = hold;
    this.ctx = ctx;
    createActors();
  }

  /**
   * Shows the BlackFadeCutscene with the specified parameters.
   *
   * @param messages The list of text messages to display
   * @param fadeIn Whether to fade in when showing
   * @param fadeOut Whether to fade out when hiding
   * @param onComplete Callback to run when all messages have been shown
   * @param targetIds The target entity ids this UI should be shown for
   * @return The created UIComponent
   * @throws NullPointerException if onComplete is null
   */
  public static UIComponent show(
      List<Tuple<String, Integer>> messages,
      boolean fadeIn,
      boolean fadeOut,
      Runnable onComplete,
      int... targetIds) {
    return show(messages, fadeIn, fadeOut, false, onComplete, targetIds);
  }

  /**
   * Shows the BlackFadeCutscene with explicit control over whether the user may close it.
   *
   * @param messages The list of text messages to display
   * @param fadeIn Whether to fade in when showing
   * @param fadeOut Whether to fade out when hiding
   * @param canBeClosed Whether the user may close the cutscene with the configured close key
   * @param onComplete Callback to run when all messages have been shown or the cutscene is closed
   * @param targetIds The target entity ids this UI should be shown for
   * @return The created UIComponent
   * @throws NullPointerException if onComplete is null
   */
  public static UIComponent show(
      List<Tuple<String, Integer>> messages,
      boolean fadeIn,
      boolean fadeOut,
      boolean canBeClosed,
      Runnable onComplete,
      int... targetIds) {
    Objects.requireNonNull(onComplete, "onComplete callback cannot be null");
    DialogContext ctx = context(messages, fadeIn, fadeOut, false);

    UIComponent ui = DialogFactory.show(ctx, true, canBeClosed, targetIds);

    ui.registerCallback(
        DialogContextKeys.ON_RESUME,
        data -> {
          UIUtils.closeDialog(ui, true);
          onComplete.run();
        });
    if (canBeClosed) {
      ui.registerCallback(DialogContextKeys.ON_CLOSE, data -> onComplete.run());
    }

    return ui;
  }

  /**
   * Shows the BlackFadeCutscene and keeps the screen black after the last message. The callback
   * runs once the last message faded out, the dialog stays open until it is closed by code.
   *
   * @param messages The list of text messages to display
   * @param fadeIn Whether to fade in when showing
   * @param onComplete Callback to run when all messages have been shown
   * @param targetIds The target entity ids this UI should be shown for
   * @return The created UIComponent
   * @throws NullPointerException if onComplete is null
   */
  public static UIComponent showAndHold(
      List<Tuple<String, Integer>> messages,
      boolean fadeIn,
      Runnable onComplete,
      int... targetIds) {
    Objects.requireNonNull(onComplete, "onComplete callback cannot be null");
    UIComponent ui =
        DialogFactory.show(context(messages, fadeIn, false, true), true, false, targetIds);
    ui.registerCallback(DialogContextKeys.ON_RESUME, data -> onComplete.run());
    return ui;
  }

  private static DialogContext context(
      List<Tuple<String, Integer>> messages, boolean fadeIn, boolean fadeOut, boolean hold) {
    return DialogContext.builder()
        .type(DialogType.DefaultTypes.TEXT_CUTSCENE)
        .put(DialogContextKeys.MESSAGE, messages.stream().map(Tuple::a).toArray(String[]::new))
        .put(FONT_SIZES_KEY, messages.stream().mapToInt(Tuple::b).toArray())
        .put(FADE_IN_KEY, fadeIn)
        .put(FADE_OUT_KEY, fadeOut)
        .put(HOLD_KEY, hold)
        .build();
  }

  /**
   * Shows the BlackFadeCutscene with default fade settings (both enabled).
   *
   * @param messages The list of text messages to display
   * @param onComplete Callback to run when all messages have been shown
   * @return The created UIComponent
   * @throws NullPointerException if onComplete is null
   */
  public static UIComponent show(List<Tuple<String, Integer>> messages, Runnable onComplete) {
    Objects.requireNonNull(onComplete, "onComplete callback cannot be null");
    return show(messages, true, true, onComplete);
  }

  /**
   * Builds a pause menu from the given dialog context.
   *
   * <p>On headless servers, returns a {@link HeadlessDialogGroup} placeholder.
   *
   * @param ctx The dialog context containing the message, title, and confirmation callback
   * @return A fully configured pause menu or HeadlessDialogGroup
   */
  public static Group build(DialogContext ctx) {
    String[] messages = ctx.require(DialogContextKeys.MESSAGE, String[].class);
    int[] fontSizes = ctx.require(FONT_SIZES_KEY, int[].class);
    boolean fadeIn = ctx.find(FADE_IN_KEY, Boolean.class).orElse(true);
    boolean fadeOut = ctx.find(FADE_OUT_KEY, Boolean.class).orElse(true);
    boolean hold = ctx.find(HOLD_KEY, Boolean.class).orElse(false);

    // On headless server, return a placeholder
    if (Game.isHeadless()) {
      return new HeadlessDialogGroup();
    }

    BlackFadeCutscene cutscene =
        new BlackFadeCutscene(messages, fontSizes, fadeIn, fadeOut, hold, ctx);
    BaseContainerUI container = new BaseContainerUI(cutscene, true, false);
    Runnable advance =
        () -> {
          if (!cutscene.isAnimating) cutscene.advanceMessage();
        };
    UIUtils.onCloseRequest(container, advance);
    UIUtils.onUiAction(container, UiActions.CONFIRM, advance);
    return container;
  }

  private void createActors() {
    setBackground(UIUtils.defaultSkin().newDrawable("white", Color.BLACK));

    this.setTouchable(Touchable.enabled);

    // Create centered message label
    messageLabel = Scene2dElementFactory.createLabel("", FontSpec.of(FONT_SIZE, Color.WHITE));
    messageLabel.setAlignment(Align.center);
    messageLabel.setWrap(true);
    this.add(messageLabel).width(Game.windowWidth() * 0.5f).center();

    // Add click listener to advance messages
    this.addListener(
        new ClickListener(Input.Buttons.LEFT) {
          @Override
          public void clicked(InputEvent event, float x, float y) {
            if (!isAnimating) {
              advanceMessage();
            }
          }
        });

    // Initial setup
    if (fadeIn) {
      this.getColor().a = 0f;
      messageLabel.getColor().a = 0f;
      this.addAction(
          Actions.sequence(Actions.fadeIn(FADE_DURATION), Actions.run(this::showCurrentMessage)));
    } else {
      messageLabel.getColor().a = 0f;
      showCurrentMessage();
    }
  }

  private void showCurrentMessage() {
    if (currentMessageIndex < messages.length) {
      isAnimating = true;
      String text = messages[currentMessageIndex];
      int fontSize = fontSizes[currentMessageIndex];
      Label.LabelStyle style = messageLabel.getStyle();
      style.font = FontHelper.getFont(FontSpec.of(fontSize));
      messageLabel.setStyle(style);
      messageLabel.setText(text);
      messageLabel.addAction(
          Actions.sequence(
              Actions.fadeIn(TEXT_FADE_DURATION), Actions.run(() -> isAnimating = false)));
    }
  }

  private void advanceMessage() {
    currentMessageIndex++;

    if (currentMessageIndex < messages.length) {
      // Fade out current message, then show next
      isAnimating = true;
      messageLabel.addAction(
          Actions.sequence(
              Actions.fadeOut(TEXT_FADE_DURATION), Actions.run(this::showCurrentMessage)));
    } else {
      // All messages shown, complete the cutscene
      completeCutscene();
    }
  }

  private void completeCutscene() {
    isAnimating = true;
    if (hold) {
      // Only the text fades, the screen stays black until the dialog is closed by code.
      messageLabel.addAction(
          Actions.sequence(
              Actions.fadeOut(TEXT_FADE_DURATION),
              Actions.run(() ->
                  DialogCallbackResolver.createButtonCallback(
                          ctx.dialogId(), DialogContextKeys.ON_RESUME)
                      .accept(null))));
    } else if (fadeOut) {
      // Fade out text first, then fade out background, then run callback
      messageLabel.addAction(Actions.fadeOut(TEXT_FADE_DURATION));
      this.addAction(
          Actions.sequence(
              Actions.delay(TEXT_FADE_DURATION),
              Actions.fadeOut(FADE_DURATION),
              Actions.run(() -> {
                DialogCallbackResolver.createButtonCallback(
                        ctx.dialogId(), DialogContextKeys.ON_RESUME)
                    .accept(null);
              })));
    } else {
      DialogCallbackResolver.createButtonCallback(ctx.dialogId(), DialogContextKeys.ON_RESUME)
          .accept(null);
    }
  }

  @Override
  public void act(float delta) {
    super.act(delta);
    setUserObject(isAnimating ? Cursors.WAIT : Cursors.INTERACT);
    // Update label width on resize
    if (this.getCell(messageLabel) != null) {
      this.getCell(messageLabel).width(Game.windowWidth() * 0.5f);
    }
  }
}
