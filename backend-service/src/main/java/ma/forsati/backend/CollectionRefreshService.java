package ma.forsati.backend;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * One durable global refresh, coalesced requests, fenced leases and remote I/O outside
 * transactions.
 */
@Service
public class CollectionRefreshService {
  public record SourceResult(
      String sourceId,
      String state,
      Integer valid,
      Integer invalid,
      Integer outboxPending,
      String code,
      Instant finishedAt) {}

  public record View(
      UUID id,
      String state,
      Instant createdAt,
      Instant startedAt,
      Instant finishedAt,
      List<String> sources,
      List<SourceResult> results,
      String currentSource,
      long availableJobs,
      Instant nextAllowedAt,
      String failureCode) {}

  public record Ticket(View refresh, boolean started) {}

  record Lease(UUID id, UUID token, List<String> sources, List<SourceResult> results) {}

  public static final class NoActiveSources extends RuntimeException {}

  private final JdbcTemplate db;
  private final SourceCollectionClient collector;
  private final TransactionTemplate transactions;
  private final boolean workerEnabled;

  public CollectionRefreshService(
      JdbcTemplate db,
      SourceCollectionClient collector,
      PlatformTransactionManager transactionManager,
      @Value("${forsati.refresh-worker-enabled:true}") boolean workerEnabled) {
    this.db = db;
    this.collector = collector;
    this.transactions = new TransactionTemplate(transactionManager);
    this.workerEnabled = workerEnabled;
  }

  public Ticket request() {
    return transactions.execute(
        transaction -> {
          db.queryForList("SELECT pg_advisory_xact_lock(72416127)");
          var active =
              db.queryForList(
                  "SELECT id FROM collection_refresh WHERE state IN ('QUEUED','RUNNING') LIMIT 1");
          if (!active.isEmpty()) return new Ticket(get((UUID) active.getFirst().get("id")), false);
          var recent =
              db.queryForList(
                  "SELECT id FROM collection_refresh WHERE"
                      + " coalesce(finished_at,created_at)>now()-interval '5 minutes' ORDER BY"
                      + " created_at DESC LIMIT 1");
          if (!recent.isEmpty()) return new Ticket(get((UUID) recent.getFirst().get("id")), false);
          var sources =
              db
                  .queryForList(
                      "SELECT id FROM sources WHERE enabled AND authorization_status='AUTHORIZED'"
                          + " AND integration_status='READY' AND verified_on<=current_date AND"
                          + " expires_on>=current_date ORDER BY id",
                      String.class)
                  .stream()
                  .filter(SourceCollectionClient.SUPPORTED::contains)
                  .toList();
          if (sources.isEmpty()) throw new NoActiveSources();
          UUID id = UUID.randomUUID();
          db.update(
              "INSERT INTO collection_refresh(id,state,sources) VALUES(?,'QUEUED',?::jsonb)",
              id,
              Json.write(sources));
          return new Ticket(get(id), true);
        });
  }

  private static Instant instant(ResultSet row, String key) throws SQLException {
    Timestamp value = row.getTimestamp(key);
    return value == null ? null : value.toInstant();
  }

  public View latest() {
    var ids =
        db.queryForList(
            "SELECT id FROM collection_refresh ORDER BY created_at DESC LIMIT 1", UUID.class);
    return ids.isEmpty() ? null : get(ids.getFirst());
  }

  public View get(UUID id) {
    var rows =
        db.query(
            "SELECT * FROM collection_refresh WHERE id=?",
            (r, n) -> {
              Instant created = instant(r, "created_at"), finished = instant(r, "finished_at");
              return new View(
                  id,
                  r.getString("state"),
                  created,
                  instant(r, "started_at"),
                  finished,
                  List.of(Json.read(r.getString("sources"), String[].class)),
                  List.of(Json.read(r.getString("results"), SourceResult[].class)),
                  r.getString("current_source"),
                  0,
                  (finished == null ? created : finished).plusSeconds(300),
                  r.getString("failure_code"));
            },
            id);
    if (rows.isEmpty()) throw new NoSuchElementException("Refresh not found");
    View v = rows.getFirst();
    long count =
        Objects.requireNonNull(
            db.queryForObject(
                "SELECT count(*) FROM jobs WHERE status='ACTIVE' AND ((facts->>'deadline') IS NULL"
                    + " OR (facts->>'deadline')::date>=current_date)",
                Long.class));
    return new View(
        v.id(),
        v.state(),
        v.createdAt(),
        v.startedAt(),
        v.finishedAt(),
        v.sources(),
        v.results(),
        v.currentSource(),
        count,
        v.nextAllowedAt(),
        v.failureCode());
  }

