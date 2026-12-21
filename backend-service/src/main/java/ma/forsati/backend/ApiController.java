package ma.forsati.backend;

import jakarta.validation.*;
import jakarta.validation.constraints.*;
import java.util.*;
import ma.forsati.contracts.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ApiController {
  private final JobRepository jobs;
  private final WorkQueue queue;
  private final AccountService accounts;
  private final CandidateService candidates;
  private final CvService cvs;
  private final JdbcTemplate db;

  public ApiController(
      JobRepository j,
      WorkQueue q,
      AccountService a,
      CandidateService c,
      CvService cv,
      JdbcTemplate db) {
    jobs = j;
    queue = q;
    accounts = a;
    candidates = c;
    cvs = cv;
    this.db = db;
  }

  private UUID user(Authentication a) {
    return UUID.fromString(a.getName());
  }

  @GetMapping("/api/v1/jobs")
  public Page<JobView> search(
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String city,
      @RequestParam(defaultValue = "") String type,
      @RequestParam(defaultValue = "") String domain,
      @RequestParam(defaultValue = "") String contract,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    if (q.length() > 200
        || city.length() > 120
        || type.length() > 80
        || domain.length() > 200
        || contract.length() > 80) throw new IllegalArgumentException("Filter too long");
    return jobs.search(q, city, type, domain, contract, page, size);
  }

  @GetMapping("/api/v1/jobs/{id}")
  public JobView job(@PathVariable UUID id) {
    return jobs.get(id);
  }

  @GetMapping("/api/v1/analytics")
  public Map<String, Object> analytics() {
    return jobs.analytics();
  }

  @GetMapping("/api/v1/sources")
  public List<Map<String, Object>> sources() {
    return db.queryForList(
        "SELECT id,name,url,enabled,authorization_status,verified_on,integration_status,integration_notes,priority FROM sources ORDER BY name");
  }

  @PostMapping("/internal/v1/jobs")
  public JobView ingest(@Valid @RequestBody JobInput x) {
    return jobs.ingest(x);
  }

  @PostMapping("/api/v1/auth/register")
  public Map<String, Object> register(@Valid @RequestBody AccountService.Credentials c) {
    return accounts.register(c);
  }

  @PostMapping("/api/v1/auth/login")
  public Map<String, Object> login(@Valid @RequestBody AccountService.Credentials c) {
    return accounts.login(c);
  }

  @PostMapping("/api/v1/me/logout")
  public void logout(@RequestHeader("Authorization") String auth) {
    accounts.logout(auth.substring(7));
  }

  @DeleteMapping("/api/v1/me")
  public void delete(Authentication a) {
    accounts.delete(user(a));
  }

  @GetMapping("/api/v1/me/profile")
  public CandidateService.Profile profile(Authentication a) {
    return candidates.profile(user(a));
  }

  public record ProfileUpdate(
      @Min(0) int version, @NotNull @Valid ProfileData data, boolean confirmed) {}

  @PutMapping("/api/v1/me/profile")
  public CandidateService.Profile save(Authentication a, @Valid @RequestBody ProfileUpdate p) {
    if (!p.confirmed()) throw new IllegalArgumentException("Explicit confirmation required");
    return candidates.save(user(a), p.version(), p.data());
  }

  @PostMapping("/api/v1/me/cv")
  public Map<String, Object> cv(@RequestParam MultipartFile file, @RequestParam boolean consent) {
    return cvs.review(file, consent);
  }

  @GetMapping("/api/v1/me/recommendations")
  public List<Map<String, Object>> recommendations(Authentication a) {
    return candidates.recommendations(user(a));
  }

  @GetMapping("/api/v1/me/skill-gaps")
  public Map<String, Long> gaps(Authentication a) {
    Map<String, Long> gaps = new TreeMap<>();
    for (var r : candidates.recommendations(user(a)))
      for (Object s : (List<?>) r.get("missingSkills")) gaps.merge(s.toString(), 1L, Long::sum);
    return gaps;
  }

  @GetMapping("/api/v1/me/favorites")
  public List<JobView> favorites(Authentication a) {
    return candidates.favorites(user(a));
  }

  @PutMapping("/api/v1/me/favorites/{id}")
  public void favorite(Authentication a, @PathVariable UUID id) {
    candidates.favorite(user(a), id, true);
  }

  @DeleteMapping("/api/v1/me/favorites/{id}")
  public void unfavorite(Authentication a, @PathVariable UUID id) {
    candidates.favorite(user(a), id, false);
  }

  public record AlertInput(@NotBlank @Size(max = 200) String query, @Size(max = 120) String city) {}

  @GetMapping("/api/v1/me/alerts")
  public List<Map<String, Object>> alerts(Authentication a) {
    return candidates.alerts(user(a));
  }

  @PostMapping("/api/v1/me/alerts")
  public void alert(Authentication a, @Valid @RequestBody AlertInput x) {
    candidates.addAlert(user(a), x.query(), x.city());
  }

  @DeleteMapping("/api/v1/me/alerts/{id}")
  public void deleteAlert(Authentication a, @PathVariable UUID id) {
    candidates.removeAlert(user(a), id);
  }

  @PostMapping("/api/v1/me/alerts/{id}/read")
  public void readAlert(Authentication a, @PathVariable UUID id) {
    candidates.readAlert(user(a), id);
  }

  @GetMapping("/api/v1/me/alerts/{id}/jobs")
  public List<JobView> matches(Authentication a, @PathVariable UUID id) {
    return candidates.alertMatches(user(a), id);
  }

  @GetMapping("/api/v1/admin/work")
  public List<Map<String, Object>> work() {
    return queue.monitor();
  }

  @PostMapping("/api/v1/admin/jobs/{id}/retry")
  public void retry(@PathVariable UUID id) {
    queue.retry(id);
  }

  @GetMapping("/api/v1/admin/runs")
  public List<Map<String, Object>> runs() {
    return db.queryForList("SELECT * FROM ingestion_runs ORDER BY started_at DESC LIMIT 100");
  }
}
