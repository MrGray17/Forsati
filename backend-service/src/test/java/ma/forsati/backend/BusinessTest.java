package ma.forsati.backend;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import ma.forsati.contracts.*;
import org.junit.jupiter.api.*;

class BusinessTest {
  static JobInput input(String description) {
    return new JobInput(
        "fixture",
        "fixture-1",
        "https://example.com/job/1",
        "https://example.com/job/1",
        "  Test   Java  ",
        "Test company",
        description,
        "MA",
        "casa",
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        Instant.now());
  }

  @Test
  void normalizationKeepsUnknownsAndCanonicalizesCity() {
    var x = JobNormalizer.normalize(input("hello"));
    assertEquals("Test Java", x.title());
    assertEquals("Casablanca", x.city());
    assertNull(x.publicationDate());
    assertNull(x.collectedAt());
  }

  @Test
  void identicalContentHasStableFingerprintAcrossObservations() {
    assertEquals(
        JobNormalizer.hash(Json.write(JobNormalizer.normalize(input("hello")))),
        JobNormalizer.hash(Json.write(JobNormalizer.normalize(input("hello")))));
    assertNotEquals(
        JobNormalizer.hash(Json.write(JobNormalizer.normalize(input("hello")))),
        JobNormalizer.hash(Json.write(JobNormalizer.normalize(input("changed")))));
  }

  @Test
  void normalizationPreservesArabic() {
    assertEquals("Rabat", JobNormalizer.city("الرباط"));
    assertEquals("فرصة", JobNormalizer.text(" فرصة "));
  }

  @Test
  void unknownAttributesAreNotScored() {
    var engine = new RecommendationEngine(new RecommendationEngine.Weights(.55, .2, .15, .1));
    var job =
        new JobView(
            UUID.randomUUID(),
            input(""),
            1,
            "ACTIVE",
            "PENDING",
            null,
            Instant.now(),
            Instant.now());
    var p = new ProfileData(List.of(), List.of(), List.of(), List.of(), null, null, null, null);
    assertNull(engine.score(p, job).get("score"));
  }

  @Test
  void explainsOverlapAndMissingSkills() {
    var engine = new RecommendationEngine(new RecommendationEngine.Weights(.55, .2, .15, .1));
    var job =
        new JobView(
            UUID.randomUUID(),
            JobNormalizer.normalize(input("")),
            1,
            "ACTIVE",
            "CLASSIFIED",
            new Prediction(
                "CLASSIFIED",
                "Software Engineering",
                .8,
                "test",
                List.of(
                    new Prediction.Skill("Java", "REQUIRED"),
                    new Prediction.Skill("SQL", "UNSPECIFIED"))),
            Instant.now(),
            Instant.now());
    var p =
        new ProfileData(
            List.of("java"), List.of("Casablanca"), List.of(), List.of(), null, null, null, null);
    var r = engine.score(p, job);
    assertEquals(List.of("Java"), r.get("matchedSkills"));
    assertEquals(List.of("SQL"), r.get("missingSkills"));
    assertEquals(60.7, r.get("score"));
  }

  @Test
  void rejectsNegativeScoringWeights() {
    assertThrows(
        IllegalArgumentException.class, () -> new RecommendationEngine.Weights(-1, 1, 1, 1));
  }

  @Test
  void rejectsNonFiniteScoringWeights() {
    for (double invalid : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
      assertThrows(IllegalArgumentException.class, () -> new RecommendationEngine.Weights(invalid, 1, 1, 1));
    }
    assertThrows(IllegalArgumentException.class, () -> new RecommendationEngine.Weights(Double.MAX_VALUE, Double.MAX_VALUE, 0, 0));
  }
}
