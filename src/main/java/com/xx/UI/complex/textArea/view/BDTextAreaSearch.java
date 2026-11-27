package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.search.BDSearchBox;
import com.xx.UI.complex.search.BDSearchPane;
import com.xx.UI.complex.search.BDSearchResource;
import com.xx.UI.complex.search.ReplaceAll;
import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.util.BDScheduler;
import javafx.beans.property.IntegerProperty;

import java.util.List;
import java.util.Map;

public class BDTextAreaSearch extends BDSearchPane {
    private final BDTextArea area;
    private final BDScheduler refreshScheduler;
    private final BDScheduler navigationScheduler;
    private final Runnable changeRunnable;

    public BDTextAreaSearch(BDTextArea content) {
        area = content;
        super(content);
        // 右键菜单的查找/替换扩展动作
        area.setOnSearchRequested(selected -> openSearch(selected, false, false));
        area.setOnReplaceRequested(selected -> openSearch(selected, true, false));
        area.setOnSearchSelectedRequested(selected -> openSearch(selected, false, true));
        refreshScheduler = new BDScheduler(this::refresh, 100);
        navigationScheduler = new BDScheduler(() -> {
            int index = area.searchBlockIndex.get();
            if (index == -1 || index >= searchBox.getSearchBlocks().size()) return;
            List<BDSearchBox.SearchResult> results = searchBox.getSearchBlocks().get(index).getResults();
            if (results.isEmpty()) return;
            BDSearchBox.SearchResult last = results.getLast();
            int line = last.line();
            if (line < 0 || line >= area.getLineCount()) return;
            int lineLength = area.getDocument().getParagraph(line).getLength();
            int offset = Math.min(last.endOffset(), lineLength);
            area.setCaretPosition(new BDTextAreaContent.Point(line, offset));
            area.refresh();
        }, 100);
        changeRunnable = refreshScheduler::run;
        mapping.addListener(area.selectRangeProperty(), (_, _, nv) -> {
                    if (isSearchSelect()) {
                        if (nv == null || nv.start() == null) setSearchSelect(false);
                        else refreshScheduler.run();
                    }
                })
                .addListener(searchSelectProperty(), (_, _, _) -> refreshScheduler.run())
                .addBDScheduler(refreshScheduler)
                .addBDScheduler(navigationScheduler)
                .addListener(area.searchBlockIndex, (_, _, _) -> navigationScheduler.run());
        area.addChangeRunnable(changeRunnable);
        mapping.addDisposeEvent(() -> area.removeChangeRunnable(changeRunnable));
    }

    /**
     * 右键菜单/快捷键打开搜索面板。
     *
     * @param selectedText 当前选中文本，可为空
     * @param replace      是否展开替换栏
     * @param inSelection  是否限定在所选内容中搜索
     */
    void openSearch(String selectedText, boolean replace, boolean inSelection) {
        setShowSearchBox(true);
        searchBox.setRetract(!replace);
        setSearchSelect(inSelection && selectedText != null && !selectedText.isEmpty());
        if (selectedText != null && !selectedText.isEmpty()) {
            searchBox.setSearchText(selectedText);
        }
        searchBox.requestFocus();
        refresh();
    }

    /**
     * 解除与编辑器的关联。搜索面板不应作为 textArea.mapping 的子节点，
     * 否则销毁搜索面板会误销毁整个编辑器的绑定。
     */
    public void dispose() {
        area.removeChangeRunnable(changeRunnable);
        area.setOnSearchRequested(null);
        area.setOnReplaceRequested(null);
        area.setOnSearchSelectedRequested(null);
        mapping.dispose();
    }

    @Override
    protected void replace(BDTextAreaContent.Point start, BDTextAreaContent.Point end, String text) {
        if (start == null || end == null) return;
        area.replace(start, end, text);
    }

    /*
     * 注意：replaceAll调用之后Node节点会被删除，暂时不想写太复杂。
     * */
    @Override
    protected ReplaceAll replaceAll() {
        return (_, newStr, _, b) -> {
            if (b) {
                area.deleteSelect();
                area.insertText(area.getCaretPosition(), newStr);
            } else {
                area.delete(0, area.getLength());
                area.insertText(0, newStr);
            }
        };
    }

    /**
     * 字面量搜索的全部替换：按块从后往前替换，尽量保留未命中区域的节点/样式。
     * 正则替换仍然走文本级回退（需要展开捕获组）。
     */
    @Override
    protected boolean replaceAllMatches(List<BDSearchBox.SearchBlock> blocks, String replacement) {
        if (blocks.isEmpty()) return true;
        // 大量命中时逐条替换会产生过多事件/刷新，回退到文本级一次性替换
        if (blocks.size() > 500) return false;
        for (int i = blocks.size() - 1; i >= 0; i--) {
            List<BDSearchBox.SearchResult> results = blocks.get(i).getResults();
            if (results.isEmpty()) continue;
            BDSearchBox.SearchResult first = results.getFirst();
            BDSearchBox.SearchResult last = results.getLast();
            replace(new BDTextAreaContent.Point(first.line(), first.startOffset()),
                    new BDTextAreaContent.Point(last.line(), last.endOffset()),
                    replacement);
        }
        return true;
    }


    @Override
    protected BDSearchResource initialResource(BDSearchPane pane) {
        return new BDSearchResource(pane) {
            @Override
            protected String getResource() {
                return area.toString();
            }

            @Override
            protected String getSelectedResource() {
                return area.getSelectedText();
            }

            @Override
            protected int getSelectedStartParagraph() {
                BDTextArea.SelectRange range = area.getSelectRange();
                if (range == null || range.start() == null) return 0;
                return range.start().paragraph();
            }

            @Override
            protected int getSelectedOffset() {
                BDTextArea.SelectRange range = area.getSelectRange();
                if (range == null || range.start() == null) return 0;
                return range.start().offset();
            }

            @Override
            protected IntegerProperty resultIndexProperty() {
                return area.searchBlockIndex;
            }

            @Override
            protected void updateResult(int searchBlockIndex, List<BDSearchBox.SearchBlock> searchBlocks, Map<Integer, List<BDSearchBox.SearchResult>> resultMap) {
                area.searchResultMap.clear();
                area.searchResultMap.putAll(resultMap);
                area.searchBlocks.clear();
                area.searchBlocks.addAll(searchBlocks);
                area.tempRefresh.set(!area.tempRefresh.get());
            }

        };

    }
}
