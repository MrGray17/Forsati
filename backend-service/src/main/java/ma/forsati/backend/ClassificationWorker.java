package ma.forsati.backend;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import ma.forsati.contracts.Prediction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ClassificationWorker {
  private final WorkQueue queue;
  private final JobRepository jobs;
  private final String url, key;
  private final boolean enabled;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  public ClassificationWorker(
      WorkQueue q,
      JobRepository j,
      @Value("${forsati.ml-url}") String u,
      @Value("${forsati.internal-key}") String k,
      @Value("${forsati.worker-enabled}") boolean e) {
    queue = q;
    jobs = j;
    url = u;
    key = k;
    enabled = e;
  }

  @Scheduled(fixedDelay = 2000)
  public void tick() {
    if (!enabled) return;
    queue
        .claim()
        .ifPresent(
            l -> {
              try {
                var x = jobs.get(l.jobId()).facts();
                var request =
                    HttpRequest.newBuilder(URI.create(url + "/internal/v1/predict"))
                        .timeout(Duration.ofSeconds(20))
                        .header("X-Internal-Key", key)
                        .header("Content-Type", "application/json")
                        .POST(
                            HttpRequest.BodyPublishers.ofString(
                                Json.write(
                                    Map.of(
                                        "text",
                                        x.title()
                                            + " "
                                            + java.util.Objects.requireNonNullElse(
                                                x.description(), "")))))
                        .build();
                var response = http.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) throw new IllegalStateException("ML_HTTP");
                queue.complete(l, Json.read(response.body(), Prediction.class));
              } catch (Exception ex) {
                if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
                queue.fail(l, "ML_UNAVAILABLE_OR_INVALID");
              }
            });
  }
}
