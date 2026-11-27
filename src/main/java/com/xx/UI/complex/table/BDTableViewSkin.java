package com.xx.UI.complex.table;

import com.xx.UI.ui.BDUI;
import javafx.collections.ListChangeListener;
import javafx.scene.control.TableColumn;
import javafx.scene.control.skin.TableViewSkin;

public class BDTableViewSkin<T, S> extends TableViewSkin<T> implements BDUI {
    private final BDTableView<T> control;

    public BDTableViewSkin(BDTableView<T> control) {
        this.control = control;
        super(control);
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        control.getStyleClass().add("bd-table-view");
    }

    @Override
    public void initProperty() {
        control.getColumns().addListener((ListChangeListener<TableColumn<T, ?>>) _ -> {
            if (control.searchBox.get() != null) control.searchBox.get().refreshSearch();
        });
    }

    @Override
    public void initEvent() {
        BDUI.super.initEvent();
    }
}
