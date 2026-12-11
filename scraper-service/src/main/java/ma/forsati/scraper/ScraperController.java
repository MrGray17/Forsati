package ma.forsati.scraper;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class ScraperController {
  private final CollectionService service;

  public ScraperController(CollectionService service) {
    this.service = service;
  }

  @PostMapping("/internal/v1/collect/{id}")
  public Map<String, Object> run(@PathVariable String id) throws Exception {
    return service.run(id);
  }

  @ExceptionHandler(SecurityException.class)
  @ResponseStatus(org.springframework.http.HttpStatus.FORBIDDEN)
  public Map<String, String> denied() {
    return Map.of("code", "SOURCE_NOT_AUTHORIZED");
  }
}
