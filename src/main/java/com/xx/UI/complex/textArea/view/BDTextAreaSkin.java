package com.xx.UI.complex.textArea.view;

import com.xx.UI.ui.BDSkin;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.geometry.Orientation;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;
import java.util.List;


public class BDTextAreaSkin extends BDSkin<BDTextArea> {

    private BDTextAreaListView listView;
    /** 自定义水平滚动条：只让内容层平移，行号槽保持固定。 */
    private ScrollBar horizontalBar;
    private AnchorPane rootPane;

    protected BDTextAreaSkin(BDTextArea bdTextArea) {
        super(bdTextArea);
    }

    @Override
    public void initUI() {
        super.initUI();
        listView = control.listView;
        horizontalBar = new ScrollBar();
        horizontalBar.setOrientation(Orientation.HORIZONTAL);
        horizontalBar.getStyleClass().add("bd-horizontal-scroll-bar");
        horizontalBar.setPrefHeight(12);
        horizontalBar.setBlockIncrement(60);

        rootPane = new AnchorPane(listView, horizontalBar);
        AnchorPane.setTopAnchor(listView, 0.0);
        AnchorPane.setLeftAnchor(listView, 0.0);
        AnchorPane.setRightAnchor(listView, 0.0);
        AnchorPane.setBottomAnchor(listView, 0.0);
        AnchorPane.setLeftAnchor(horizontalBar, 0.0);
        AnchorPane.setRightAnchor(horizontalBar, 0.0);
        AnchorPane.setBottomAnchor(horizontalBar, 0.0);
        getChildren().setAll(rootPane);
        Platform.runLater(() -> listView.requestFocus());
    }

    @Override
    public void initEvent() {
        super.initEvent();
        /* 由于control实际上未获得focus所以这里需要在listView上注册Key_Pressed事件,因为这个事件需要focus才会触发。使用eventHandel的原因是允许节点的消费*/
        mapping
                .addEventHandler(listView, KeyEvent.KEY_TYPED, event -> {
                    BDTextArea.HandleKeyEvent keyEvent = control.getHandleKeyEvent();
                    if (keyEvent.filterKeyTyped(control, event)) return;
                    keyEvent.handleKeyTyped(control, event);
                })
                .addEventHandler(listView, KeyEvent.KEY_PRESSED, event -> {
                    BDTextArea.HandleKeyEvent keyEvent = control.getHandleKeyEvent();
                    if (keyEvent.filterKeyPressed(control, event)) return;
                    keyEvent.handleKeyPressed(control, event);
                })
                .addEventHandler(listView, ContextMenuEvent.CONTEXT_MENU_REQUESTED, event -> {
                    if (event.isConsumed()) return;
                    // 空白区域右键：沿用光标位置弹出同一套菜单
                    control.showContextMenu(listView, event.getScreenX(), event.getScreenY(),
                            control.getCaretPosition());
                    event.consume();
                });
    }

    @Override
    public void initProperty() {
        super.initProperty();
        refreshLines();
        listView.recalculateContentWidth();
        Runnable refreshLinesRunnable = this::refreshLines;
        control.content.addChangeRunnable(refreshLinesRunnable);
        mapping.addDisposeEvent(() -> control.content.removeChangeRunnable(refreshLinesRunnable));
        mapping.addListener(() -> {
            int paragraph = control.getCaretPosition().paragraph();
            if (paragraph >= 0 && paragraph < control.listView.getItems().size()) {
                control.listView.getSelectionModel().select(paragraph);
            }
        }, true, control.caretPositionProperty());

        // ===== 自定义水平滚动条 =====
        // 滚动范围 = 内容最大宽度 - 可视宽度；行号槽宽度已包含在内容宽度估算里。
        DoubleBinding maxScroll = Bindings.createDoubleBinding(
                () -> Math.max(0, listView.getMaxContentWidth() - Math.max(0, listView.getWidth())),
                listView.maxContentWidthProperty(), listView.widthProperty());
        horizontalBar.maxProperty().bind(maxScroll);
        // ScrollBar 的滑块大小由 visibleAmount 决定；不设置会退化成一个小点
        horizontalBar.visibleAmountProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(0, listView.getWidth()), listView.widthProperty()));
        horizontalBar.valueProperty().bindBidirectional(listView.horizontalScroll);
        listView.horizontalScrollMax.bind(maxScroll);
        horizontalBar.visibleProperty().bind(maxScroll.greaterThan(0));
        maxScroll.addListener((_, _, value) -> {
            double max = value.doubleValue();
            if (listView.horizontalScroll.get() > max) listView.horizontalScroll.set(max);
            boolean visible = max > 0;
            AnchorPane.setBottomAnchor(listView, visible ? horizontalBar.getPrefHeight() : 0.0);
            if (!visible) listView.horizontalScroll.set(0);
        });
        AnchorPane.setBottomAnchor(listView, maxScroll.get() > 0 ? horizontalBar.getPrefHeight() : 0.0);
        mapping.addDisposeEvent(() -> {
            horizontalBar.maxProperty().unbind();
            horizontalBar.visibleAmountProperty().unbind();
            horizontalBar.valueProperty().unbindBidirectional(listView.horizontalScroll);
            listView.horizontalScrollMax.unbind();
        });
    }

    private void refreshLines() {
        int line = control.content.linesNum();
        int size = listView.getItems().size();
        if (line == size) return;
        if (size < line) {
            List<Object> list = new ArrayList<>(line - size);
            for (int i = size; i < line; i++)
                list.add(new Object());
            listView.getItems().addAll(list);
        } else listView.getItems().remove(line, size);
        // 行数变化时重新估算最大行宽，避免水平滚动范围过小
        listView.recalculateContentWidth();
    }
}
