package ma.forsati.backend;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CvService {
  private final String ml, key;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

  public CvService(
      @org.springframework.beans.factory.annotation.Value("${forsati.ml-url}") String ml,
      @org.springframework.beans.factory.annotation.Value("${forsati.internal-key}") String key) {
    this.ml = ml;
    this.key = key;
  }

  public Map<String, Object> review(MultipartFile file, boolean consent) {
    if (!consent) throw new IllegalArgumentException("Consent required");
    if (file.isEmpty()
        || file.getSize() > 5 * 1024 * 1024
        || !"application/pdf".equalsIgnoreCase(file.getContentType()))
      throw new IllegalArgumentException("PDF up to 5 MB required");
    try {
      byte[] bytes = file.getBytes();
      if (bytes.length < 5
          || !new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"))
        throw new IllegalArgumentException("Invalid PDF signature");
      try (var document = Loader.loadPDF(bytes)) {
        if (document.isEncrypted() || document.getNumberOfPages() > 30)
          throw new IllegalArgumentException("Unencrypted PDF, 30 pages maximum");
        String text = new PDFTextStripper().getText(document);
        if (text.length() > 100000) throw new IllegalArgumentException("PDF text too large");
        if (text.isBlank())
          return Map.of(
              "skills",
              List.of(),
              "requiresManualInput",
              true,
              "notice",
              "PDF scanné : saisissez vos compétences manuellement.");
        var req =
            HttpRequest.newBuilder(URI.create(ml + "/internal/v1/skills"))
                .timeout(Duration.ofSeconds(10))
                .header("X-Internal-Key", key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(Json.write(Map.of("text", text))))
                .build();
        var response = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200)
          throw new IllegalStateException("SKILL_SERVICE_UNAVAILABLE");
        return Map.of(
            "skills",
            Json.MAPPER.convertValue(
                Json.MAPPER.readTree(response.body()).get("skills"), java.util.List.class),
            "requiresManualInput",
            false,
            "notice",
            "Proposition uniquement. Corrigez puis enregistrez votre profil pour confirmer.");
      }
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      if (e instanceof InterruptedException) Thread.currentThread().interrupt();
      throw new IllegalStateException("PDF review unavailable");
    }
  }
}
