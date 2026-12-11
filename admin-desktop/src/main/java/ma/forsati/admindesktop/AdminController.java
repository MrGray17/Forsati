package ma.forsati.admindesktop;

import java.util.concurrent.Callable;
import javafx.concurrent.Task;
import javafx.scene.control.*;

/** Controller runs remote operations off the JavaFX application thread. */
public final class AdminController {
  private final AdminModel model;
  private final TextArea output;
  private final Label status;

  public AdminController(AdminModel model, TextArea output, Label status) {
    this.model = model;
    this.output = output;
    this.status = status;
  }

  private void run(Callable<String> call) {
    status.setText("Chargement…");
    Task<String> task =
        new Task<>() {
          @Override
          protected String call() throws Exception {
            return call.call();
          }
        };
    task.setOnSucceeded(
        e -> {
          output.setText(task.getValue());
          status.setText("Terminé");
        });
    task.setOnFailed(e -> status.setText("Échec : " + task.getException().getMessage()));
    Thread.ofVirtual().start(task);
  }

  public void login(String email, String password) {
    run(
        () -> {
          model.login(email, password);
          return "Connecté. Choisissez une vue ou une action.";
        });
  }

  public void inspect(String path) {
    run(() -> model.request(path, "GET", null).toPrettyString());
  }

  public void collect(String source) {
    if (!java.util.Set.of("cih", "alten").contains(source)) {
      status.setText("Source sans adaptateur");
      return;
    }
    run(
        () ->
            model
                .request("/api/v1/admin/sources/" + source + "/collect", "POST", null)
                .toPrettyString());
  }

  public void retry(String id) {
    try {
      java.util.UUID.fromString(id);
    } catch (IllegalArgumentException e) {
      status.setText("UUID offre invalide");
      return;
    }
    run(
        () -> {
          model.request("/api/v1/admin/jobs/" + id + "/retry", "POST", null);
          return "Relance demandée pour " + id;
        });
  }
}
