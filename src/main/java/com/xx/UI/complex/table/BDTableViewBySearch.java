package com.xx.UI.complex.table;

import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import com.xx.UI.complex.search.simple.box.BDSimpleSearchPane;

import java.util.LinkedHashMap;
import java.util.Objects;

public class BDTableViewBySearch<T, S> extends BDSimpleSearchPane<BDTableView.SearchEntry<Integer, Integer>> {

    public BDTableViewBySearch(BDTableView<T> tableView) {
        super(new BDSimpleSearchBox<>() {
            @Override
            public LinkedHashMap<BDTableView.SearchEntry<Integer, Integer>, String> getSearchSource() {
                LinkedHashMap<BDTableView.SearchEntry<Integer, Integer>, String> map = new LinkedHashMap<>();
                for (int i = 0; i < tableView.getItems().size(); i++) {
                    T item = tableView.getItems().get(i);
                    for (int i1 = 0; i1 < tableView.getColumns().size(); i1++) {
                        if (!(tableView.getColumns().get(i1) instanceof BDTableColumn<?, ?> rawColumn)) continue;
                        @SuppressWarnings("unchecked")
                        BDTableColumn<T, S> column = (BDTableColumn<T, S>) rawColumn;
                        if (column.getColumnInitFactory() == null) continue;
                        map.put(new BDTableView.SearchEntry<>(i, i1),
                                column.getColumnInitFactory().getInfo(item,
                                        column.getColumnInitFactory().init(item)));
                    }
                }
                return map;
            }
        }, Objects.requireNonNull(tableView, "tableView不能为null"));
        BDSimpleSearchBox<BDTableView.SearchEntry<Integer, Integer>> box = getSimpleSearchBox();
        tableView.searchBox.set(box);
        box.setChangeEvent(new BDSimpleSearchBox.SearchEvent() {
            @Override
            public void onSearchStart() {

            }

            @Override
            public void onSearchEnd() {
                BDSimpleSearchBox.SimpleSearchResult<BDTableView.SearchEntry<Integer, Integer>> searchResult = box.getSearchResult();
                if (searchResult != null)
                    BDTableColumnInitFactory.selectAndShow(tableView, searchResult.t());

            }

            @Override
            public void onPrevious(int ov, int nv) {
                BDSimpleSearchBox.SimpleSearchResult<BDTableView.SearchEntry<Integer, Integer>> searchResult = box.getSearchResult();
                if (searchResult != null)
                    BDTableColumnInitFactory.selectAndShow(tableView, searchResult.t());
            }

            @Override
            public void onNext(int ov, int nv) {
                BDSimpleSearchBox.SimpleSearchResult<BDTableView.SearchEntry<Integer, Integer>> searchResult = box.getSearchResult();
                if (searchResult != null)
                    BDTableColumnInitFactory.selectAndShow(tableView, searchResult.t());

            }
        });
    }
}
