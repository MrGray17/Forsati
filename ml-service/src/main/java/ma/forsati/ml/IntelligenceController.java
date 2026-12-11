package ma.forsati.ml;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.io.*;
import java.util.*;
import ma.forsati.contracts.Prediction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
public class IntelligenceController {
  private final SkillExtractor skills = new SkillExtractor();
  private final ModelBundle model;

  public IntelligenceController(@Value("${MODEL_PATH:}") String path) throws Exception {
    model = path.isBlank() ? null : ModelBundle.load(new File(path));
  }

  public record Text(@NotBlank @Size(max = 100000) String text) {}

  @PostMapping("/internal/v1/predict")
  public Prediction predict(@Valid @RequestBody Text text) throws Exception {
    var extracted = skills.extract(text.text());
    return model == null
        ? new Prediction("UNVALIDATED", null, null, "none-unvalidated", extracted)
        : model.predict(text.text(), extracted);
  }

  @PostMapping("/internal/v1/skills")
  public Map<String, Object> skills(@Valid @RequestBody Text text) {
    return Map.of("skills", skills.extract(text.text()));
  }

  @GetMapping("/internal/v1/model")
  public Map<String, Object> model() {
    return Map.of(
        "version",
        model == null ? "none-unvalidated" : model.version(),
        "quality",
        "Requires independent evaluation; see model card");
  }
}
