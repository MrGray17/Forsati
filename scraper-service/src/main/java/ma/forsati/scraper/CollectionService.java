package ma.forsati.scraper;

import com.fasterxml.jackson.databind.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import ma.forsati.contracts.JobInput;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CollectionService {
  private final ScraperRegistry registry;
  private final String backend, key;
  private final SafeHttp web;
  private final Path outbox;
  private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  public CollectionService(
      ScraperRegistry r,
      @Value("${BACKEND_URL:http://localhost:8080}") String backend,
      @Value("${forsati.internal-key}") String key,
      @Value("${SCRAPER_USER_AGENT:ForsatiAcademic/1.0 (permission-controlled; contact operator)}")
          String ua,
      @Value("${SCRAPER_OUTBOX:./data/outbox}") String path)
      throws Exception {
    registry = r;
    this.backend = backend;
    this.key = key;
    web = new SafeHttp(ua);
    outbox = Path.of(path);
    Files.createDirectories(outbox);
  }

  private String request(String path, String body) throws Exception {
    var b =
        HttpRequest.newBuilder(URI.create(backend + path))
            .timeout(Duration.ofSeconds(15))
            .header("X-Internal-Key", key)
            .header("Content-Type", "application/json");
    var response =
        client.send(
            body == null
                ? b.GET().build()
                : b.POST(HttpRequest.BodyPublishers.ofString(body)).build(),
            HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() / 100 != 2)
      throw new IllegalStateException("BACKEND_HTTP_" + response.statusCode());
    return response.body();
  }

  private SourceAuthorizationPolicy policy(String id) throws Exception {
    JsonNode n = json.readTree(request("/internal/v1/sources/" + id, null));
    Set<String> hosts =
        id.equals("cih")
            ? Set.of("recrutement.cihbank.ma")
            : Set.of("api.smartrecruiters.com", "jobs.smartrecruiters.com");
    return new SourceAuthorizationPolicy(
        id,
        n.path("enabled").asBoolean(),
        n.path("authorization_status").asText(),
        n.path("evidence").asText(),
        n.path("verified_on").isTextual() ? LocalDate.parse(n.path("verified_on").asText()) : null,
        n.path("expires_on").isTextual() ? LocalDate.parse(n.path("expires_on").asText()) : null,
        hosts);
  }

  public synchronized Map<String, Object> run(String id) throws Exception {
    var adapter = registry.get(id);
    var p = policy(id);
    p.requireAuthorized(Clock.systemUTC());
    UUID run = UUID.randomUUID();
    request(
        "/internal/v1/runs",
        json.writeValueAsString(
            Map.of("id", run.toString(), "sourceId", id, "status", "RUNNING", "report", Map.of())));
    int valid = 0, invalid = 0;
    try {
      for (JobInput x : adapter.collect(web, p, 2)) {
        if (x.title() == null
            || x.title().isBlank()
            || x.originalUrl() == null
            || x.sourceRecordId() == null) {
          invalid++;
          continue;
        }
        String body = json.writeValueAsString(x);
        Path spool = outbox.resolve(UUID.randomUUID() + ".json");
        Files.writeString(spool, body, StandardOpenOption.CREATE_NEW);
        valid++;
      }
      deliver();
      Map<String, Object> report =
          Map.of("valid", valid, "invalid", invalid, "outboxPending", pending());
      request(
          "/internal/v1/runs",
          json.writeValueAsString(
              Map.of(
                  "id",
                  run.toString(),
                  "sourceId",
                  id,
                  "status",
                  valid > 0 ? "FINISHED" : "FAILED",
                  "report",
                  report)));
      return report;
    } catch (Exception e) {
      request(
          "/internal/v1/runs",
          json.writeValueAsString(
              Map.of(
                  "id",
                  run.toString(),
                  "sourceId",
                  id,
                  "status",
                  "FAILED",
                  "report",
                  Map.of("code", "COLLECTION_FAILED"))));
      throw e;
    }
  }

  private long pending() throws Exception {
    try (var files = Files.list(outbox)) {
      return files.filter(p -> p.toString().endsWith(".json")).count();
    }
  }

  @Scheduled(fixedDelay = 30000)
  public synchronized void deliver() {
    try (var files = Files.list(outbox)) {
      for (Path p : files.filter(f -> f.toString().endsWith(".json")).limit(100).toList()) {
        try {
          request("/internal/v1/jobs", Files.readString(p));
          Files.delete(p);
        } catch (Exception e) {
          break;
        }
      }
    } catch (Exception e) {
      System.getLogger(getClass().getName())
          .log(System.Logger.Level.WARNING, "Outbox delivery unavailable");
    }
  }

  @Scheduled(cron = "0 0 4 * * *", zone = "Africa/Casablanca")
  public void scheduled() {
    for (String id : registry.ids())
      try {
        if (policy(id).enabled()) run(id);
      } catch (Exception e) {
        System.getLogger(getClass().getName())
            .log(System.Logger.Level.WARNING, "Collection unavailable: " + id);
      }
  }
}
