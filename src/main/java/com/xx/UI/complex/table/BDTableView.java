package com.xx.UI.complex.table;

import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import com.xx.UI.util.BDMapping;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;
import javafx.scene.control.Skin;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BDTableView<T> extends TableView<T> {
    final SimpleObjectProperty<BDSimpleSearchBox<SearchEntry<Integer, Integer>>> searchBox = new SimpleObjectProperty<>();
    private final SimpleListProperty<SelectRange> range = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final BDMapping mapping = new BDMapping();
    private final SimpleObjectProperty<Point2D> dragStart = new SimpleObjectProperty<>();
    private final SimpleListProperty<SelectRange> tempSelectRanges =
            new SimpleListProperty<>(FXCollections.observableArrayList());
    // 新增：活动锚点
    private final SimpleObjectProperty<SearchEntry<Integer, Integer>> anchor = new SimpleObjectProperty<>();
    // 在 BDTableView 类中新增字段
    private boolean dragControlDown = false;

    public BDTableView() {
        sortPolicyProperty().set(tableView -> {
            Comparator<? super T> comparator = tableView.getComparator();
            if (comparator == null || tableView.getItems() == null || tableView.getItems().isEmpty()) {
                return true;
            }
            try {
                FXCollections.sort(tableView.getItems(), comparator);
            } catch (UnsupportedOperationException ex) {
                // items 可能是只读列表，保持原顺序并让 TableView 按默认策略处理
                return false;
            }
            if (searchBox.get() != null) searchBox.get().refreshSearch();
            return true;
        });
        setRowFactory(_ -> new BDTableRow<>());
    }

    // getter / setter
    public SearchEntry<Integer, Integer> getAnchor() {
        return anchor.get();
    }

    public void setAnchor(SearchEntry<Integer, Integer> anchor) {
        this.anchor.set(anchor);
    }

    public SimpleObjectProperty<SearchEntry<Integer, Integer>> anchorProperty() {
        return anchor;
    }

    // getter / setter
    Point2D getDragStart() {
        return dragStart.get();
    }

    void setDragStart(Point2D p) {
        dragStart.set(p);
    }

    ObservableList<SelectRange> getTempSelectRanges() {
        return tempSelectRanges.get();
    }


    SimpleListProperty<SelectRange> tempSelectRangesProperty() {
        return tempSelectRanges;
    }

    List<SelectRange> getRange() {
        return range.get();
    }

    void setRange(List<SelectRange> range) {
        this.range.setAll(range);
    }

    void setRange(SelectRange range) {
        this.range.setAll(range);
    }

    void addRange(SelectRange selectRange) {
        // 去重：如果已存在完全相同选区，不重复添加
        if (!this.range.contains(selectRange)) {
            this.range.add(selectRange);
        }
    }

    SelectRange inRange(SearchEntry<Integer, Integer> searchEntry) {
        for (SelectRange selectRange : range)
            if (selectRange.inRange(searchEntry))
                return selectRange;
        return null;
    }

    /**
     * 获取所有包含指定单元格坐标的选区（用于多范围边框渲染）
     */
    public List<SelectRange> getRangesContaining(SearchEntry<Integer, Integer> entry) {
        if (entry == null) return List.of();
        List<SelectRange> result = new ArrayList<>();
        for (SelectRange range : getRange()) {
            if (range.inRange(entry)) {
                result.add(range);
            }
        }
        return result;
    }

    /**
     * 拖拽开始时锁定的 Ctrl 状态
     */
    public boolean isDragControlDown() {
        return dragControlDown;
    }

    public void setDragControlDown(boolean dragControlDown) {
        this.dragControlDown = dragControlDown;
    }

    public SimpleListProperty<SelectRange> rangeProperty() {
        return range;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new BDTableViewSkin<>(this);
    }

    public BDMapping getMapping() {
        return mapping;
    }


    public record SearchEntry<T, S>(T t, S s) {

    }

    public record SelectRange(int startRow, int startCol, int endRow, int endCol) {
        // 紧凑构造函数：自动规范化
        public SelectRange {
            if (startRow > endRow) {
                int tmp = startRow;
                startRow = endRow;
                endRow = tmp;
            }
            if (startCol > endCol) {
                int tmp = startCol;
                startCol = endCol;
                endCol = tmp;
            }
        }

        public boolean isOne() {
            return startRow == endRow && startCol == endCol;
        }

        public boolean inRange(BDTableView.SearchEntry<Integer, Integer> entry) {
            if (entry == null) return false;
            return entry.t() >= startRow && entry.t() <= endRow
                    && entry.s() >= startCol && entry.s() <= endCol;
        }

    }
}
