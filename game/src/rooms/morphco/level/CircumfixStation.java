package rooms.morphco.level;

import com.badlogic.gdx.math.MathUtils;
import engine.Entity;
import engine.Game;
import engine.network.codec.Attributes;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.sound.Sounds;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.emote.Emote;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogFeedbackRouter;
import feature.hud.dialogs.DialogState;
import feature.inventory.Item;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import rooms.morphco.items.CircumfixFragmentItem;
import rooms.morphco.items.CircumfixMagazineItem;
import rooms.morphco.puzzles.CircumfixPuzzle;
import rooms.morphco.ui.MorphCoDialogs;
import rooms.morphco.util.MorphCoAchievements;
import rooms.morphco.util.MorphCoSounds;
import rooms.morphco.util.MorphCoText;
import rooms.morphco.util.MorphCoTracking;

/**
 * The circumfixes of A-12.
 *
 * <p>Error 204 took the circumfixes of A-12 apart; their six parts lie in the pile of odds and
 * ends. At the assembly station they become {ge- ... -e}, {be- ... -ig} and {ge- ... -en} again.
 * After the last one the station hands out the full magazine, which the players carry to A-12; its
 * lever only moves with the magazine. While nobody carries the magazine and A-12 lacks it, the
 * station hands out a new one, so a magazine lost with a player comes back. The parts live in the
 * inventory of the player who took them; the station shows and uses the parts of all connected
 * players, since the circumfixes belong to the team. In the close-up of the pile the players dig
 * for the parts and take them one at a time. The pile holds every part that is neither assembled
 * nor carried by a connected player, so parts lost with a player who left or with a loaded savegame
 * come back. A player who enters the game, including one who rejoins, carries no parts. The station
 * stays open after an assembly and shows the result itself.
 */
final class CircumfixStation {

  private static final String STATION = "world.a12.station-title";
  private static final String PILE = "world.a12.pile-title";

  // The places of all parts in the pile, see MorphCoDialogs.PILE_SLOTS.
  private static final int ALL_SLOTS = (1 << CircumfixPuzzle.PILE.size()) - 1;

  private final MorphCoLevel level;
  private final MorphCoState state;
  // The pile looks the same for every player.
  private final int pileSeed = MathUtils.random.nextInt();

  CircumfixStation(MorphCoLevel level) {
    this.level = level;
    this.state = level.state();
  }

  /** Creates the pile, the station and the boxes next to it. */
  void spawn() {
    MorphCoObjects.onInteract("pile", (self, player) -> pile(player));
    MorphCoObjects.onInteract("station", (self, player) -> station(player));
    for (int index = 0; index < 2; index++) {
      MorphCoObjects.onInteract(
          "boxes" + index, (self, player) -> MorphCoProps.note(player, "world.a12.boxes"));
    }
  }

  private void pile(Entity player) {
    List<CircumfixPuzzle.Fragment> parts = inPile(state, Game.allPlayers());
    if (parts.isEmpty()) {
      MorphCoProps.popup(player, PILE, "world.a12.pile-empty");
      return;
    }
    DialogContext context =
        DialogContext.builder()
            .type(MorphCoDialogs.PILE)
            .put(MorphCoDialogs.HEAP_SEED, pileSeed)
            .build();
    UIComponent ui = DialogFactory.show(context, player.id());
    // Parts that came back since the last look show in every open pile.
    pileSlots(ui);
    ui.registerCallback(
        MorphCoDialogs.SUBMIT,
        payload -> {
          if (payload instanceof DialogResponseMessage.StringValue(String slot)
              && slot.matches("\\d")
              && Integer.parseInt(slot) < CircumfixPuzzle.PILE.size()) {
            take(player, ui, Integer.parseInt(slot));
          }
        });
  }

  // The part leaves every open pile; another player may have been faster, a full inventory keeps
  // none.
  private void take(Entity player, UIComponent pile, int slot) {
    CircumfixPuzzle.Fragment part = CircumfixPuzzle.PILE.get(slot);
    int slots = pileSlots(pile);
    if ((slots & 1 << slot) == 0) {
      answer(player, pile, MorphCoText.key("world.a12.pile-gone", part.label()), false);
      return;
    }
    InventoryComponent inventory = player.fetch(InventoryComponent.class).orElseThrow();
    if (!inventory.add(CircumfixFragmentItem.of(part))) {
      answer(player, pile, MorphCoText.key("world.a12.pile-full", part.label()), false);
      return;
    }
    DialogState.of(pile).put(MorphCoDialogs.PILE_SLOTS, slots & ~(1 << slot));
    DialogState.find(MorphCoDialogs.STATION.type()).ifPresent(this::publish);
    Sounds.playFor(MorphCoSounds.TAKE, player);
    boolean first = level.observe(MorphCoState.PILE_TAKEN);
    if (first) MorphCoTracking.started(MorphCoTracking.Puzzle.CIRCUMFIX);
    String text = first ? "world.a12.pile-taken" : "world.a12.pile-got";
    answer(player, pile, MorphCoText.key(text, part.label()), true);
  }

