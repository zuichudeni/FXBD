package com.xx.UI.complex.search;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import javafx.beans.property.*;
import javafx.scene.Node;

import java.util.List;
import java.util.Map;

public abstract class BDSearchPane extends BDControl {
    protected final BDSearchBox searchBox;
    final BDSearchResource bdSearchResource;
    private final SimpleObjectProperty<Node> content = new SimpleObjectProperty<>();
    private final SimpleBooleanProperty showSearchBox = new SimpleBooleanProperty(false);

    public BDSearchPane(Node content) {
        this.searchBox = new BDSearchBox(this);
        setContent(content);
        bdSearchResource = initialResource(this);
        mapping.bindBidirectional(searchBox.searchBlockIndex, bdSearchResource.resultIndexProperty());
    }

    public BDSearchPane(BDSearchBox searchBox, Node content) {
        this.searchBox = searchBox;
        setContent(content);
        bdSearchResource = initialResource(this);
        mapping.bindBidirectional(searchBox.searchBlockIndex, bdSearchResource.resultIndexProperty());
    }

    public Node getContent() {
        return content.get();
    }

    /** 搜索框控件，供宿主/测试访问搜索状态与操作。 */
    public BDSearchBox getSearchBox() {
        return searchBox;
    }

    public void setContent(Node content) {
        this.content.set(content);
    }

    public ReadOnlyObjectProperty<Node> contentProperty() {
        return content;
    }

    public boolean isShowSearchBox() {
        return showSearchBox.get();
    }

    public void setShowSearchBox(boolean showSearchBox) {
        this.showSearchBox.set(showSearchBox);
    }

    public ReadOnlyBooleanProperty showSearchBoxProperty() {
        return showSearchBox;
    }

    public boolean isSearchSelect() {
        return searchBox.isSearchSelected();
    }

    public void setSearchSelect(boolean searchSelect) {
        searchBox.setSearchSelected(searchSelect);
    }

    public BooleanProperty searchSelectProperty() {
        return searchBox.searchSelectedProperty();
    }

    public void setContentText(String text) {
        searchBox.triggerSearchImmediate(text);
    }

    public void setContentText(String text, long delayMillis) {
        searchBox.triggerSearch(text, delayMillis);
    }

    public void refresh() {
        if (!isShowSearchBox()) {
            clearSearch();
            return;
        }
        String resource;
        if (searchBox.isSearchSelected()) {
            resource = bdSearchResource.getSelectedResource();
        } else {
            resource = bdSearchResource.getResource();
        }
        // 输入过程中做轻量防抖，避免每个按键都立即启动一次全文扫描
        searchBox.triggerSearch(resource, 120);
    }

    /**
     * 清空搜索结果（搜索框、计数以及文本区高亮）。
     */
    public void clearSearch() {
        searchBox.clearSearch();
        bdSearchResource.updateResult(-1, List.of(), Map.of());
    }

    protected abstract void replace(BDTextAreaContent.Point start, BDTextAreaContent.Point end, String text);

    /*
     * @param originallyText 原文本
     * @param laterText 被替换后的文本
     * @param replaceText 替换文本
     * */
    protected abstract ReplaceAll replaceAll();

    /**
     * 按搜索结果逐块执行“全部替换”。字面量搜索可由宿主实现为保留节点结构的逐块替换；
     * 返回 false 表示宿主不支持，调用方应回退到文本级替换。
     */
    protected boolean replaceAllMatches(List<BDSearchBox.SearchBlock> blocks, String replacement) {
        return false;
    }

    protected abstract BDSearchResource initialResource(BDSearchPane pane);

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDSearchPaneSkin(this);
    }
}
