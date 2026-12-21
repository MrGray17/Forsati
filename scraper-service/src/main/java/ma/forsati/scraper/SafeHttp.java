package ma.forsati.scraper;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/** HTTPS allowlist, public-address validation, redirects disabled, bounded response and retries. */
public final class SafeHttp {
  private final HttpClient client =
      HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(8))
          .followRedirects(HttpClient.Redirect.NEVER)
          .build();
  private final Map<String, Long> next = new HashMap<>();
  private final String userAgent;

  private record RobotsSnapshot(String body, Instant checkedAt) {}

  private final Map<String, RobotsSnapshot> robots = new HashMap<>();

  public SafeHttp(String userAgent) {
    if (userAgent == null || userAgent.isBlank())
      throw new IllegalArgumentException("Contactable user agent required");
    this.userAgent = userAgent;
  }

  public static void validate(URI uri, Set<String> hosts) throws IOException {
    if (!"https".equalsIgnoreCase(uri.getScheme())
        || uri.getHost() == null
        || uri.getUserInfo() != null
        || uri.getFragment() != null
        || (uri.getPort() != -1 && uri.getPort() != 443)
        || !hosts.contains(uri.getHost().toLowerCase(Locale.ROOT)))
      throw new SecurityException("URL outside source allowlist");
    for (InetAddress a : InetAddress.getAllByName(uri.getHost())) {
      byte[] b = a.getAddress();
      if (a.isAnyLocalAddress()
          || a.isLoopbackAddress()
          || a.isLinkLocalAddress()
          || a.isSiteLocalAddress()
          || a.isMulticastAddress()
          || (b.length == 16 && (b[0] & 0xfe) == 0xfc)
          || (b.length == 4
              && ((b[0] & 255) == 0
                  || (b[0] & 255) >= 224
                  || ((b[0] & 255) == 100 && (b[1] & 255) >= 64 && (b[1] & 255) <= 127))))
        throw new SecurityException("Non-public destination");
    }
  }

  private synchronized void limit(String host) throws InterruptedException {
    long now = System.currentTimeMillis();
    long delay = next.getOrDefault(host, 0L) - now;
    if (delay > 0) Thread.sleep(delay);
    next.put(host, System.currentTimeMillis() + 1500);
  }

  public static long retryAfter(String value, Clock clock) {
    if (value == null) return 0;
    try {
      return Math.min(60000, Math.max(0, Long.parseLong(value) * 1000));
    } catch (NumberFormatException ex) {
      try {
        return Math.min(
            60000,
            Math.max(
                0,
                Duration.between(
                        clock.instant(),
                        ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
                            .toInstant())
                    .toMillis()));
      } catch (Exception ignored) {
        return 0;
      }
    }
  }

  public String get(URI uri, SourceAuthorizationPolicy policy)
      throws IOException, InterruptedException {
    policy.requireAuthorized(Clock.systemUTC());
    URI current = uri;
    for (int redirect = 0; redirect < 4; redirect++) {
      validate(current, policy.allowedHosts());
      if (!current.getPath().equals("/robots.txt")) {
        RobotsSnapshot snapshot = robots.get(current.getHost());
        if (snapshot == null || snapshot.checkedAt().isBefore(Instant.now().minusSeconds(3600))) {
          String body = get(URI.create("https://" + current.getHost() + "/robots.txt"), policy);
          snapshot = new RobotsSnapshot(body, Instant.now());
          robots.put(current.getHost(), snapshot);
        }
        String path =
            current.getRawPath()
                + (current.getRawQuery() == null ? "" : "?" + current.getRawQuery());
        if (!RobotsRules.allows(snapshot.body(), userAgent, path))
          throw new SecurityException("Source robots rules prohibit requested path");
      }
      for (int attempt = 0; attempt < 3; attempt++) {
        limit(current.getHost());
        var request =
            HttpRequest.newBuilder(current)
                .timeout(Duration.ofSeconds(20))
                .header("User-Agent", userAgent)
                .header("Accept", "text/html,application/json")
                .GET()
                .build();
        HttpResponse<byte[]> response;
        try {
          response =
              client.send(
                  request, info -> new BoundedBodySubscriber(2_000_000, Duration.ofSeconds(20)));
        } catch (IOException ex) {
          if (attempt == 2) throw ex;
          Thread.sleep((1L << attempt) * 500 + ThreadLocalRandom.current().nextInt(200));
          continue;
        }
        int status = response.statusCode();
        {
          if (status >= 300 && status < 400) {
            if (uri.getPath().equals("/robots.txt"))
              throw new IOException("Robots redirect requires manual policy verification");
            String location =
                response
                    .headers()
                    .firstValue("Location")
                    .orElseThrow(() -> new IOException("Missing redirect"));
            current = current.resolve(location);
            validate(current, policy.allowedHosts());
            break;
          }
          if (status == 429 || status == 503 || status == 502 || status == 504) {
            if (attempt == 2) throw new IOException("HTTP retry exhausted: " + status);
            long wait =
                Math.max(
                    retryAfter(
                        response.headers().firstValue("Retry-After").orElse(null),
                        Clock.systemUTC()),
                    (1L << attempt) * 1000);
            Thread.sleep(wait + ThreadLocalRandom.current().nextInt(200));
            continue;
          }
          if (status != 200) throw new IOException("HTTP " + status);
          byte[] bytes = response.body();
          return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        }
      }
    }
    throw new IOException("Redirect or retry limit");
  }
}
