package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 选区渲染冒烟：空白行整行填充、当前行只填充真正选中的内容、聚焦/失焦样式切换。
 */
public class SelectionSmoke {
    static final CountDownLatch done = new CountDownLatch(1);
    static final AtomicReference<Throwable> failure = new AtomicReference<>();

    static final String TEXT = """
            public class A {
                void f() {

                    int x = 1;

                    int y = 2;
                }
            }
            """;

    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {
            try {
                setup();
            } catch (Throwable t) {
                failure.set(t);
                t.printStackTrace();
                done.countDown();
            }
        });
        if (!done.await(25, TimeUnit.SECONDS)) {
            System.err.println("SELECTION SMOKE TIMEOUT");
            Platform.exit();
            System.exit(2);
        }
        Platform.exit();
        if (failure.get() != null) System.exit(1);
    }

    static void setup() {
        BDTextArea area = new BDTextArea(TEXT);
        area.setFileType(BDTextFileType.JAVA);
        area.setSelectRange(new BDTextArea.SelectRange(
                new BDTextAreaContent.Point(1, 0), new BDTextAreaContent.Point(6, 4)));
        area.setCaretPosition(new BDTextAreaContent.Point(6, 4));

        StackPane holder = new StackPane(area);
        Scene scene = new Scene(holder, 900, 600);
        File css = new File("D:/project/FXBD/src/main/resources/css/cupertino-light.css");
        scene.getStylesheets().add(css.toURI().toString());
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setX(80);
        stage.setY(80);
        stage.setOpacity(0.01);
        stage.show();
        stage.requestFocus();
        area.listView.requestFocus();

        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
            Platform.runLater(() -> {
                try {
                    checks(area, scene, stage);
                } catch (Throwable t) {
                    failure.set(t);
                    t.printStackTrace();
                    done.countDown();
                    stage.close();
                }
            });
        }, "selection-smoke-delay").start();
    }

    static void checks(BDTextArea area, Scene scene, Stage stage) {
        area.applyCss();
        area.layout();

        BDTextCell blankCell = cellAt(area, 2);
        BDTextCell normalCell = cellAt(area, 3);
        BDTextCell caretCell = cellAt(area, 6);
        if (blankCell == null || normalCell == null || caretCell == null)
            throw new AssertionError("visible cells missing");

        Region blankSelection = (Region) blankCell.lookup(".bd-selection");
        Region normalSelection = (Region) normalCell.lookup(".bd-selection");
        Region caretSelection = (Region) caretCell.lookup(".bd-selection");
        if (blankSelection == null || normalSelection == null || caretSelection == null)
            throw new AssertionError("selection node missing");
        System.out.println("blank idx=" + blankCell.getIndex() + " vis=" + blankSelection.isVisible()
                + " w=" + blankSelection.getWidth() + " x=" + blankSelection.getLayoutX()
                + " fill=" + fillOf(blankSelection));
        System.out.println("normal idx=" + normalCell.getIndex() + " vis=" + normalSelection.isVisible()
                + " w=" + normalSelection.getWidth() + " x=" + normalSelection.getLayoutX()
                + " fill=" + fillOf(normalSelection));
        System.out.println("caret idx=" + caretCell.getIndex() + " vis=" + caretSelection.isVisible()
                + " w=" + caretSelection.getWidth() + " x=" + caretSelection.getLayoutX()
                + " fill=" + fillOf(caretSelection));
        Node currentLine = caretCell.lookup(".bd-current-line");
        System.out.println("caret current-line visible=" + (currentLine != null && currentLine.isVisible())
                + " focusedWith=" + area.isFocusedWith());
        if (!blankSelection.isVisible()) throw new AssertionError("blank line selection invisible");
        if (blankSelection.getWidth() < 100)
            throw new AssertionError("blank line selection width=" + blankSelection.getWidth());
        if (!normalSelection.isVisible()) throw new AssertionError("normal selection invisible");
        if (!caretSelection.isVisible()) throw new AssertionError("caret line selection invisible");
        // 光标行不能整行填充，只能覆盖真正选中的文本
        if (caretSelection.getWidth() >= caretCell.getWidth() - 20)
            throw new AssertionError("caret line selection covers entire row: " + caretSelection.getWidth());

        Paint blankFill = fillOf(blankSelection);
        Paint normalFill = fillOf(normalSelection);
        Paint caretFill = fillOf(caretSelection);
        if (blankFill == null) throw new AssertionError("blank line selection has no fill");
        if (!normalFill.equals(area.getSelectedRangeFill()))
            throw new AssertionError("normal selection fill=" + normalFill);
        if (!caretFill.equals(area.getSelectedRangeFill()))
            throw new AssertionError("caret selection fill=" + caretFill);
        if (!caretSelection.getPseudoClassStates().contains(PseudoClass.getPseudoClass("caret-line")))
            throw new AssertionError("caret line pseudo missing");

        javafx.scene.image.WritableImage image = scene.snapshot(null);
        save(image, "selection-smoke.png");
        boolean focused = area.isFocusedWith();
        if (focused) {
            if (caretSelection.getPseudoClassStates().contains(PseudoClass.getPseudoClass("unfocused")))
                throw new AssertionError("focused selection marked unfocused");
            if (currentLine == null || !currentLine.isVisible())
                throw new AssertionError("current line highlight not visible when focused");
        }

        // 把焦点移到外部容器，验证失焦样式：选区弱化、当前行高亮隐藏
        Node holder = area.getParent();
        holder.setFocusTraversable(true);
        holder.requestFocus();
        PauseTransition pause = new PauseTransition(Duration.millis(350));
        pause.setOnFinished(_ -> {
            try {
                area.applyCss();
                area.layout();
                BDTextCell cell = cellAt(area, 6);
                Region selection = (Region) cell.lookup(".bd-selection");
                if (selection == null) throw new AssertionError("caret selection missing after blur");
                if (area.isFocusedWith()) throw new AssertionError("text area should lose focus");
                if (!selection.getPseudoClassStates().contains(PseudoClass.getPseudoClass("unfocused")))
                    throw new AssertionError("unfocused pseudo missing");
                Paint unfocusedFill = fillOf(selection);
                if (!area.getUnfocusedSelectedRangeFill().equals(unfocusedFill))
                    throw new AssertionError("unfocused selection fill=" + unfocusedFill);
                Node line = cell.lookup(".bd-current-line");
                if (line != null && line.isVisible())
                    throw new AssertionError("current line visible after blur");
                save(scene.snapshot(null), "selection-unfocused.png");
                System.out.println("SELECTION SMOKE OK: blankWidth=" + blankSelection.getWidth()
                        + " normal=" + normalFill + " caret=" + caretFill
                        + " caretWidth=" + caretSelection.getWidth()
                        + " focused=" + focused + " unfocusedFill=" + unfocusedFill
                        + " snapshot=D:/project/FXBD/target/harness/selection-smoke.png");
            } catch (Throwable t) {
                failure.set(t);
                t.printStackTrace();
            } finally {
                done.countDown();
                stage.close();
            }
        });
        pause.play();
    }

    static void save(javafx.scene.image.WritableImage image, String name) {
        javafx.scene.image.PixelReader reader = image.getPixelReader();
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        java.awt.image.BufferedImage buffered = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                buffered.setRGB(x, y, reader.getArgb(x, y));
        java.io.File out = new java.io.File("D:/project/FXBD/target/harness/" + name);
        try {
            javax.imageio.ImageIO.write(buffered, "png", out);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    static BDTextCell cellAt(BDTextArea area, int index) {
        for (javafx.scene.Node node : area.listView.lookupAll(".list-cell")) {
            if (node instanceof BDTextCell cell && cell.getIndex() == index && cell.isVisible())
                return cell;
        }
        return null;
    }

    static Paint fillOf(Region region) {
        if (region.getBackground() == null || region.getBackground().getFills().isEmpty()) return null;
        return region.getBackground().getFills().getFirst().getFill();
    }
}
