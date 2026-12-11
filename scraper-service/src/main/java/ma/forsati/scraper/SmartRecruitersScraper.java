package ma.forsati.scraper;

import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.util.*;
import ma.forsati.contracts.JobInput;
import org.jsoup.Jsoup;

/**
 * Documented Posting API schema. Public API robots currently prohibits our agent: adapter remains
 * disabled.
 */
public final class SmartRecruitersScraper extends AbstractJobScraper {
  private final ObjectMapper json = new ObjectMapper();

  public String sourceId() {
    return "alten";
  }

  private String text(JsonNode n, String key) {
    return n.path(key).isTextual() ? n.path(key).asText() : null;
  }

  public List<JobInput> parse(String raw) throws Exception {
    var root = json.readTree(raw);
    if (!root.path("content").isArray())
      throw new IllegalArgumentException("Missing content array");
    List<JobInput> jobs = new ArrayList<>();
    for (var n : root.path("content")) {
      String country = text(n.path("location"), "country");
      if (!"ma".equalsIgnoreCase(country)) continue;
      String id = text(n, "id"), url = text(n, "postingUrl");
      if (id == null || url == null || text(n, "name") == null) continue;
      String released = text(n, "releasedDate");
      java.time.LocalDate published = null;
      if (released != null)
        try {
          published =
              java.time.Instant.parse(released).atOffset(java.time.ZoneOffset.UTC).toLocalDate();
        } catch (Exception ignored) {
        }
      String description = null;
      if (n.path("jobAd").path("sections").isObject()) {
        StringBuilder b = new StringBuilder();
        n.path("jobAd")
            .path("sections")
            .forEach(
                s -> {
                  if (s.path("text").isTextual())
                    b.append(Jsoup.parse(s.path("text").asText()).text()).append(' ');
                });
        description = b.toString();
      }
      jobs.add(
          job(
              id,
              url,
              text(n, "name"),
              text(n.path("company"), "name"),
              description,
              text(n.path("location"), "city"),
              "MA",
              null,
              text(n.path("typeOfEmployment"), "label"),
              published));
    }
    return jobs;
  }

  public List<JobInput> collect(SafeHttp http, SourceAuthorizationPolicy policy, int maxPages)
      throws Exception {
    policy.requireAuthorized(java.time.Clock.systemUTC());
    var out = new ArrayList<JobInput>();
    for (int p = 0; p < Math.min(maxPages, 5); p++) {
      String raw =
          http.get(
              URI.create(
                  "https://api.smartrecruiters.com/v1/companies/ALTEN/postings?country=ma&limit=100&offset="
                      + (p * 100)),
              policy);
      JsonNode root = json.readTree(raw);
      if (!root.path("content").isArray())
        throw new IllegalArgumentException("Missing content array");
      for (JsonNode item : root.path("content")) {
        if (!"ma".equalsIgnoreCase(text(item.path("location"), "country"))) continue;
        String id = text(item, "id");
        if (id == null || !id.matches("[A-Za-z0-9-]{1,100}")) continue;
        JsonNode detail =
            json.readTree(
                http.get(
                    URI.create("https://api.smartrecruiters.com/v1/companies/ALTEN/postings/" + id),
                    policy));
        var wrapper = json.createObjectNode();
        wrapper.putArray("content").add(detail);
        out.addAll(parse(json.writeValueAsString(wrapper)));
      }
      if ((p + 1) * 100 >= root.path("totalFound").asInt()) break;
    }
    if (out.isEmpty()) throw new IllegalStateException("No valid Moroccan records");
    return out;
  }
}
