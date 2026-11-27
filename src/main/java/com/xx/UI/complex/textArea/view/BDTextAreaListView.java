package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.util.BDMapping;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.*;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListView;
import javafx.util.Duration;

import java.lang.ref.WeakReference;

public class BDTextAreaListView extends ListView<Object> {
    protected final BDMapping mapping = new BDMapping();
    final BDTextAreaContent content;
    final BDTextArea textArea;
    final SimpleBooleanProperty caretBlink = new SimpleBooleanProperty();
    final SimpleBooleanProperty caretVisible = new SimpleBooleanProperty(true);
    final DoubleProperty verticalScroll = new SimpleDoubleProperty(0);
    final DoubleProperty horizontalScroll = new SimpleDoubleProperty(0);
    final DoubleProperty horizontalScrollMax = new SimpleDoubleProperty(0);
    /** 所有可见行中估算出的最大内容宽度，用于水平滚动范围。 */
    private final SimpleDoubleProperty maxContentWidth = new SimpleDoubleProperty(0);
    BDTextAreaContent.Point selectStart = null;

    public BDTextAreaListView(BDTextArea textArea, BDTextAreaContent content) {
        this.content = content;
        this.textArea = textArea;
        setCellFactory(_ -> new BDTextCell(this));
    }

    /**
     * 根据文档最长行重新估算内容宽度，供水平滚动条计算滚动范围。
     * 只在初始加载/行数变化时调用，避免单行输入时做 O(n) 扫描。
     */
    void recalculateContentWidth() {
        int lineCount = content.linesNum();
        double maxLength = 1;
        for (int paragraph = 0; paragraph < lineCount; paragraph++) {
            maxLength = Math.max(maxLength, content.getParagraph(paragraph).getLength());
        }
        double gutter = textArea.isLineNumberVisible() ? textArea.getGutterWidth() : 0;
        double estimated = gutter + textArea.getTextFlowPadding().getLeft()
                + textArea.getTextFlowPadding().getRight() + maxLength * 8.4 + 16;
        // 先按最长行重置估算值，可见 cell 布局后再用真实宽度向上修正
        maxContentWidth.set(estimated);
    }

    /** 记录某个 cell 的内容宽度，取最大值用于水平滚动范围。 */
    void updateContentWidth(double width) {
        if (width > maxContentWidth.get()) {
            maxContentWidth.set(width);
        }
    }

    SimpleDoubleProperty maxContentWidthProperty() {
        return maxContentWidth;
    }

    double getMaxContentWidth() {
        return maxContentWidth.get();
    }

    public double getHorizontalScroll() {
        return horizontalScroll.get();
    }

    public ReadOnlyDoubleProperty horizontalScrollProperty() {
        return horizontalScroll;
    }

    public double getVerticalScroll() {
        return verticalScroll.get();
    }

    public ReadOnlyDoubleProperty verticalScrollProperty() {
        return verticalScroll;
    }

    public IndexedCell<?> getFirstVisibleCell() {
        return getSkin() == null ? null : ((BDTextAreaListViewSKin) getSkin()).firstVisibleCell();
    }

    public IndexedCell<?> getLastVisibleCell() {
        return getSkin() == null ? null : ((BDTextAreaListViewSKin) getSkin()).lastVisibleCell();
    }


    @Override
    protected BDTextAreaListViewSKin createDefaultSkin() {
        return new BDTextAreaListViewSKin(this);
    }

    static final class CaretBlinking {
        private final Timeline caretTimeline;
        private final WeakReference<BooleanProperty> blinkPropertyRef;

        public CaretBlinking(BooleanProperty var1, BDMapping mapping) {
            this.blinkPropertyRef = new WeakReference<>(var1);
            this.caretTimeline = new Timeline();
            this.caretTimeline.setCycleCount(-1);
            this.caretTimeline.getKeyFrames().addAll(
                    new KeyFrame(Duration.ZERO, (_) -> this.setBlink(true)),
                    new KeyFrame(Duration.seconds(0.5F), (_) -> this.setBlink(false)),
                    new KeyFrame(Duration.seconds(1.0F)));
            mapping.addDisposeEvent(this::dispose);
            start();
        }

        public void start() {
            this.caretTimeline.play();
        }

        public void playFromStart() {
            this.caretTimeline.playFromStart();
        }

        public void stop() {
            this.caretTimeline.stop();
        }

        public void dispose() {
            stop();
            caretTimeline.getKeyFrames().clear();
        }

        private void setBlink(boolean var1) {
            BooleanProperty var2 = this.blinkPropertyRef.get();
            if (var2 == null) {
                this.caretTimeline.stop();
            } else {
                var2.set(var1);
            }
        }
    }
}
