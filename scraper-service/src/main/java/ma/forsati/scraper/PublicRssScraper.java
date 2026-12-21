package ma.forsati.scraper;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.*;
import java.util.*;
import ma.forsati.contracts.JobInput;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;

/** Published RSS only: no discovery of private APIs or fetching linked vacancy/candidate pages. */
public final class PublicRssScraper extends AbstractJobScraper {
  private final String id, feed, company;
  private static final Set<String> CITIES =
      Set.of(
          "casablanca",
          "rabat",
          "tanger",
          "marrakech",
          "fès",
          "fes",
          "meknès",
          "meknes",
          "agadir",
          "kénitra",
          "kenitra",
          "oujda",
          "tétouan",
          "tetouan",
          "mohammedia",
          "el jadida",
          "safi",
          "béni mellal",
          "beni mellal",
          "nador",
          "berrechid",
          "nouaceur",
          "dakhla",
          "laâyoune",
          "settat",
          "témara",
          "temara",
          "bouskoura");

  public PublicRssScraper(String id, String feed, String company) {
    this.id = id;
    this.feed = feed;
    this.company = company;
  }

  public String sourceId() {
    return id;
  }

  public String feedUrl() {
    return feed;
  }

  public List<JobInput> parse(String xml) throws Exception {
    if (xml.toUpperCase(Locale.ROOT).contains("<!DOCTYPE"))
      throw new IllegalArgumentException("RSS document types are not accepted");
    var doc = Jsoup.parse(xml, feed, Parser.xmlParser());
    if (doc.selectFirst("rss > channel") == null)
      throw new IllegalArgumentException("RSS schema changed");
    var jobs = new ArrayList<JobInput>();
    var seen = new HashSet<String>();
    for (var item : doc.select("rss > channel > item")) {
      if (jobs.size() >= 100) break;
      String url = item.select("link").text().strip();
      String title = item.select("title").text().strip();
      URI parsed;
      try {
        parsed = URI.create(url);
      } catch (IllegalArgumentException e) {
        continue;
      }
      // RSS may link to the official custom domain, but never to private/foreign destinations.
      Set<String> hosts =
          id.equals("credit-maroc")
              ? Set.of("carriere.creditdumaroc.ma", "creditdumaroc-career.talent-soft.com")
              : Set.of("jawb.ma");
      if (!"https".equals(parsed.getScheme())
          || !hosts.contains(parsed.getHost())
          || parsed.getUserInfo() != null
          || title.isBlank()
          || title.length() > 300
          || !seen.add(url)) continue;
      String recordId =
          HexFormat.of()
              .formatHex(
                  MessageDigest.getInstance("SHA-256")
                      .digest(url.getBytes(StandardCharsets.UTF_8)));
      String city = null, contract = null, domain = null;
      var categories = item.select("category");
      // Both published feeds expose sector, then city, then optional contract categories.
      if (categories.size() >= 2) {
        String sector = categories.getFirst().text().strip();
        String location = categories.get(1).text().strip();
        if (!sector.isEmpty()
            && sector.length() <= 200
            && !CITIES.contains(sector.toLowerCase(Locale.ROOT))) domain = sector;
        if (!location.isEmpty()
            && location.length() <= 120
            && !Set.of("CDI", "CDD", "Stage", "Freelance", "Intérim", "Alternance")
                .contains(location)) city = location;
      }
      for (var category : item.select("category")) {
        String value = category.text().strip();
        if (CITIES.contains(value.toLowerCase(Locale.ROOT))) city = value;
        if (Set.of("CDI", "CDD", "Stage", "Freelance", "Intérim", "Alternance").contains(value))
          contract = value;
      }
      LocalDate published = null;
      try {
        published =
            ZonedDateTime.parse(
                    item.select("pubDate").text().replaceAll(" Z$", " GMT"),
                    DateTimeFormatter.RFC_1123_DATE_TIME)
                .toLocalDate();
      } catch (DateTimeParseException ignored) {
      }
      String description = Jsoup.parse(item.select("description").text()).text().strip();
      jobs.add(
          new JobInput(
              id,
              recordId,
              url,
              url,
              title,
              company,
              description.isEmpty() ? null : description,
              city != null && CITIES.contains(city.toLowerCase(Locale.ROOT)) ? "MA" : null,
              city,
              null,
              "Stage".equals(contract) ? "INTERNSHIP" : null,
              contract,
              null,
              domain,
              null,
              null,
              published,
              null,
              Instant.now()));
    }
    return jobs;
  }

  public List<JobInput> collect(SafeHttp http, SourceAuthorizationPolicy policy, int maxPages)
      throws Exception {
    policy.requireAuthorized(Clock.systemUTC());
    return parse(http.get(URI.create(feed), policy));
  }
}
