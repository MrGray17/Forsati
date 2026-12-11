package ma.forsati.contracts;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import org.junit.jupiter.api.Test;

class CanonicalJsonTest {
  @Test
  void canonicalDatesRoundTripWithDiscoveredJavaTimeModule() throws Exception {
    var mapper = new ObjectMapper().findAndRegisterModules();
    var input =
        new JobInput(
            "synthetic",
            "fixture",
            "https://example.com/fixture",
            "https://example.com/fixture",
            "Synthetic contract fixture",
            null,
            null,
            "MA",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            LocalDate.of(2026, 12, 11),
            null,
            Instant.parse("2026-12-11T12:00:00Z"));
    var result = mapper.readValue(mapper.writeValueAsString(input), JobInput.class);
    assertEquals(input, result);
    assertNull(result.company());
    assertNull(result.deadline());
  }
}
