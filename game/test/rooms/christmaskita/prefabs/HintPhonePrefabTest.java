package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import feature.prefabs.GameFlags;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabRegistry;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.IntNode;
import tools.jackson.databind.node.StringNode;

/** Tests that the hint phone hands out the stages of the first open step. */
class HintPhonePrefabTest {

  @AfterEach
  void cleanup() {
    GameFlags.clear();
  }

  @Test
  void stagesFollowTheFirstOpenStep() {
    KitaPrefabs.register();
    PrefabInstance phone =
        PrefabRegistry.require(HintPhonePrefab.TYPE)
            .newInstance("telefon")
            .withProperty("steps", IntNode.valueOf(2))
            .withProperty("flag-1", StringNode.valueOf("a"))
            .withProperty("hint-1", StringNode.valueOf("Tipp"))
            .withProperty("detail-1", StringNode.valueOf("Genauer"))
            .withProperty("solution-1", StringNode.valueOf("Lösung"))
            .withProperty("flag-2", StringNode.valueOf("b"))
            .withProperty("hint-2", StringNode.valueOf("Tipp 2"))
            .withProperty("solution-2", StringNode.valueOf("Lösung 2"));

    assertEquals(OptionalInt.of(0), HintPhonePrefab.openStep(phone));
    assertEquals(List.of("Tipp", "Genauer", "Lösung"), HintPhonePrefab.stages(phone, 0));
    // A blank concrete hint ends the step, so its solution is never offered first.
    GameFlags.set("a", Optional.empty());
    assertEquals(OptionalInt.of(1), HintPhonePrefab.openStep(phone));
    assertEquals(List.of("Tipp 2"), HintPhonePrefab.stages(phone, 1));
    GameFlags.set("b", Optional.empty());
    assertTrue(HintPhonePrefab.openStep(phone).isEmpty());
  }
}
