package com.xx.UI.complex.textArea.view.dataFormat.analyse;

import com.xx.UI.complex.textArea.content.listener.ContentChangeEvent;
import com.xx.UI.complex.textArea.content.listener.ContentChangeListener;
import com.xx.UI.complex.textArea.content.segment.Paragraph;
import com.xx.UI.complex.textArea.view.BDTextArea;
import com.xx.UI.util.BDScheduler;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;

import java.util.List;
import java.util.Objects;

public abstract class BDTextInitFactory<T extends Enum<?> & Analyse.BDTextEnum<T>> {
    private static final PseudoClass DATABLOCK_ENTRY_PSEUDO_CLASS =
            PseudoClass.getPseudoClass("caret");
    // 默认工厂使用泛型适配器
    protected final BDAnalyse<T> analyse;
    protected final BDTextArea textArea;
    private final Runnable disableRunnable;
    private final BDScheduler scheduler;
    protected ContentChangeListener changeListener;
    private boolean disposed;

    public BDTextInitFactory(BDTextArea textArea, BDAnalyse<T> analyse) {
        this.textArea = textArea;
        this.analyse = analyse;
        textArea
                .getMapping()
                .addBDScheduler(scheduler = new BDScheduler(() ->
                        analyse.setTextAsync(textArea.toString(), textArea::invalidateStyles), 250));
        changeListener = e -> {
            analyse.setProcessing(true);
            if (e.getChangeType().equals(ContentChangeEvent.ChangeType.RESET)) {
                // 整篇替换：旧 token/block 缓存全部失效，异步重新分析全文
                analyse.setTextAsync(textArea.toString(), textArea::invalidateStyles);
                textArea.invalidateStyles();
                return;
            }
            if (e.getChangeType().equals(ContentChangeEvent.ChangeType.INSERT))
                analyse.append(e.getStartParaIndex(), e.getStartOffset(), e.getChangedParagraphs());
            else if (e.getChangeType().equals(ContentChangeEvent.ChangeType.DELETE))
                analyse.delete(e.getStartParaIndex(), e.getStartOffset(), e.getEndParaIndex(), e.getEndOffset(), e.getChangedParagraphs());
            else {
                // REPLACE 事件在纯插入（start == end）时 changedParagraphs 为空，不能传给 delete
                List<Paragraph> changedParagraphs = e.getChangedParagraphs();
                if (changedParagraphs != null && !changedParagraphs.isEmpty()) {
                    analyse.delete(e.getStartParaIndex(), e.getStartOffset(),
                            e.getEndParaIndex(), e.getEndOffset(), changedParagraphs);
                }
                if (e.getChangedSegment() != null) {
                    Paragraph paragraph = new Paragraph();
                    paragraph.appendString(e.getChangedSegment().getInfo());
                    analyse.append(e.getStartParaIndex(), e.getStartOffset(), List.of(paragraph));
                }
            }
            textArea.refresh();
            scheduler.run();
        };
        textArea.addContentChangeListener(changeListener);
        // 使用 shutdownNow，避免在 FX 线程上 awaitTermination 阻塞界面
        disableRunnable = analyse::shutdownNow;
        textArea.getMapping().addDisposeEvent(disableRunnable);
    }

    /**
     * 根据传入的段落索引和段落内容，返回该段落的返回该段落的block列表。
     */
    public final List<DataBlock<T, ?>> splitDataBlocks(int paragraphIndex, Paragraph paragraph) {
        // getDataBlock 在 token 缓存为空时会退化为 UNDEFINED 块，
        // 没有必要在渲染热路径上再走一遍默认实现。
        return analyse.getDataBlock(paragraphIndex, paragraph);
    }

    /**
     * 务必不要修改Text的内容，否则会导致显示异常。
     * 原因：会进行内容一致性检测以保证文本内容与显示一致。
     */
    public abstract void renderingText(Text text, Region textPane, DataBlock<T, ?> dataBlock);

    public abstract void renderingNode(Node node, Region nodePane, DataBlock<T, ?> dataBlock);

    /**
     * 用以渲染DataBlockEntry 的文本部分，同样务必不要修改Text的内容，否则会导致显示异常。
     */
    public void renderingDataBlockEntryText(BDAnalyse.DataBlockEntry<T> entry, Text left, Region leftPane, Text right, Region rightPane) {
        if (!Objects.equals(left, right)) caretDataBlockEntryText(left, leftPane);
        caretDataBlockEntryText(right, rightPane);
    }

    public void caretDataBlockEntryText(Text text, Region pane) {
        if (text != null)
            text.pseudoClassStateChanged(DATABLOCK_ENTRY_PSEUDO_CLASS, true);
        if (pane != null)
            pane.pseudoClassStateChanged(DATABLOCK_ENTRY_PSEUDO_CLASS, true);
    }

    public void removeCaretDataBlockEntryText(Text text, Region pane) {
        if (text != null)
            text.pseudoClassStateChanged(DATABLOCK_ENTRY_PSEUDO_CLASS, false);

        if (pane != null)
            pane.pseudoClassStateChanged(DATABLOCK_ENTRY_PSEUDO_CLASS, false);

    }

    public void renderingDataBlockEntryNode(BDAnalyse.DataBlockEntry<T> entry, Node left, Node right) {

    }

    public void dispose() {
        if (disposed) return;
        disposed = true;
        scheduler.dispose();
        if (textArea != null) {
            textArea.removeContentChangeListener(changeListener);
            textArea.getMapping().removeBDScheduler(scheduler);
            textArea.getMapping().removeDisposeEvent(disableRunnable);
        }
        // 关键：切换工厂/销毁编辑器时显式关闭分析线程，不能只依赖 mapping 的 dispose 事件
        analyse.shutdownNow();
    }

    public BDAnalyse<T> getAnalyse() {
        return analyse;
    }
}