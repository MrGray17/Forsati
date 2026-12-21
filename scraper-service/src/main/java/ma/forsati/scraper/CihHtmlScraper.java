package ma.forsati.scraper;

import java.net.URI;
import java.util.*;
import ma.forsati.contracts.JobInput;
import org.jsoup.Jsoup;

/**
 * Public selectors inspected on 2026-12-11/12. Activation requires a dated operator policy decision;
 * robots are independently enforced by SafeHttp on every requested path.
 */
public final class CihHtmlScraper extends AbstractJobScraper {
  public String sourceId() {
    return "cih";
  }

  public List<JobInput> parse(String html, String base) {
    var doc = Jsoup.parse(html, base);
    List<JobInput> jobs = new ArrayList<>();
    for (var link : doc.select("h3.offreLink > a[href]")) {
      var row = link.closest("tr");
      if (row == null) continue;
      String url = link.absUrl("href");
      var id = java.util.regex.Pattern.compile("/(\\d+)_offre-emploi-").matcher(url);
      if (!id.find()) continue;
      String meta = row.select("small").text();
      String[] pieces = meta.split(" - ", 2);
      String city = row.select("td").size() >= 3 ? row.select("td").get(2).text() : null;
      String contract =
          pieces.length == 2 && Set.of("CDI", "CDD", "Stage", "Intérim").contains(pieces[1])
              ? pieces[1]
              : null;
      String type = contract != null && contract.equals("Stage") ? "INTERNSHIP" : null;
      jobs.add(
          job(
              id.group(1),
              url,
              link.text(),
              "CIH BANK",
              null,
              city,
              "MA",
              type,
              contract,
              date(pieces[0])));
    }
    return jobs;
  }

  public String detail(String html) {
    var doc = Jsoup.parse(html);
    var section = doc.selectFirst(".offer-detail");
    return section == null ? null : section.text();
  }

  public List<JobInput> collect(SafeHttp http, SourceAuthorizationPolicy policy, int maxPages)
      throws Exception {
    policy.requireAuthorized(java.time.Clock.systemUTC());
    List<JobInput> result = new ArrayList<>();
    for (int page = 0; page < Math.min(maxPages, 5); page++) {
      var uri = URI.create("https://recrutement.cihbank.ma/front-offres.html?page=" + page);
      String html = http.get(uri, policy);
      var parsed = parse(html, uri.toString());
      if (parsed.isEmpty()) {
        if (page == 0) throw new IllegalStateException("Source schema changed or no listings");
        break;
      }
      for (JobInput x : parsed) {
        String description = detail(http.get(URI.create(x.originalUrl()), policy));
        result.add(
            new JobInput(
                x.sourceId(),
                x.sourceRecordId(),
                x.originalUrl(),
                x.canonicalUrl(),
                x.title(),
                x.company(),
                description,
                x.country(),
                x.city(),
                x.region(),
                x.opportunityType(),
                x.contractType(),
                x.workplace(),
                x.sourceDomain(),
                x.experience(),
                x.education(),
                x.publicationDate(),
                x.deadline(),
                x.collectedAt()));
      }
    }
    return result;
  }
}
