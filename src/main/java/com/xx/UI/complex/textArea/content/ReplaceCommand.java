package com.xx.UI.complex.textArea.content;

import com.xx.UI.complex.textArea.content.BDTextAreaContent.Point;
import com.xx.UI.complex.textArea.content.segment.NodeSegment;
import com.xx.UI.complex.textArea.content.segment.Paragraph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 替换命令：把 [start, end) 区间替换为文本或节点，并作为一个整体参与撤销/重做。
 */
public class ReplaceCommand extends ContentCommand {
    private final int start;
    private final int end;
    private final String text;
    private final NodeSegment<?> segment;

    private final List<Paragraph> deletedParagraphs = new ArrayList<>();
    private final Point oldSelectionStart;
    private final Point oldSelectionEnd;
    private int insertedLength;

    public ReplaceCommand(int start, int end, String text, boolean fireEvent, BDTextAreaContent content) {
        super(content.locatePosition(start), content, fireEvent);
        if (start < 0 || end < start || end > content.length()) {
            throw new IndexOutOfBoundsException("Invalid replace range [" + start + ", " + end + "]");
        }
        this.start = start;
        this.end = end;
        this.text = Objects.requireNonNull(text, "Text cannot be null");
        this.segment = null;
        this.oldSelectionStart = content.getStart();
        this.oldSelectionEnd = content.getEnd();
    }

    public ReplaceCommand(int start, int end, NodeSegment<?> segment, boolean fireEvent, BDTextAreaContent content) {
        super(content.locatePosition(start), content, fireEvent);
        if (start < 0 || end < start || end > content.length()) {
            throw new IndexOutOfBoundsException("Invalid replace range [" + start + ", " + end + "]");
        }
        this.start = start;
        this.end = end;
        this.text = null;
        this.segment = Objects.requireNonNull(segment, "Segment cannot be null");
        this.oldSelectionStart = content.getStart();
        this.oldSelectionEnd = content.getEnd();
    }

    @Override
    public void execute() {
        List<Paragraph> deleted = text != null
                ? content.replaceAction(start, end, text, fireEvent)
                : content.replaceAction(start, end, segment, fireEvent);
        deletedParagraphs.clear();
        deletedParagraphs.addAll(deleted);
        insertedLength = text != null ? text.length() : segment.getLength();
        endCaret = content.getCaretPosition();
    }

    @Override
    public void unexecute() {
        // 先移除替换进来的内容，再把旧内容插回，最后恢复光标/选区
        if (insertedLength > 0) {
            content.deleteAction(start, start + insertedLength, fireEvent);
        }
        content.insertParagraphs(start, deletedParagraphs, fireEvent);
        content.setCaretPosition(startCaret);
        if (oldSelectionStart != null && oldSelectionEnd != null) {
            try {
                content.setSelectRange(oldSelectionStart, oldSelectionEnd);
            } catch (IndexOutOfBoundsException ignored) {
                // 文档在撤销期间被外部修改时忽略选区恢复
            }
        }
    }

    @Override
    public boolean merge(Command command) {
        // 替换操作语义差异较大，不做合并，避免撤销粒度错乱
        return false;
    }

    @Override
    Point getEndPoint() {
        int paragraph = startCaret.paragraph();
        int offset = startCaret.offset();
        if (segment != null) {
            return new Point(paragraph, offset + segment.getLength());
        }
        int newlines = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') newlines++;
        }
        if (newlines == 0) {
            return new Point(paragraph, offset + text.length());
        }
        int lastNewline = text.lastIndexOf('\n');
        return new Point(paragraph + newlines, text.length() - lastNewline - 1);
    }
}
