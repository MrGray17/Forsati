package ma.forsati.ml;

import com.fasterxml.jackson.databind.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import weka.classifiers.*;
import weka.classifiers.bayes.NaiveBayesMultinomial;
import weka.classifiers.functions.*;
import weka.classifiers.functions.supportVector.PolyKernel;
import weka.classifiers.meta.FilteredClassifier;
import weka.classifiers.rules.ZeroR;
import weka.core.*;
import weka.filters.unsupervised.attribute.StringToWordVector;

/** Offline training entry point; no network and no business database access. */
public final class TrainingPipeline {
  public record Label(
      String id, String text, String category, String labelOrigin, String reviewer) {}

  public record Split(List<Label> train, List<Label> validation, List<Label> test) {}

  private static Set<String> words(String s) {
    return new HashSet<>(List.of(new TextProcessor().process(s).split(" +")));
  }

  private static double similarity(Set<String> a, Set<String> b) {
    var union = new HashSet<>(a);
    union.addAll(b);
    var intersection = new HashSet<>(a);
    intersection.retainAll(b);
    return union.isEmpty() ? 1 : (double) intersection.size() / union.size();
  }

  /**
   * Collapse exact/near duplicates before partitioning; reject conflicting labels. O(n^2), intended
   * for initial <=1000 corpus.
   */
  public List<Label> deduplicate(List<Label> labels) {
    Set<String> ids = new HashSet<>();
    List<Set<String>> tokens = new ArrayList<>();
    int[] parents = new int[labels.size()];
    for (int i = 0; i < labels.size(); i++) {
      Label x = labels.get(i);
      if (x.id() == null
          || !ids.add(x.id())
          || !"HUMAN_REVIEWED".equals(x.labelOrigin())
          || x.reviewer() == null
          || x.reviewer().isBlank()
          || x.text() == null
          || x.text().isBlank()
          || x.category() == null
          || x.category().isBlank())
        throw new IllegalArgumentException(
            "Unique IDs and independent human-reviewed labels required");
      tokens.add(words(x.text()));
      parents[i] = i;
    }
    for (int i = 0; i < labels.size(); i++)
      for (int k = 0; k < i; k++)
        if (similarity(tokens.get(i), tokens.get(k)) >= 0.85) {
          int a = root(parents, i), b = root(parents, k);
          if (a != b) parents[a] = b;
        }
    Map<Integer, Label> groups = new LinkedHashMap<>();
    for (int i = 0; i < labels.size(); i++) {
      int r = root(parents, i);
      Label old = groups.putIfAbsent(r, labels.get(i));
      if (old != null && !old.category().equals(labels.get(i).category()))
        throw new IllegalArgumentException("Conflicting duplicate labels");
    }
    return new ArrayList<>(groups.values());
  }

  private static int root(int[] parents, int index) {
    while (parents[index] != index) {
      parents[index] = parents[parents[index]];
      index = parents[index];
    }
    return index;
  }

  public Split split(List<Label> labels, long seed) {
    Map<String, List<Label>> by = new TreeMap<>();
    deduplicate(labels)
        .forEach(x -> by.computeIfAbsent(x.category(), k -> new ArrayList<>()).add(x));
    if (by.size() < 2) throw new IllegalArgumentException("At least two classes required");
    var train = new ArrayList<Label>();
    var val = new ArrayList<Label>();
    var test = new ArrayList<Label>();
    for (var group : by.values()) {
      if (group.size() < 5)
        throw new IllegalArgumentException("At least five independent groups per class required");
      Collections.shuffle(group, new Random(seed));
      int n = Math.max(1, group.size() / 5);
      test.addAll(group.subList(0, n));
      val.addAll(group.subList(n, 2 * n));
      train.addAll(group.subList(2 * n, group.size()));
    }
    return new Split(train, val, test);
  }

  public Instances instances(List<Label> rows, List<String> categories) {
    ArrayList<Attribute> attrs = new ArrayList<>();
    attrs.add(new Attribute("text", (ArrayList<String>) null));
    attrs.add(new Attribute("category", new ArrayList<>(categories)));
    Instances data = new Instances("forsati-v1", attrs, rows.size());
    data.setClassIndex(1);
    for (Label x : rows) {
      var item = new DenseInstance(2);
      item.setDataset(data);
      item.setValue(0, new TextProcessor().process(x.text()));
      item.setValue(1, x.category());
      data.add(item);
    }
    return data;
  }

