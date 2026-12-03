package rooms.morphco.level;

import com.badlogic.gdx.math.MathUtils;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.sound.SoundSpec;
import engine.sound.Sounds;
import feature.components.UIComponent;
import feature.emote.Emote;
import feature.hud.UIUtils;
import feature.hud.dialogs.ChoiceOption;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogFactory;
import feature.hud.dialogs.DialogState;
import java.util.ArrayList;
import java.util.List;
import rooms.morphco.items.MorphCoBookItem;
import rooms.morphco.petrinet.MorphCoMilestone;
import rooms.morphco.puzzles.WordClassPuzzle;
import rooms.morphco.ui.MorphCoDialogs;
import rooms.morphco.util.MorphCoAchievements;
import rooms.morphco.util.MorphCoSounds;
import rooms.morphco.util.MorphCoText;
import rooms.morphco.util.MorphCoTracking;

/**
 * The inflection line F-04.
 *
 * <p>The handbook on the shelf explains which word classes can be inflected. With it, players sort
 * the words of two sentences into the crates next to the machine. The machine itself works again
 * once the crates are right and A-12 delivers the correct affixes.
 */
final class FlexionLine {

  /** Faulty word forms on the conveyor belt, in the order of the script. */
  static final List<String> FAULTY_FORMS =
      List.of("du schreiben", "Gemäuse", "undes", "zerkleinst");

  private static final String MACHINE = "world.f04.machine-title";
  private static final String SHELF = "world.f04.shelf-title";

  private final MorphCoLevel level;
  private final MorphCoState state;
  // The waste paper basket looks the same for every player.
  private final int trashSeed = MathUtils.random.nextInt();
  private Entity screen;
  private Entity flexionMachine;
  private Entity belt;

  FlexionLine(MorphCoLevel level) {
    this.level = level;
    this.state = level.state();
  }

  /** Creates the machine, the crates, the conveyor belt and the inventory of the hall. */
  void spawn() {
    MorphCoObjects.on(
        "flexion-machine",
        entity -> {
          flexionMachine = entity;
          MorphCoProps.interact(entity, (self, player) -> machine(player));
          if (state.done(MorphCoMilestone.F04_REPAIRED)) MorphCoProps.switchOn(entity);
        });
    MorphCoObjects.on(
        "f04-screen",
        entity -> {
          screen = entity;
          MorphCoProps.interact(
              entity,
              (self, player) ->
                  MorphCoProps.popup(
                      player,
                      "world.f04.screen-title",
                      state.done(MorphCoMilestone.F04_REPAIRED)
                          ? "world.f04.screen-fixed"
                          : "world.f04.screen"));
          if (state.done(MorphCoMilestone.F04_REPAIRED)) MorphCoProps.switchOn(entity);
        });

    // One crate per inflectable word class, labelled like the crates in the sorting dialog.
    for (int index = 0; index < WordClassPuzzle.Crate.values().length; index++) {
      MorphCoObjects.onInteract("crate" + index, (self, player) -> crates(player));
    }
    // The belt is one long object. The reach counts from its middle, so half the belt's width is
    // added to bring both ends into reach; it also reaches that far above and below the middle.
    MorphCoObjects.on(
        "conveyor",
        entity -> {
          belt = entity;
          float reach =
              MorphCoProps.REACH + entity.fetch(DrawComponent.class).orElseThrow().getWidth() / 2;
          MorphCoProps.interact(
              entity,
              (self, player) ->
                  MorphCoProps.popup(player, "world.f04.conveyor-title", "world.f04.conveyor"),
              reach);
          if (state.done(MorphCoMilestone.F04_REPAIRED)) MorphCoProps.switchOn(entity);
        });
    for (int index = 0; index < FAULTY_FORMS.size(); index++) {
      String form = FAULTY_FORMS.get(index);
      MorphCoObjects.onInteract(
          "conveyor-word" + index, (self, player) -> conveyorWord(player, form));
    }

    MorphCoObjects.onInteract("shelf-f04-a", (self, player) -> shelf(player));
    MorphCoObjects.onInteract("trash-f04", (self, player) -> trash(player));
    poster("poster_f04_1", "poster_form", "world.f04.poster1");
    poster("poster_f04_2", "poster_warning", "world.f04.poster2");
    MorphCoObjects.onInteract(
        "plant-f04",
        (self, player) -> {
          MorphCoProps.note(player, "world.f04.plant");
          level.seen(MorphCoState.PLANT_PREFIX, "f04", player);
        });
    MorphCoObjects.onInteract(
        "f04-door-sign", (self, player) -> MorphCoProps.note(player, "world.f04.sign"));
  }

  private void poster(String name, String art, String textKey) {
    MorphCoObjects.onInteract(
        name,
        (self, player) -> {
          MorphCoProps.picture(player, art, textKey);
          level.seen(MorphCoState.POSTER_PREFIX, name, player);
        });
  }

  private void conveyorWord(Entity player, String form) {
    level.observe(MorphCoState.CONVEYOR_SEEN);
    MorphCoProps.popup(
        player,
        "world.f04.conveyor-title",
        state.done(MorphCoMilestone.F04_REPAIRED)
            ? "world.f04.conveyor-word-fixed"
            : "world.f04.conveyor-word",
        form);
  }

