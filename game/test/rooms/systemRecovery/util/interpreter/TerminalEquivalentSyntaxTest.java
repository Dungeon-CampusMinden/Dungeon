package rooms.systemRecovery.util.interpreter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import rooms.systemRecovery.modules.interpreter.TerminalInterpreter;

/** Covers equivalent Java forms the System Recovery terminal accepts, and wrong code it rejects. */
class TerminalEquivalentSyntaxTest {

  private final TerminalInterpreter interpreter = TerminalInterpreter.instance();

  @BeforeEach
  void setUp() {
    interpreter.reset();
    TerminalInterpreterSetup.setupPreviewStates();
  }

  private static Stream<Arguments> acceptedForms() {
    return Stream.of(
        Arguments.of(TerminalStep.ENERGY_ARRAY, "int[] energie;\nenergie = new int[5];"),
        Arguments.of(TerminalStep.STORAGE_ARRAY, "int[][] lager;\nlager = new int[3][4];"),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count;
            count = 0;
            for (String part : module) {
                if (part != null) count++;
            }
            display.show(count);
            """),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count = 0;
            for (String part : module)
                if (null != part)
                    count += 1;
            System.out.println(count);
            """),
        Arguments.of(TerminalStep.MODULE_LENGTH, "System.out.print(module.length);"),
        Arguments.of(
            TerminalStep.TRANSPORT_COLLECT,
            "for (int i = 0; i < pakete.length; i++) roboter.collect();"),
        Arguments.of(
            TerminalStep.CENTRAL_SORT,
            """
            for (int i = 0; i < array.length - 1; i++)
                for (int j = 0; j < array.length - 1 - i; j++)
                    if (array[j] > array[j + 1]) {
                        int temp;
                        temp = array[j];
                        array[j] = array[j + 1];
                        array[j + 1] = temp;
                    }
            """));
  }

  @ParameterizedTest
  @MethodSource("acceptedForms")
  void equivalentFormIsAcceptedAndStoredAsTyped(TerminalStep step, String source) {
    interpreter.synchronizeState(step.stateId());

    assertTrue(interpreter.interpret(source));
    assertEquals(source, interpreter.acceptedInputs().getFirst().source());
  }

  private static Stream<Arguments> rejectedForms() {
    return Stream.of(
        Arguments.of(TerminalStep.ENERGY_ARRAY, "int[] energie; energie = new int[4];"),
        Arguments.of(TerminalStep.ENERGY_ARRAY, "int[] energie; strom = new int[5];"),
        Arguments.of(TerminalStep.ENERGY_ARRAY, "energie = new int[5]; int[] energie;"),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count;
            for (String part : module) {
                count = 0;
                if (part != null) count++;
            }
            display.show(count);
            """),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count = 0;
            for (String part : module) {
                if (part != null) System.out.println(part); count++;
            }
            display.show(count);
            """),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count = 0;
            for (String part : module) {
                if (part != null);
                count++;
            }
            display.show(count);
            """),
        Arguments.of(
            TerminalStep.INVENTORY_COUNT,
            """
            int count = 0;
            for (String part : module) {
                if (null == part) count++;
            }
            display.show(count);
            """),
        Arguments.of(TerminalStep.MODULE_LENGTH, "System.out.println(module);"));
  }

  @ParameterizedTest
  @MethodSource("rejectedForms")
  void wrongCodeStaysRejected(TerminalStep step, String source) {
    assertFalse(interpreter.analyzeState(step.stateId(), source));
  }
}
