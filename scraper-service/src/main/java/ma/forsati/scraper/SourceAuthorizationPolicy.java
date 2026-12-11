package ma.forsati.scraper;

import java.time.*;
import java.util.*;

public record SourceAuthorizationPolicy(
    String id,
    boolean enabled,
    String authorizationStatus,
    String evidence,
    LocalDate verifiedOn,
    LocalDate expiresOn,
    Set<String> allowedHosts) {
  public void requireAuthorized(Clock clock) {
    LocalDate today = LocalDate.now(clock);
    if (!enabled
        || !"AUTHORIZED".equals(authorizationStatus)
        || evidence == null
        || evidence.isBlank()
        || verifiedOn == null
        || verifiedOn.isAfter(today)
        || expiresOn == null
        || expiresOn.isBefore(today)
        || allowedHosts == null
        || allowedHosts.isEmpty())
      throw new SecurityException(
          "Source disabled: dated collection, storage and use authorization required");
  }
}
