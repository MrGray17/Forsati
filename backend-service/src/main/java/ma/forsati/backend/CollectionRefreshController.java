package ma.forsati.backend;

import java.util.*;
import org.springframework.context.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.bind.annotation.*;

@RestController
public class CollectionRefreshController {
  private final CollectionRefreshService service;

  public CollectionRefreshController(CollectionRefreshService service) {
    this.service = service;
  }

  public record Snapshot(CollectionRefreshService.View refresh) {}

  @GetMapping("/api/v1/refresh")
  public Snapshot latest() {
    return new Snapshot(service.latest());
  }

  @GetMapping("/api/v1/refresh/{id}")
  public CollectionRefreshService.View status(@PathVariable UUID id) {
    return service.get(id);
  }

  @PostMapping("/api/v1/refresh")
  public ResponseEntity<CollectionRefreshService.Ticket> request() {
    var ticket = service.request();
    return ResponseEntity.status(ticket.started() ? 202 : 200).body(ticket);
  }

  @ExceptionHandler(CollectionRefreshService.NoActiveSources.class)
  public ResponseEntity<?> noSources() {
    return ResponseEntity.status(409).body(Map.of("code", "NO_ACTIVE_SOURCES", "status", 409));
  }

  @Bean("collectionRefreshScheduler")
  ThreadPoolTaskScheduler refreshScheduler() {
    var scheduler = new ThreadPoolTaskScheduler();
    scheduler.setPoolSize(1);
    scheduler.setThreadNamePrefix("collection-refresh-");
    scheduler.setDaemon(true);
    return scheduler;
  }
}
