package feature.interaction.sorting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests what a sorting board keeps on the server: the targets and the count of wrong terms. */
class SortingTest {

  // "Dog" belongs in bin 0, "Rose" in bin 1 and "Stone" in no bin.
  private static final Sorting SORTING =
      new Sorting(
          "",
          "",
          List.of("Dog", "Rose", "Stone"),
          List.of("Animals", "Plants"),
          List.of(0, 1, Sorting.NONE));

  @Test
  void solutionTravelsOnlyOnceSolved() {
    assertEquals(Optional.empty(), view(false).solution());
    assertEquals(Optional.of(List.of(0, 1, Sorting.NONE)), view(true).solution());
  }

  @Test
  void wrongCountCountsEveryTermOutOfPlace() {
    assertEquals(0, SORTING.wrongCount(new int[] {0, 1, Sorting.NONE}));
    // A term without a bin is wrong in any bin.
    assertEquals(2, SORTING.wrongCount(new int[] {1, 1, 0}));
    // Missing entries count as outside of all bins.
    assertEquals(1, SORTING.wrongCount(new int[] {0}));
  }

  private static Sorting.View view(boolean solved) {
    DialogContext.Builder dialog = DialogContext.builder().type(DialogType.DefaultTypes.SORTING);
    SORTING.put(dialog, solved);
    return Sorting.View.from(dialog.build());
  }
}
