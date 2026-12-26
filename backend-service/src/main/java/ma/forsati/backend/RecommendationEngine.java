package ma.forsati.backend;

import java.util.*;
import ma.forsati.contracts.Prediction.Skill;

public final class RecommendationEngine {
  public record Weights(double skills, double domain, double city, double type) {
    public Weights {
      if (skills < 0 || domain < 0 || city < 0 || type < 0 || skills + domain + city + type <= 0)
        throw new IllegalArgumentException("Invalid weights");
    }
  }

  private final Weights weights;

  public RecommendationEngine(Weights w) {
    weights = w;
  }

  public Map<String, Object> score(ProfileData p, JobView j) {
    var matched = new ArrayList<String>();
    var missing = new ArrayList<String>();
    var reasons = new ArrayList<String>();
    var limitations = new ArrayList<String>();
    double numerator = 0, denominator = 0;
    var skills = j.prediction() == null ? List.<Skill>of() : j.prediction().skills();
    Set<String> own = new HashSet<>();
    p.skills().forEach(s -> own.add(s.toLowerCase(Locale.ROOT)));
    for (var s : skills) {
      if (own.contains(s.name().toLowerCase(Locale.ROOT))) matched.add(s.name());
      else missing.add(s.name());
    }
    if (!skills.isEmpty() && !p.skills().isEmpty()) {
      numerator += weights.skills() * (double) matched.size() / skills.size();
      denominator += weights.skills();
      reasons.add(matched.size() + " compétence(s) partagée(s) sur " + skills.size());
    } else limitations.add("Compétences insuffisamment renseignées");
    String domain = j.prediction() == null ? null : j.prediction().category();
    if (domain != null && !p.domains().isEmpty()) {
      denominator += weights.domain();
      if (p.domains().stream().anyMatch(domain::equalsIgnoreCase)) {
        numerator += weights.domain();
        reasons.add("Domaine souhaité");
      }
    } else limitations.add("Domaine non évalué");
    if (j.facts().city() != null && !p.cities().isEmpty()) {
      denominator += weights.city();
      if (p.cities().stream().anyMatch(j.facts().city()::equalsIgnoreCase)) {
        numerator += weights.city();
        reasons.add("Ville souhaitée");
      }
    } else limitations.add("Localisation non évaluée");
    if (j.facts().opportunityType() != null && !p.opportunityTypes().isEmpty()) {
      denominator += weights.type();
      if (p.opportunityTypes().stream().anyMatch(j.facts().opportunityType()::equalsIgnoreCase)) {
        numerator += weights.type();
        reasons.add("Type d'opportunité souhaité");
      }
    } else limitations.add("Type non évalué");
    String experience = j.facts().experience();
    if (experience != null && !experience.isBlank()) {
      limitations.add("Expérience demandée par la source : " + experience);
      if (p.yearsExperience() != null)
        limitations.add("Expérience déclarée : " + p.yearsExperience() + " an(s). Vérifiez les exigences.");
    }
    limitations.add("Expérience non scorée : exigences non structurées");
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("job", j);
    result.put(
        "score", denominator == 0 ? null : Math.round(1000 * numerator / denominator) / 10.0);
    result.put("matchedSkills", matched);
    result.put("missingSkills", missing);
    result.put("reasons", reasons);
    result.put("limitations", limitations);
    result.put("engineVersion", "compatibility-v1");
    return result;
  }
}
