package com.xx.UI.complex.stage;

import atlantafx.base.controls.Notification;
import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import com.xx.UI.util.LazyValue;
import javafx.animation.*;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.input.DragEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.Objects;

/*
 * BDStage 的内容区域。
 *
 * <p>内部用 SplitPane 组装中心内容与四个方向的侧边栏，支持侧边栏展开/收起动画、
 * 侧边栏项拖拽换位、拖拽独立成窗，以及右上角通知。</p>
 * */
public class BDContent extends BDControl {
    private static final Duration ANIMATION_DURATION = Duration.millis(200);
    static BDSideBarItem DRAG_ITEM;
    final Pane centerPane = new StackPane();
    final SplitPane rightSplitPane = new SplitPane();
    final SplitPane bottomSplitPane = new SplitPane();
    final SplitPane leftSplitPane = new SplitPane();
    final SplitPane horizontalSplitPane = new SplitPane(centerPane);
    final SplitPane verticalSplitPane = new SplitPane(horizontalSplitPane);
    //  背景
    final Rectangle splitBack = new Rectangle();
    //  Tooltip
    final Text text = new Text();
    final Pane tooltip = new StackPane(text);
    final VBox notification = new VBox();
    final ScrollPane notificationPane = new ScrollPane(notification);
    final Pane horizontalRootPane = new AnchorPane(verticalSplitPane, splitBack, tooltip, notificationPane);
    final BorderPane borderPane = new BorderPane(horizontalRootPane);
    final LazyValue<BDSidebar> topSideBar = new LazyValue<>(() -> {
        BDSidebar topSidebar = new BDSidebar(this, BDDirection.TOP);
        borderPane.setTop(topSidebar);
        return topSidebar;
    });
    final LazyValue<BDSidebar> bottomSideBar = new LazyValue<>(() -> {
        BDSidebar bottomSidebar = new BDSidebar(this, BDDirection.BOTTOM);
        borderPane.setBottom(bottomSidebar);
        return bottomSidebar;
    });
    final LazyValue<BDSidebar> leftSideBar = new LazyValue<>(() -> {
        BDSidebar leftSidebar = new BDSidebar(this, BDDirection.LEFT);
        borderPane.setLeft(leftSidebar);
        return leftSidebar;
    });
    final LazyValue<BDSidebar> rightSideBar = new LazyValue<>(() -> {
        BDSidebar rightSidebar = new BDSidebar(this, BDDirection.RIGHT);
        borderPane.setRight(rightSidebar);
        return rightSidebar;
    });
    final SimpleListProperty<atlantafx.base.controls.Notification> notifications = new SimpleListProperty<>(FXCollections.observableArrayList());
    final Timeline splitBackAnimation = new Timeline();
    private final SimpleObjectProperty<Node> content = new SimpleObjectProperty<>();
    // 动画控制属性
    private final BooleanProperty animationEnabled = new SimpleBooleanProperty(true);
    private final PseudoClass TOOL_TIP_SHOW = PseudoClass.getPseudoClass("show");
    boolean rightPaneShow = false;
    double rightPaneDivider = 0.5;
    boolean bottomPaneShow = false;
    double bottomPaneDivider = 0.5;
    boolean leftPaneShow = false;
    double leftPaneDivider = 0.5;
    boolean leftShow = false;
    double leftDivider = 0.2;
    boolean rightShow = false;
    double rightDivider = 0.8;
    boolean bottomShow = false;
    double bottomDivider = 0.8;
    BDSidebar.BDDragData tempDragData;
    String styleClass;
    // 每个方向最多存在一个正在运行的展开/收起动画。
    // 使用 SidebarAnimation 统一管理“被新动画打断时如何收尾”，避免手动触发
    // Timeline.onFinished 导致的结构状态错乱与快速点击时分隔条位置失控。
    private SidebarAnimation bottomAnimation;
    private SidebarAnimation leftAnimation;
    private SidebarAnimation rightAnimation;

