package rooms.christmaskita.meta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Tests that the tracking follows the steps of the house phone in the level. */
class KitaProgressTest {

  @Test
  void everyStepOfTheHousePhoneHasATrackedPuzzle() throws IOException {
    JsonNode level;
    try (InputStream in =
        getClass().getResourceAsStream("/levels/christmasKita/christmaskita_1.level")) {
      level = JsonMapper.builder().build().readTree(in);
    }
    JsonNode phone = null;
    for (JsonNode prefab : level.get("prefabs")) {
      if (prefab.get("type").asString().equals("hint-phone")) phone = prefab.get("properties");
    }
    int steps = phone.get("steps").asInt();
    assertEquals(14, steps);
    for (int i = 1; i <= steps; i++) {
      String flag = phone.get("flag-" + i).asString();
      assertTrue(KitaProgress.phonePuzzle(flag).isPresent(), flag);
    }
  }
}
