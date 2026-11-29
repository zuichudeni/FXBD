package com.xx.UI.complex.stage;

import com.xx.UI.complex.stage.BDContent;
import com.xx.UI.complex.stage.BDContentBuilder;
import com.xx.UI.complex.stage.BDDirection;
import com.xx.UI.complex.stage.BDInSequence;
import com.xx.UI.complex.stage.BDSideBarItem;
import com.xx.UI.complex.stage.BDSideContent;
import com.xx.UI.ui.BDIcon;
import com.xx.UI.util.Util;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Stage 包冒烟：验证侧边栏快速点击不会再抛异常或让分隔条位置失控。
 */
public class StageSmoke {
    static final CountDownLatch done = new CountDownLatch(1);
    static final AtomicReference<Throwable> failure = new AtomicReference<>();

    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {
            try {
                run();
            } catch (Throwable t) {
                failure.set(t);
                t.printStackTrace();
            } finally {
                done.countDown();
            }
        });
        if (!done.await(25, TimeUnit.SECONDS)) {
            System.err.println("STAGE SMOKE TIMEOUT");
            Platform.exit();
            System.exit(2);
        }
        Platform.exit();
        if (failure.get() != null) System.exit(1);
    }

    static void run() {
        BDContent content = new BDContent();
        content.setContent(new Label("中心内容"));

        BDSideContent bottom = new BDSideContent();
        bottom.setTitle("底部面板");
        bottom.setContent(new Label("底部内容"));
        BDSideBarItem bottomItem = new BDSideBarItem("底部", Util.getImageView(20, BDIcon.RUN),
                Util.getImageView(20, BDIcon.RUN_DARK), BDDirection.BOTTOM, BDInSequence.FRONT, bottom);

        BDSideContent left = new BDSideContent();
        left.setTitle("左侧面板");
        left.setContent(new Label("左侧内容"));
        BDSideBarItem leftItem = new BDSideBarItem("左侧", Util.getImageView(20, BDIcon.FOLDER),
                Util.getImageView(20, BDIcon.FOLDER_DARK), BDDirection.LEFT, BDInSequence.FRONT, left);

        content = new BDContentBuilder().addSideNode(bottomItem, leftItem).addCenterNode(content.getContent()).build();

        StackPane holder = new StackPane(content);
        Scene scene = new Scene(holder, 800, 600);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setX(60);
        stage.setY(60);
        stage.setOpacity(0.01);
        stage.show();
        stage.requestFocus();

        // 快速点击：交替选中/取消，多次打断展开/收起动画
        for (int round = 0; round < 30; round++) {
            bottomItem.setSelected(!bottomItem.isSelected());
            leftItem.setSelected(!leftItem.isSelected());
        }

        // 结束后两个都应处于关闭状态（偶数次 toggle）
        bottomItem.setSelected(false);
        leftItem.setSelected(false);
        content.refreshDivider();

        // 校验分隔条位置都落在 [0,1]
        for (var divider : content.verticalSplitPane.getDividers()) {
            double p = divider.getPosition();
            if (p < 0 || p > 1) throw new AssertionError("vertical divider out of range: " + p);
        }
        for (var divider : content.horizontalSplitPane.getDividers()) {
            double p = divider.getPosition();
            if (p < 0 || p > 1) throw new AssertionError("horizontal divider out of range: " + p);
        }

        // 徽标更新冒烟
        bottomItem.setBadge(3);
        content.applyCss();
        content.layout();
        bottomItem.setBadge(0);

        System.out.println("STAGE SMOKE OK");
        stage.close();
    }
}
