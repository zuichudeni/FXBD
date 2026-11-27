package com.xx.UI.complex.table;

import javafx.scene.control.Skin;
import javafx.scene.control.TableRow;

public class BDTableRow<T> extends TableRow<T> {
    @Override
    protected Skin<?> createDefaultSkin() {
        return new BDTableRowSkin<>(this);
    }
}
