package ma.forsati.scraper;

import java.time.*;
import java.time.format.*;
import ma.forsati.contracts.JobInput;

public abstract class AbstractJobScraper implements JobScraper {
  protected LocalDate date(String value) {
    if (value == null || value.isBlank()) return null;
    for (var f :
        new DateTimeFormatter[] {
          DateTimeFormatter.ISO_LOCAL_DATE,
          DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT)
        })
      try {
        return LocalDate.parse(value, f);
      } catch (DateTimeParseException ignored) {
      }
    return null;
  }

  protected JobInput job(
      String id,
      String url,
      String title,
      String company,
      String description,
      String city,
      String country,
      String type,
      String contract,
      LocalDate published) {
    return new JobInput(
        sourceId(),
        id,
        url,
        url,
        title,
        company,
        description,
        country,
        city,
        null,
        type,
        contract,
        null,
        null,
        null,
        null,
        published,
        null,
        Instant.now());
  }
}
