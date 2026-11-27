package com.xx.UI.complex.list;

import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import com.xx.UI.ui.BDUI;
import com.xx.UI.ui.BDVirtualUI;
import com.xx.UI.util.BDMapping;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ListCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Text;

import java.util.List;
import java.util.Objects;

public class BDListCell<T> extends ListCell<T> implements BDUI, BDVirtualUI {
    protected final BDListView<T> listView;
    protected final Text text = new Text();
    protected final BDMapping mapping = new BDMapping();
    protected final PseudoClass select = PseudoClass.getPseudoClass("selected");
    protected final AnchorPane searchPane = new AnchorPane();
    protected final HBox preHbox = new HBox();
    protected final HBox nextHbox = new HBox();
    protected final HBox hBox = new HBox();
    protected final Pane root = new AnchorPane(searchPane, hBox);

    public BDListCell(BDListView<T> listView) {
        this.listView = listView;
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        searchPane.getStyleClass().add("bd-list-cell-search-pane");
        text.getStyleClass().add("bd-list-cell-text");
        preHbox.getStyleClass().add("bd-list-hbox-pre");
        nextHbox.getStyleClass().add("bd-list-hbox-next");
        hBox.getStyleClass().add("bd-list-hbox");
        root.getStyleClass().add("bd-list-root");
        getStyleClass().add("bd-list-cell");
        AnchorPane.setLeftAnchor(hBox, .0);
        AnchorPane.setTopAnchor(hBox, .0);
        AnchorPane.setBottomAnchor(hBox, .0);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        AnchorPane.setLeftAnchor(searchPane, .0);
        AnchorPane.setRightAnchor(searchPane, .0);
        AnchorPane.setTopAnchor(searchPane, .0);
        AnchorPane.setBottomAnchor(searchPane, .0);
    }

    @Override
    public void initProperty() {
        BDMapping tempMapping = new BDMapping();
        mapping.addChildren(tempMapping);
        // item 变化由 updateItem 统一处理；这里只跟随搜索框替换监听器，避免重复渲染
        mapping.addListener(() -> {
                    tempMapping.dispose();
                    if (listView.searchBox.get() != null) {
                        tempMapping.addListener(listView.searchBox.get().refreshProperty(), (_, _, _) -> refreshSearchWord());
                        tempMapping.addListener(listView.searchBox.get().searchResultProperty(), (_, ov, nv) -> {
                            if ((ov != null && Objects.equals(ov.t(), getItem())) || (nv != null && Objects.equals(nv.t(), getItem()))) {
                                refreshSearchWord();
                            }
                        });
                    }
                }, true, listView.searchBox);
    }

    @Override
    public void initEvent() {
        hBox.setMouseTransparent(true);
    }

    @Override
    protected void updateItem(T t, boolean b) {
        super.updateItem(t, b);
        disposeVirtual();
        if (!isEmpty()) {
            initVirtualUI();
            initVirtualEvent();
            initVirtualProperty();
        }
    }

    @Override
    public void initVirtualUI() {
        BDListCellInitFactory<T> factory = listView.getListCellInitFactory();
        if (factory == null) {
            text.setText("");
            hBox.getChildren().setAll(preHbox, text, nextHbox);
            setGraphic(root);
            return;
        }
        Node graphic = factory.initGraphic(getItem());
        String info = factory.getInfo(getItem());
        text.setText(info);
        if (graphic != null)
            hBox.getChildren().setAll(preHbox, graphic, text, nextHbox);
        else hBox.getChildren().setAll(preHbox, text, nextHbox);
        factory.rendering(getItem(), graphic, text, hBox);
//        检查text的内容是否被更改
        if (!Objects.equals(info, text.getText()))
            throw new UnsupportedOperationException("文本信息发生了变化：oldText=%s,newText=%s".formatted(info, text.getText()));
        if (graphic != null && !hBox.getChildren().contains(graphic))
            throw new UnsupportedOperationException("不能删除graphic");
        if (!hBox.getChildren().contains(text))
            throw new UnsupportedOperationException("不能删除text");
        setGraphic(root);
        applyCss();
        layout();
        refreshSearchWord();
    }

    private void refreshSearchWord() {
        searchPane.getChildren().clear();
        if (isEmpty()) return;
        BDSimpleSearchBox<T> box = listView.searchBox.get();
        if (box == null || box.getSearchMap().isEmpty()) return;
        List<BDSimpleSearchBox.SimpleSearchResult<T>> resultList = box.getSearchMap().get(getItem());
        if (resultList != null && !resultList.isEmpty()) {
            Bounds textBounds = text.localToScene(text.getLayoutBounds());
            Bounds paneBounds = searchPane.localToScene(searchPane.getLayoutBounds());
            BDSimpleSearchBox.SimpleSearchResult<T> current = box.searchResultProperty().get();
            resultList.forEach(result -> {
                PathElement[] start = text.caretShape(result.startOffset(), true);
                PathElement[] end = text.caretShape(result.endOffset(), true);
                Pane pane = new Pane();
                AnchorPane.setTopAnchor(pane, .0);
                AnchorPane.setBottomAnchor(pane, .0);
                double startX = ((MoveTo) start[0]).getX();
                pane.setPrefWidth(((MoveTo) end[0]).getX() - startX);
                pane.getStyleClass().add("bd-listview-search-back");
                pane.pseudoClassStateChanged(select, Objects.equals(current, result));
                pane.setLayoutX(textBounds.getMinX() - paneBounds.getMinX() + startX);
                pane.setOnMouseClicked(_ -> {
                    BDSimpleSearchBox<T> currentBox = listView.searchBox.get();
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