    public BDContent() {
        // 控件销毁时停止所有动画，避免后台动画继续持有控件引用
        mapping.addDisposeEvent(this::stopAllAnimations);
    }

    /**
     * 单个侧边栏的展开/收起动画。
     *
     * <p>直接复用 {@link Timeline#setOnFinished} 时，新动画打断旧动画需要手动触发
     * onFinished，容易造成重复清理与分隔条位置失控。这里把“动画”与“收尾动作”绑定，
     * 并保证收尾动作只执行一次：自然结束或被打断都只会走一遍 {@link #complete}。</p>
     */
    private static final class SidebarAnimation {
        private final Timeline timeline;
        private final Runnable complete;
        private boolean completed;

        SidebarAnimation(Timeline timeline, Runnable complete) {
            this.timeline = timeline;
            this.complete = complete;
            this.timeline.setOnFinished(_ -> finish());
        }

        /** 从头播放动画。 */
        void play() {
            completed = false;
            timeline.playFromStart();
        }

        /** 动画自然结束或被打断时调用；收尾动作只执行一次。 */
        private void finish() {
            if (completed) return;
            completed = true;
            if (complete != null) complete.run();
        }

        /** 被新动画打断：立即停表并执行收尾。 */
        void interrupt() {
            timeline.stop();
            finish();
        }
    }

    /** 设置内容区域附加的样式类（可空）。 */
    public void setStyleClass(String styleClass) {
        this.styleClass = styleClass;
    }

    /** 返回中心内容节点。 */
    public Node getContent() {
        return content.get();
    }

    /** 设置中心内容节点。 */
    public void setContent(Node content) {
        this.content.set(content);
    }

    /** 中心内容节点属性。 */
    public SimpleObjectProperty<Node> contentProperty() {
        return content;
    }

    /** 是否启用侧边栏展开/收起动画。 */
    public boolean isAnimationEnabled() {
        return animationEnabled.get();
    }

    /** 设置是否启用侧边栏展开/收起动画。 */
    public void setAnimationEnabled(boolean enabled) {
        animationEnabled.set(enabled);
    }

