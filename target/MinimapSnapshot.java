import com.xx.UI.complex.textArea.view.BDMinimap;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** 临时截图验证，位于 target 目录，不属于交付源码。 */
public final class MinimapSnapshot {
    public static void main(String[] args) throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.startup(() -> {
            try {
                BDMinimap minimap = new BDMinimap();
                minimap.setPrefSize(80, 600);
                minimap.setLineProvider(() -> 400, line -> {
                    int indent = line % 5 * 2;
                    int length = 10 + (line * 37) % 130;
                    return " ".repeat(indent) + "code_" + line + " " + "x".repeat(length);
                });
                minimap.setMarkerProvider(line -> {
                    if (line % 53 == 0) return Color.web("#E2B93B");
                    if (line % 89 == 0) return Color.web("#E05252");
                    return null;
                });
                minimap.setViewportProvider(() -> 110.0, () -> 48.0);
                minimap.setOnHoverLine(line -> { });
                minimap.refresh();

                StackPane root = new StackPane(minimap);
                root.setStyle("-fx-background-color: #1E1F22; -fx-padding: 20;");
                Scene scene = new Scene(root, 120, 640);
                Stage stage = new Stage();
                stage.setScene(scene);
                stage.show();
                minimiseLater(scene, done, failure);
            } catch (Throwable t) {
                failure.set(t);
                done.countDown();
            }
        });
        if (!done.await(30, TimeUnit.SECONDS)) {
            Platform.exit();
            throw new AssertionError("snapshot timeout");
        }
        Platform.exit();
        if (failure.get() != null) {
            failure.get().printStackTrace(System.err);
            System.exit(1);
        }
        System.out.println("snapshot written: target/minimap-snapshot.png");
    }

    private static void minimiseLater(Scene scene, CountDownLatch done,
                                      AtomicReference<Throwable> failure) {
        Platform.runLater(() -> Platform.runLater(() -> {
            try {
                scene.getRoot().applyCss();
                scene.getRoot().layout();
                WritableImage image = scene.snapshot(null);
                int width = (int) image.getWidth();
                int height = (int) image.getHeight();
                BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                PixelReader reader = image.getPixelReader();
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        buffered.setRGB(x, y, reader.getArgb(x, y));
                    }
                }
                ImageIO.write(buffered, "png", new File("target/minimap-snapshot.png"));
            } catch (Throwable t) {
                failure.set(t);
            } finally {
                done.countDown();
            }
        }));
    }
}
