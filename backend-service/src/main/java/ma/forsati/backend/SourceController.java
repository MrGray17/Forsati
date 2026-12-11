package ma.forsati.backend;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class SourceController {
  private final JdbcTemplate db;
  private final String scraper, key;
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  public SourceController(
      JdbcTemplate db,
      @Value("${forsati.scraper-url}") String scraper,
      @Value("${forsati.internal-key}") String key) {
    this.db = db;
    this.scraper = scraper;
    this.key = key;
  }

  @GetMapping("/internal/v1/sources/{id}")
  public Map<String, Object> policy(@PathVariable String id) {
    var rows = db.queryForList("SELECT * FROM sources WHERE id=?", id);
    if (rows.isEmpty()) throw new NoSuchElementException("Source not found");
    return rows.getFirst();
  }

  public record Approval(
      boolean enabled,
      @Size(max = 4000) String evidence,
      LocalDate verifiedOn,
      LocalDate expiresOn,
      boolean collectionAllowed,
      boolean storageAllowed,
      boolean intendedUseAllowed) {}

  @PutMapping("/api/v1/admin/sources/{id}")
  public void approve(@PathVariable String id, @Valid @RequestBody Approval approval) {
    policy(id);
    if (approval.enabled()
        && (!approval.collectionAllowed()
            || !approval.storageAllowed()
            || !approval.intendedUseAllowed()
            || approval.evidence() == null
            || approval.evidence().length() < 21
            || approval.verifiedOn() == null
            || approval.verifiedOn().isAfter(LocalDate.now())
            || approval.expiresOn() == null
            || approval.expiresOn().isBefore(LocalDate.now())))
      throw new IllegalArgumentException(
          "Dated permission covering collection, retention and intended use required");
    db.update(
        "UPDATE sources SET enabled=?,authorization_status=?,evidence=?,verified_on=?,expires_on=?"
            + " WHERE id=?",
        approval.enabled(),
        approval.enabled() ? "AUTHORIZED" : "PENDING_PERMISSION",
        approval.evidence(),
        approval.verifiedOn(),
        approval.expiresOn(),
        id);
  }

  @PostMapping("/api/v1/admin/sources/{id}/collect")
  public Object collect(@PathVariable String id) throws Exception {
    if (!Set.of("cih", "alten").contains(id))
      throw new IllegalArgumentException("Adapter unavailable");
    var p = policy(id);
    if (!Boolean.TRUE.equals(p.get("enabled")))
      throw new IllegalArgumentException("Source disabled");
    var response =
        client.send(
            HttpRequest.newBuilder(URI.create(scraper + "/internal/v1/collect/" + id))
                .timeout(Duration.ofMinutes(3))
                .header("X-Internal-Key", key)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build(),
            HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) throw new IllegalStateException("COLLECTION_UNAVAILABLE");
    return Json.MAPPER.readValue(response.body(), java.util.Map.class);
  }

  public record Run(
      @NotNull UUID id,
      @NotBlank String sourceId,
      @Pattern(regexp = "RUNNING|FINISHED|FAILED") String status,
      @NotNull Map<String, Object> report) {}

  @PostMapping("/internal/v1/runs")
  public void report(@Valid @RequestBody Run run) {
    db.update(
        "INSERT INTO ingestion_runs(id,source_id,status,report) VALUES(?,?,?,?::jsonb) ON"
            + " CONFLICT(id) DO UPDATE SET"
            + " status=excluded.status,report=excluded.report,finished_at=now() WHERE"
            + " ingestion_runs.source_id=excluded.source_id",
        run.id(),
        run.sourceId(),
        run.status(),
        Json.write(run.report()));
  }
}