  public FilteredClassifier train(String algorithm, Instances train) throws Exception {
    Classifier c =
        switch (algorithm) {
          case "baseline" -> new ZeroR();
          case "naive-bayes" -> new NaiveBayesMultinomial();
          case "logistic" -> new Logistic();
          case "linear-svm" -> {
            var svm = new SMO();
            var kernel = new PolyKernel();
            kernel.setExponent(1);
            svm.setKernel(kernel);
            svm.setBuildCalibrationModels(true);
            svm.setRandomSeed(42);
            yield svm;
          }
          default -> throw new IllegalArgumentException("Unknown algorithm");
        };
    var vector = new StringToWordVector();
    vector.setAttributeIndices("first");
    vector.setLowerCaseTokens(true);
    vector.setTFTransform(true);
    vector.setIDFTransform(true);
    vector.setOutputWordCounts(true);
    vector.setWordsToKeep(5000);
    var pipeline = new FilteredClassifier();
    pipeline.setFilter(vector);
    pipeline.setClassifier(c);
    pipeline.buildClassifier(train);
    return pipeline;
  }

  public Map<String, Object> metrics(Evaluation evaluation, List<String> categories) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("accuracy", evaluation.pctCorrect() / 100);
    double precision = 0, recall = 0, f1 = 0;
    List<Map<String, Object>> per = new ArrayList<>();
    for (int i = 0; i < categories.size(); i++) {
      double p = finite(evaluation.precision(i)),
          r = finite(evaluation.recall(i)),
          f = finite(evaluation.fMeasure(i));
      precision += p;
      recall += r;
      f1 += f;
      double support = Arrays.stream(evaluation.confusionMatrix()[i]).sum();
      per.add(
          Map.of(
              "category",
              categories.get(i),
              "precision",
              p,
              "recall",
              r,
              "f1",
              f,
              "support",
              support));
    }
    m.put("macroPrecision", precision / categories.size());
    m.put("macroRecall", recall / categories.size());
    m.put("macroF1", f1 / categories.size());
    m.put("perClass", per);
    m.put("confusionMatrix", evaluation.confusionMatrix());
    return m;
  }

  private static double finite(double x) {
    return Double.isFinite(x) ? x : 0;
  }

  public Map<String, Object> run(Path input, Path output) throws Exception {
    byte[] bytes = Files.readAllBytes(input);
    ObjectMapper json = new ObjectMapper();
    List<Label> rows = new ArrayList<>();
    for (String line : new String(bytes, java.nio.charset.StandardCharsets.UTF_8).split("\\R"))
      if (!line.isBlank()) rows.add(json.readValue(line, Label.class));
    Split split = split(rows, 42);
    var categories = split.train().stream().map(Label::category).distinct().sorted().toList();
    Instances train = instances(split.train(), categories),
        validation = instances(split.validation(), categories),
        test = instances(split.test(), categories);
    Map<String, Object> comparisons = new LinkedHashMap<>();
    double best = -1;
    String selected = null;
    for (String name : List.of("baseline", "naive-bayes", "logistic", "linear-svm")) {
      var model = train(name, train);
      var evaluation = new Evaluation(train);
      evaluation.evaluateModel(model, validation);
      Map<String, Object> result = metrics(evaluation, categories);
      comparisons.put(name, result);
      double score = ((Number) result.get("macroF1")).doubleValue();
      if (score > best) {
        best = score;
        selected = name;
      }
    }
    // Hyperparameter/model selection ends here. Final test is used once for the selected model and
    // baseline.
    var model = train(selected, train);
    var evaluation = new Evaluation(train);
    evaluation.evaluateModel(model, test);
    var baseline = train("baseline", train);
    var baselineEval = new Evaluation(train);
    baselineEval.evaluateModel(baseline, test);
    String version =
        HexFormat.of()
            .formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))
            .substring(0, 16);
    Files.createDirectories(output);
    new ModelBundle(model, new Instances(train, 0), version, selected)
        .save(output.resolve("model.bin").toFile());
    Map<String, Object> report = new LinkedHashMap<>();
    report.put(
        "datasetSha256",
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
    report.put("seed", 42);
    report.put("selected", selected);
    report.put("validation", comparisons);
    report.put("test", metrics(evaluation, categories));
    report.put("baselineTest", metrics(baselineEval, categories));
    report.put(
        "partitions",
        Map.of(
            "train",
            split.train().stream().map(Label::id).toList(),
            "validation",
            split.validation().stream().map(Label::id).toList(),
            "test",
            split.test().stream().map(Label::id).toList()));
    json.writerWithDefaultPrettyPrinter()
        .writeValue(output.resolve("evaluation.json").toFile(), report);
    return report;
  }

  public static void main(String[] args) throws Exception {
    if (args.length != 2)
      throw new IllegalArgumentException(
          "Usage: TrainingPipeline annotations.jsonl output-directory");
    new TrainingPipeline().run(Path.of(args[0]), Path.of(args[1]));
  }
}
