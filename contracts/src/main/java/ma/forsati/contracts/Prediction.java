package ma.forsati.contracts;

import java.util.List;

public record Prediction(
    String status, String category, Double score, String modelVersion, List<Skill> skills) {
  public record Skill(String name, String requirement) {}
}
