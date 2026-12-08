package rooms.christmaskita.prefabs;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import engine.Entity;
import engine.Game;
import engine.sound.Sounds;
import engine.utils.BaseContainerUI;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
import feature.achievements.AchievementPopupSystem;
import feature.components.InventoryComponent;
import feature.components.ItemComponent;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogType;
import feature.hud.dialogs.HeadlessDialogGroup;
import feature.inventory.Item;
import feature.inventory.items.HintItem;
import feature.prefabs.ItemArtifact;
import feature.systems.EventScheduler;
import java.util.BitSet;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import rooms.christmaskita.KitaSounds;
import rooms.christmaskita.KitaText;

/**
 * Tells a player about a new item: a short sound and a card "Neu im Rucksack: …" with the item's
 * icon above the bottom edge; the icon then flies to the corner and fades. The cards wait in the
 * queue of the {@link AchievementPopupSystem}, so cards of items received in quick succession
 * follow one another.
 *
 * <p>The server shows the card only to the receiving player, see {@link #show}. Items handed over
 * by prefabs announce themselves through {@link KitaPrefabs#give}, items picked up from the floor
 * through {@link #watchPickups}. Items laid into a receptacle, given back after a wrong try or
 * restored from a save game make no card, and every item makes its card only once.
 */
public final class ItemNotice {

  private static final String KEY_TEXT = "christmasKita.item-notice.text";
  private static final String KEY_ICON = "christmasKita.item-notice.icon";
  private static final String FONT = "fonts/Roboto-Bold.ttf";
  private static final float ICON_SIZE = 48f;
  private static final float BOTTOM_MARGIN = 120f;
  private static final float FADE_SECONDS = 0.2f;
  private static final float SHOW_SECONDS = 1.6f;
  private static final float FLY_SECONDS = 0.7f;
  // The transport dialog only carries the card to the client, which then shows it on its own.
  private static final long TRANSPORT_MILLIS = 1_000;
  private static final long CARD_MILLIS = 2_200;
  private static final Set<InventoryComponent> WATCHED =
      Collections.newSetFromMap(new WeakHashMap<>());
  // Items that had their card; dropping and picking one up again makes no second card.
  private static final Set<Item> ANNOUNCED = Collections.newSetFromMap(new WeakHashMap<>());

  private enum Type implements DialogType {
    ITEM_NOTICE;

    @Override
    public String type() {
      return "christmasKita.item-notice";
    }
  }

  private ItemNotice() {}

  /** Registers the card; called by {@link KitaPrefabs#register()} in every runtime. */
  static void register() {
    DialogFactory.register(Type.ITEM_NOTICE, ItemNotice::build);
  }

  /**
   * Shows the card of a new item to one player, unless the item had its card before. The name
   * travels as the item's untranslated name key, which the client resolves; all Kita items are
   * {@link HintItem}s and keep it in their data. Other items fall back to their name in the
   * server's language.
   *
   * @param who receiving player
   * @param item the new item
   */
  static void show(Entity who, Item item) {
    if (!ANNOUNCED.add(item)) return;
    String name = item.itemData().getOrDefault(HintItem.DATA_KEY_NAME, item.displayName());
    DialogContext context =
        DialogContext.builder()
            .type(Type.ITEM_NOTICE)
            .center(false)
            .put(KEY_TEXT, KitaText.key("arcade.new-item", name))
            .put(KEY_ICON, KitaPrefabs.icon(ItemArtifact.of(item)))
            .build();
    UIComponent ui = DialogFactory.show(context, false, false, who.id());
    EventScheduler.scheduleAction(() -> UIUtils.closeDialog(ui, true), TRANSPORT_MILLIS);
  }

  /**
   * Announces the items a player picks up from the floor from now on; calling it again for the same
   * player does nothing. Only items that still lie in the level count, so items moved between slots
   * or restored from a save game make no card.
   *
   * @param player player to watch
   */
  public static void watchPickups(Entity player) {
    player
        .fetch(InventoryComponent.class)
        .filter(WATCHED::add)
        .ifPresent(inventory ->
            inventory.onItemAdded(
                inventory
                    .onItemAdded()
                    .andThen(item -> {
                      if (lyingInLevel(item)) show(player, item);
                    })));
  }

