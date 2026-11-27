package com.xx.UI.complex.tree;

import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import com.xx.UI.ui.BDUI;
import com.xx.UI.ui.BDVirtualUI;
import com.xx.UI.util.BDMapping;
import javafx.beans.Observable;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Border;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicInteger;

import static com.xx.UI.complex.tree.BDTreeCellInitFactory.getDeep;

public class BDTreeCell<T> extends TreeCell<T> implements BDVirtualUI, BDUI {
    protected final BDTreeView<T> treeView;
    protected final Text text = new Text();
    protected final BDMapping mapping = new BDMapping();
    protected final PseudoClass select = PseudoClass.getPseudoClass("selected");
    protected final AnchorPane searchPane = new AnchorPane();
    protected final HBox preHbox = new HBox();
    protected final HBox nextHbox = new HBox();
    protected final HBox hBox = new HBox();
    protected final Pane linePane = new AnchorPane();
    protected final Pane root = new AnchorPane(searchPane, linePane, hBox);
    protected final double translateX = -24;
    protected final double disclosureNodeWidth = 20;
    protected final ImageView imageView = new ImageView();
    protected final Label disclosureNode = new Label();
    protected final PseudoClass focus = PseudoClass.getPseudoClass("focus");

    public BDTreeCell(BDTreeView<T> treeView) {
        this.treeView = treeView;
        treeView.getMapping().addChildren(mapping);
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        searchPane.getStyleClass().add("bd-tree-cell-search-pane");
        text.getStyleClass().add("bd-tree-cell-text");
        preHbox.getStyleClass().add("bd-tree-hbox-pre");
        nextHbox.getStyleClass().add("bd-tree-hbox-next");
        hBox.getStyleClass().add("bd-tree-hbox");
        root.getStyleClass().add("bd-tree-root");
        getStyleClass().add("bd-tree-cell");
        AnchorPane.setLeftAnchor(hBox, .0);
        AnchorPane.setTopAnchor(hBox, .0);
        AnchorPane.setBottomAnchor(hBox, .0);
        setPadding(Insets.EMPTY);
        setBorder(Border.EMPTY);
        setFont(Font.font(20));
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        imageView.setFitWidth(disclosureNodeWidth);
        imageView.setPreserveRatio(true);
        disclosureNode.setPadding(Insets.EMPTY);
        disclosureNode.setGraphic(imageView);
        disclosureNode.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        disclosureNode.setAlignment(Pos.CENTER);
        AnchorPane.setLeftAnchor(linePane, .0);
        AnchorPane.setTopAnchor(linePane, .0);
        AnchorPane.setBottomAnchor(linePane, .0);
        AnchorPane.setLeftAnchor(searchPane, .0);
        AnchorPane.setRightAnchor(searchPane, .0);
        AnchorPane.setTopAnchor(searchPane, .0);
        AnchorPane.setBottomAnchor(searchPane, .0);
        AnchorPane.setTopAnchor(disclosureNode, .0);
        AnchorPane.setBottomAnchor(disclosureNode, .0);
        AnchorPane.setLeftAnchor(disclosureNode, translateX);
        linePane.setMouseTransparent(true);
    }

    @Override
    public void initProperty() {
        BDMapping tempMapping = new BDMapping();
        mapping.addChildren(tempMapping);
        // item 变化由 updateItem 统一处理；选择变化只需刷新聚焦线，避免整行重复渲染
        mapping.addListener(this::refreshFocusLine, false, (Observable) treeView.selectBroItem)
                .addListener(() -> {
                    tempMapping.dispose();
                    if (treeView.searchBox.get() != null) {
                        tempMapping.addListener(treeView.searchBox.get().refreshProperty(), (_, _, _) -> refreshSearchWord());
                        tempMapping.addListener(treeView.searchBox.get().searchResultProperty(), (_, ov, nv) -> {
                            if ((ov != null && Objects.equals(ov.t(), getItem())) || (nv != null && Objects.equals(nv.t(), getItem())))
                                refreshSearchWord();
                        });
                    }
                }, true, treeView.searchBox);
    }

    @Override
    public void initEvent() {
        hBox.setMouseTransparent(true);
        mapping.addEventHandler(disclosureNode, MouseEvent.MOUSE_CLICKED, _ -> {
            TreeItem<T> treeItem = getTreeItem();
            if (treeItem != null)
                treeItem.setExpanded(!treeItem.isExpanded());
        });
    }

