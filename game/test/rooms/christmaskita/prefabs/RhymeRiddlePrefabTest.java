package rooms.christmaskita.prefabs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
}
