package com.xx.UI.complex.textArea.view;

import com.xx.UI.ui.BDUI;
import com.xx.UI.util.BDMapping;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Orientation;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.skin.ListViewSkin;
import javafx.scene.control.skin.VirtualFlow;

public class BDTextAreaListViewSKin extends ListViewSkin<Object> implements BDUI {
    private final BDMapping mapping;
    private final BDTextArea textArea;
    private final BDTextAreaListView listView;
    private VirtualFlow<?> virtualFlow;
    private ScrollBar vBar;
    private ScrollBar hBar;
    private boolean pannableBound;
    private boolean vBarBound;
    private boolean hBarHidden;


    public BDTextAreaListViewSKin(final BDTextAreaListView control) {
        super(control);
        mapping = control.mapping;
        this.textArea = control.textArea;
        this.listView = control;
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        virtualFlow = (VirtualFlow<?>) listView.lookup(".virtual-flow");
        if (virtualFlow == null) {
            // ListViewSkin 的 VirtualFlow 尚未加入场景图时延后初始化，避免皮肤构造期 NPE
            Platform.runLater(this::initUI);
            return;
        }
        virtualFlow.setFixedCellSize(-1);
        virtualFlow.setPannable(true);
        locateScrollBars();
        bindScrollBars();
    }

    /** VirtualFlow 的滚动条可能在皮肤构造后才创建，这里按需重新查找。 */
    private void locateScrollBars() {
        if (virtualFlow == null) return;
        virtualFlow.lookupAll(".scroll-bar").forEach(e -> {
            if (e instanceof ScrollBar bar) {
                if (bar.getOrientation().equals(Orientation.VERTICAL)) {
                    if (vBar == null) vBar = bar;
                } else if (hBar == null) {
                    hBar = bar;
                }
            }
        });
    }

    private void bindScrollBars() {
        if (!pannableBound && virtualFlow != null) {
            mapping.bindProperty(virtualFlow.pannableProperty(), listView.textArea.pannableProperty());
            pannableBound = true;
        }
        if (!vBarBound && vBar != null) {
            mapping.bindBidirectional(listView.verticalScroll, vBar.valueProperty());
            vBarBound = true;
        }
        if (hBar != null) {
            // 使用 BDTextAreaSkin 中的自定义水平滚动条（行号槽固定），
            // 隐藏 VirtualFlow 自带的横向滚动条。
            hideHorizontalBar();
        }
    }

    /** VirtualFlow 可能自己把 hBar 重新设为可见，用监听器持续压住。 */
    private void hideHorizontalBar() {
        if (hBar == null) locateScrollBars();
        if (hBar == null) return;
        if (!hBarHidden) {
            hBarHidden = true;
            hBar.visibleProperty().addListener((_, _, visible) -> {
                if (visible) {
                    hBar.setVisible(false);
                    hBar.setManaged(false);
                }
            });
        }
        hBar.setVisible(false);
        hBar.setManaged(false);
    }

    @Override
    public void initEvent() {
        BDUI.super.initEvent();
    }

    IndexedCell<?> firstVisibleCell() {
        return virtualFlow == null ? null : virtualFlow.getFirstVisibleCell();
    }

    IndexedCell<?> lastVisibleCell() {
        return virtualFlow == null ? null : virtualFlow.getLastVisibleCell();
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        // VirtualFlow 每次布局都可能重新显示自带的横向滚动条，这里持续隐藏
        hideHorizontalBar();
        // 竖直滚动条也可能在皮肤构造后才创建，补一次绑定
        if (!vBarBound) bindScrollBars();
    }

    @Override
    public void initProperty() {
        BDTextAreaListView.CaretBlinking blinking = new BDTextAreaListView.CaretBlinking(listView.caretBlink, mapping);
        com.xx.UI.complex.textArea.content.listener.CaretChangeListener caretListener = _ -> blinking.playFromStart();
        listView.content.addCaretChangeListener(caretListener);
        mapping.addDisposeEvent(() -> listView.content.removeCaretChangeListener(caretListener));
        mapping.binding(listView.caretVisible,
                        Bindings.createBooleanBinding(() -> listView.caretBlink.get() &&
                                        textArea.isDisplayCaret() &&
                                        textArea.isFocusedWith() &&
                                        !textArea.isDisabled(),
                                listView.caretBlink,
                                textArea.displayCaretProperty(),
                                textArea.focusedWithProperty(),
                                textArea.disabledProperty()))
                .addListener(() -> refreshScroll().run(), true, listView.getSelectionModel().selectedIndexProperty());
        bindScrollBars();
        Platform.runLater(() -> refreshScroll().run());
        textArea.refreshScroll = refreshScroll();
    }

    private Runnable refreshScroll() {
        return () -> {
            if (virtualFlow == null) return;
            IndexedCell<?> startCell = virtualFlow.getFirstVisibleCell();
            IndexedCell<?> endCell = virtualFlow.getLastVisibleCell();
            if (startCell != null && endCell != null && virtualFlow.getCellCount() > 0) {
                int selectedIndex = listView.getSelectionModel().getSelectedIndex();
                if (selectedIndex < 0) return;
                if (selectedIndex <= startCell.getIndex() + 1) {
                    listView.scrollTo(Math.max(selectedIndex - 1, 0));
                } else if (selectedIndex >= endCell.getIndex() - 1) {
                    listView.scrollTo(Math.min(selectedIndex - (endCell.getIndex() - startCell.getIndex()) + 2, virtualFlow.getCellCount() - 1));
                }
            }
        };
    }
}
