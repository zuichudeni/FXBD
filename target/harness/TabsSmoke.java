package com.xx.UI.complex;

import com.xx.UI.complex.BDTabPane.BDTab;
import com.xx.UI.complex.BDTabPane.BDTabDir;
import com.xx.UI.complex.BDTabPane.BDTabItem;
import com.xx.UI.complex.BDTabPane.BDTabPane;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TreeItem;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.concurrent.atomic.AtomicReference;

public class TabsSmoke extends Application {
    private static final AtomicReference<Throwable> failure = new AtomicReference<>();

    @Override
    public void start(Stage stage) {
        try {
            BDTabItem rootItem = new BDTabItem(new BDTab("A"), new BDTab("B"));
            BDTabPane pane = new BDTabPane(rootItem);
            stage.setScene(new Scene(pane, 800, 500));
            stage.show();

            delay(500, () -> {
                try {
                    if (rootItem.getTabs().size() != 2) throw new AssertionError("initial tabs");
                    if (pane.getTabsCount() != 2) throw new AssertionError("initial count=" + pane.getTabsCount());

                    BDTab c = new BDTab("C");
                    rootItem.addTab(c);
                    if (rootItem.getTabs().size() != 3) throw new AssertionError("after add");
                    c.close();
                    if (rootItem.getTabs().size() != 2) throw new AssertionError("after close");

                    // 未挂载 tab 的 close 不应抛异常
                    new BDTab("ghost").close();

                    BDTab splitTab = new BDTab("D");
                    if (!rootItem.addItem(BDTabDir.RIGHT, splitTab)) throw new AssertionError("split failed");
                    if (pane.getRoot().getChild() == null) throw new AssertionError("child missing");
                    if (pane.getTabsCount() != 3) throw new AssertionError("split count=" + pane.getTabsCount());

                    // 叶节点 removeItem 不应 NPE
                    BDTabItem leaf = pane.getRoot().getChild().second();
                    if (leaf.removeItem(leaf)) throw new AssertionError("leaf removeItem should fail");
                    // 关闭分裂叶子的最后一个标签，触发父节点回收
                    splitTab.close();
                    if (pane.getTabsCount() != 2) throw new AssertionError("after leaf close count=" + pane.getTabsCount());

                    TreeItem<String> treeRoot = new TreeItem<>("root");
                    TreeItem<String> child = new TreeItem<>("child");
                    treeRoot.getChildren().add(child);
                    com.xx.UI.complex.tree.BDTreeCellInitFactory.openAt(child);
                    if (!treeRoot.isExpanded()) throw new AssertionError("openAt failed");

                    System.out.println("TABS SMOKE OK count=" + pane.getTabsCount());
                    Platform.exit();
                } catch (Throwable t) {
                    fail(t);
                }
            });
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void delay(double millis, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(_ -> action.run());
        pause.play();
    }

    private static void fail(Throwable t) {
        failure.set(t);
        t.printStackTrace();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
        if (failure.get() != null) {
            throw new AssertionError("TABS SMOKE FAILED", failure.get());
        }
    }
}
