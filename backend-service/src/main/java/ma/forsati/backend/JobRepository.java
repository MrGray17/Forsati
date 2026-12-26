package ma.forsati.backend;

import java.sql.*;
import java.util.*;
import ma.forsati.contracts.*;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JobRepository {
  private final JdbcTemplate db;

  public JobRepository(JdbcTemplate db) {
    this.db = db;
  }

  private final RowMapper<JobView> mapper =
      (r, n) ->
          new JobView(
              r.getObject("id", UUID.class),
              Json.read(r.getString("facts"), JobInput.class),
              r.getInt("revision"),
              r.getString("status"),
              r.getString("classification_status"),
              r.getString("prediction") == null
                  ? null
                  : Json.read(r.getString("prediction"), Prediction.class),
              r.getTimestamp("first_collected_at").toInstant(),
              r.getTimestamp("last_observed_at").toInstant());

  @Transactional
  public JobView ingest(JobInput raw) {
    JobInput x = JobNormalizer.normalize(raw);
    String facts = Json.write(x), hash = JobNormalizer.hash(facts);
    UUID proposed = UUID.randomUUID();
    if (!Boolean.TRUE.equals(
        db.queryForObject(
            "SELECT (enabled AND authorization_status='AUTHORIZED' AND verified_on<=current_date"
                + " AND expires_on>=current_date) FROM sources WHERE id=?",
            Boolean.class,
            x.sourceId()))) throw new IllegalArgumentException("Source not authorized/enabled");
    db.update(
        "INSERT INTO"
            + " jobs(id,source_id,source_record_id,title,company,city,opportunity_type,contract_type,facts,content_hash)"
            + " VALUES(?,?,?,?,?,?,?,?,?::jsonb,?) ON CONFLICT(source_id,source_record_id) DO"
            + " NOTHING",
        proposed,
        x.sourceId(),
        x.sourceRecordId(),
        x.title(),
        x.company(),
        x.city(),
        x.opportunityType(),
        x.contractType(),
        facts,
        hash);
    var rows =
        db.queryForList(
            "SELECT id,content_hash,revision FROM jobs WHERE source_id=? AND source_record_id=? FOR"
                + " UPDATE",
            x.sourceId(),
            x.sourceRecordId());
    var row = rows.getFirst();
    UUID id = (UUID) row.get("id");
    if (!hash.equals(row.get("content_hash")))
      db.update(
          "UPDATE jobs SET"
              + " title=?,company=?,city=?,opportunity_type=?,contract_type=?,facts=?::jsonb,content_hash=?,revision=revision+1,prediction=NULL,classification_status='PENDING',status='ACTIVE'"
              + " WHERE id=?",
          x.title(),
          x.company(),
          x.city(),
          x.opportunityType(),
          x.contractType(),
          facts,
          hash,
          id);
    db.update(
        "UPDATE jobs SET last_observed_at=now(),status=CASE WHEN (facts->>'deadline')::date <"
            + " current_date THEN 'EXPIRED' ELSE 'ACTIVE' END WHERE id=?",
        id);
    db.update(
        "INSERT INTO classification_work(id,job_id,revision) SELECT ?,id,revision FROM jobs WHERE"
            + " id=? ON CONFLICT(job_id,revision) DO NOTHING",
        UUID.randomUUID(),
        id);
    return get(id);
  }

  public JobView get(UUID id) {
    var rows = db.query("SELECT * FROM jobs WHERE id=?", mapper, id);
    if (rows.isEmpty()) throw new NoSuchElementException("Opportunity not found");
    return rows.getFirst();
  }

  public Page<JobView> search(String q, String city, String type, int page, int size) {
    return search(q, city, type, "", "", page, size);
  }

  public Page<JobView> search(
      String q, String city, String type, String domain, String contract, int page, int size) {
    if (page < 0 || size < 1 || size > 100)
      throw new IllegalArgumentException("Invalid pagination");
    String where =
        " WHERE status='ACTIVE' AND ((facts->>'deadline') IS NULL OR (facts->>'deadline')::date >="
            + " current_date) AND (?='' OR to_tsvector('simple',title || ' ' ||"
            + " coalesce(company,'')) @@ plainto_tsquery('simple',?) OR EXISTS (SELECT 1 FROM"
            + " jsonb_array_elements(coalesce(prediction->'skills','[]'::jsonb)) skill WHERE"
            + " lower(skill->>'name')=lower(?))) AND (?='' OR city=?) AND (?='' OR"
            + " opportunity_type=?) AND (?='' OR"
            + " coalesce(prediction->>'category',facts->>'sourceDomain')=?) AND (?='' OR"
            + " lower(contract_type)=lower(?))";
    Object[] params = {q, q, q, city, city, type, type, domain, domain, contract, contract};
    long total =
        Objects.requireNonNull(
            db.queryForObject("SELECT count(*) FROM jobs" + where, Long.class, params));
    var p = new ArrayList<Object>(Arrays.asList(params));
    p.add(size);
    p.add((long) page * size);
    return new Page<>(
        db.query(
            "SELECT * FROM jobs" + where + " ORDER BY first_collected_at DESC,id LIMIT ? OFFSET ?",
            mapper,
            p.toArray()),
        total,
        page,
        size);
  }

  public List<JobView> recommendationCandidates() {
    return db.query(
        "SELECT * FROM jobs WHERE status='ACTIVE' AND ((facts->>'deadline') IS NULL OR"
            + " (facts->>'deadline')::date >= current_date) ORDER BY first_collected_at DESC,id",
        mapper);
  }

  public Map<String, Object> analytics() {
    var out = new LinkedHashMap<String, Object>();
    out.put(
        "total", db.queryForObject("SELECT count(*) FROM jobs WHERE status='ACTIVE'", Long.class));
    out.put(
        "period",
        db.queryForList(
            "SELECT min(first_collected_at) AS first,max(last_observed_at) AS last FROM jobs"));
    for (String field : List.of("city", "contract_type", "source_id", "classification_status"))
      out.put(
          field,
          db.queryForList(
              "SELECT coalesce("
                  + field
                  + ",'Inconnu') AS name,count(*) AS count FROM jobs WHERE status='ACTIVE' GROUP BY"
                  + " 1 ORDER BY 2 DESC,1"));
    out.put(
        "skills",
        db.queryForList(
            "SELECT skill->>'name' AS name,count(*) AS count FROM jobs CROSS JOIN LATERAL"
                + " jsonb_array_elements(coalesce(prediction->'skills','[]')) skill WHERE"
                + " status='ACTIVE' GROUP BY 1 ORDER BY 2 DESC,1 LIMIT 20"));
    out.put(
        "domains",
        db.queryForList(
            "SELECT coalesce(prediction->>'category','Non classé') AS name,count(*) AS count FROM"
                + " jobs WHERE status='ACTIVE' GROUP BY 1 ORDER BY 2 DESC,1"));
    out.put(
        "sampleNotice",
        "Échantillon des sources collectées, non représentatif de tout le marché marocain.");
    return out;
  }
}