  // Item#collect removes the world entity only after the item reached the inventory.
  private static boolean lyingInLevel(Item item) {
    return Game.levelEntities(Set.of(ItemComponent.class))
        .anyMatch(
            entity -> entity.fetch(ItemComponent.class).map(c -> c.item() == item).orElse(false));
  }

  private static Group build(DialogContext context) {
    String text =
        Game.localization()
            .getCurrentTranslator()
            .translate(context.require(KEY_TEXT, String.class));
    if (Game.isHeadless()) return new HeadlessDialogGroup("", text);
    String icon = context.require(KEY_ICON, String.class);
    Game.system(
        AchievementPopupSystem.class,
        system -> system.enqueue(Type.ITEM_NOTICE.type(), CARD_MILLIS, () -> card(text, icon)));
    return new HeadlessDialogGroup();
  }

  private static BaseContainerUI card(String text, String iconPath) {
    Table card = new Table(UIUtils.defaultSkin());
    card.setBackground("window_background_big");
    card.pad(10f, 14f, 10f, 18f);
    Image icon = new Image(visible(TextureMap.instance().textureAt(new SimpleIPath(iconPath))));
    icon.setScaling(Scaling.fit);
    card.add(icon).size(ICON_SIZE).padRight(10f);
    card.add(Scene2dElementFactory.createLabel(text, FontSpec.of(FONT, 20, Color.BLACK)));
    card.pack();
    BaseContainerUI container =
        new BaseContainerUI(card, Align.bottom, 0f, BOTTOM_MARGIN, false, false);
    container.setTouchable(Touchable.disabled);
    container.getColor().a = 0f;
    Sounds.playUi(KitaSounds.ITEM);
    container.addAction(
        Actions.sequence(
            Actions.fadeIn(FADE_SECONDS),
            Actions.delay(SHOW_SECONDS),
            Actions.run(() -> fly(icon)),
            Actions.fadeOut(FLY_SECONDS / 2f)));
    return container;
  }

  // The opaque part of an icon: world sprites can sit small on a larger transparent area, such as
  // the office key, which would look tiny on the card.
  private static TextureRegion visible(Texture texture) {
    int width = texture.getWidth();
    BitSet opaque = TextureMap.instance().opaquePixels(texture).orElse(null);
    if (opaque == null || opaque.isEmpty()) return new TextureRegion(texture);
    int left = width;
    int right = 0;
    int top = opaque.nextSetBit(0) / width;
    int bottom = opaque.previousSetBit(opaque.length()) / width;
    for (int pixel = opaque.nextSetBit(0); pixel >= 0; pixel = opaque.nextSetBit(pixel + 1)) {
      left = Math.min(left, pixel % width);
      right = Math.max(right, pixel % width);
    }
    return new TextureRegion(texture, left, top, right - left + 1, bottom - top + 1);
  }

  // A copy of the icon leaves the card and shrinks into the lower right corner.
  private static void fly(Image icon) {
    Stage stage = icon.getStage();
    Vector2 start = icon.localToStageCoordinates(new Vector2(0f, 0f));
    Image flying = new Image(icon.getDrawable());
    flying.setScaling(Scaling.fit);
    flying.setBounds(start.x, start.y, icon.getWidth(), icon.getHeight());
    flying.setOrigin(Align.center);
    flying.setTouchable(Touchable.disabled);
    stage.addActor(flying);
    flying.addAction(
        Actions.sequence(
            Actions.parallel(
                Actions.moveTo(
                    stage.getWidth() - ICON_SIZE - 24f, 24f, FLY_SECONDS, Interpolation.pow2In),
                Actions.scaleTo(0.4f, 0.4f, FLY_SECONDS),
                Actions.sequence(
                    Actions.delay(FLY_SECONDS * 0.6f), Actions.fadeOut(FLY_SECONDS * 0.4f))),
            Actions.removeActor()));
  }
}
