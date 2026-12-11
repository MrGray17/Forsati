package ma.forsati.ml;

import java.io.*;
import java.util.*;
import ma.forsati.contracts.Prediction;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.*;

public final class ModelBundle implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
  private final FilteredClassifier model;
  private final Instances header;
  private final String version;
  private final String algorithm;

  public ModelBundle(FilteredClassifier model, Instances header, String version, String algorithm) {
    this.model = model;
    this.header = new Instances(header, 0);
    this.version = version;
    this.algorithm = algorithm;
  }

  public synchronized Prediction predict(String text, List<Prediction.Skill> skills)
      throws Exception {
    Instance x = new DenseInstance(2);
    x.setDataset(header);
    x.setValue(0, new TextProcessor().process(text));
    x.setMissing(1);
    double[] scores = model.distributionForInstance(x);
    int best = Utils.maxIndex(scores);
    return new Prediction(
        "CLASSIFIED",
        header.classAttribute().value(best),
        scores[best],
        version + ":" + algorithm,
        skills);
  }

  public String version() {
    return version;
  }

  public void save(File file) throws Exception {
    SerializationHelper.write(file.getAbsolutePath(), this);
  }

  /** Load only operator-controlled local artifacts, never user uploads. */
  public static ModelBundle load(File file) throws Exception {
    return (ModelBundle) SerializationHelper.read(file.getAbsolutePath());
  }
}
