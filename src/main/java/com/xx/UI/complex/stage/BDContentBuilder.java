package com.xx.UI.complex.stage;

import javafx.scene.Node;

import java.util.Arrays;

/**
 * BDContent 构建器，用于声明式地组装窗口内容区域：
 * 中心内容、四个方向的侧边栏以及底部/顶部扩展区。
 */
public class BDContentBuilder {
    private final BDContent bdContent = new BDContent();

    /**
     * 按方向与前后序加入普通节点（非 BDSideBarItem）。
     */
    void addNode(BDDirection directory, BDInSequence inSequence, Node... nodes) {
        switch (directory) {
            case TOP:
                for (Node node : nodes) {
                    if (inSequence.equals(BDInSequence.FRONT))
                        bdContent.topSideBar.get().addFrontSideNode(node, inSequence);
                    else bdContent.topSideBar.get().addAfterSideNode(node);
                }
                break;
            case RIGHT:
                for (Node node : nodes)
                    bdContent.rightSideBar.get().addFrontSideNode(node, inSequence);
                break;
            case BOTTOM:
                for (Node node : nodes) {
                    if (inSequence.equals(BDInSequence.FRONT))
                        bdContent.bottomSideBar.get().addFrontSideNode(node, inSequence);
                    else bdContent.bottomSideBar.get().addAfterSideNode(node);
                }
                break;
            case LEFT:
                for (Node node : nodes)
                    bdContent.leftSideBar.get().addFrontSideNode(node, inSequence);
                break;
            case null, default:
                break;
        }
    }

    /**
     * 按指定方向与前后序添加节点。节点中属于 {@link BDSideBarItem} 的会被当作侧边栏项，
     * 其余当作普通节点。
     *
     * @return 当前构建器实例，支持链式调用
     */
    public BDContentBuilder addSideNode(BDDirection directory, BDInSequence inSequence, Node... node) {
        if (node.length != 0) {
            BDSideBarItem[] items = Arrays.stream(node).filter(n -> n instanceof BDSideBarItem).map(n -> (BDSideBarItem) n).toArray(BDSideBarItem[]::new);
            Node[] nodes = Arrays.stream(node).filter(n -> !(n instanceof BDSideBarItem)).toArray(Node[]::new);
            addSideNode(items);
            addNode(directory, inSequence, nodes);
        }
        return this;
    }

    /**
     * 添加侧边栏项（方向/前后序取自项自身）。
     *
     * @return 当前构建器实例，支持链式调用
     */
    public BDContentBuilder addSideNode(BDSideBarItem... items) {
        for (BDSideBarItem item : items) {
            if (item.getDirection().equals(BDDirection.LEFT) || item.getDirection().equals(BDDirection.RIGHT))
                addNode(item.getDirection(), item.getInSequence(), item);
            else if (item.getInSequence().equals(BDInSequence.FRONT))
                bdContent.leftSideBar.get().addAfterSideNode(item);
            else bdContent.rightSideBar.get().addAfterSideNode(item);
        }
        return this;
    }

    /** 设置中心内容节点。 */
    public BDContentBuilder addCenterNode(Node node) {
        bdContent.setContent(node);
        return this;
    }

    /** 设置内容区域的附加样式类。 */
    public BDContentBuilder setStyleClass(String styleClass) {
        this.bdContent.setStyleClass(styleClass);
        return this;
    }

    /** 构建并返回 {@link BDContent}。 */
    public BDContent build() {
        return bdContent;
    }
}
