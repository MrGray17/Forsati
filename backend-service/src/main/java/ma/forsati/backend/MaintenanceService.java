package ma.forsati.backend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public final class MaintenanceService {
  private final JdbcTemplate db;

  public MaintenanceService(JdbcTemplate db) {
    this.db = db;
  }

  @Scheduled(cron = "0 15 * * * *", zone = "Africa/Casablanca")
  public void expireAndPrune() {
    db.update(
        "UPDATE jobs SET status='EXPIRED' WHERE status='ACTIVE' AND (facts->>'deadline')::date <"
            + " current_date");
    db.update("DELETE FROM sessions WHERE expires_at<now()");
  }
}
