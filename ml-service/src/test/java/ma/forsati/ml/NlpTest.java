package ma.forsati.ml;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;

class NlpTest {
  private final SkillExtractor extractor = new SkillExtractor();

  private Set<String> names(String text) {
    Set<String> names = new HashSet<>();
    extractor.extract(text).forEach(s -> names.add(s.name()));
    return names;
  }

  @Test
  void distinguishesJavaAndJavascript() {
    assertEquals(Set.of("JavaScript"), names("JavaScript developer"));
    assertEquals(Set.of("Java", "JavaScript"), names("Java / JavaScript"));
  }

  @Test
  void punctuationLanguagesAreIndependent() {
    assertEquals(Set.of("C++", "C#", ".NET"), names("C++, C# et .NET"));
    assertEquals(Set.of("C"), names("Langage C requis"));
  }

  @Test
  void rejectsSubstrings() {
    assertTrue(names("GitHub, excellement, JavaScripted, cosmosql").isEmpty());
  }

  @Test
  void multiwordAndNonTechnical() {
    assertEquals(
        Set.of("Power BI", "Project Management", "Accounting", "SAP"),
        names("Power BI, gestion de projet, comptabilité et SAP"));
  }

  @Test
  void requiredAndPreferredContext() {
    var result = extractor.extract("Docker requis. Atout : Azure.");
    assertEquals(
        "PREFERRED",
        result.stream()
            .filter(s -> s.name().equals("Azure"))
            .findFirst()
            .orElseThrow()
            .requirement());
    assertEquals(
        "REQUIRED",
        result.stream()
            .filter(s -> s.name().equals("Docker"))
            .findFirst()
            .orElseThrow()
            .requirement());
    assertEquals("REQUIRED", extractor.extract("Maîtrise Java").getFirst().requirement());
  }

  @Test
  void handlesNull() {
    assertTrue(extractor.extract(null).isEmpty());
    assertEquals("", new TextProcessor().process(null));
  }

  @Test
  void unicodeAndStopwords() {
    var p = new TextProcessor();
    assertEquals("java docker", p.process("ＪＡＶＡ et Docker pour the"));
    assertEquals("البيانات", p.process("في البَيَانات"));
  }

  @Test
  void rejectsWeakLabels() {
    var pipeline = new TrainingPipeline();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            pipeline.split(
                List.of(new TrainingPipeline.Label("1", "java", "software", "WEAK", "x")), 42));
  }

  @Test
  void rejectsInsufficientGroups() {
    var pipeline = new TrainingPipeline();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            pipeline.split(
                List.of(
                    new TrainingPipeline.Label(
                        "1", "java", "software", "HUMAN_REVIEWED", "fixture reviewer")),
                42));
  }

  @Test
  void detectsConflictingDuplicates() {
    var pipeline = new TrainingPipeline();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            pipeline.deduplicate(
                List.of(
                    new TrainingPipeline.Label(
                        "1", "java docker sql", "a", "HUMAN_REVIEWED", "fixture reviewer"),
                    new TrainingPipeline.Label(
                        "2", "java docker sql", "b", "HUMAN_REVIEWED", "fixture reviewer"))));
  }

  @Test
  void fullTrainingWorkflowUsesDisjointPartitions(@org.junit.jupiter.api.io.TempDir Path directory)
      throws Exception {
    // Explicitly synthetic test corpus exercising the HUMAN_REVIEWED gate; not genuine labels or
    // quality evidence.
    var rows = new ArrayList<TrainingPipeline.Label>();
    for (String category : List.of("software", "finance"))
      for (int i = 0; i < 10; i++)
        rows.add(
            new TrainingPipeline.Label(
                category + i,
                category
                    + " "
                    + (category.equals("software") ? "java" : "accounting")
                    + " distinct"
                    + i
                    + " object"
                    + i
                    + " feature"
                    + i,
                category,
                "HUMAN_REVIEWED",
                "SYNTHETIC_TEST_REVIEWER"));
    var json = new com.fasterxml.jackson.databind.ObjectMapper();
    Path input = directory.resolve("synthetic-only.jsonl");
    Files.write(
        input,
        rows.stream()
            .map(
                x -> {
                  try {
                    return json.writeValueAsString(x);
                  } catch (Exception e) {
                    throw new RuntimeException(e);
                  }
                })
            .toList());
    var result = new TrainingPipeline().run(input, directory.resolve("output"));
    assertEquals(4, ((Map<?, ?>) result.get("validation")).size());
    assertTrue(Files.exists(directory.resolve("output/model.bin")));
    var partitions = (Map<?, ?>) result.get("partitions");
    var all = new HashSet<Object>();
    int total = 0;
    for (Object value : partitions.values())
      for (Object id : (List<?>) value) {
        total++;
        assertTrue(all.add(id), "Partition leakage");
      }
    assertEquals(20, total);
    assertNotNull(
        ModelBundle.load(directory.resolve("output/model.bin").toFile())
            .predict("java", List.of())
            .category());
  }

  @Test
  void trainsSerializesAndLoadsActualWekaModel(@org.junit.jupiter.api.io.TempDir Path directory)
      throws Exception {
    // Synthetic fixture checks mechanics only. These are never reported as genuine independent
    // model quality.
    var pipeline = new TrainingPipeline();
    var rows = new ArrayList<TrainingPipeline.Label>();
    for (String s :
        List.of("java spring developer", "docker sql engineer", "java typescript software"))
      rows.add(
          new TrainingPipeline.Label(
              UUID.randomUUID().toString(), s, "software", "SYNTHETIC_TEST", "test"));
    for (String s :
        List.of("finance accounting audit", "comptabilité bilan trésorerie", "finance excel audit"))
      rows.add(
          new TrainingPipeline.Label(
              UUID.randomUUID().toString(), s, "finance", "SYNTHETIC_TEST", "test"));
    var data = pipeline.instances(rows, List.of("finance", "software"));
    for (String algorithm : List.of("baseline", "naive-bayes", "logistic", "linear-svm")) {
      var trained = pipeline.train(algorithm, data);
      var bundle = new ModelBundle(trained, data, "synthetic-mechanics-only", algorithm);
      var file = directory.resolve(algorithm + ".bin").toFile();
      bundle.save(file);
      var prediction =
          ModelBundle.load(file).predict("java developer", extractor.extract("java developer"));
      assertNotNull(prediction.category());
      assertTrue(prediction.score() >= 0 && prediction.score() <= 1);
      assertEquals("CLASSIFIED", prediction.status());
    }
  }
}
