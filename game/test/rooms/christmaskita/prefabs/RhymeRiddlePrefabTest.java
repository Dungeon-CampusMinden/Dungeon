package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Game;
import engine.language.Language;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import rooms.christmaskita.KitaText;

/** Tests how leniently the rhyme riddle compares answers. */
class RhymeRiddlePrefabTest {

  private static final String ACCEPTED = "Symbolhaftigkeit|Fantasie|So-tun-als-ob";

  @Test
  void ignoresCaseUmlautsSpacesAndPunctuation() {
    assertTrue(RhymeRiddlePrefab.accepts("so tun als ob!", ACCEPTED));
    assertTrue(RhymeRiddlePrefab.accepts("Spaß", "Spass"));
  }

  @Test
  void acceptsAnAnswerInsideALongerText() {
    assertTrue(RhymeRiddlePrefab.accepts("Das ist die Fantasie", ACCEPTED));
  }

  @Test
  void rejectsOtherAndEmptyAnswers() {
    assertFalse(RhymeRiddlePrefab.accepts("Nachahmung", ACCEPTED));
    assertFalse(RhymeRiddlePrefab.accepts("  ?! ", ACCEPTED));
  }

  @Test
  void everyRiddleOfTheLevelAcceptsGermanAndEnglishAnswers() throws IOException {
    Game.localization().registerTranslationFile(Language.DE, "language/christmasKita/de.json");
    Game.localization().registerTranslationFile(Language.EN, "language/christmasKita/en.json");
    String level;
    try (InputStream in =
        getClass().getResourceAsStream("/levels/christmasKita/christmaskita_1.level")) {
      level = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    Matcher keys = Pattern.compile("\"answers\": \"([^\"]+)\"").matcher(level);
    int riddles = 0;
    while (keys.find()) {
      riddles++;
      List<String> languages = KitaText.inAllLanguages(keys.group(1));
      assertEquals(2, languages.size(), keys.group(1));
      String accepted = String.join("|", languages);
      for (String answers : languages) {
        String first = answers.split("\\|")[0];
        assertTrue(RhymeRiddlePrefab.accepts(first, accepted), keys.group(1) + ": " + first);
      }
    }
    assertEquals(4, riddles);
    String fantasy =
        String.join("|", KitaText.inAllLanguages("christmasKita.level.reim-3.answers"));
    assertTrue(RhymeRiddlePrefab.accepts("Fantasie", fantasy));
    assertTrue(RhymeRiddlePrefab.accepts("imagination", fantasy));
  }
}
