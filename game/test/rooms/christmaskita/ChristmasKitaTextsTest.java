package rooms.christmaskita;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Checks the language files of the Kita against each other and against the level. */
class ChristmasKitaTextsTest {

  private static JsonNode read(String path) throws IOException {
    try (InputStream in = ChristmasKitaTextsTest.class.getClassLoader().getResourceAsStream(path)) {
      return JsonMapper.builder()
          .build()
          .readTree(new String(in.readAllBytes(), StandardCharsets.UTF_8));
    }
  }

  // Every text of a language file under its dotted key.
  private static Map<String, String> texts(String language) throws IOException {
    Map<String, String> texts = new TreeMap<>();
    collect(read("language/christmasKita/" + language + ".json"), "", texts);
    return texts;
  }

  private static void collect(JsonNode node, String prefix, Map<String, String> texts) {
    if (node.isObject()) {
      node.properties().forEach(e -> collect(e.getValue(), prefix + e.getKey() + ".", texts));
    } else {
      texts.put(prefix.substring(0, prefix.length() - 1), node.asString());
    }
  }

  @Test
  void bothLanguagesHaveTheSameKeysAndNoEmptyText() throws IOException {
    Map<String, String> de = texts("de");
    Map<String, String> en = texts("en");
    assertEquals(de.keySet(), en.keySet());
    List<String> empty = new ArrayList<>();
    de.forEach((key, text) -> {
      if (text.isBlank() || en.get(key).isBlank()) empty.add(key);
    });
    assertTrue(empty.isEmpty(), "Empty texts: " + empty);
  }

  @Test
  void everyTextKeyOfTheLevelExists() throws IOException {
    Map<String, String> de = texts("de");
    List<String> missing = new ArrayList<>();
    for (JsonNode prefab : read("levels/christmasKita/christmaskita_1.level").get("prefabs")) {
      prefab
          .path("properties")
          .properties()
          .forEach(e -> {
            String value = e.getValue().asString("");
            if (value.startsWith("christmasKita.") && !de.containsKey(value)) missing.add(value);
          });
    }
    assertTrue(missing.isEmpty(), "Level keys without text: " + missing);
  }
}
