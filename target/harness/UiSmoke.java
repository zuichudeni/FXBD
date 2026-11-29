import com.xx.UI.complex.textArea.view.BDTextArea;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class UiSmoke {
    static final CountDownLatch done = new CountDownLatch(1);
    static final AtomicReference<Throwable> failure = new AtomicReference<>();

    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {
            try {
                createUi();
            } catch (Throwable t) {
                fail(t);
            }
        });
        if (!done.await(25, TimeUnit.SECONDS)) {
            System.err.println("UI SMOKE TIMEOUT");
            Platform.exit();
            System.exit(2);
        }
        Platform.exit();
        if (failure.get() != null) System.exit(1);
    }

    static void createUi() {
        BDTextArea area = new BDTextArea("""
                package demo;

                public class A {
                    // comment
                    private String s = "hello";
                    public int add(int a, int b) {
                        return a + b;
                    }
                }
                """);
        area.setFileType(BDTextFileType.JAVA);
        BorderPane root = new BorderPane(area);
        Scene scene = new Scene(root, 900, 600);
        File css = new File("D:/project/FXBD/src/main/resources/css/cupertino-light.css");
        scene.getStylesheets().add(css.toURI().toString());
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setX(100);
        stage.setY(100);
        stage.setOpacity(0.01);
        stage.show();
        stage.requestFocus();
        area.requestFocus();

        // 等待异步语法分析和布局完成后再检查/截图
        new Thread(() -> {
            try {
                Thread.sleep(1200);
            } catch (InterruptedException ignored) {
            }
            Platform.runLater(() -> {
                try {
                    runChecks(area, root, scene, stage);
                } catch (Throwable t) {
                    fail(t);
                } finally {
                    done.countDown();
                }
            });
        }, "ui-smoke-delay").start();
    }

    static void runChecks(BDTextArea area, BorderPane root, Scene scene, Stage stage) {
        root.applyCss();
        root.layout();
        area.applyCss();
        area.layout();

        long lineNumbers = root.lookupAll(".bd-line-number").size();
        long gutters = root.lookupAll(".bd-gutter").size();
        long currentLines = root.lookupAll(".bd-current-line").size();
        long carets = root.lookupAll(".bd-caret").size();
        long guides = root.lookupAll(".bd-indent-guide").size();
        System.out.println("lookup: lineNumbers=" + lineNumbers + " gutters=" + gutters
                + " currentLines=" + currentLines + " carets=" + carets + " guides=" + guides);
        Node hbar = root.lookup(".bd-horizontal-scroll-bar");
        if (hbar instanceof javafx.scene.control.ScrollBar sb)
            System.out.println("hbar visible=" + sb.isVisible() + " max=" + sb.getMax());
        long visibleHbars = root.lookupAll(".scroll-bar").stream()
                .filter(n -> n instanceof javafx.scene.control.ScrollBar sb && sb.getOrientation() == javafx.geometry.Orientation.HORIZONTAL && sb.isVisible())
                .count();
        System.out.println("visible horizontal scrollbars=" + visibleHbars);
        root.lookupAll(".scroll-bar").stream()
                .filter(n -> n instanceof javafx.scene.control.ScrollBar sb && sb.getOrientation() == javafx.geometry.Orientation.HORIZONTAL && sb.isVisible())
                .forEach(n -> {
                    javafx.scene.control.ScrollBar sb = (javafx.scene.control.ScrollBar) n;
                    System.out.println("  hbar class=" + sb.getStyleClass() + " parent="
                            + (sb.getParent() == null ? "null" : sb.getParent().getClass().getSimpleName() + sb.getParent().getStyleClass())
                            + " max=" + sb.getMax() + " w=" + sb.getWidth());
                });

        Node gutterNode = root.lookup(".bd-gutter");
        if (gutterNode != null) {
            System.out.println("gutter bounds=" + gutterNode.getLayoutBounds()
                    + " width=" + gutterNode.getBoundsInParent().getWidth()
                    + " visible=" + gutterNode.isVisible());
        }

        Node flow = root.lookup(".bd-text-flow");
        if (flow instanceof javafx.scene.layout.HBox box) {
            System.out.println("flow padding=" + box.getPadding() + " bounds=" + box.getLayoutBounds()
                    + " layoutX=" + box.getLayoutX());
            for (Node child : box.getChildren()) {
                if (child instanceof javafx.scene.layout.StackPane pane) {
                    System.out.println("text pane layoutX=" + child.getLayoutX() + " w=" + child.getBoundsInParent().getWidth()
                            + " text=" + (pane.getChildren().isEmpty() ? "" : ((javafx.scene.text.Text) pane.getChildren().get(0)).getText()));
                    break;
                }
            }
        }

        for (Node n : root.lookupAll(".BDTextarea-java-text")) {
            if (n instanceof javafx.scene.text.Text text) {
                String t = text.getText();
                if (t != null && (t.equals("package") || t.equals("class") || t.equals("demo"))) {
                    System.out.println("token '" + t + "' classes=" + text.getStyleClass() + " fill=" + text.getFill());
                }
            }
        }

        Node number = root.lookup(".bd-line-number");
        if (number instanceof Label label) {
            System.out.println("line-number text=" + label.getText() + " fill=" + label.getTextFill()
                    + " bounds=" + label.getLayoutBounds());
            if (label.getText() == null || label.getText().isEmpty()) throw new AssertionError("empty line number");
        } else {
            throw new AssertionError("line-number not found");
        }

        Node caret = root.lookup(".bd-caret");
        if (caret instanceof Rectangle rect) {
            Paint fill = rect.getFill();
            System.out.println("caret fill=" + fill + " x=" + rect.getTranslateX() + " y=" + rect.getTranslateY()
                    + " h=" + rect.getHeight());
            if (fill == null) throw new AssertionError("caret fill is null");
        } else {
            throw new AssertionError("caret not found");
        }

        long visibleCurrentLines = root.lookupAll(".bd-current-line").stream()
                .filter(Node::isVisible).count();
        System.out.println("visible current lines=" + visibleCurrentLines);

        Node current = root.lookup(".bd-current-line");
        if (current instanceof Rectangle currentRect) {
            System.out.println("current-line fill=" + currentRect.getFill()
                    + " opacity=" + currentRect.getOpacity() + " visible=" + currentRect.isVisible());
            if (currentRect.getFill() == null || currentRect.getFill().toString().equals("0x00000000")) {
                throw new AssertionError("current line fill not styled: " + currentRect.getFill());
            }
        } else {
            throw new AssertionError("current-line not found");
        }

        // 基础编辑/撤销/选区 API 冒烟
        area.selectAll();
        if (area.getSelectedText().isEmpty()) throw new AssertionError("selectAll failed");
        area.setCaretPosition(new com.xx.UI.complex.textArea.content.BDTextAreaContent.Point(0, 0));
        area.insertText(0, "// x\n");
        if (!area.getText().startsWith("// x\n")) throw new AssertionError("insert failed");
        area.undo();
        if (area.getText().startsWith("// x\n")) throw new AssertionError("undo failed");

        // 搜索面板冒烟：构造、刷新、清空、销毁
        try {
            com.xx.UI.complex.textArea.view.BDTextAreaSearch searchPane =
                    new com.xx.UI.complex.textArea.view.BDTextAreaSearch(area);
            searchPane.setShowSearchBox(true);
            searchPane.refresh();
            searchPane.clearSearch();
            searchPane.dispose();
            System.out.println("search pane ok");
        } catch (Throwable t) {
            throw new AssertionError("search pane failed", t);
        }

        // 文件 API 冒烟：打开/识别/保存/修改状态
        try {
            java.nio.file.Path py = java.nio.file.Path.of("D:/project/FXBD/target/harness/sample.py");
            java.nio.file.Files.createDirectories(py.getParent());
            java.nio.file.Files.writeString(py, "print('hello')\n");
            area.open(py);
            if (area.getFileType() != com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType.PYTHON) {
                throw new AssertionError("file type detect on open: " + area.getFileType());
            }
            if (!area.getText().contains("print")) throw new AssertionError("open text");
            if (area.isModified()) throw new AssertionError("open should reset modified");

            java.nio.file.Path saved = java.nio.file.Path.of("D:/project/FXBD/target/harness/saved.txt");
            area.insertText(area.getLength(), "# note\n");
            if (!area.isModified()) throw new AssertionError("edit should set modified");
            area.save(saved);
            if (area.isModified()) throw new AssertionError("save should reset modified");
            if (!java.nio.file.Files.readString(saved).contains("# note")) throw new AssertionError("saved content");
            System.out.println("file api: type=" + area.getFileType() + " file=" + area.getCurrentFile());
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }

        try {
            WritableImage image = scene.snapshot(null);
            PixelReader reader = image.getPixelReader();
            int w = (int) image.getWidth();
            int h = (int) image.getHeight();
            BufferedImage buffered = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    buffered.setRGB(x, y, reader.getArgb(x, y));
                }
            }
            File out = new File("D:/project/FXBD/target/harness/ui-smoke.png");
            ImageIO.write(buffered, "png", out);
            System.out.println("snapshot=" + out.getAbsolutePath());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        area.dispose();
        stage.close();
    }

    static void fail(Throwable t) {
        failure.set(t);
        t.printStackTrace();
        done.countDown();
    }
}
