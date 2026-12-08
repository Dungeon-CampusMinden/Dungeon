package rooms.christmaskita.prefabs;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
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
import com.badlogic.gdx.utils.TimeUtils;
import engine.Entity;
import engine.Game;
import engine.sound.Sounds;
import engine.utils.BaseContainerUI;
import engine.utils.FontSpec;
import engine.utils.Scene2dElementFactory;
import engine.utils.components.draw.TextureMap;
import engine.utils.components.path.SimpleIPath;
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
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import rooms.christmaskita.KitaSounds;
import rooms.christmaskita.KitaText;

/**
 * Tells a player about a new item: a short sound and a card "Neu im Rucksack: …" with the item's
 * icon above the bottom edge; the icon then flies to the corner and fades. Cards of items received
 * in quick succession follow one another.
 *
 * <p>The server shows the card only to the receiving player, see {@link #show}. Items handed over
 * by prefabs announce themselves through {@link KitaPrefabs#give}, items picked up from the floor
 * through {@link #watchPickups}. Items laid into a receptacle, given back after a wrong try or
 * restored from a save game make no card.
 */
public final class ItemNotice {

  private static final String KEY_TEXT = "christmasKita.item-notice.text";
  private static final String KEY_ICON = "christmasKita.item-notice.icon";
  private static final String FONT = "fonts/Roboto-Bold.ttf";
  private static final String FALLBACK_ICON = "items/rpg/item_sack.png";
  private static final float ICON_SIZE = 48f;
  private static final float BOTTOM_MARGIN = 120f;
  private static final float FADE_SECONDS = 0.2f;
  private static final float SHOW_SECONDS = 1.6f;
  private static final float FLY_SECONDS = 0.7f;
  // The transport dialog only carries the card to the client, which then shows it on its own.
  private static final long TRANSPORT_MILLIS = 1_000;
  private static final Set<InventoryComponent> WATCHED =
      Collections.newSetFromMap(new WeakHashMap<>());
  // When the last queued card is gone on this client; later cards wait until then.
  private static long freeAt;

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
   * Shows the card of a new item to one player.
   *
   * @param who receiving player
   * @param item the new item
   */
  static void show(Entity who, Item item) {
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
    Stage stage = Game.stage().orElse(null);
    if (stage != null) stage.addActor(card(stage, text, context.require(KEY_ICON, String.class)));
    return new HeadlessDialogGroup();
  }

  private static BaseContainerUI card(Stage stage, String text, String iconPath) {
    Table card = new Table(UIUtils.defaultSkin());
    card.setBackground("window_background_big");
    card.pad(10f, 14f, 10f, 18f);
    Image icon = new Image(texture(iconPath));
    icon.setScaling(Scaling.fit);
    card.add(icon).size(ICON_SIZE).padRight(10f);
    card.add(Scene2dElementFactory.createLabel(text, FontSpec.of(FONT, 20, Color.BLACK)));
    card.pack();
    BaseContainerUI container =
        new BaseContainerUI(card, Align.bottom, 0f, BOTTOM_MARGIN, false, false);
    container.setTouchable(Touchable.disabled);
    container.getColor().a = 0f;
    long now = TimeUtils.millis();
    float wait = Math.max(0f, (freeAt - now) / 1000f);
    freeAt = now + (long) ((wait + FADE_SECONDS + SHOW_SECONDS + FLY_SECONDS) * 1000f);
    container.addAction(
        Actions.sequence(
            Actions.delay(wait),
            Actions.run(() -> Sounds.playUi(KitaSounds.ITEM)),
            Actions.fadeIn(FADE_SECONDS),
            Actions.delay(SHOW_SECONDS),
            Actions.run(() -> fly(stage, icon)),
            Actions.fadeOut(FLY_SECONDS / 2f),
            Actions.removeActor()));
    return container;
  }

  // A copy of the icon leaves the card and shrinks into the lower right corner.
  private static void fly(Stage stage, Image icon) {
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

  private static Texture texture(String path) {
    Texture texture = TextureMap.instance().textureAt(new SimpleIPath(path));
    return texture != null
        ? texture
        : TextureMap.instance().textureAt(new SimpleIPath(FALLBACK_ICON));
  }
}