  private void shelf(Entity player) {
    List<ChoiceOption> options = new ArrayList<>();
    options.add(book("book-green", "green"));
    options.add(book("book-zero", "zero"));
    options.add(book("book-handbook", "handbook"));
    options.add(book("book-evidentia", "evidentia"));
    options.add(book("book-morph1", "morph1"));
    DialogFactory.showMultipleChoiceDialog(
        MorphCoText.key("world.f04.shelf"),
        MorphCoText.key(SHELF),
        options,
        false,
        true,
        payload -> {
          if (payload instanceof DialogResponseMessage.StringValue(String book)) read(book, player);
        },
        () -> {},
        player.id());
  }

  private static ChoiceOption book(String key, String value) {
    return ChoiceOption.of(MorphCoText.key("world.f04." + key), value);
  }

  private void read(String book, Entity player) {
    level.seen(MorphCoState.BOOK_PREFIX, "f04-" + book, player);
    Game.audio().playGlobal(SoundSpec.builder("flipping_through_book"));
    switch (book) {
      case "handbook" -> {
        MorphCoBooks.take(player, new MorphCoBookItem.Manual());
        if (level.complete(MorphCoMilestone.HANDBOOK_READ)) {
          MorphCoTracking.interaction("handbook", "read", player);
        }
      }
      case "morph1" -> {
        MorphCoBooks.take(player, new MorphCoBookItem.Part1());
        level.observe(MorphCoState.MORPH1_READ);
      }
      default -> MorphCoProps.popup(player, SHELF, "world.f04.book-" + book + "-text");
    }
  }

  // Optional clue: finding the report only adds it to the quest log, nothing waits for it. It
  // unfolds in every open basket.
  private void trash(Entity player) {
    UIComponent ui =
        DialogFactory.show(
            DialogContext.builder()
                .type(MorphCoDialogs.TRASH)
                .put(MorphCoDialogs.COMPLAINT_FOUND, state.has(MorphCoState.COMPLAINT_SEEN))
                .put(MorphCoDialogs.HEAP_SEED, trashSeed)
                .build(),
            player.id());
    ui.registerCallback(
        MorphCoDialogs.SUBMIT,
        payload -> {
          level.observe(MorphCoState.COMPLAINT_SEEN);
          DialogState.of(ui).put(MorphCoDialogs.REPORT_UNFOLDED, true);
        });
  }

  private void crates(Entity player) {
    if (state.done(MorphCoMilestone.WORD_CLASSES_SORTED)) {
      MorphCoProps.popup(player, "world.f04.crates-title", "world.f04.crates-done");
      return;
    }
    if (!state.done(MorphCoMilestone.HANDBOOK_READ)) {
      MorphCoProps.popup(player, "world.f04.crates-title", "world.f04.crates-locked");
      return;
    }
    UIComponent ui =
        DialogFactory.show(
            DialogContext.builder().type(MorphCoDialogs.WORD_CLASSES).build(), player.id());
    ui.registerCallback(
        MorphCoDialogs.SUBMIT,
        payload -> {
          if (!(payload instanceof DialogResponseMessage.StringValue(String answer))) return;
          WordClassPuzzle.Result result = WordClassPuzzle.check(WordClassPuzzle.decode(answer));
          MorphCoTracking.attempt(
              MorphCoTracking.Puzzle.WORD_CLASSES,
              "crates",
              "assignment",
              answer,
              result.solved(),
              player);
          if (!result.solved()) {
            Sounds.playFor(MorphCoSounds.WRONG, player);
            // Everyone at the crates sees what is wrong while the words lie as checked.
            DialogState.of(ui).put(MorphCoDialogs.CHECKED, answer);
            return;
          }
          UIUtils.closeDialogs(MorphCoDialogs.WORD_CLASSES, context -> true);
          if (!level.complete(MorphCoMilestone.WORD_CLASSES_SORTED)) return;
          Game.audio().playGlobal(SoundSpec.builder("retro_event_correct"));
          MorphCoTracking.solved(MorphCoTracking.Puzzle.WORD_CLASSES);
          MorphCoAchievements.WORD_CLASSES.unlock();
          MorphCoProps.popupReaction(
              player, Emote.STARS, "world.f04.crates-title", "world.f04.crates-solved");
        });
  }

  private void machine(Entity player) {
    String text;
    if (state.done(MorphCoMilestone.F04_REPAIRED)) {
      text = "world.f04.machine-done";
    } else if (!state.done(MorphCoMilestone.HANDBOOK_READ)) {
      text = "world.f04.machine-locked";
    } else {
      boolean crates = state.done(MorphCoMilestone.WORD_CLASSES_SORTED);
      boolean affixes = state.done(MorphCoMilestone.A12_REPAIRED);
      MorphCoTracking.started(MorphCoTracking.Puzzle.FLEXION);
      if (crates && affixes) {
        repair(player);
        return;
      }
      level.observe(MorphCoState.MACHINE_INSPECTED);
      if (!crates && !affixes) text = "world.f04.machine-inspect";
      else text = crates ? "world.f04.machine-need-a12" : "world.f04.machine-need-crates";
    }
    MorphCoProps.popup(player, MACHINE, text);
  }

  private void repair(Entity player) {
    if (!level.complete(MorphCoMilestone.F04_REPAIRED)) return;
    MorphCoProps.switchOn(screen);
    MorphCoProps.switchOn(flexionMachine);
    MorphCoProps.switchOn(belt);
    Game.audio().playGlobal(SoundSpec.builder("system_recovery_conveyor_start"));
    MorphCoTracking.solved(MorphCoTracking.Puzzle.FLEXION);
    MorphCoAchievements.FLEXION.unlock();
    MorphCoProps.popupReaction(player, Emote.STARS, MACHINE, "world.f04.machine-repaired");
  }
}