    @Override
    protected void updateItem(T item, boolean empty) {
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
        BDTreeCellInitFactory<T> factory = treeView.getTreeCellInitFactory();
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
        else
            hBox.getChildren().setAll(preHbox, text, nextHbox);
        factory.rendering(getItem(), graphic, text, hBox);
//        检查text的内容是否被更改
        if (!Objects.equals(info, text.getText()))
            throw new UnsupportedOperationException("文本信息发生了变化：oldText=%s,newText=%s".formatted(info, text.getText()));
        if (graphic != null && !hBox.getChildren().contains(graphic))
            throw new UnsupportedOperationException("不能删除graphic");
        if (!hBox.getChildren().contains(text))
            throw new UnsupportedOperationException("不能删除text");
        setGraphic(root);
        refreshLine();
        refreshDisclosureNode();
        applyCss();
        layout();
        refreshSearchWord();
    }

    private void refreshFocusLine() {
        TreeItem<T> treeItem = getTreeItem();
        if (treeItem == null || linePane.getChildren().isEmpty()) return;
        List<Node> focusItem = new ArrayList<>();
        if (treeView.selectBroItem.contains(treeItem)) {
            if (!treeItem.isExpanded())
                focusItem.add(linePane.getChildren().getFirst());
            else if (!treeItem.isLeaf() && linePane.getChildren().size() > 1)
                focusItem.add(linePane.getChildren().get(1));
        } else {
            treeView.selectBroItem.forEach(broItem -> {
                int deep = getDeep(broItem, treeItem);
                if (deep != -1) {
                    int index = !treeItem.isExpanded() ? deep : (!treeItem.isLeaf() ? deep + 1 : -1);
                    if (index >= 0 && index < linePane.getChildren().size())
                        focusItem.add(linePane.getChildren().get(index));
                } else if (Objects.equals(broItem.getParent(), treeItem))
                    focusItem.add(linePane.getChildren().getFirst());
            });
        }
        linePane.getChildren().forEach(node -> node.pseudoClassStateChanged(focus, focusItem.contains(node)));
    }

    private void refreshDisclosureNode() {
        root.getChildren().remove(disclosureNode);
        if (getTreeItem() == null) return;
        if (!getTreeItem().isLeaf()) {
            root.getChildren().add(disclosureNode);
            imageView.setImage(treeView.getTreeCellInitFactory().getDisclosureNodeImage(getTreeItem().isExpanded()));
        }
    }

    private void refreshSearchWord() {
        searchPane.getChildren().clear();
        if (isEmpty()) return;
        BDSimpleSearchBox<T> box = treeView.searchBox.get();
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
                pane.getStyleClass().add("bd-treeview-search-back");
                pane.pseudoClassStateChanged(select, Objects.equals(current, result));
                pane.setLayoutX(textBounds.getMinX() - paneBounds.getMinX() + startX);
                pane.setOnMouseClicked(_ -> {
                    BDSimpleSearchBox<T> currentBox = treeView.searchBox.get();
                    if (currentBox != null) currentBox.setSearchResult(result);
                });
                searchPane.getChildren().add(pane);
            });
        }
    }

    private void refreshLine() {
        linePane.getChildren().clear();
        TreeItem<T> treeItem = getTreeItem();
        if (treeItem == null) return;
        Stack<TreeItem<T>> stack = new Stack<>();
        stack.push(treeItem);
        AtomicInteger index = new AtomicInteger(1);
        if (!treeItem.getChildren().isEmpty() && treeItem.isExpanded())
            linePane.getChildren().add(getLine(0));
        while (!stack.empty()) {
            TreeItem<T> pop = stack.pop();
            if (pop.getParent() instanceof TreeItem<T> parent) {
                stack.push(parent);
                Pane line = getLine(index.getAndIncrement());
                linePane.getChildren().add(line);
            }
        }
        refreshFocusLine();
    }

    private Pane getLine(int level) {
        Pane line = new Pane();
        line.getStyleClass().add("bd-tree-cell-line");
        AnchorPane.setLeftAnchor(line, .0);
        AnchorPane.setTopAnchor(line, level == 0 ? root.getHeight() / 1.5 : .0);
        AnchorPane.setBottomAnchor(line, .0);
        line.setTranslateX(translateX * (level + 1) + disclosureNodeWidth / 2 + line.getPrefWidth() / 2);
        return line;
    }

    @Override
    public void disposeVirtual() {
        setGraphic(null);
        setDisclosureNode(null);
        hBox.getChildren().clear();
        searchPane.getChildren().clear();
        linePane.getChildren().clear();
        root.getChildren().remove(disclosureNode);
    }
}
