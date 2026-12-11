package ma.forsati.ml;

import java.util.*;
import java.util.regex.*;
import ma.forsati.contracts.Prediction.Skill;

public final class SkillExtractor {
  private final Map<String, Pattern> patterns = new LinkedHashMap<>();

  public SkillExtractor() {
    add("Java", "java");
    add("JavaScript", "javascript", "js");
    add("TypeScript", "typescript");
    add("Spring Boot", "spring boot");
    add("Python", "python");
    add("SQL", "sql");
    add("PostgreSQL", "postgresql", "postgres");
    add("Docker", "docker");
    add("Kubernetes", "kubernetes", "k8s");
    add("AWS", "aws", "amazon web services");
    add("Azure", "azure");
    add("Git", "git");
    add("Apache Spark", "apache spark", "spark");
    add("Airflow", "airflow");
    add("Power BI", "power bi", "powerbi");
    add("Excel", "excel");
    add("SAP", "sap");
    add("Accounting", "accounting", "comptabilité", "comptabilite");
    add("Project Management", "project management", "gestion de projet");
    add("C++", "c++");
    add("C", "c");
    add("C#", "c#");
    add(".NET", ".net", "dotnet");
    add("Sales", "vente", "sales");
    add("Logistics", "logistique", "logistics");
    add("Recruitment", "recrutement", "recruitment");
    add("Customer Service", "service client", "customer service");
  }

  private void add(String name, String... aliases) {
    patterns.put(
        name,
        Pattern.compile(
            "(?iu)(?<![\\p{L}\\p{N}_+#.])(?:"
                + String.join("|", Arrays.stream(aliases).map(Pattern::quote).toList())
                + ")(?![\\p{L}\\p{N}_+#])"));
  }

  public List<Skill> extract(String text) {
    String value =
        java.text.Normalizer.normalize(
            Objects.requireNonNullElse(text, ""), java.text.Normalizer.Form.NFKC);
    var result = new ArrayList<Skill>();
    patterns.forEach(
        (name, p) -> {
          var m = p.matcher(value);
          String requirement = null;
          while (m.find()) {
            int a = Math.max(0, m.start() - 70), b = Math.min(value.length(), m.end() + 50);
            String before = value.substring(a, m.start()).toLowerCase(Locale.ROOT);
            String after = value.substring(m.end(), b).toLowerCase(Locale.ROOT);
            boolean
                preferred =
                    before.matches(
                            "(?s).*(souhaité|souhaitee|souhaitée|preferred|atout|idéalement)[^.;\n"
                                + "]*")
                        || after.matches(
                            "(?s)^\\s*(?:est\\s+)?(?:souhaité|souhaitée|preferred|apprécié).*"),
                required =
                    before.matches("(?s).*(requis|required|exigé|obligatoire|maîtrise)[^.;\n]*")
                        || after.matches(
                            "(?s)^\\s*(?:est\\s+)?(?:requis|required|exigé|obligatoire).*");
            String current = preferred ? "PREFERRED" : required ? "REQUIRED" : "UNSPECIFIED";
            if (requirement == null
                || current.equals("REQUIRED")
                || requirement.equals("UNSPECIFIED")) requirement = current;
          }
          if (requirement != null) result.add(new Skill(name, requirement));
        });
    return List.copyOf(result);
  }
}
