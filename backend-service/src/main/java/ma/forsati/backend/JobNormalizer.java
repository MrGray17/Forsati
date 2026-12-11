package ma.forsati.backend;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.text.Normalizer;
import java.util.*;
import ma.forsati.contracts.JobInput;

public final class JobNormalizer {
  private JobNormalizer() {}

  public static String text(String s) {
    if (s == null) return null;
    String normalized =
        Normalizer.normalize(s, Normalizer.Form.NFKC).replaceAll("\\s+", " ").trim();
    return normalized.isEmpty() ? null : normalized;
  }

  public static String city(String s) {
    String n = text(s);
    if (n == null) return null;
    return switch (n.toLowerCase(Locale.ROOT)) {
      case "casa", "casablanca" -> "Casablanca";
      case "rabat", "الرباط" -> "Rabat";
      case "tanger", "tangier" -> "Tanger";
      case "fès", "fes", "fez" -> "Fès";
      default -> n;
    };
  }

  public static String hash(String value) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  private static String url(String s) {
    URI u = URI.create(s);
    if (!"https".equalsIgnoreCase(u.getScheme())
        || u.getHost() == null
        || u.getUserInfo() != null
        || u.getFragment() != null) throw new IllegalArgumentException("HTTPS source URL required");
    return u.normalize().toString();
  }

  public static JobInput normalize(JobInput x) {
    if (x.country() != null && !"MA".equalsIgnoreCase(x.country()))
      throw new IllegalArgumentException("Moroccan records only");
    return new JobInput(
        text(x.sourceId()),
        text(x.sourceRecordId()),
        url(x.originalUrl()),
        url(x.canonicalUrl()),
        text(x.title()),
        text(x.company()),
        text(x.description()),
        x.country() == null ? null : "MA",
        city(x.city()),
        text(x.region()),
        text(x.opportunityType()),
        text(x.contractType()),
        text(x.workplace()),
        text(x.sourceDomain()),
        text(x.experience()),
        text(x.education()),
        x.publicationDate(),
        x.deadline(),
        null);
  }
}
