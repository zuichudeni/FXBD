package com.xx.UI.complex.table;

import javafx.scene.Node;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;

import java.util.Comparator;

public interface BDTableColumnInitFactory<T, S> extends Comparator<S> {

    static <T> void selectAndShow(BDTableView<T> tableView, BDTableView.SearchEntry<Integer, Integer> t) {
        // 基本判空与索引有效性检查
        if (tableView == null || t == null) return;
        Integer rowIndex = t.t();
        Integer colIndex = t.s();
        if (rowIndex == null || colIndex == null) return;
        if (rowIndex < 0 || rowIndex >= tableView.getItems().size()) return;
        if (colIndex < 0 || colIndex >= tableView.getColumns().size()) return;

        TableColumn<T, ?> targetColumn = tableView.getColumns().get(colIndex);
        // 先选中目标单元格
        tableView.getSelectionModel().clearAndSelect(rowIndex, targetColumn);

        // 获取当前可见行范围
        int[] rowRange = getVisibleRowRange(tableView);
        boolean rowVisible = rowRange[0] != -1 &&
                rowIndex >= rowRange[0] && rowIndex <= rowRange[1];
        // 判断目标列是否完全可见
        boolean colVisible = isColumnFullyVisible(tableView, targetColumn);

        // 仅在不可见时触发滚动
        if (!rowVisible || !colVisible) {
            if (!rowVisible) {
                int scrollToRow = rowIndex;
                if (rowRange[0] != -1) {
                    if (rowRange[0] == rowRange[1]) {
                        scrollToRow = rowIndex - 1;
                    } else if (rowIndex < rowRange[0]) {
                        scrollToRow = rowIndex - 2;
                    } else if (rowIndex > rowRange[1]) {
                        scrollToRow = rowIndex - (rowRange[1] - rowRange[0]) + 3;
                    } else if (rowIndex == rowRange[1]) {
                        scrollToRow = rowIndex - (rowRange[1] - rowRange[0]) + 1;
                    }
                    // 边界保护，防止索引越界
                    scrollToRow = Math.clamp(scrollToRow, 0, tableView.getItems().size() - 1);
                }
                tableView.scrollTo(scrollToRow);
            }
            if (!colVisible) {
                tableView.scrollToColumn(targetColumn);
            }
        }
    }

    /**
     * 获取 TableView 当前可见的行范围 [firstIndex, lastIndex]。
     * 若无法获取则返回 [-1, -1]。
     */
    static int[] getVisibleRowRange(TableView<?> tableView) {
        VirtualFlow<?> virtualFlow = (VirtualFlow<?>) tableView.lookup(".virtual-flow");
        if (virtualFlow == null) return new int[]{-1, -1};
        IndexedCell<?> first = virtualFlow.getFirstVisibleCell();
        IndexedCell<?> last = virtualFlow.getLastVisibleCell();
        if (first == null || last == null) return new int[]{-1, -1};
        return new int[]{first.getIndex(), last.getIndex()};
    }

    /**
     * 判断指定列在 TableView 的水平方向是否完全可见。
     */
    static boolean isColumnFullyVisible(TableView<?> tableView, TableColumn<?, ?> column) {
        if (tableView == null || column == null) return false;
        // 计算列左边界（基于可见叶子列累加宽度）
        double colPos = 0;
        for (TableColumn<?, ?> col : tableView.getVisibleLeafColumns()) {
            if (col == column) break;
            colPos += col.getWidth();
        }
        double colWidth = column.getWidth();
        // 获取水平滚动偏移
        ScrollBar hBar = (ScrollBar) tableView.lookup(".scroll-bar:horizontal");
        double hScroll = (hBar != null) ? hBar.getValue() : 0;
        // 获取视口宽度
        Region viewport = (Region) tableView.lookup(".viewport");
        double viewWidth = (viewport != null) ? viewport.getWidth() : tableView.getWidth();
        // 列完全在视口内才算可见
        return colPos >= hScroll && (colPos + colWidth) <= (hScroll + viewWidth);
    }

    // ---------- 以下为原有方法，无变更 ----------
    Node initGraphic(T t, S s);

    default String getInfo(T t, S s) {
        return s.toString();
    }

    void rendering(T t, S s, Node graphic, Text text, Region pane);

    S init(T t);

    @Override
    default int compare(S o1, S o2) {
        if (o1 == null && o2 == null) return 0;
        else if (o1 == null) return -1;
        else if (o2 == null) return 1;
        return o1.toString().compareTo(o2.toString());
    }
}