  void recoverExpired() {
    db.update(
        "UPDATE collection_refresh SET state=CASE WHEN attempts>=3 THEN CASE WHEN EXISTS (SELECT 1"
            + " FROM jsonb_array_elements(results) r WHERE r->>'state'='FINISHED') THEN 'PARTIAL'"
            + " ELSE 'FAILED' END ELSE 'QUEUED' END,finished_at=CASE WHEN attempts>=3 THEN now()"
            + " ELSE NULL END,failure_code=CASE WHEN attempts>=3 THEN 'RECOVERY_EXHAUSTED' ELSE"
            + " NULL END,current_source=NULL,fencing_token=NULL,lease_until=NULL WHERE"
            + " state='RUNNING' AND lease_until<now()");
  }

  Optional<Lease> claim() {
    UUID token = UUID.randomUUID();
    var rows =
        db.query(
            "UPDATE collection_refresh SET"
                + " state='RUNNING',started_at=coalesce(started_at,now()),attempts=attempts+1,fencing_token=?,lease_until=now()+interval"
                + " '4 minutes' WHERE id=(SELECT id FROM collection_refresh WHERE state='QUEUED'"
                + " FOR UPDATE SKIP LOCKED LIMIT 1) RETURNING id,sources,results",
            (r, n) ->
                new Lease(
                    r.getObject("id", UUID.class),
                    token,
                    List.of(Json.read(r.getString("sources"), String[].class)),
                    List.of(Json.read(r.getString("results"), SourceResult[].class))),
            token);
    return rows.stream().findFirst();
  }

  boolean record(Lease lease, List<SourceResult> results) {
    return db.update(
            "UPDATE collection_refresh SET"
                + " results=?::jsonb,current_source=NULL,lease_until=now()+interval '4 minutes'"
                + " WHERE id=? AND fencing_token=? AND state='RUNNING' AND lease_until>=now()",
            Json.write(results),
            lease.id(),
            lease.token())
        == 1;
  }

  boolean finish(Lease lease, List<SourceResult> results) {
    long successful = results.stream().filter(r -> r.state().equals("FINISHED")).count();
    String state =
        successful == lease.sources().size() ? "FINISHED" : successful == 0 ? "FAILED" : "PARTIAL";
    return db.update(
            "UPDATE collection_refresh SET"
                + " state=?,results=?::jsonb,finished_at=now(),current_source=NULL,fencing_token=NULL,lease_until=NULL"
                + " WHERE id=? AND fencing_token=? AND state='RUNNING' AND lease_until>=now()",
            state,
            Json.write(results),
            lease.id(),
            lease.token())
        == 1;
  }

  private static Integer number(Map<String, Object> report, String key) {
    return report.get(key) instanceof Number value
            && value.longValue() >= 0
            && value.longValue() <= Integer.MAX_VALUE
            && value.doubleValue() == value.longValue()
        ? value.intValue()
        : null;
  }

  void execute(Lease lease) {
    var results = new ArrayList<>(lease.results());
    for (String source : lease.sources()) {
      if (results.stream().anyMatch(r -> r.sourceId().equals(source))) continue;
      if (db.update(
              "UPDATE collection_refresh SET current_source=?,lease_until=now()+interval '4"
                  + " minutes' WHERE id=? AND fencing_token=? AND state='RUNNING' AND"
                  + " lease_until>=now()",
              source,
              lease.id(),
              lease.token())
          != 1) return;
      SourceResult result;
      try {
        var report = collector.collect(source);
        Integer pending = number(report, "outboxPending");
        if (pending == null || number(report, "valid") == null || number(report, "invalid") == null)
          throw new IllegalStateException("INVALID_COLLECTION_REPORT");
        result =
            new SourceResult(
                source,
                pending != null && pending > 0 ? "DELIVERY_PENDING" : "FINISHED",
                number(report, "valid"),
                number(report, "invalid"),
                pending,
                null,
                Instant.now());
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
        return; // Durable lease recovery resumes after a process stop; no invented source failure.
      } catch (Exception failed) {
        result =
            new SourceResult(
                source, "FAILED", null, null, null, "COLLECTION_UNAVAILABLE", Instant.now());
      }
      results.add(result);
      if (!record(lease, results)) return;
    }
    finish(lease, results);
  }

  void workOne() {
    recoverExpired();
    claim().ifPresent(this::execute);
  }

  @Scheduled(
      fixedDelayString = "${forsati.refresh-poll-ms:1000}",
      scheduler = "collectionRefreshScheduler")
  public void scheduled() {
    if (workerEnabled) workOne();
  }
}
