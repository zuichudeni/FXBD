package com.xx.UI.complex.table;

import com.xx.UI.ui.BDIcon;
import com.xx.UI.ui.BDUI;
import com.xx.UI.util.BDMapping;
import com.xx.UI.util.Util;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.TableColumn;

import java.util.Objects;

public class BDTableColumn<T, S> extends TableColumn<T, S> implements BDUI {
    private final BDMapping mapping = new BDMapping();
    private final SimpleObjectProperty<BDTableColumnInitFactory<T, S>> columnInitFactory = new SimpleObjectProperty<>();

    public BDTableColumn(BDTableView<T> tableView, BDTableColumnInitFactory<T, S> initFactory) {
        Objects.requireNonNull(tableView, "tableView不能为null");
        Objects.requireNonNull(initFactory, "initFactory不能为null");
        setColumnInitFactory(initFactory);
        setCellFactory(_ -> new BDTableCell<>(tableView, this));
        setCellValueFactory(param -> new SimpleObjectProperty<>(getColumnInitFactory().init(param.getValue())));
        setComparator(initFactory);
        initUI();
        initEvent();
        initProperty();
        tableView.getMapping().addChildren(mapping);
    }

    @Override
    public void initUI() {
        getStyleClass().add("bd-table-column");
    }

    @Override
    public void initProperty() {
        mapping.addListener(() -> {
            if (isSortable()) {
                if (getSortType() == SortType.ASCENDING) {
                    setSortNode(Util.getImageView(25, BDIcon.CHEVRON_UP));
                } else if (getSortType() == SortType.DESCENDING) {
                    setSortNode(Util.getImageView(25, BDIcon.CHEVRON_DOWN));
                } else {
                    setSortNode(Util.getImageView(25, BDIcon.COLLAPSE_ALL));
                }
            } else setSortNode(null);
        }, true, sortableProperty(), sortTypeProperty());
    }

    @Override
    public void initEvent() {
        BDUI.super.initEvent();
    }

    public BDTableColumnInitFactory<T, S> getColumnInitFactory() {
        return columnInitFactory.get();
    }

    public void setColumnInitFactory(BDTableColumnInitFactory<T, S> columnInitFactory) {
        this.columnInitFactory.set(Objects.requireNonNull(columnInitFactory, "columnInitFactory不能为null"));
    }

    public SimpleObjectProperty<BDTableColumnInitFactory<T, S>> columnInitFactoryProperty() {
        return columnInitFactory;
    }
}
