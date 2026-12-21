package ma.forsati.scraper;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PublicRssScraperTest {
  private final PublicRssScraper jawb =
      new PublicRssScraper("jawb", "https://jawb.ma/rss.xml", null);

  @Test
  void publishedRssPreservesFactsAndUnknownEmployerAndStableIdentity() throws Exception {
    String fixture =
        "<rss><channel><item><title>SYNTHETIC test stage</title>"
            + "<link>https://jawb.ma/offres/synthetic-test</link><category>Rabat</category><category>Stage</category><description>&lt;p&gt;Synthetic"
            + " Java test&lt;/p&gt;</description><pubDate>Fri, 11 Dec 2026 17:23:49"
            + " GMT</pubDate></item></channel></rss>";
    var job = jawb.parse(fixture).getFirst();
    assertEquals("Rabat", job.city());
    assertEquals("MA", job.country());
    assertEquals("INTERNSHIP", job.opportunityType());
    assertEquals("Synthetic Java test", job.description());
    assertEquals(LocalDate.of(2026, 12, 11), job.publicationDate());
    assertNull(job.company());
    assertNull(job.deadline());
    assertNull(job.sourceDomain());
    assertEquals(job.sourceRecordId(), jawb.parse(fixture).getFirst().sourceRecordId());
  }

  @Test
  void feedLinksOutsideSourceAndDuplicateItemsAreRejected() throws Exception {
    String item = "<item><title>SYNTHETIC</title><link>https://jawb.ma/offres/test</link></item>";
    var jobs =
        jawb.parse(
            "<rss><channel>"
                + item
                + item
                + "<item><title>Bad destination</title>"
                + "<link>https://127.0.0.1/private</link></item></channel></rss>");
    assertEquals(1, jobs.size());
    assertNull(jobs.getFirst().city());
    assertNull(jobs.getFirst().country());
    assertNull(jobs.getFirst().description());
  }

  @Test
  void talentsoftUtcDateAndOfficialCustomDomainArePreserved() throws Exception {
    var scraper =
        new PublicRssScraper(
            "credit-maroc", "https://creditdumaroc-career.talent-soft.com/feed", "Crédit du Maroc");
    var job =
        scraper
            .parse(
                "<rss><channel><item><title>SYNTHETIC</title><link>https://carriere.creditdumaroc.ma/Pages/Offre/detailoffre.aspx?idOffre=999999</link><category>"
                    + "  Casablanca</category><pubDate>Fri, 11 Dec 2026 10:23:16"
                    + " Z</pubDate></item></channel></rss>")
            .getFirst();
    assertEquals(LocalDate.of(2026, 12, 11), job.publicationDate());
    assertEquals("Casablanca", job.city());
    assertNull(job.contractType());
    assertTrue(job.originalUrl().startsWith("https://carriere.creditdumaroc.ma/"));
    assertFalse(
        new ScraperRegistry()
            .allowedHosts("credit-maroc")
            .contains("creditdumaroc-employee.talent-soft.com"));
  }

  @Test
  void schemaChangesAndDtdFailClearly() {
    assertThrows(IllegalArgumentException.class, () -> jawb.parse("<html>Not a feed</html>"));
    assertThrows(
        IllegalArgumentException.class,
        () -> jawb.parse("<!DOCTYPE rss SYSTEM 'file:///private'><rss><channel/></rss>"));
  }

  @Test
  void explicitFeedCityAndSectorRemainFactsEvenWhenCountryIsNotRecognized() throws Exception {
    var job =
        jawb.parse(
                "<rss><channel><item><title>SYNTHETIC</title><link>https://jawb.ma/offres/unknown-location</link><category>Synthetic"
                    + " sector</category><category>Location not in country"
                    + " dictionary</category><category>CDD</category></item></channel></rss>")
            .getFirst();
    assertEquals("Location not in country dictionary", job.city());
    assertEquals("Synthetic sector", job.sourceDomain());
    assertEquals("CDD", job.contractType());
    assertNull(job.country());
  }
}
