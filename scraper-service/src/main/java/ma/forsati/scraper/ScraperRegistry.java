package ma.forsati.scraper;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class ScraperRegistry {
  private final Map<String, JobScraper> sources =
      Map.of("cih", new CihHtmlScraper(), "alten", new SmartRecruitersScraper());

  public JobScraper get(String id) {
    var adapter = sources.get(id);
    if (adapter == null) throw new IllegalArgumentException("No verified adapter for source");
    return adapter;
  }

  public Set<String> ids() {
    return sources.keySet();
  }
}
