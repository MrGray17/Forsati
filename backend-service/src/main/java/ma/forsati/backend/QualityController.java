package ma.forsati.backend;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class QualityController {
  private final JdbcTemplate db;

  public QualityController(JdbcTemplate db) {
    this.db = db;
  }

  @GetMapping("/api/v1/admin/quality")
  public Map<String, Object> quality() {
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("records", db.queryForObject("SELECT count(*) FROM jobs", Long.class));
    report.put(
        "quarantinedAttempts", db.queryForObject("SELECT count(*) FROM quarantine", Long.class));
    report.put(
        "revisions", db.queryForObject("SELECT coalesce(sum(revision-1),0) FROM jobs", Long.class));
    report.put(
        "work",
        db.queryForList(
            "SELECT state,count(*) AS count FROM classification_work GROUP BY state ORDER BY"
                + " state"));
    report.put(
        "expired",
        db.queryForObject("SELECT count(*) FROM jobs WHERE status='EXPIRED'", Long.class));
    Map<String, Object> missing = new LinkedHashMap<>();
    for (String field :
        List.of(
            "company",
            "city",
            "region",
            "description",
            "contractType",
            "opportunityType",
            "publicationDate",
            "deadline")) {
      missing.put(
          field,
          db.queryForObject(
              "SELECT count(*) FROM jobs WHERE facts->>? IS NULL OR facts->>?=''",
              Long.class,
              field,
              field));
    }
    report.put("missingFieldCounts", missing);
    report.put("languageDistribution", "Not inferred: language detection remains unvalidated");
    report.put(
        "deduplication", "Unique source/record identity; conservative cross-source retention");
    return report;
  }
}
