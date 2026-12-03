package feature.survey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Checks the Morph & Co. survey files as the game loads them. */
class MorphCoSurveyFilesTest {

  @Test
  void knowledgeTestsCrossBetweenPreAndPost() {
    List<SurveyDefinition.Question> preA = knowledgeTest("pre-a");
    List<SurveyDefinition.Question> preB = knowledgeTest("pre-b");

    assertEquals(16, preA.size());
    assertEquals(16, preB.size());
    assertNotEquals(preA, preB);
    assertEquals(preA, knowledgeTest("post-b"));
    assertEquals(preB, knowledgeTest("post-a"));
  }

  @Test
  void everyFileHasItsOwnQuestionnaireId() {
    Set<String> ids =
        Stream.of("pre-a", "pre-b", "post-a", "post-b")
            .map(name -> load(name).questionnaireId())
            .collect(Collectors.toSet());

    assertEquals(4, ids.size());
  }

  private static List<SurveyDefinition.Question> knowledgeTest(String name) {
    return load(name).questions().stream()
        .filter(question -> question.id().matches("[ab]\\d\\d_.+"))
        .toList();
  }

  private static SurveyDefinition load(String name) {
    return SurveyDefinition.load("surveys/" + name + "-morph-co.json")
        .orElseThrow(() -> new AssertionError(name + " does not load"));
  }
}
