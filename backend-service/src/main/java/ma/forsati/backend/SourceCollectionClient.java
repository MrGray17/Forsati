package ma.forsati.backend;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Shared authenticated transport; callers select reviewed sources, and scraper rechecks policy. */
@Component
public class SourceCollectionClient {
  public static final Set<String> SUPPORTED = Set.of("cih", "alten", "credit-maroc", "jawb");
  private final String scraper, key;
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  public SourceCollectionClient(
      @Value("${forsati.scraper-url}") String scraper,
      @Value("${forsati.internal-key}") String key) {
    this.scraper = scraper;
    this.key = key;
  }

  public Map<String, Object> collect(String id) throws Exception {
    if (!SUPPORTED.contains(id)) throw new IllegalArgumentException("Adapter unavailable");
    var response =
        client.send(
            HttpRequest.newBuilder(URI.create(scraper + "/internal/v1/collect/" + id))
                .timeout(Duration.ofMinutes(3))
                .header("X-Internal-Key", key)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build(),
            HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) throw new IllegalStateException("COLLECTION_UNAVAILABLE");
    return Json.MAPPER.readValue(
        response.body(),
        new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
  }
}
