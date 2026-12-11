package ma.forsati.admindesktop;

import com.fasterxml.jackson.databind.*;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;

/** Desktop model owns only HTTP session state; never database credentials. */
public final class AdminModel {
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
  private final ObjectMapper json = new ObjectMapper();
  private final URI base;
  private String token;

  public AdminModel(String base) {
    this.base = URI.create(base);
    if (!this.base.getScheme().equals("https")
        && !(this.base.getScheme().equals("http")
            && java.util.Set.of("localhost", "127.0.0.1").contains(this.base.getHost())))
      throw new IllegalArgumentException("HTTPS backend required outside localhost");
  }

  public void login(String email, String password) throws Exception {
    var reply =
        request(
            "/api/v1/auth/login",
            "POST",
            json.writeValueAsString(Map.of("email", email, "password", password)));
    if (!reply.path("role").asText().equals("ADMIN"))
      throw new SecurityException("Administrator account required");
    token = reply.path("token").asText();
  }

  public JsonNode request(String path, String method, String body) throws Exception {
    var b =
        HttpRequest.newBuilder(base.resolve(path))
            .timeout(Duration.ofSeconds(180))
            .header("Content-Type", "application/json");
    if (token != null) b.header("Authorization", "Bearer " + token);
    var response =
        http.send(
            b.method(
                    method,
                    body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build(),
            HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() / 100 != 2)
      throw new IllegalStateException("Backend HTTP " + response.statusCode());
    return response.body().isBlank() ? json.createObjectNode() : json.readTree(response.body());
  }
}
