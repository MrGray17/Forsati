package ma.forsati.backend;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
  @Bean
  org.springframework.security.core.userdetails.UserDetailsService noBasicUsers() {
    return name -> {
      throw new org.springframework.security.core.userdetails.UsernameNotFoundException(
          "Bearer authentication only");
    };
  }

  @Bean
  ApplicationRunner admin(
      AccountService service,
      @Value("${ADMIN_EMAIL:}") String email,
      @Value("${ADMIN_PASSWORD:}") String password) {
    return args -> service.bootstrap(email, password);
  }

  @Bean
  SecurityFilterChain security(
      HttpSecurity http, AccountService accounts, @Value("${forsati.internal-key}") String secret)
      throws Exception {
    if (secret.length() < 32)
      throw new IllegalArgumentException("INTERNAL_API_KEY requires at least 32 characters");
    return http.csrf(c -> c.disable())
        .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/actuator/health",
                        "/openapi.json",
                        "/api/v1/auth/**",
                        "/api/v1/jobs/**",
                        "/api/v1/analytics",
                        "/api/v1/sources")
                    .permitAll()
                    .requestMatchers(
                        org.springframework.http.HttpMethod.GET,
                        "/api/v1/refresh",
                        "/api/v1/refresh/*")
                    .permitAll()
                    .requestMatchers("/internal/**")
                    .hasRole("INTERNAL")
                    .requestMatchers("/api/v1/admin/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            e ->
                e.authenticationEntryPoint(
                        (q, r, x) -> {
                          r.setStatus(401);
                          r.setContentType("application/json");
                          r.getWriter().write("{\"code\":\"UNAUTHENTICATED\"}");
                        })
                    .accessDeniedHandler(
                        (q, r, x) -> {
                          r.setStatus(403);
                          r.setContentType("application/json");
                          r.getWriter().write("{\"code\":\"FORBIDDEN\"}");
                        }))
        .addFilterBefore(
            new AccessFilter(accounts, secret), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  static final class AccessFilter extends OncePerRequestFilter {
    private final AccountService accounts;
    private final byte[] key;
    private final ConcurrentHashMap<String, Bucket> limits = new ConcurrentHashMap<>();

    private record Bucket(long window, int count) {}

    AccessFilter(AccountService a, String k) {
      accounts = a;
      key = k.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest req, HttpServletResponse res, FilterChain chain)
        throws ServletException, IOException {
      String correlation = UUID.randomUUID().toString();
      res.setHeader("X-Request-ID", correlation);
      res.setHeader("Cache-Control", "no-store");
      if (req.getRequestURI().startsWith("/api/v1/auth/") || req.getRequestURI().endsWith("/cv")) {
        long window = System.currentTimeMillis() / 60000;
        limits.entrySet().removeIf(e -> e.getValue().window() < window);
        if (limits.size() > 10000) {
          res.setStatus(429);
          return;
        }
        Bucket b =
            limits.compute(
                req.getRemoteAddr(),
                (k, old) ->
                    new Bucket(
                        window, old == null || old.window() != window ? 1 : old.count() + 1));
        if (b.count() > 20) {
          res.setStatus(429);
          res.setHeader("Retry-After", "60");
          res.setContentType("application/json");
          res.getWriter().write("{\"code\":\"RATE_LIMITED\"}");
          return;
        }
      }
      String internal = req.getHeader("X-Internal-Key");
      String auth = req.getHeader("Authorization");
      if (req.getRequestURI().startsWith("/internal/")
          && internal != null
          && MessageDigest.isEqual(key, internal.getBytes(StandardCharsets.UTF_8)))
        SecurityContextHolder.getContext()
            .setAuthentication(
                new UsernamePasswordAuthenticationToken(
                    "internal", null, List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))));
      else if (auth != null && auth.startsWith("Bearer ") && auth.length() < 200)
        accounts
            .identify(auth.substring(7))
            .ifPresent(
                i ->
                    SecurityContextHolder.getContext()
                        .setAuthentication(
                            new UsernamePasswordAuthenticationToken(
                                i.id().toString(),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + i.role())))));
      chain.doFilter(req, res);
    }
  }
}
