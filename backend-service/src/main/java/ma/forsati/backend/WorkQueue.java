package ma.forsati.backend;

import java.util.*;
import ma.forsati.contracts.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class WorkQueue {
  private final JdbcTemplate db;

  public WorkQueue(JdbcTemplate db) {
    this.db = db;
  }

  public record Lease(UUID id, UUID jobId, int revision, int attempts, UUID token) {}

  public Optional<Lease> claim() {
    db.update(
        "UPDATE classification_work SET state='FAILED',last_error='RETRY_EXHAUSTED' WHERE"
            + " state='LEASED' AND lease_until<now() AND attempts>=5");
    db.update(
        "UPDATE jobs j SET classification_status='FAILED' FROM classification_work w WHERE"
            + " w.job_id=j.id AND w.revision=j.revision AND w.state='FAILED' AND"
            + " j.classification_status='PENDING'");
    UUID token = UUID.randomUUID();
    var list =
        db.query(
            "UPDATE classification_work SET state='LEASED',token=?,lease_until=now()+interval '45"
                + " seconds',attempts=attempts+1 WHERE id=(SELECT id FROM classification_work WHERE"
                + " ((state='PENDING' AND available_at<=now()) OR (state='LEASED' AND"
                + " lease_until<now())) AND attempts<5 ORDER BY available_at,id FOR UPDATE SKIP"
                + " LOCKED LIMIT 1) RETURNING *",
            (r, n) ->
                new Lease(
                    r.getObject("id", UUID.class),
                    r.getObject("job_id", UUID.class),
                    r.getInt("revision"),
                    r.getInt("attempts"),
                    r.getObject("token", UUID.class)),
            token);
    return list.stream().findFirst();
  }

  @Transactional
  public boolean complete(Lease l, Prediction p) {
    if (p == null
        || p.skills() == null
        || p.modelVersion() == null
        || !Set.of("CLASSIFIED", "UNVALIDATED").contains(p.status())
        || ("CLASSIFIED".equals(p.status())
            && (p.category() == null
                || p.score() == null
                || !Double.isFinite(p.score())
                || p.score() < 0
                || p.score() > 1))) throw new IllegalArgumentException("Invalid prediction");
    db.queryForList("SELECT id FROM jobs WHERE id=? FOR UPDATE", l.jobId());
    int done =
        db.update(
            "UPDATE jobs SET prediction=?::jsonb,classification_status=? WHERE id=? AND revision=?"
                + " AND EXISTS(SELECT 1 FROM classification_work WHERE id=? AND token=? AND"
                + " state='LEASED' AND lease_until>now())",
            Json.write(p),
            p.status(),
            l.jobId(),
            l.revision(),
            l.id(),
            l.token());
    db.update(
        "UPDATE classification_work SET state=?,lease_until=NULL WHERE id=? AND token=? AND"
            + " state='LEASED' AND lease_until>now()",
        done == 1 ? "DONE" : "SUPERSEDED",
        l.id(),
        l.token());
    return done == 1;
  }

  @Transactional
  public void fail(Lease l, String code) {
    db.queryForList("SELECT id FROM jobs WHERE id=? FOR UPDATE", l.jobId());
    int changed =
        db.update(
            "UPDATE classification_work SET state=CASE WHEN attempts>=5 THEN 'FAILED' ELSE"
                + " 'PENDING' END,last_error=?,available_at=now()+(least(300,power(2,attempts)) *"
                + " interval '1 second'),lease_until=NULL WHERE id=? AND token=? AND state='LEASED'"
                + " AND lease_until>now()",
            code,
            l.id(),
            l.token());
    if (changed > 0 && l.attempts() >= 5)
      db.update(
          "UPDATE jobs SET classification_status='FAILED' WHERE id=? AND revision=?",
          l.jobId(),
          l.revision());
  }

  @Transactional
  public void retry(UUID job) {
    db.queryForList("SELECT id FROM jobs WHERE id=? FOR UPDATE", job);
    db.update(
        "UPDATE classification_work w SET"
            + " state='PENDING',attempts=0,available_at=now(),token=NULL,lease_until=NULL FROM jobs"
            + " j WHERE w.job_id=j.id AND j.id=? AND w.revision=j.revision AND w.state='FAILED'",
        job);
    db.update(
        "UPDATE jobs SET classification_status='PENDING' WHERE id=? AND"
            + " classification_status='FAILED'",
        job);
  }

  public List<Map<String, Object>> monitor() {
    return db.queryForList(
        "SELECT w.id,w.job_id,w.revision,w.state,w.attempts,w.last_error,w.lease_until,j.title FROM"
            + " classification_work w JOIN jobs j ON j.id=w.job_id ORDER BY w.available_at DESC"
            + " LIMIT 200");
  }
}
