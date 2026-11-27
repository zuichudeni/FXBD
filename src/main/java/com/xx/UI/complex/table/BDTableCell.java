package com.xx.UI.complex.table;

import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import com.xx.UI.ui.BDUI;
import com.xx.UI.ui.BDVirtualUI;
import com.xx.UI.util.BDMapping;
import javafx.beans.Observable;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TableCell;
import javafx.scene.input.MouseDragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BDTableCell<T, S> extends TableCell<T, S> implements BDUI, BDVirtualUI {
    protected final Text text = new Text();
    protected final BDMapping mapping = new BDMapping();
    protected final BDTableView<T> tableView;
    protected final PseudoClass select = PseudoClass.getPseudoClass("selected");
    protected final AnchorPane searchPane = new AnchorPane();
    protected final HBox preHbox = new HBox();
    protected final HBox nextHbox = new HBox();
    protected final HBox hBox = new HBox();
    protected final Pane root = new AnchorPane(searchPane, hBox);
    protected final BDTableColumn<T, S> column;
    protected final PseudoClass top = PseudoClass.getPseudoClass("top");
    protected final PseudoClass right = PseudoClass.getPseudoClass("right");
    protected final PseudoClass bottom = PseudoClass.getPseudoClass("bottom");
    protected final PseudoClass left = PseudoClass.getPseudoClass("left");
    protected final PseudoClass center = PseudoClass.getPseudoClass("center");
    protected final PseudoClass start = PseudoClass.getPseudoClass("start");

    public BDTableCell(BDTableView<T> tableView, BDTableColumn<T, S> column) {
        this.tableView = tableView;
        this.column = column;
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        searchPane.getStyleClass().add("bd-table-cell-search-pane");
        text.getStyleClass().add("bd-table-cell-text");
        preHbox.getStyleClass().add("bd-table-hbox-pre");
        nextHbox.getStyleClass().add("bd-table-hbox-next");
        hBox.getStyleClass().add("bd-table-hbox");
        root.getStyleClass().add("bd-table-root");
        getStyleClass().add("bd-table-cell");
        AnchorPane.setLeftAnchor(hBox, .0);
        AnchorPane.setTopAnchor(hBox, .0);
        AnchorPane.setRightAnchor(hBox, .0);
        AnchorPane.setBottomAnchor(hBox, .0);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        AnchorPane.setLeftAnchor(searchPane, .0);
        AnchorPane.setRightAnchor(searchPane, .0);
        AnchorPane.setTopAnchor(searchPane, .0);
        AnchorPane.setBottomAnchor(searchPane, .0);
        setPadding(Insets.EMPTY);
        setFont(Font.font(0));
    }

    @Override
    public void initProperty() {
        BDMapping tempMapping = new BDMapping();
        mapping.addChildren(tempMapping)
                // item 变化由 updateItem 统一处理，避免重复渲染
                .addListener(() -> {
                    tempMapping.dispose();
                    if (tableView.searchBox.get() != null) {
                        tempMapping.addListener(tableView.searchBox.get().refreshProperty(), (_, _, _) -> refreshSearchWord());
                        tempMapping.addListener(tableView.searchBox.get().searchResultProperty(), (_, ov, nv) -> {
                            if ((ov != null && Objects.equals(ov.t(), getEntry())) || (nv != null && Objects.equals(nv.t(), getEntry()))) {
                                refreshSearchWord();
                            }
                        });
                    }
                }, true, tableView.searchBox)
                .addListener(this::refreshCell, true, (Observable) tableView.rangeProperty());
    }

    @Override
    public void initEvent() {
        hBox.setMouseTransparent(true);
        mapping.addEventFilter(this, MouseEvent.MOUSE_CLICKED, event -> {
                    if (isEmpty() || getItem() == null) return;
                    BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
                    if (entry == null) return;

                    // ----- Shift + 点击：从锚点扩展到当前格 -----
                    if (event.isShiftDown() && tableView.getAnchor() != null) {
                        BDTableView.SearchEntry<Integer, Integer> anchor = tableView.getAnchor();
                        int minRow = Math.min(anchor.t(), entry.t());
                        int maxRow = Math.max(anchor.t(), entry.t());
                        int minCol = Math.min(anchor.s(), entry.s());
                        int maxCol = Math.max(anchor.s(), entry.s());
                        BDTableView.SelectRange range = new BDTableView.SelectRange(minRow, minCol, maxRow, maxCol);
                        tableView.setRange(range);
                        // 锚点保持不变（符合 Excel 习惯）
                        return;
                    }

                    // ----- 普通 / Ctrl + 点击 -----
                    BDTableView.SelectRange range = new BDTableView.SelectRange(entry.t(), entry.s(), entry.t(), entry.s());
                    if (!event.isControlDown()) {
                        tableView.setRange(range);
                    } else {
                        tableView.addRange(range);
                    }
                    // 更新锚点为本次点击的单元格
                    tableView.setAnchor(entry);
                })
                .addEventFilter(this, MouseEvent.DRAG_DETECTED, event -> {
                    if (isEmpty() || getItem() == null) return;
                    startFullDrag();
                    BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
                    if (entry != null) {
                        // 实例化拖拽起点（假设已迁移到 tableView 实例）
                        tableView.setDragStart(new Point2D(entry.t(), entry.s()));
                    }
                    // 锁住此时的 Ctrl 状态
                    tableView.setDragControlDown(event.isControlDown());
                    // 若按下 Ctrl，则保存当前选区作为基准
                    if (event.isControlDown()) {
                        tableView.getTempSelectRanges().setAll(tableView.getRange());
                    }
                })
                .addEventFilter(this, MouseDragEvent.MOUSE_DRAG_OVER, _ -> {
                    if (!tableView.isFocused()) tableView.requestFocus();
                    if (isEmpty() || getItem() == null) return;
                    Point2D dragStart = tableView.getDragStart();
                    if (dragStart != null) {
                        BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
                        if (entry == null) return;
                        BDTableView.SelectRange range = new BDTableView.SelectRange(
                                (int) dragStart.getX(), (int) dragStart.getY(), entry.t(), entry.s());
                        // 使用锁定的修饰键状态
                        if (!tableView.isDragControlDown()) {
                            tableView.setRange(range);
                        } else {
                            // Ctrl 拖拽：基础选区 + 当前拖拽矩形
                            List<BDTableView.SelectRange> combined = new ArrayList<>(tableView.getTempSelectRanges());
                            combined.add(range);
                            tableView.setRange(combined);
                        }
                    }
                })
                .addEventFilter(this, MouseEvent.MOUSE_RELEASED, event -> {
                    // 拖拽结束：将锚点设为拖拽起点（活动单元格）
                    Point2D ds = tableView.getDragStart();
                    if (ds != null)
                        tableView.setAnchor(new BDTableView.SearchEntry<>((int) ds.getX(), (int) ds.getY()));
                    // 清理拖拽临时状态
                    tableView.tempSelectRangesProperty().clear();
                    tableView.setDragControlDown(false);
                });
    }

    @Override
    protected void updateItem(S item, boolean empty) {
        super.updateItem(item, empty);
        disposeVirtual();
        if (!isEmpty()) {
            initVirtualUI();
            initVirtualEvent();
            initVirtualProperty();
        }
    }

    @Override
    public void initVirtualUI() {
        Node graphic = column.getColumnInitFactory().initGraphic(getTableRow().getItem(), getItem());
        String info = column.getColumnInitFactory().getInfo(getTableRow().getItem(), getItem());
        text.setText(info);
        if (graphic != null) hBox.getChildren().setAll(preHbox, graphic, text, nextHbox);
        else hBox.getChildren().setAll(preHbox, text, nextHbox);
        column.getColumnInitFactory().rendering(getTableRow().getItem(), getItem(), graphic, text, hBox);

//        检查text的内容是否被更改
        if (!Objects.equals(info, text.getText()))
            throw new UnsupportedOperationException("文本信息发生了变化：oldText=%s,newText=%s".formatted(info, text.getText()));
        if (graphic != null && !hBox.getChildren().contains(graphic))
            throw new UnsupportedOperationException("不能删除graphic");
        if (!hBox.getChildren().contains(text)) throw new UnsupportedOperationException("不能删除text");
        setGraphic(root);
        refreshCell();
        applyCss();
        layout();
        refreshSearchWord();
    }

    private BDTableView.SearchEntry<Integer, Integer> getEntry() {
        if (getTableRow() == null || getTableView() == null) return null;
        return new BDTableView.SearchEntry<>(getTableRow().getIndex(), getTableView().getColumns().indexOf(getTableColumn()));
    }

    private void refreshCell() {
        if (isEmpty()) {
            updatePseudoClass(List.of());
            return;
        }
        BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
        if (entry == null) {
            updatePseudoClass(List.of());
            return;
        }
        List<BDTableView.SelectRange> containingRanges = tableView.getRangesContaining(entry);
        if (containingRanges.isEmpty()) {
            updatePseudoClass(List.of());
            return;
        }
        refreshRange(containingRanges);
    }

    private void refreshRange(List<BDTableView.SelectRange> ranges) {
        var list = new ArrayList<PseudoClass>();
        if (!isEmpty() && getItem() != null && !ranges.isEmpty()) {
            BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
            if (entry == null) return;
            Point2D dragStart = tableView.getDragStart();

            boolean showTop = false, showRight = false, showBottom = false, showLeft = false;
            boolean showStart = false;

            // 遍历所有覆盖该单元格的范围，聚合边界状态
            for (BDTableView.SelectRange range : ranges) {
                if (range.startRow() == entry.t()) showTop = true;
                if (range.endRow() == entry.t()) showBottom = true;
                if (range.startCol() == entry.s()) showLeft = true;
                if (range.endCol() == entry.s()) showRight = true;

                // start 伪类：拖拽起始单元格 或 某范围是单格
                if (range.isOne()) showStart = true;
                if (dragStart != null && (int) dragStart.getX() == entry.t() && (int) dragStart.getY() == entry.s()) {
                    showStart = true;
                }
            }

            if (showTop) list.add(top);
            if (showRight) list.add(right);
            if (showBottom) list.add(bottom);
            if (showLeft) list.add(left);
            // 若不在任何边界上，且确实有范围覆盖，则视为中心
            if (!showTop && !showRight && !showBottom && !showLeft) {
                list.add(center);
            }
            if (showStart) list.add(start);
        }
        updatePseudoClass(list);
    }

    private void updatePseudoClass(List<PseudoClass> list) {
        if (!list.contains(top)) this.pseudoClassStateChanged(top, false);
        if (!list.contains(right)) this.pseudoClassStateChanged(right, false);
        if (!list.contains(bottom)) this.pseudoClassStateChanged(bottom, false);
        if (!list.contains(left)) this.pseudoClassStateChanged(left, false);
        if (!list.contains(center)) this.pseudoClassStateChanged(center, false);
        if (!list.contains(start)) this.pseudoClassStateChanged(start, false);
        list.forEach(pseudoClass -> this.pseudoClassStateChanged(pseudoClass, true));
    }

    private void refreshSearchWord() {
        searchPane.getChildren().clear();
        if (isEmpty()) return;
        BDSimpleSearchBox<BDTableView.SearchEntry<Integer, Integer>> box = tableView.searchBox.get();
        if (box == null || box.getSearchMap().isEmpty()) return;
        BDTableView.SearchEntry<Integer, Integer> entry = getEntry();
        List<BDSimpleSearchBox.SimpleSearchResult<BDTableView.SearchEntry<Integer, Integer>>> resultList =
                box.getSearchMap().get(entry);
        if (resultList != null && !resultList.isEmpty()) {
            Bounds textBounds = text.localToScene(text.getLayoutBounds());
            Bounds paneBounds = searchPane.localToScene(searchPane.getLayoutBounds());
            BDSimpleSearchBox.SimpleSearchResult<BDTableView.SearchEntry<Integer, Integer>> current =
                    box.searchResultProperty().get();
            resultList.forEach(result -> {
                PathElement[] start = text.caretShape(result.startOffset(), true);
                PathElement[] end = text.caretShape(result.endOffset(), true);
                Pane pane = new Pane();
                AnchorPane.setTopAnchor(pane, .0);
                AnchorPane.setBottomAnchor(pane, .0);
                double startX = ((MoveTo) start[0]).getX();
                pane.setPrefWidth(((MoveTo) end[0]).getX() - startX);
                pane.getStyleClass().add("bd-tableview-search-back");
                pane.pseudoClassStateChanged(select, Objects.equals(current, result));
                pane.setLayoutX(textBounds.getMinX() - paneBounds.getMinX() + startX);
                pane.setOnMouseClicked(_ -> {
                    BDSimpleSearchBox<BDTableView.SearchEntry<Integer, Integer>> currentBox = tableView.searchBox.get();
                    if (currentBox != null) currentBox.setSearchResult(result);
                });
                searchPane.getChildren().add(pane);
            });
        }
    }

    @Override
    public void initVirtualEvent() {
        BDVirtualUI.super.initVirtualEvent();
    }

    @Override
    public void initVirtualProperty() {
        BDVirtualUI.super.initVirtualProperty();
    }

    @Override
    public void disposeVirtual() {
        setGraphic(null);
        hBox.getChildren().clear();
        searchPane.getChildren().clear();
    }
}
