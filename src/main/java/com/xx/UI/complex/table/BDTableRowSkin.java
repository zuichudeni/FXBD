package com.xx.UI.complex.table;

import com.xx.UI.ui.BDUI;
import javafx.scene.control.skin.TableRowSkin;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;

public class BDTableRowSkin<T> extends TableRowSkin<T> implements BDUI {
    private final BDTableRow<T> control;

    public BDTableRowSkin(BDTableRow<T> control) {
        this.control = control;
        super(control);
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        control.getStyleClass().add("bd-table-row");
        control.setBackground(Background.EMPTY);
        control.setBorder(Border.EMPTY);
    }

    @Override
    public void initProperty() {
        BDUI.super.initProperty();
    }

    @Override
    public void initEvent() {
        BDUI.super.initEvent();
    }
}
