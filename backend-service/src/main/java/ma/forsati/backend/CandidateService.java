package ma.forsati.backend;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateService {
  private final JdbcTemplate db;
  private final JobRepository jobs;
  private final RecommendationEngine engine;

  public CandidateService(
      JdbcTemplate db, JobRepository jobs, org.springframework.core.env.Environment env) {
    this.db = db;
    this.jobs = jobs;
    engine =
        new RecommendationEngine(
            new RecommendationEngine.Weights(
                env.getProperty("SCORE_SKILLS", Double.class, 0.55),
                env.getProperty("SCORE_DOMAIN", Double.class, 0.2),
                env.getProperty("SCORE_CITY", Double.class, 0.15),
                env.getProperty("SCORE_TYPE", Double.class, 0.1)));
  }

  public record Profile(int version, ProfileData data) {}

  public Profile profile(UUID user) {
    return db.query(
            "SELECT version,data FROM profiles WHERE user_id=?",
            (r, n) ->
                new Profile(r.getInt("version"), Json.read(r.getString("data"), ProfileData.class)),
            user)
        .getFirst();
  }

  public Profile save(UUID user, int expected, ProfileData data) {
    int changed =
        db.update(
            "UPDATE profiles SET version=version+1,data=?::jsonb,updated_at=now() WHERE user_id=?"
                + " AND version=?",
            Json.write(data),
            user,
            expected);
    if (changed != 1)
      throw new org.springframework.dao.OptimisticLockingFailureException(
          "Profile changed; reload before saving");
    return profile(user);
  }

  public List<Map<String, Object>> recommendations(UUID user) {
    Profile profile = profile(user);
    List<Map<String, Object>> result = new ArrayList<>();
    for (JobView job : jobs.recommendationCandidates()) {
      var score = engine.score(profile.data(), job);
      score.put("profileVersion", profile.version());
      score.put("jobRevision", job.revision());
      result.add(score);
    }
    result.sort(
        Comparator.comparingDouble(
                (Map<String, Object> x) ->
                    x.get("score") == null ? -1 : ((Number) x.get("score")).doubleValue())
            .reversed());
    return new ArrayList<>(result.subList(0, Math.min(100, result.size())));
  }

  public List<JobView> favorites(UUID user) {
    return db.query(
        "SELECT job_id FROM favorites WHERE user_id=? ORDER BY created_at DESC",
        (r, n) -> jobs.get(r.getObject(1, UUID.class)),
        user);
  }

  public void favorite(UUID user, UUID job, boolean value) {
    jobs.get(job);
    if (value)
      db.update(
          "INSERT INTO favorites(user_id,job_id) VALUES(?,?) ON CONFLICT DO NOTHING", user, job);
    else db.update("DELETE FROM favorites WHERE user_id=? AND job_id=?", user, job);
  }

  public List<Map<String, Object>> alerts(UUID user) {
    return db.queryForList(
        "SELECT a.id,a.query,a.city,a.created_at,a.last_read_at,(SELECT count(*) FROM jobs j WHERE"
            + " j.status='ACTIVE' AND j.first_collected_at>a.last_read_at AND"
            + " (to_tsvector('simple',j.title || ' ' || coalesce(j.company,'')) @@"
            + " plainto_tsquery('simple',a.query) OR EXISTS (SELECT 1 FROM"
            + " jsonb_array_elements(coalesce(j.prediction->'skills','[]'::jsonb)) skill WHERE"
            + " lower(skill->>'name')=lower(a.query))) AND ((j.facts->>'deadline') IS NULL OR"
            + " (j.facts->>'deadline')::date>=current_date) AND (a.city IS NULL OR a.city='' OR"
            + " a.city=j.city)) AS unread FROM alerts a WHERE a.user_id=? ORDER BY a.created_at"
            + " DESC",
        user);
  }

  @Transactional
  public void addAlert(UUID user, String q, String city) {
    db.queryForList("SELECT id FROM accounts WHERE id=? FOR UPDATE", user);
    if (db.queryForObject("SELECT count(*) FROM alerts WHERE user_id=?", Integer.class, user) >= 20)
      throw new IllegalArgumentException("20 alerts maximum");
    db.update(
        "INSERT INTO alerts(id,user_id,query,city) VALUES(?,?,?,?)",
        UUID.randomUUID(),
        user,
        q,
        city);
  }

  public void removeAlert(UUID user, UUID id) {
    db.update("DELETE FROM alerts WHERE user_id=? AND id=?", user, id);
  }

  public void readAlert(UUID user, UUID id) {
    db.update("UPDATE alerts SET last_read_at=now() WHERE user_id=? AND id=?", user, id);
  }

  public List<JobView> alertMatches(UUID user, UUID id) {
    var rows = db.queryForList("SELECT query,city FROM alerts WHERE user_id=? AND id=?", user, id);
    if (rows.isEmpty()) throw new NoSuchElementException("Alert not found");
    return jobs.search(
            (String) rows.getFirst().get("query"),
            Objects.toString(rows.getFirst().get("city"), ""),
            "",
            0,
            100)
        .items();
  }
}
