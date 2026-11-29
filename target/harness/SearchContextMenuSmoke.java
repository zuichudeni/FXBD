package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.search.BDSearchBox;
import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.MenuItem;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.File;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 右键菜单 + 搜索功能冒烟测试。
 */
public class SearchContextMenuSmoke {
    static final CountDownLatch done = new CountDownLatch(1);
    static final AtomicReference<Throwable> failure = new AtomicReference<>();

    static BDTextArea area;
    static BDTextAreaSearch searchPane;
    static Stage stage;

    static final String TEXT = "cat\nconcatenate\ncat\n";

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
        if (!done.await(30, TimeUnit.SECONDS)) {
            System.err.println("SEARCH/CONTEXT SMOKE TIMEOUT");
            Platform.exit();
            System.exit(2);
        }
        Platform.exit();
        if (failure.get() != null) System.exit(1);
    }

    static void setup() {
        area = new BDTextArea(TEXT);
        searchPane = new BDTextAreaSearch(area);
        StackPane root = new StackPane(searchPane);
        Scene scene = new Scene(root, 900, 600);
        File css = new File("D:/project/FXBD/src/main/resources/css/cupertino-light.css");
        scene.getStylesheets().add(css.toURI().toString());
        stage = new Stage();
        stage.setScene(scene);
        stage.setX(80);
        stage.setY(80);
        stage.setOpacity(0.01);
        stage.show();
        stage.requestFocus();
        // 搜索面板可见时触发/刷新搜索；隐藏时 refresh 会清空高亮（预期行为）
        searchPane.setShowSearchBox(true);

        delay(800, SearchContextMenuSmoke::phaseContextMenu);
    }

    static void phaseContextMenu() {
        try {
            area.applyCss();
            area.layout();
            if (!area.hasSearchRequested()) throw new AssertionError("search action not registered");

            BDTextCell cell = cellAt(0);
            if (cell == null) throw new AssertionError("cell0 missing");

            // 有选区：删除可用
            area.setSelectRange(new BDTextArea.SelectRange(
                    new BDTextAreaContent.Point(0, 0), new BDTextAreaContent.Point(0, 3)));
            area.setCaretPosition(new BDTextAreaContent.Point(0, 3));
            area.applyCss();
            area.layout();
            area.showContextMenu(cell, 200, 200, new BDTextAreaContent.Point(0, 1));
            ContextMenu menu = findMenu();
            if (menu == null) throw new AssertionError("text context menu not shown");
            snapshot(menu, "context-menu.png");
            assertItem(menu, "撤销");
            assertItem(menu, "复制");
            assertItem(menu, "粘贴");
            assertItem(menu, "粘贴为纯文本");
            assertItem(menu, "查找");
            assertItem(menu, "替换");
            assertItem(menu, "转到行…");
            assertItem(menu, "插入日期时间");
            assertItem(menu, "添加书签");
            MenuItem deleteItem = item(menu, "删除");
            if (deleteItem.isDisable()) throw new AssertionError("delete should be enabled with selection");
            MenuItem copyItem = item(menu, "复制");
            copyItem.fire();
            // Windows 剪贴板写入是异步的，这里不立即断言内容；菜单项动作已触发
            menu.hide();

            // 无选区：删除禁用
            area.setSelectRange(null);
            area.applyCss();
            area.layout();
            area.showContextMenu(cell, 200, 200, new BDTextAreaContent.Point(0, 0));
            menu = findMenu();
            if (menu == null) throw new AssertionError("text context menu not shown without selection");
            if (!item(menu, "删除").isDisable()) throw new AssertionError("delete should be disabled");
            String[] itemTexts = menu.getItems().stream()
                    .map(MenuItem::getText).filter(java.util.Objects::nonNull).toArray(String[]::new);
            if (java.util.Arrays.stream(itemTexts).noneMatch("粘贴为纯文本"::equals))
                throw new AssertionError("plain paste menu missing: " + java.util.Arrays.toString(itemTexts));
            menu.hide();

            // 右键事件走 cell 处理链
            Event.fireEvent(cell, new ContextMenuEvent(ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                    20, 20, 800, 400, false, null));
            ContextMenu firedMenu = findMenu();
            if (firedMenu == null) throw new AssertionError("context menu event not handled");
            firedMenu.hide();

            // 书签菜单项
            area.setCaretPosition(new BDTextAreaContent.Point(1, 0));
            area.showContextMenu(cell, 200, 200, new BDTextAreaContent.Point(1, 0));
            menu = findMenu();
            item(menu, "添加书签").fire();
            if (!area.isBookmarked(1)) throw new AssertionError("bookmark menu item failed");
            menu.hide();

            BDSearchBox box = searchPane.getSearchBox();
            box.setWholeWord(true);
            box.setSearchText("cat");
            box.triggerSearchImmediate(area.getText());
            delay(700, SearchContextMenuSmoke::phaseWholeWord);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseWholeWord() {
        try {
            BDSearchBox box = searchPane.getSearchBox();
            if (box.getSearchBlockCount() != 2)
                throw new AssertionError("whole word count=" + box.getSearchBlockCount());
            if (!box.getSearchHistory().contains("cat"))
                throw new AssertionError("search history missing");
            box.nextSearchBlock();
            if (box.getSearchBlockIndex() != 1)
                throw new AssertionError("next index=" + box.getSearchBlockIndex());
            box.previousSearchBlock();
            if (box.getSearchBlockIndex() != 0)
                throw new AssertionError("prev index=" + box.getSearchBlockIndex());

            // 非法正则：错误状态、结果清空
            box.setWholeWord(false);
            box.setSearchRegex(true);
            box.setSearchText("[");
            box.triggerSearchImmediate(area.getText());
            delay(700, SearchContextMenuSmoke::phaseInvalidRegex);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseInvalidRegex() {
        try {
            BDSearchBox box = searchPane.getSearchBox();
            if (box.getSearchBlockCount() != 0)
                throw new AssertionError("invalid regex count=" + box.getSearchBlockCount());
            if (box.getSearchError() == null || box.getSearchError().isEmpty())
                throw new AssertionError("invalid regex error not set");
            box.setSearchRegex(false);
            box.setWholeWord(true);
            area.setSelectRange(new BDTextArea.SelectRange(
                    new BDTextAreaContent.Point(0, 0), new BDTextAreaContent.Point(0, 3)));
            box.setSearchSelected(true);
            box.setSearchText("cat");
            box.triggerSearchImmediate(area.getSelectedText());
            delay(700, SearchContextMenuSmoke::phaseSearchSelected);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseSearchSelected() {
        try {
            BDSearchBox box = searchPane.getSearchBox();
            if (box.getSearchBlockCount() != 1)
                throw new AssertionError("selected search count=" + box.getSearchBlockCount()
                        + " selectedText=" + area.getSelectedText()
                        + " selectedFlag=" + box.isSearchSelected()
                        + " error=" + box.getSearchError()
                        + " blocks=" + box.getSearchBlocks().size()
                        + " show=" + searchPane.isShowSearchBox());
            box.setSearchSelected(false);
            // 重新在全文范围搜索，准备测试替换
            box.setSearchText("cat");
            box.triggerSearchImmediate(area.getText());
            delay(700, SearchContextMenuSmoke::phaseReplaceOne);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseReplaceOne() {
        try {
            BDSearchBox box = searchPane.getSearchBox();
            if (box.getSearchBlockCount() != 2)
                throw new AssertionError("replace search count=" + box.getSearchBlockCount());
            box.setRetract(false);
            searchPane.applyCss();
            searchPane.layout();
            snapshot(stage, "search-smoke.png");
            javafx.scene.control.TextArea replaceField = (javafx.scene.control.TextArea)
                    searchPane.lookupAll(".text-area").stream()
                            .filter(n -> n instanceof javafx.scene.control.TextArea t
                                    && "替换".equals(t.getPromptText()))
                            .findFirst().orElseThrow(() -> new AssertionError("replace field missing"));
            javafx.scene.control.Button replaceButton = (javafx.scene.control.Button)
                    searchPane.lookupAll(".button").stream()
                            .filter(n -> n instanceof javafx.scene.control.Button b
                                    && "替换(P)".equals(b.getText()))
                            .findFirst().orElseThrow(() -> new AssertionError("replace button missing"));
            replaceField.setText("dog");
            replaceButton.fire();
            delay(700, SearchContextMenuSmoke::phaseReplaceAll);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseReplaceAll() {
        try {
            if (!area.getText().startsWith("dog\nconcatenate\ncat"))
                throw new AssertionError("replace one failed: " + area.getText());
            javafx.scene.control.Button replaceAllButton = (javafx.scene.control.Button)
                    searchPane.lookupAll(".button").stream()
                            .filter(n -> n instanceof javafx.scene.control.Button b
                                    && "全部替换(A)".equals(b.getText()))
                            .findFirst().orElseThrow(() -> new AssertionError("replace all button missing"));
            replaceAllButton.fire();
            delay(700, SearchContextMenuSmoke::phaseAfterReplaceAll);
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void phaseAfterReplaceAll() {
        try {
            String text = area.getText();
            if (!text.equals("dog\nconcatenate\ndog\n"))
                throw new AssertionError("replace all failed: " + text);
            BDSearchBox box = searchPane.getSearchBox();
            System.out.println("SEARCH/CONTEXT MENU SMOKE OK: wholeWord=2 invalidRegexError=ok selected=1 "
                    + "history=" + box.getSearchHistory() + " replaced=" + text.replace("\n", "\\n"));
            finish();
        } catch (Throwable t) {
            failure.set(t);
            t.printStackTrace();
            finish();
        }
    }

    static void finish() {
        if (stage != null) stage.close();
        if (area != null) area.dispose();
        done.countDown();
    }

    static ContextMenu findMenu() {
        return Window.getWindows().stream()
                .filter(w -> w instanceof ContextMenu menu && menu.isShowing())
                .map(ContextMenu.class::cast)
                .findFirst().orElse(null);
    }

    static MenuItem item(ContextMenu menu, String text) {
        return menu.getItems().stream()
                .filter(i -> text.equals(i.getText()))
                .findFirst().orElseThrow(() -> new AssertionError("menu item missing: " + text));
    }

    static void assertItem(ContextMenu menu, String text) {
        item(menu, text);
    }

    static void snapshot(Window window, String name) {
        if (window.getScene() == null) return;
        try {
            javafx.scene.image.WritableImage image = window.getScene().snapshot(null);
            javafx.scene.image.PixelReader reader = image.getPixelReader();
            int w = (int) image.getWidth();
            int h = (int) image.getHeight();
            java.awt.image.BufferedImage buffered = new java.awt.image.BufferedImage(
                    w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    buffered.setRGB(x, y, reader.getArgb(x, y));
                }
            }
            java.io.File out = new java.io.File("D:/project/FXBD/target/harness/" + name);
            javax.imageio.ImageIO.write(buffered, "png", out);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static BDTextCell cellAt(int index) {
        for (javafx.scene.Node node : area.listView.lookupAll(".list-cell")) {
            if (node instanceof BDTextCell cell && cell.getIndex() == index && cell.isVisible())
                return cell;
        }
        return null;
    }

    static void delay(long millis, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(_ -> {
            try {
                action.run();
            } catch (Throwable t) {
                failure.set(t);
                t.printStackTrace();
                finish();
            }
        });
        pause.play();
    }
}
