package ma.forsati.backend;

import jakarta.validation.constraints.*;
import java.security.SecureRandom;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
  private final JdbcTemplate db;
  private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder(12);
  private final SecureRandom random = new SecureRandom();

  public AccountService(JdbcTemplate db) {
    this.db = db;
  }

  public record Credentials(
      @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Size(min = 12, max = 72) String password) {}

  public record Identity(UUID id, String role) {}

  @Transactional
  public Map<String, Object> register(Credentials c) {
    if (c.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException("Password too long");
    UUID id = UUID.randomUUID();
    db.update(
        "INSERT INTO accounts(id,email,password_hash) VALUES(?,?,?)",
        id,
        c.email().trim().toLowerCase(Locale.ROOT),
        passwords.encode(c.password()));
    db.update("INSERT INTO profiles(user_id) VALUES(?)", id);
    return session(id, "CANDIDATE");
  }

  public Map<String, Object> login(Credentials c) {
    var rows =
        db.queryForList(
            "SELECT id,password_hash,role FROM accounts WHERE email=?",
            c.email().trim().toLowerCase(Locale.ROOT));
    String hash =
        rows.isEmpty()
            ? "$2a$12$uyhhL.3aM/wtI4LsLdEu3u9vJ86vXnYSmhs/ym8c6mWd43iuqVCuS"
            : (String) rows.getFirst().get("password_hash");
    boolean valid = passwords.matches(c.password(), hash);
    if (rows.isEmpty() || !valid)
      throw new org.springframework.security.authentication.BadCredentialsException(
          "Invalid credentials");
    var row = rows.getFirst();
    return session((UUID) row.get("id"), (String) row.get("role"));
  }

  private Map<String, Object> session(UUID id, String role) {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    db.update("DELETE FROM sessions WHERE expires_at<now()");
    db.update(
        "INSERT INTO sessions(token_hash,user_id,expires_at) VALUES(?,?,now()+interval '8 hours')",
        JobNormalizer.hash(token),
        id);
    return Map.of("token", token, "id", id, "role", role);
  }

  public Optional<Identity> identify(String token) {
    return db
        .query(
            "SELECT a.id,a.role FROM sessions s JOIN accounts a ON a.id=s.user_id WHERE"
                + " s.token_hash=? AND s.expires_at>now()",
            (r, n) -> new Identity(r.getObject("id", UUID.class), r.getString("role")),
            JobNormalizer.hash(token))
        .stream()
        .findFirst();
  }

  public void logout(String token) {
    db.update("DELETE FROM sessions WHERE token_hash=?", JobNormalizer.hash(token));
  }

  public void delete(UUID id) {
    db.update("DELETE FROM accounts WHERE id=?", id);
  }

  public void bootstrap(String email, String password) {
    if (email.isBlank() || password.isBlank()) return;
    if (password.length() < 12
        || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException("Admin password must have 12-72 bytes");
    UUID id = UUID.randomUUID();
    int created =
        db.update(
            "INSERT INTO accounts(id,email,password_hash,role) VALUES(?,?,?,'ADMIN') ON"
                + " CONFLICT(email) DO NOTHING",
            id,
            email.toLowerCase(Locale.ROOT),
            passwords.encode(password));
    if (created == 1) db.update("INSERT INTO profiles(user_id) VALUES(?)", id);
  }
}
