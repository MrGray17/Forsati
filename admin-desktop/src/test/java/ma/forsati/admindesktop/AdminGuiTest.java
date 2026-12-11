package ma.forsati.admindesktop;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "RUN_GUI_TESTS", matches = "1")
class AdminGuiTest {
  @Test
  void rendersUsefulDesktopControlsWithoutShowingAWindow() throws Exception {
    System.setProperty("forsati.gui.smoke", "true");
    System.setProperty("prism.order", "sw");
    CompletableFuture<Void> done = new CompletableFuture<>();
    Platform.startup(
        () -> {
          try {
            Stage stage = new Stage();
            new AdminApplication().start(stage);
            var scene = stage.getScene();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            var labels =
                scene.getRoot().lookupAll(".button").stream()
                    .filter(n -> n instanceof Button)
                    .map(n -> ((Button) n).getText())
                    .toList();
            assertTrue(
                labels.containsAll(
                    java.util.List.of(
                        "Connexion",
                        "Offres",
                        "Sources",
                        "Classifications",
                        "Collectes",
                        "Collecter si autorisée",
                        "Relancer")));
            var snapshot = scene.snapshot(null);
            assertEquals(1040, snapshot.getWidth());
            assertEquals(680, snapshot.getHeight());
            var image =
                new java.awt.image.BufferedImage(
                    1040, 680, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            var reader = snapshot.getPixelReader();
            for (int y = 0; y < 680; y++)
              for (int x = 0; x < 1040; x++) image.setRGB(x, y, reader.getArgb(x, y));
            Path output = Path.of("../docs/evidence/javafx-admin.png");
            Files.createDirectories(output.getParent());
            javax.imageio.ImageIO.write(image, "png", output.toFile());
            stage.close();
            done.complete(null);
          } catch (Throwable error) {
            done.completeExceptionally(error);
          }
        });
    try {
      done.get(20, TimeUnit.SECONDS);
    } finally {
      Platform.exit();
    }
  }
}