    /** 动画开关属性。 */
    public BooleanProperty animationEnabledProperty() {
        return animationEnabled;
    }

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDContentSkin(this);
    }

    /** 拖拽侧边栏项经过本内容区时是否接受（可被子类覆盖以限制拖拽）。 */
    public boolean acceptDragItem(BDSideBarItem item) {
        return true;
    }

    /** 拖拽侧边栏项离开本内容区时是否处理（可被子类覆盖）。 */
    public boolean acceptExitItem(BDSideBarItem item) {
        return true;
    }

    /** 拖拽侧边栏项在本内容区释放时是否接受（可被子类覆盖）。 */
    public boolean acceptDragDropped(BDSideBarItem item) {
        return true;
    }

    final void changeSplitBack(BDSidebar.BDDragData dragData, DragEvent event) {
        dragHove(dragData, event.getSceneX(), event.getSceneY());
        if (dragData == null) {
            stopSplitBackAnimation();
            return;
        }
        if (tempDragData != null && tempDragData.getDirection().equals(dragData.getDirection()) && tempDragData.getInSequence().equals(dragData.getInSequence()))
            return;
        tempDragData = dragData;
        splitBackAnimation.stop();
        double layoutX = 0;
        double layoutY = 0;
        double height = 0;
        double width = 0;
        switch (dragData.getDirection()) {
            case LEFT -> {
                layoutX = 0;
                layoutY = dragData.getInSequence().equals(BDInSequence.FRONT) ? 0 : horizontalRootPane.getHeight() * leftPaneDivider;
                width = horizontalRootPane.getWidth() * leftDivider;
                height = dragData.getInSequence().equals(BDInSequence.FRONT) ? horizontalRootPane.getHeight() * leftPaneDivider : horizontalRootPane.getHeight() * (1 - leftPaneDivider);
            }
            case RIGHT -> {
                layoutX = horizontalRootPane.getWidth() * rightDivider;
                layoutY = dragData.getInSequence().equals(BDInSequence.FRONT) ? 0 : horizontalRootPane.getHeight() * rightPaneDivider;
                width = horizontalRootPane.getWidth() * (1 - rightDivider);
                height = dragData.getInSequence().equals(BDInSequence.FRONT) ? horizontalRootPane.getHeight() * rightPaneDivider : horizontalRootPane.getHeight() * (1 - rightPaneDivider);

            }
            case TOP -> throw new IllegalArgumentException("DragData 不能为 TOP");
            case BOTTOM -> {
                layoutX = dragData.getInSequence().equals(BDInSequence.FRONT) ? 0 : horizontalRootPane.getWidth() * bottomPaneDivider;
                layoutY = horizontalRootPane.getHeight() * bottomDivider;
                width = dragData.getInSequence().equals(BDInSequence.FRONT) ? horizontalRootPane.getWidth() * bottomPaneDivider : horizontalRootPane.getWidth() * (1 - bottomPaneDivider);
                height = horizontalRootPane.getHeight() * (1 - bottomDivider);
            }
        }
        KeyFrame o = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.opacityProperty(), 1, Interpolator.LINEAR));
        KeyFrame x = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.layoutXProperty(), layoutX, Interpolator.LINEAR));
        KeyFrame y = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.layoutYProperty(), layoutY, Interpolator.LINEAR));
        KeyFrame h = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.heightProperty(), height, Interpolator.LINEAR));
        KeyFrame w = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.widthProperty(), width, Interpolator.LINEAR));
        splitBackAnimation.getKeyFrames().setAll(o, x, y, h, w);
        splitBackAnimation.play();

    }

    /**
     * 打断指定方向正在运行的动画并清空引用。
     *
     * @return 被打断的动画；没有正在运行的动画时返回 {@code null}
     */
    private SidebarAnimation stopAnimation(BDDirection direction) {
        return switch (direction) {
            case BOTTOM -> {
                SidebarAnimation old = bottomAnimation;
                bottomAnimation = null;
                if (old != null) old.interrupt();
                yield old;
            }
            case LEFT -> {
                SidebarAnimation old = leftAnimation;
                leftAnimation = null;
                if (old != null) old.interrupt();
                yield old;
            }
            case RIGHT -> {
                SidebarAnimation old = rightAnimation;
                rightAnimation = null;
                if (old != null) old.interrupt();
                yield old;
            }
            case TOP -> null;
            case null -> null;
        };
    }

    /**
     * 停止所有展开/收起动画与拖拽高亮动画。
     */
    private void stopAllAnimations() {
        stopAnimation(BDDirection.BOTTOM);
        stopAnimation(BDDirection.LEFT);
        stopAnimation(BDDirection.RIGHT);
        splitBackAnimation.stop();
    }

    // 辅助方法：直接设置分隔条位置而不使用动画
    private void setDividerPositionWithoutAnimation(SplitPane.Divider divider, double position) {
        if (divider != null) {
            divider.setPosition(position);
        }
    }

    final void showSidebar(BDSideBarItem item) {
        BDInSequence inSequence = item.getInSequence();
        Node contentNode = item.getSideContent();
        BDDirection direction = item.getDirection();

        // 停止当前方向的动画
        stopAnimation(direction);

        switch (direction) {
            case BOTTOM -> {
                if (verticalSplitPane.getItems().contains(bottomSplitPane)) {
                    if (!bottomSplitPane.getItems().contains(contentNode)) {
                        if (inSequence.equals(BDInSequence.FRONT))
                            bottomSplitPane.getItems().addFirst(contentNode);
                        else
                            bottomSplitPane.getItems().addLast(contentNode);
                    }

                    if (!bottomSplitPane.getDividers().isEmpty()) {
                        bottomSplitPane.getDividers().getFirst().setPosition(inSequence.equals(BDInSequence.FRONT) ? 0 : 1);

                        if (isAnimationEnabled() && item.tempAnimation) {
                            bottomAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(bottomSplitPane.getDividers().getFirst().positionProperty(), bottomPaneDivider))),
                                    null);
                            bottomAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(bottomSplitPane.getDividers().getFirst(), bottomPaneDivider);
                        }
                        bottomPaneShow = true;
                    }
                } else {
                    bottomSplitPane.getItems().clear();
                    bottomSplitPane.getItems().add(contentNode);
                    verticalSplitPane.getItems().addLast(bottomSplitPane);

                    verticalSplitPane.getDividers().getLast().setPosition(1);

                    if (isAnimationEnabled() && item.tempAnimation) {
                        bottomAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(verticalSplitPane.getDividers().getLast().positionProperty(), bottomDivider))),
                                null);
                        bottomAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(verticalSplitPane.getDividers().getLast(), bottomDivider);
                    }
                    bottomShow = true;
                }
            }
            case LEFT -> {
                if (horizontalSplitPane.getItems().contains(leftSplitPane)) {
                    if (!leftSplitPane.getItems().contains(contentNode)) {
                        if (inSequence.equals(BDInSequence.FRONT))
                            leftSplitPane.getItems().addFirst(contentNode);
                        else
                            leftSplitPane.getItems().addLast(contentNode);
                    }

                    if (!leftSplitPane.getDividers().isEmpty()) {
                        leftSplitPane.getDividers().getFirst().setPosition(inSequence.equals(BDInSequence.FRONT) ? 0 : 1);

                        if (isAnimationEnabled() && item.tempAnimation) {
                            leftAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(leftSplitPane.getDividers().getFirst().positionProperty(), leftPaneDivider))),
                                    null);
                            leftAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(leftSplitPane.getDividers().getFirst(), leftPaneDivider);
                        }
                        leftPaneShow = true;
                    }
                } else {
                    // 保存水平SplitPane的分隔条位置
                    double[] savedPositions = horizontalSplitPane.getDividerPositions();

                    leftSplitPane.getItems().clear();
                    leftSplitPane.getItems().add(contentNode);
                    horizontalSplitPane.getItems().addFirst(leftSplitPane);

                    double[] positions = new double[horizontalSplitPane.getDividers().size() + 1];
                    positions[0] = 0;
                    System.arraycopy(savedPositions, 0, positions, 1, savedPositions.length);
                    horizontalSplitPane.setDividerPositions(positions);

                    if (isAnimationEnabled() && item.tempAnimation) {
                        leftAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(horizontalSplitPane.getDividers().getFirst().positionProperty(), leftDivider))),
                                null);
                        leftAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(horizontalSplitPane.getDividers().getFirst(), leftDivider);
                    }
                    leftShow = true;
                }
            }
            case RIGHT -> {
                if (horizontalSplitPane.getItems().contains(rightSplitPane)) {
                    if (!rightSplitPane.getItems().contains(contentNode)) {
                        if (inSequence.equals(BDInSequence.FRONT)) rightSplitPane.getItems().addFirst(contentNode);
                        else rightSplitPane.getItems().addLast(contentNode);
                    }

                    if (!rightSplitPane.getDividers().isEmpty()) {
                        rightSplitPane.getDividers().getFirst().setPosition(inSequence.equals(BDInSequence.FRONT) ? 0 : 1);

                        if (isAnimationEnabled() && item.tempAnimation) {
                            rightAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(rightSplitPane.getDividers().getFirst().positionProperty(), rightPaneDivider))),
                                    null);
                            rightAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(rightSplitPane.getDividers().getFirst(), rightPaneDivider);
                        }
                        rightPaneShow = true;
                    }
                } else {
                    rightSplitPane.getItems().clear();
                    rightSplitPane.getItems().add(contentNode);
                    horizontalSplitPane.getItems().addLast(rightSplitPane);
                    horizontalSplitPane.getDividers().getLast().setPosition(1);

                    if (isAnimationEnabled() && item.tempAnimation) {
                        rightAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(horizontalSplitPane.getDividers().getLast().positionProperty(), rightDivider))),
                                null);
                        rightAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(horizontalSplitPane.getDividers().getLast(), rightDivider);
                    }
                    rightShow = true;
                }
            }
        }
    }

    final void closeSidebar(BDSideBarItem item) {
        Node contentNode = item.getSideContent();
        BDDirection direction = item.getDirection();

        // 打断当前方向正在运行的动画。settled 表示打断前没有动画在跑，
        // 此时分隔条处于稳定位置，可以安全记录当前分隔位置，供下次展开还原。
        boolean settled = stopAnimation(direction) == null;

        switch (direction) {
            case BOTTOM -> {
                if (!bottomSplitPane.getItems().contains(contentNode)) return;

                boolean hasMultipleItems = bottomSplitPane.getItems().size() > 1;

                if (hasMultipleItems) {
                    if (settled) {
                        bottomPaneDivider = bottomSplitPane.getDividers().getFirst().getPosition();
                        bottomPaneShow = false;
                    }

                    if (isAnimationEnabled() && item.tempAnimation) {
                        double target = item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1;
                        bottomAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(bottomSplitPane.getDividers().getFirst().positionProperty(), target))),
                                () -> bottomSplitPane.getItems().remove(contentNode));
                        bottomAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(bottomSplitPane.getDividers().getFirst(),
                                item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1);
                        bottomSplitPane.getItems().remove(contentNode);
                    }
                } else {
                    // 保存垂直 SplitPane 中其他分隔条的位置（排除最后一个）
                    double[] savedPositions = new double[Math.max(0, verticalSplitPane.getDividers().size() - 1)];
                    for (int i = 0; i < savedPositions.length; i++) {
                        savedPositions[i] = verticalSplitPane.getDividers().get(i).getPosition();
                    }

                    if (!verticalSplitPane.getDividers().isEmpty()) {
                        int lastDividerIndex = verticalSplitPane.getDividers().size() - 1;
                        bottomDivider = verticalSplitPane.getDividers().get(lastDividerIndex).getPosition();
                        bottomShow = false;

                        if (isAnimationEnabled() && item.tempAnimation) {
                            bottomAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(verticalSplitPane.getDividers().get(lastDividerIndex).positionProperty(), 1))),
                                    () -> {
                                        bottomSplitPane.getItems().remove(contentNode);
                                        verticalSplitPane.getItems().remove(bottomSplitPane);
                                        restoreDividerPositions(verticalSplitPane, savedPositions);
                                    });
                            bottomAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(verticalSplitPane.getDividers().get(lastDividerIndex), 1);
                            bottomSplitPane.getItems().remove(contentNode);
                            verticalSplitPane.getItems().remove(bottomSplitPane);
                            restoreDividerPositions(verticalSplitPane, savedPositions);
                        }
                    } else {
                        bottomSplitPane.getItems().remove(contentNode);
                        verticalSplitPane.getItems().remove(bottomSplitPane);
                    }
                }
            }
            case LEFT -> {
                if (!leftSplitPane.getItems().contains(contentNode)) return;
                boolean hasMultipleItems = leftSplitPane.getItems().size() > 1;

                if (hasMultipleItems) {
                    if (settled) {
                        leftPaneDivider = leftSplitPane.getDividers().getFirst().getPosition();
                        leftPaneShow = false;
                    }

                    if (isAnimationEnabled() && item.tempAnimation) {
                        double target = item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1;
                        leftAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(leftSplitPane.getDividers().getFirst().positionProperty(), target))),
                                () -> leftSplitPane.getItems().remove(contentNode));
                        leftAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(leftSplitPane.getDividers().getFirst(),
                                item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1);
                        leftSplitPane.getItems().remove(contentNode);
                    }
                } else {
                    // 保存水平 SplitPane 中其他分隔条的位置（排除第一个）
                    double[] savedPositions = new double[Math.max(0, horizontalSplitPane.getDividers().size() - 1)];
                    for (int i = 1; i < horizontalSplitPane.getDividers().size(); i++) {
                        savedPositions[i - 1] = horizontalSplitPane.getDividers().get(i).getPosition();
                    }

                    if (!horizontalSplitPane.getDividers().isEmpty()) {
                        if (settled) {
                            leftDivider = horizontalSplitPane.getDividers().getFirst().getPosition();
                            leftShow = false;
                        }

                        if (isAnimationEnabled() && item.tempAnimation) {
                            leftAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(horizontalSplitPane.getDividers().getFirst().positionProperty(), 0))),
                                    () -> {
                                        leftSplitPane.getItems().remove(contentNode);
                                        horizontalSplitPane.getItems().remove(leftSplitPane);
                                        restoreDividerPositions(horizontalSplitPane, savedPositions);
                                    });
                            leftAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(horizontalSplitPane.getDividers().getFirst(), 0);
                            leftSplitPane.getItems().remove(contentNode);
                            horizontalSplitPane.getItems().remove(leftSplitPane);
                            restoreDividerPositions(horizontalSplitPane, savedPositions);
                        }
                    } else {
                        leftSplitPane.getItems().remove(contentNode);
                        horizontalSplitPane.getItems().remove(leftSplitPane);
                    }
                }
            }
            case RIGHT -> {
                if (!rightSplitPane.getItems().contains(contentNode)) return;

                boolean hasMultipleItems = rightSplitPane.getItems().size() > 1;

                if (hasMultipleItems) {
                    if (settled) {
                        rightPaneDivider = rightSplitPane.getDividers().getFirst().getPosition();
                        rightPaneShow = false;
                    }

                    if (isAnimationEnabled() && item.tempAnimation) {
                        double target = item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1;
                        rightAnimation = new SidebarAnimation(
                                new Timeline(new KeyFrame(ANIMATION_DURATION,
                                        new KeyValue(rightSplitPane.getDividers().getFirst().positionProperty(), target))),
                                () -> rightSplitPane.getItems().remove(contentNode));
                        rightAnimation.play();
                    } else {
                        setDividerPositionWithoutAnimation(rightSplitPane.getDividers().getFirst(),
                                item.getInSequence().equals(BDInSequence.FRONT) ? 0 : 1);
                        rightSplitPane.getItems().remove(contentNode);
                    }
                } else {
                    // 保存水平 SplitPane 中其他分隔条的位置（排除最后一个）
                    double[] savedPositions = new double[Math.max(0, horizontalSplitPane.getDividers().size() - 1)];
                    for (int i = 0; i < savedPositions.length; i++) {
                        savedPositions[i] = horizontalSplitPane.getDividers().get(i).getPosition();
                    }

                    if (!horizontalSplitPane.getDividers().isEmpty()) {
                        int lastDividerIndex = horizontalSplitPane.getDividers().size() - 1;
                        rightDivider = horizontalSplitPane.getDividers().get(lastDividerIndex).getPosition();
                        rightShow = false;

                        if (isAnimationEnabled() && item.tempAnimation) {
                            rightAnimation = new SidebarAnimation(
                                    new Timeline(new KeyFrame(ANIMATION_DURATION,
                                            new KeyValue(horizontalSplitPane.getDividers().get(lastDividerIndex).positionProperty(), 1))),
                                    () -> {
                                        rightSplitPane.getItems().remove(contentNode);
                                        horizontalSplitPane.getItems().remove(rightSplitPane);
                                        restoreDividerPositions(horizontalSplitPane, savedPositions);
                                    });
                            rightAnimation.play();
                        } else {
                            setDividerPositionWithoutAnimation(horizontalSplitPane.getDividers().get(lastDividerIndex), 1);
                            rightSplitPane.getItems().remove(contentNode);
                            horizontalSplitPane.getItems().remove(rightSplitPane);
                            restoreDividerPositions(horizontalSplitPane, savedPositions);
                        }
                    } else {
                        rightSplitPane.getItems().remove(contentNode);
                        horizontalSplitPane.getItems().remove(rightSplitPane);
                    }
                }
            }
        }
    }

    /**
     * 把预先保存的分隔条位置写回 SplitPane。
     * 关闭某个侧边栏会移除一个分隔条，这里按“剩余分隔条数量”取前 N 个位置恢复。
     */
    private static void restoreDividerPositions(SplitPane pane, double[] positions) {
        for (int i = 0; i < Math.min(pane.getDividers().size(), positions.length); i++) {
            pane.getDividers().get(i).setPosition(positions[i]);
        }
    }

    void refreshDivider() {
        // 记录用户拖拽后的分隔条位置，供下次展开还原。
        // 每个分支都先校验 flag 与分隔条数量，避免残留状态导致 NoSuchElementException。
        if (leftPaneShow && !leftSplitPane.getDividers().isEmpty())
            leftPaneDivider = leftSplitPane.getDividers().getFirst().getPosition();
        if (rightPaneShow && !rightSplitPane.getDividers().isEmpty())
            rightPaneDivider = rightSplitPane.getDividers().getFirst().getPosition();
        if (bottomPaneShow && !bottomSplitPane.getDividers().isEmpty())
            bottomPaneDivider = bottomSplitPane.getDividers().getFirst().getPosition();
        if (leftShow && !horizontalSplitPane.getDividers().isEmpty())
            leftDivider = horizontalSplitPane.getDividers().getFirst().getPosition();
        if (rightShow && !horizontalSplitPane.getDividers().isEmpty())
            rightDivider = horizontalSplitPane.getDividers().getLast().getPosition();
        if (bottomShow && !verticalSplitPane.getDividers().isEmpty())
            bottomDivider = verticalSplitPane.getDividers().getFirst().getPosition();
    }

    void hideAllItemBack() {
        topSideBar.applyIfNotNone(BDSidebar::hideItemBack);
        rightSideBar.applyIfNotNone(BDSidebar::hideItemBack);
        bottomSideBar.applyIfNotNone(BDSidebar::hideItemBack);
        leftSideBar.applyIfNotNone(BDSidebar::hideItemBack);
        stopSplitBackAnimation();
        hideToolTip();
    }

    void stopSplitBackAnimation() {
        splitBackAnimation.stop();
        KeyFrame o = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.opacityProperty(), 0, Interpolator.LINEAR));
        KeyFrame x = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.layoutXProperty(), horizontalSplitPane.getWidth() / 2, Interpolator.LINEAR));
        KeyFrame y = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.layoutYProperty(), horizontalSplitPane.getHeight() / 2, Interpolator.LINEAR));
        KeyFrame h = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.heightProperty(), 0, Interpolator.LINEAR));
        KeyFrame w = new KeyFrame(ANIMATION_DURATION, new KeyValue(splitBack.widthProperty(), 0, Interpolator.LINEAR));
        splitBackAnimation.getKeyFrames().setAll(o, x, y, h, w);
        splitBackAnimation.play();
        tempDragData = null;
    }

    /** 返回当前通知列表（可直接修改）。 */
    public ObservableList<Notification> getNotifications() {
        return notifications.get();
    }

    /** 通知列表属性。 */
    public SimpleListProperty<Notification> notificationsProperty() {
        return notifications;
    }

    /**
     * 添加一条通知并置顶显示。若通知未设置关闭回调，会自动绑定“关闭即移除”。
     *
     * @param notification 要添加的通知
     */
    public void addNotification(atlantafx.base.controls.Notification notification) {
        Objects.requireNonNull(notification, "notification不能为null");
        if (notification.getOnClose() == null)
            notification.setOnClose(_ -> this.removeNotification(notification));
        this.notifications.addFirst(notification);
    }

    /** 移除指定通知。 */
    public boolean removeNotification(Notification notification) {
        return notifications.remove(notification);
    }

    void hoverToolTipShow(BDSideBarItem item) {
        tooltip.pseudoClassStateChanged(TOOL_TIP_SHOW, true);
        text.setText(item.getName() + (item.getShortcutKey() == null ? "" : " " + item.getShortcutKey()));
        layout();
        applyCss();
        Bounds itemBounds = item.localToScene(item.getLayoutBounds());
        Bounds rootBounds = horizontalRootPane.localToScene(horizontalRootPane.getLayoutBounds());
        double tooltipWidth = tooltip.getWidth();
        double tooltipHeight = tooltip.getHeight();
        double layoutY = itemBounds.getMinY() - rootBounds.getMinY() - (tooltipHeight - itemBounds.getHeight()) / 2;
        double layoutX;
        if (item.getDirection().equals(BDDirection.LEFT))
            layoutX = 10;
        else if (item.getDirection().equals(BDDirection.RIGHT))
            layoutX = rootBounds.getWidth() - tooltipWidth - 10;
        else if (item.getInSequence().equals(BDInSequence.FRONT))
            layoutX = 10;
        else layoutX = rootBounds.getWidth() - tooltipWidth - 10;
        tooltip.setLayoutX(Math.min(layoutX, horizontalSplitPane.getWidth() - tooltipWidth));
        tooltip.setLayoutY(layoutY);
    }

    void dragHove(BDSidebar.BDDragData dragData, double scenex, double sceney) {
        Bounds rootBounds = horizontalRootPane.localToScene(horizontalRootPane.getLayoutBounds());
        sceney -= rootBounds.getMinY();
        scenex -= rootBounds.getMinX();
        if (dragData == null) {
            tooltip.setManaged(true);
            tooltip.setVisible(true);
            text.setText("窗口独立显示");
            tooltip.layout();
            tooltip.applyCss();
            tooltip.setLayoutX(scenex - tooltip.getWidth() / 2);
            tooltip.setLayoutY(sceney + DRAG_ITEM.getHeight() / 2 + 20);
            return;
        }
        String s = "移至";
        if (dragData.getDirection().equals(BDDirection.LEFT))
            s += " 左侧" + (dragData.inSequence.equals(BDInSequence.FRONT) ? " 顶部" : " 底部");
        else if (dragData.getDirection().equals(BDDirection.RIGHT))
            s += " 右侧" + (dragData.inSequence.equals(BDInSequence.FRONT) ? " 顶部" : " 底部");
        else s += (dragData.inSequence.equals(BDInSequence.FRONT) ? " 左侧" : " 右侧") + " 底部";
        tooltip.setVisible(true);
        tooltip.setManaged(true);
        text.setText(s);
        tooltip.layout();
        tooltip.applyCss();
        double layoutx;
        if (dragData.getDirection().equals(BDDirection.LEFT)) {
            layoutx = scenex + DRAG_ITEM.getWidth() / 2 + 10;
        } else if (dragData.getDirection().equals(BDDirection.RIGHT)) {
            layoutx = scenex - DRAG_ITEM.getWidth() / 2 - tooltip.getWidth() - 10;
        } else if (dragData.getInSequence().equals(BDInSequence.FRONT))
            layoutx = scenex + DRAG_ITEM.getWidth() / 2 + 10;
        else layoutx = scenex - DRAG_ITEM.getWidth() / 2 - tooltip.getWidth() - 10;
        tooltip.setLayoutY(Math.min(sceney - tooltip.getHeight() / 2, horizontalSplitPane.getHeight() - tooltip.getHeight()));
        tooltip.setLayoutX(Math.min(layoutx, horizontalSplitPane.getWidth() - tooltip.getWidth()));
    }

    void hideToolTip() {
        tooltip.pseudoClassStateChanged(TOOL_TIP_SHOW, false);
    }

}