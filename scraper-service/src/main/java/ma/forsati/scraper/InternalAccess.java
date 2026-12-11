package ma.forsati.scraper;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public final class InternalAccess extends OncePerRequestFilter {
  private final byte[] key;

  public InternalAccess(@Value("${forsati.internal-key}") String secret) {
    if (secret.length() < 32)
      throw new IllegalArgumentException("INTERNAL_API_KEY requires 32 characters");
    key = secret.getBytes(StandardCharsets.UTF_8);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    if (!req.getRequestURI().equals("/actuator/health")) {
      String supplied = req.getHeader("X-Internal-Key");
      if (supplied == null
          || !MessageDigest.isEqual(key, supplied.getBytes(StandardCharsets.UTF_8))) {
        res.setStatus(401);
        res.setContentType("application/json");
        res.getWriter().write("{\"code\":\"UNAUTHENTICATED\"}");
        return;
      }
    }
    chain.doFilter(req, res);
  }
}
