package ma.forsati.admindesktop;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** MVC JavaFX administration view; authenticated backend is the only data source. */
public final class AdminApplication extends Application {
  @Override
  public void start(Stage stage) {
    var output = new TextArea();
    output.setEditable(false);
    output.setWrapText(true);
    var status = new Label("Connectez-vous avec un compte administrateur.");
    var model =
        new AdminModel(
            System.getenv().getOrDefault("FORSATI_BACKEND_URL", "http://localhost:8080"));
    var controller = new AdminController(model, output, status);
    var email = new TextField();
    email.setPromptText("Adresse e-mail administrateur");
    email.setPrefWidth(260);
    email.setAccessibleText("Adresse e-mail");
    var password = new PasswordField();
    password.setPromptText("Mot de passe");
    password.setPrefWidth(220);
    password.setAccessibleText("Mot de passe");
    var login = new Button("Connexion");
    login.setOnAction(
        e -> {
          controller.login(email.getText(), password.getText());
          password.clear();
        });
    var jobs = new Button("Offres");
    jobs.setOnAction(e -> controller.inspect("/api/v1/jobs?size=100"));
    var sources = new Button("Sources");
    sources.setOnAction(e -> controller.inspect("/api/v1/sources"));
    var work = new Button("Classifications");
    work.setOnAction(e -> controller.inspect("/api/v1/admin/work"));
    var runs = new Button("Collectes");
    runs.setOnAction(e -> controller.inspect("/api/v1/admin/runs"));
    var source = new ComboBox<String>();
    source.getItems().addAll("cih", "alten");
    source.setValue("cih");
    source.setAccessibleText("Source à collecter");
    var collect = new Button("Collecter si autorisée");
    collect.setOnAction(e -> controller.collect(source.getValue()));
    var jobId = new TextField();
    jobId.setPromptText("UUID offre en échec");
    jobId.setPrefWidth(310);
    jobId.setAccessibleText("UUID offre à relancer");
    var retry = new Button("Relancer");
    retry.setOnAction(e -> controller.retry(jobId.getText()));
    var root =
        new VBox(
            18,
            new Label("FORSATI / Console d’administration"),
            new HBox(10, email, password, login),
            new HBox(10, jobs, sources, work, runs),
            new HBox(10, source, collect, jobId, retry),
            output,
            status);
    root.setPadding(new Insets(24));
    VBox.setVgrow(output, Priority.ALWAYS);
    root.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13; -fx-background-color: #f4f7f1;");
    stage.setTitle("Forsati — Administration JavaFX");
    stage.setScene(new Scene(root, 1040, 680));
    if (!Boolean.getBoolean("forsati.gui.smoke")) stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
