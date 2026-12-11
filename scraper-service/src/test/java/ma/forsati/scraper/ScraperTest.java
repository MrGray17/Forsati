package ma.forsati.scraper;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;

class ScraperTest {
  @Test
  void cihUsesObservedStructureWithSyntheticContent() {
    String html =
        "<table><tr><td><h3 class='offreLink'><a href='99999_offre-emploi-synthetic.html'>Synthetic"
            + " test position</a></h3><small>10-12-2026 -"
            + " CDI</small></td><td>Test</td><td>Rabat</td></tr></table>";
    var jobs = new CihHtmlScraper().parse(html, "https://recrutement.cihbank.ma/front-offres.html");
    assertEquals(1, jobs.size());
    assertEquals("99999", jobs.getFirst().sourceRecordId());
    assertEquals("Rabat", jobs.getFirst().city());
    assertEquals(LocalDate.of(2026, 12, 10), jobs.getFirst().publicationDate());
    assertNull(jobs.getFirst().description());
    assertNull(jobs.getFirst().opportunityType());
  }

  @Test
  void unknownContractNeverBecomesFact() {
    var x =
        new CihHtmlScraper()
            .parse(
                "<table><tr><td><h3 class='offreLink'><a"
                    + " href='99999_offre-emploi-test.html'>Test</a></h3><small>invalid -"
                    + " #999</small></td><td></td><td></td></tr></table>",
                "https://recrutement.cihbank.ma");
    assertEquals(1, x.size());
    assertNull(x.getFirst().contractType());
    assertNull(x.getFirst().publicationDate());
  }

  @Test
  void detailsStripHtml() {
    assertEquals(
        "Test Java",
        new CihHtmlScraper().detail("<div class='offer-detail'><h3>Test</h3><p>Java</p></div>"));
  }

  @Test
  void jsonExcludesOtherCountriesAndPreservesUnknowns() throws Exception {
    String raw =
        "{\"content\":[{\"id\":\"synthetic-1\",\"postingUrl\":\"https://example.com/synthetic-job\",\"uuid\":\"synthetic-uuid\",\"name\":\"Fixture"
            + " job\",\"location\":{\"country\":\"ma\",\"city\":\"Rabat\"}},{\"id\":\"foreign\",\"name\":\"Foreign\",\"location\":{\"country\":\"fr\"}}]}";
    var jobs = new SmartRecruitersScraper().parse(raw);
    assertEquals(1, jobs.size());
    assertNull(jobs.getFirst().company());
    assertNull(jobs.getFirst().publicationDate());
  }

  @Test
  void malformedJsonFails() {
    assertThrows(Exception.class, () -> new SmartRecruitersScraper().parse("{}"));
  }

  @Test
  void authorizationFailsClosed() {
    var p =
        new SourceAuthorizationPolicy(
            "test",
            false,
            "AUTHORIZED",
            "permission",
            LocalDate.of(2026, 12, 10),
            LocalDate.of(2027, 1, 1),
            Set.of("example.com"));
    assertThrows(
        SecurityException.class,
        () ->
            p.requireAuthorized(
                Clock.fixed(Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC)));
  }

  @Test
  void expiredAuthorizationIsRejected() {
    var p =
        new SourceAuthorizationPolicy(
            "test",
            true,
            "AUTHORIZED",
            "permission",
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 10),
            Set.of("example.com"));
    assertThrows(
        SecurityException.class,
        () ->
            p.requireAuthorized(
                Clock.fixed(Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC)));
  }

  @Test
  void validAuthorizationPasses() {
    new SourceAuthorizationPolicy(
            "test",
            true,
            "AUTHORIZED",
            "permission",
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 20),
            Set.of("example.com"))
        .requireAuthorized(Clock.fixed(Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC));
  }

  @Test
  void blocksSsrfBeforeNetwork() {
    assertThrows(
        SecurityException.class,
        () -> SafeHttp.validate(URI.create("https://127.0.0.1/test"), Set.of("127.0.0.1")));
    assertThrows(
        SecurityException.class,
        () -> SafeHttp.validate(URI.create("http://example.com"), Set.of("example.com")));
    assertThrows(
        SecurityException.class,
        () ->
            SafeHttp.validate(URI.create("https://example.com@localhost"), Set.of("example.com")));
    assertThrows(
        SecurityException.class,
        () -> SafeHttp.validate(URI.create("https://other.example"), Set.of("example.com")));
  }

  @Test
  void retryAfterSupportsBothFormsAndBounds() {
    Clock c = Clock.fixed(Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC);
    assertEquals(2000, SafeHttp.retryAfter("2", c));
    assertEquals(60000, SafeHttp.retryAfter("999", c));
    assertEquals(10000, SafeHttp.retryAfter("Fri, 11 Dec 2026 00:00:10 GMT", c));
    assertEquals(0, SafeHttp.retryAfter("invalid", c));
  }
}
