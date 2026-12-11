package ma.forsati.backend;

import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiErrors {
  private final org.springframework.jdbc.core.JdbcTemplate db;

  public ApiErrors(org.springframework.jdbc.core.JdbcTemplate db) {
    this.db = db;
  }

  @ExceptionHandler({
    IllegalArgumentException.class,
    org.springframework.web.bind.MethodArgumentNotValidException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.bind.MissingServletRequestParameterException.class
  })
  ResponseEntity<?> invalid(Exception e, jakarta.servlet.http.HttpServletRequest request) {
    if (request.getRequestURI().equals("/internal/v1/jobs"))
      db.update(
          "INSERT INTO quarantine(id,reason) VALUES(?,'INVALID_INPUT')",
          java.util.UUID.randomUUID());
    return error(400, "INVALID_INPUT");
  }

  @ExceptionHandler(NoSuchElementException.class)
  ResponseEntity<?> missing(Exception e) {
    return error(404, "NOT_FOUND");
  }

  @ExceptionHandler({
    org.springframework.dao.DuplicateKeyException.class,
    org.springframework.dao.OptimisticLockingFailureException.class
  })
  ResponseEntity<?> conflict(Exception e) {
    return error(409, "CONFLICT");
  }

  @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
  ResponseEntity<?> auth(Exception e) {
    return error(401, "INVALID_CREDENTIALS");
  }

  @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
  ResponseEntity<?> large(Exception e) {
    return error(413, "UPLOAD_TOO_LARGE");
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<?> unexpected(Exception e) {
    return error(503, "SERVICE_UNAVAILABLE");
  }

  private ResponseEntity<?> error(int status, String code) {
    return ResponseEntity.status(status).body(Map.of("code", code, "status", status));
  }
}