  // Shares the places of the parts in the pile now, if they changed, and returns them.
  private int pileSlots(UIComponent pile) {
    DialogState shared = DialogState.of(pile);
    Optional<Integer> shown = shared.find(MorphCoDialogs.PILE_SLOTS);
    int slots = pileSlots(shown.orElse(ALL_SLOTS), inPile(state, Game.allPlayers()));
    if (!shown.equals(Optional.of(slots))) shared.put(MorphCoDialogs.PILE_SLOTS, slots);
    return slots;
  }

  /**
   * Returns which places of the pile show a part, see {@link MorphCoDialogs#PILE_SLOTS}. A part
   * keeps its place while it stays in the pile, so every player sees the part they clicked leave; a
   * part that comes back takes the first free place of its kind.
   *
   * @param shown the places that showed a part so far
   * @param parts the parts in the pile now, see {@link #inPile}
   * @return the places that show a part now
   */
  static int pileSlots(int shown, List<CircumfixPuzzle.Fragment> parts) {
    List<CircumfixPuzzle.Fragment> left = new ArrayList<>(parts);
    int slots = 0;
    for (int slot = 0; slot < CircumfixPuzzle.PILE.size(); slot++) {
      if ((shown & 1 << slot) != 0 && left.remove(CircumfixPuzzle.PILE.get(slot)))
        slots |= 1 << slot;
    }
    for (int slot = 0; slot < CircumfixPuzzle.PILE.size(); slot++) {
      if ((slots & 1 << slot) == 0 && left.remove(CircumfixPuzzle.PILE.get(slot)))
        slots |= 1 << slot;
    }
    return slots;
  }

  // Only the client of the digging player gets the answer; which parts left the pile all players
  // at it get with its shared state.
  private static void answer(Entity player, UIComponent pile, String text, boolean taken) {
    DialogFeedbackRouter.send(
        player,
        pile.dialogContext().dialogId(),
        Attributes.builder()
            .put(MorphCoDialogs.FEEDBACK_TEXT, text)
            .put(MorphCoDialogs.FEEDBACK_GOOD, taken)
            .build());
  }

  /**
   * Returns the parts in the pile: those of the circumfixes not assembled yet that no player
   * carries.
   *
   * @param state room state with the assembled circumfixes
   * @param players players whose inventories hold parts
   * @return parts in the order of the pile
   */
  static List<CircumfixPuzzle.Fragment> inPile(MorphCoState state, Stream<Entity> players) {
    List<CircumfixPuzzle.Fragment> parts = new ArrayList<>(CircumfixPuzzle.PILE);
    for (CircumfixPuzzle.Circumfix circumfix : state.assembled()) {
      parts.remove(circumfix.front());
      parts.remove(circumfix.back());
    }
    parts(players).forEach(part -> parts.remove(part.fragment()));
    return parts;
  }

  /**
   * Puts all parts a player carries back into the pile, takes the magazine back to the station and
   * closes their station dialog and the open piles.
   *
   * <p>A rejoining player gets back their old hero with its inventory. The pile and the station
   * have handed out those parts and the magazine again in the meantime, so the hero must not keep
   * them. The server would also show the station dialog again with the old parts.
   *
   * @param player hero of a player who just entered the game
   */
  static void returnToPile(Entity player) {
    UIUtils.closeDialogs(MorphCoDialogs.STATION, player);
    InventoryComponent inventory = player.fetch(InventoryComponent.class).orElse(null);
    if (inventory == null) return;
    inventory.remove(CircumfixMagazineItem.class, inventory.count(CircumfixMagazineItem.class));
    int carried = inventory.count(CircumfixFragmentItem.class);
    if (carried == 0) return;
    inventory.remove(CircumfixFragmentItem.class, carried);
    // Open piles still lack the parts that are back now, open stations still show them.
    UIUtils.closeDialogs(MorphCoDialogs.PILE, context -> true);
    UIUtils.closeDialogs(MorphCoDialogs.STATION, context -> true);
  }

  private void station(Entity player) {
    if (state.allAssembled()) {
      if (state.has(MorphCoState.MAGAZINE_INSERTED)) {
        MorphCoProps.popup(player, STATION, "world.a12.station-done");
      } else if (!magazineMissing(state, Game.allPlayers())) {
        MorphCoProps.popup(player, STATION, "world.a12.station-carried");
      } else if (handOutMagazine(player)) {
        MorphCoProps.popup(player, STATION, "world.a12.station-magazine");
      } else {
        MorphCoProps.popup(player, STATION, "world.a12.station-full");
      }
      return;
    }
    List<CircumfixFragmentItem> parts = parts(Game.allPlayers());
    if (parts.isEmpty()) {
      MorphCoProps.popup(player, STATION, "world.a12.station-empty");
      return;
    }
    DialogContext context =
        DialogContext.builder()
            .type(MorphCoDialogs.STATION)
            .put(DialogContextKeys.ENTITY, player.id())
            // The entity names the player, and all players work at the one station.
            .put(DialogContextKeys.STATE, MorphCoDialogs.STATION.type())
            .build();
    UIComponent ui = DialogFactory.show(context, player.id());
    publish(DialogState.of(ui));
    ui.registerCallback(
        MorphCoDialogs.SUBMIT,
        payload -> {
          if (payload instanceof DialogResponseMessage.StringValue(String answer)) {
            assemble(answer, player, ui);
          }
        });
  }

