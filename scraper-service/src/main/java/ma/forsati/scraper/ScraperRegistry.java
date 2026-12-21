package ma.forsati.scraper;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class ScraperRegistry {
  private final Map<String, JobScraper> sources =
      Map.of(
          "cih",
          new CihHtmlScraper(),
          "alten",
          new SmartRecruitersScraper(),
          "credit-maroc",
          new PublicRssScraper(
              "credit-maroc",
              "https://creditdumaroc-career.talent-soft.com/handlers/offerRss.ashx?LCID=1036",
              "Crédit du Maroc"),
          "jawb",
          new PublicRssScraper("jawb", "https://jawb.ma/rss.xml", null));

  public Set<String> allowedHosts(String id) {
    get(id);
    return switch (id) {
      case "cih" -> Set.of("recrutement.cihbank.ma");
      case "credit-maroc" -> Set.of("creditdumaroc-career.talent-soft.com");
      case "jawb" -> Set.of("jawb.ma");
      default -> Set.of("api.smartrecruiters.com", "jobs.smartrecruiters.com");
    };
  }

  public JobScraper get(String id) {
    var adapter = sources.get(id);
    if (adapter == null) throw new IllegalArgumentException("No verified adapter for source");
    return adapter;
  }

  public Set<String> ids() {
    return sources.keySet();
  }
}
