package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ScrollBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 书签、固定行号槽与水平滚动的冒烟测试（折叠/滚动条预览已回退）。
 */
public class TextAreaFeatureSmoke {
    static final CountDownLatch done = new CountDownLatch(1);
    static final AtomicReference<Throwable> failure = new AtomicReference<>();
    static BDTextArea plainArea;
    static Stage plainStage;

    static final String TEXT = """
            public class A {
                void f() {
                    int x = 1;
                }
            }
            """ + "x".repeat(300);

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
            System.err.println("TEXTAREA SMOKE TIMEOUT");
            Platform.exit();
            System.exit(2);
        }
        Platform.exit();
        if (failure.get() != null) System.exit(1);
    }

    static void setup() {
        BDTextArea area = new BDTextArea(TEXT);
        area.setFileType(BDTextFileType.JAVA);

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

        // 默认高亮工厂下的结构变更/撤销回归
        plainArea = new BDTextArea("a\nb\nc");
        plainStage = new Stage();
        plainStage.setScene(new Scene(new StackPane(plainArea), 400, 300));
        plainStage.setX(520);
        plainStage.setY(80);
        plainStage.setOpacity(0.01);
        plainStage.show();

        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
            Platform.runLater(() -> {
                try {
                    checks(area);
                } catch (Throwable t) {
                    failure.set(t);
                    t.printStackTrace();
                } finally {
                    done.countDown();
                    stage.close();
                    if (plainStage != null) plainStage.close();
                }
            });
        }, "textarea-smoke-delay").start();
    }

    static void checks(BDTextArea area) {
        area.applyCss();
        area.layout();

        // 默认高亮工厂：多行插入 + 撤销不应因刷新顺序越界
        plainArea.applyCss();
        plainArea.layout();
        plainArea.insertText(0, "x\n");
        plainArea.applyCss();
        plainArea.layout();
        if (plainArea.getLineCount() != 4)
            throw new AssertionError("plain line count after insert: " + plainArea.getLineCount());
        plainArea.undo();
        plainArea.applyCss();
        plainArea.layout();
        if (plainArea.getLineCount() != 3)
            throw new AssertionError("plain line count after undo: " + plainArea.getLineCount());

        if (area.getLineCount() != 6) throw new AssertionError("line count: " + area.getLineCount());
        if (area.listView.getItems().size() != 6)
            throw new AssertionError("items: " + area.listView.getItems().size());
        if (area.lookup(".bd-minimap") != null) throw new AssertionError("minimap should be removed");
        if (area.lookup(".bd-fold-marker") != null) throw new AssertionError("fold marker should be removed");

        // 书签
        area.addBookmark(1);
        area.applyCss();
        area.layout();
        if (!area.isBookmarked(1)) throw new AssertionError("bookmark not added");
        if (area.lookupAll(".bd-gutter-marker").isEmpty())
            throw new AssertionError("bookmark gutter icon missing");
        area.toggleBookmark(1);
        if (area.isBookmarked(1)) throw new AssertionError("bookmark not removed");

        // 水平滚动：内容层平移，行号槽固定
        area.scrollTo(0);
        area.applyCss();
        area.layout();
        ScrollBar horizontalBar = (ScrollBar) area.lookup(".bd-horizontal-scroll-bar");
        if (horizontalBar == null) throw new AssertionError("custom horizontal scrollbar missing");
        if (horizontalBar.getMax() <= 0) throw new AssertionError("horizontal max=" + horizontalBar.getMax());
        horizontalBar.setValue(80);
        area.applyCss();
        area.layout();
        IndexedCell<?> first = area.listView.getFirstVisibleCell();
        if (!(first instanceof BDTextCell cell)) throw new AssertionError("first cell missing");
        double contentTranslate = cell.getContentLayer().getTranslateX();
        double gutterTranslate = cell.getGutter().getTranslateX();
        if (Math.abs(contentTranslate + 80) > 0.6)
            throw new AssertionError("content translate: " + contentTranslate);
        if (Math.abs(gutterTranslate) > 0.001)
            throw new AssertionError("gutter moved: " + gutterTranslate);
        double gutterX = cell.getGutter().localToScene(cell.getGutter().getLayoutBounds()).getMinX();

        horizontalBar.setValue(0);
        area.applyCss();
        area.layout();
        double gutterX2 = cell.getGutter().localToScene(cell.getGutter().getLayoutBounds()).getMinX();
        if (Math.abs(gutterX - gutterX2) > 0.6)
            throw new AssertionError("gutter X changed with scroll: " + gutterX + " -> " + gutterX2);

        // 截图：书签 + 固定行号槽
        area.addBookmark(2);
        area.setCaretPosition(new BDTextAreaContent.Point(2, 0));
        area.applyCss();
        area.layout();
        javafx.scene.image.WritableImage image = area.getScene().snapshot(null);
        javafx.scene.image.PixelReader reader = image.getPixelReader();
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        java.awt.image.BufferedImage buffered = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                buffered.setRGB(x, y, reader.getArgb(x, y));
        java.io.File out = new java.io.File("D:/project/FXBD/target/harness/textarea-features.png");
        try {
            javax.imageio.ImageIO.write(buffered, "png", out);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("TEXTAREA BOOKMARK SMOKE OK: gutterX=" + gutterX
                + " contentScroll=" + contentTranslate + " snapshot=" + out.getAbsolutePath());
    }
}