  // Tells every open station which parts the players carry and which circumfixes are assembled. A
  // station shows nothing else, so each one that opens renews this for all of them.
  private void publish(DialogState station) {
    station.put(
        Attributes.builder()
            .put(
                MorphCoDialogs.FRAGMENTS,
                parts(Game.allPlayers()).stream().map(part -> part.fragment().name()).toList())
            .put(MorphCoDialogs.ASSEMBLED, state.assembled().stream().map(Enum::name).toList())
            .build(),
        null);
  }

  private static List<CircumfixFragmentItem> parts(Stream<Entity> players) {
    return players.flatMap(player -> parts(player).stream()).toList();
  }

  private static List<CircumfixFragmentItem> parts(Entity player) {
    return player
        .fetch(InventoryComponent.class)
        .map(inventory ->
            inventory.items(CircumfixFragmentItem.class).stream()
                .map(CircumfixFragmentItem.class::cast)
                .toList())
        .orElse(List.of());
  }

  private void assemble(String answer, Entity player, UIComponent station) {
    String[] bowls = answer.split("\\|");
    if (bowls.length != 2) return;
    Optional<CircumfixPuzzle.Fragment> left = CircumfixPuzzle.Fragment.parse(bowls[0]);
    Optional<CircumfixPuzzle.Fragment> right = CircumfixPuzzle.Fragment.parse(bowls[1]);
    if (left.isEmpty() || right.isEmpty()) return;
    Optional<CircumfixPuzzle.Circumfix> circumfix =
        CircumfixPuzzle.combine(left.get(), right.get());
    MorphCoTracking.attempt(
        MorphCoTracking.Puzzle.CIRCUMFIX,
        "assembly-station",
        "pair",
        answer,
        circumfix.isPresent(),
        player);
    if (circumfix.isEmpty()) {
      Sounds.playFor(MorphCoSounds.NO_CIRCUMFIX, player);
      return;
    }
    if (!consume(Game.allPlayers().toList(), left.get(), right.get())) return;
    if (!level.assemble(circumfix.get())) return;
    publish(DialogState.of(station));
    Sounds.play(MorphCoSounds.ASSEMBLED);
    if (state.allAssembled()) {
      MorphCoProps.emote(player, Emote.STARS);
      MorphCoTracking.solved(MorphCoTracking.Puzzle.CIRCUMFIX);
      MorphCoAchievements.COMBINATORIAL.unlock();
      // With a full inventory the station keeps the magazine until the next visit.
      if (!handOutMagazine(player)) MorphCoProps.popup(player, STATION, "world.a12.station-full");
    }
  }

  private static boolean handOutMagazine(Entity player) {
    boolean added =
        player
            .fetch(InventoryComponent.class)
            .map(inventory -> inventory.add(new CircumfixMagazineItem()))
            .orElse(false);
    if (added) Sounds.playFor(MorphCoSounds.TAKE, player);
    return added;
  }

  /**
   * Checks whether the station has to hand out the magazine: all circumfixes are assembled, but the
   * magazine is neither in A-12 nor carried by a connected player.
   *
   * @param state room state with the assembled circumfixes
   * @param players connected players
   * @return whether the magazine is missing
   */
  static boolean magazineMissing(MorphCoState state, Stream<Entity> players) {
    return state.allAssembled()
        && !state.has(MorphCoState.MAGAZINE_INSERTED)
        && players.noneMatch(player ->
            player
                .fetch(InventoryComponent.class)
                .map(inventory -> inventory.count(CircumfixMagazineItem.class) > 0)
                .orElse(false));
  }

  /**
   * Takes the two parts of a circumfix from the players who carry them, one part each or both from
   * one player.
   *
   * @param players connected players
   * @param left front part
   * @param right back part
   * @return whether the players carried both parts; otherwise nobody loses a part
   */
  static boolean consume(
      List<Entity> players, CircumfixPuzzle.Fragment left, CircumfixPuzzle.Fragment right) {
    Optional<CircumfixFragmentItem> leftItem = find(players, left, null);
    Optional<CircumfixFragmentItem> rightItem = find(players, right, leftItem.orElse(null));
    if (leftItem.isEmpty() || rightItem.isEmpty()) return false;
    for (Entity player : players) {
      player
          .fetch(InventoryComponent.class)
          .ifPresent(inventory -> {
            inventory.remove(leftItem.get());
            inventory.remove(rightItem.get());
          });
    }
    return true;
  }

  private static Optional<CircumfixFragmentItem> find(
      List<Entity> players, CircumfixPuzzle.Fragment fragment, Item other) {
    return parts(players.stream()).stream()
        .filter(part -> part.fragment() == fragment && part != other)
        .findFirst();
  }
}
