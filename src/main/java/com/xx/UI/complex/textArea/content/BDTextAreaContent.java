package com.xx.UI.complex.textArea.content;

import com.xx.UI.complex.textArea.content.listener.*;
import com.xx.UI.complex.textArea.content.segment.NodeSegment;
import com.xx.UI.complex.textArea.content.segment.Paragraph;
import com.xx.UI.complex.textArea.content.segment.Segment;
import com.xx.UI.complex.textArea.content.segment.TextSegment;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BDTextAreaContent implements Serializable, Content {
    private static final Logger LOGGER = Logger.getLogger(BDTextAreaContent.class.getName());

    /** 连续编辑合并为一次历史记录的默认时间窗口（毫秒）。 */
    public static final long DEFAULT_CHANGED_INTERVAL_MILLIS = 2000L;

    /**
     * @deprecated 命名不规范，请使用 {@link #DEFAULT_CHANGED_INTERVAL_MILLIS}；
     * 保留可变字段以兼容旧代码自定义窗口。
     */
    @Deprecated(since = "1.0", forRemoval = false)
    public static Long CHANGED__INTERVALS_TIME = DEFAULT_CHANGED_INTERVAL_MILLIS;
    private final transient List<Paragraph> paragraphs = new ArrayList<>();
    private final transient HistoryMemos historyMemos = new HistoryMemos(); // 历史记录
    private final StringBuilder fullContent = new StringBuilder(); // 缓存整个文本内容
    private final transient List<ContentChangeListener> listeners = new CopyOnWriteArrayList<>(); // 新增监听器列表
    private final transient List<Runnable> changeRunnable = new CopyOnWriteArrayList<>();// 如果发生变更就调用。
    private final transient List<CaretChangeListener> caretChangeListeners = new CopyOnWriteArrayList<>(); // 新增光标监听器列表
    private final transient List<SelectRangeChangeListener> selectRangeChangeListeners = new CopyOnWriteArrayList<>(); // 新增光标监听器列表
    private Point caretPosition = new Point(0, 0); // 光标位置
    //    选中区域
    private Point start = null; // 开始位置
    private Point end = null; // 结束位置
    /**
     * 每个段落首字符的全局偏移（长度 paragraphs.size() + 1，最后一项等于全文长度）。
     * 通过惰性重建 + 二分查找，避免每次编辑都线性扫描全部段落。
     */
    private transient int[] paragraphStarts;
    private transient boolean paragraphStartsDirty = true;
    private transient String cachedText;


    public BDTextAreaContent() {
        ensureAtLeastOneParagraph();
    }

    public static String formatParagraphs(List<Paragraph> paragraphs) {
        StringBuilder fullContent = new StringBuilder();
        int size = paragraphs.size();
        for (int i = 0; i < size; i++) {
            fullContent.append(paragraphs.get(i).toString());
            if (i < size - 1) {
                fullContent.append('\n'); // 段落间添加换行符
            }
        }
        return fullContent.toString();
    }

    @Override
    public String get(int start, int end) {
        if (start < 0 || end > length() || start > end) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid Range [%d, %d] in content of length %d", start, end, length())
            );
        }
        if (start == end) return "";
        // 直接使用 StringBuilder.substring，避免先把整篇文档 toString()
        return fullContent.substring(start, end);
    }

    /**
     * 返回当前选区文本。相比逐段拼接，这里直接把选区换算成全局偏移后做一次 substring，
     * 复杂度 O(选区长度)，不会复制整篇文档。
     */
    public String getSelectedText() {
        if (start == null || end == null) return "";
        int startIndex = getGlobalPosition(start);
        int endIndex = getGlobalPosition(end);
        if (startIndex > endIndex) {
            int temp = startIndex;
            startIndex = endIndex;
            endIndex = temp;
        }
        if (startIndex == endIndex) return "";
        return fullContent.substring(startIndex, endIndex);
    }

    /**
     * 返回整篇文档的纯文本。
     */
    public String getText() {
        return toString();
    }

    /**
     * 文档当前包含的段落列表（只读视图）。
     */
    public List<Paragraph> getParagraphs() {
        return Collections.unmodifiableList(paragraphs);
    }

    @Override
    public void insert(int index, String text, boolean fireEvent) {
        if (index < 0 || index > length()) {
            throw new IndexOutOfBoundsException(
                    String.format("Insert position %d out of bounds [0, %d]", index, length())
            );
        }

        if (text == null) throw new IllegalArgumentException("Text cannot be null");
        if (text.isEmpty()) return;

        text = Content.filterInput(text, false, false);
        if (text.isEmpty()) return;
        historyMemos.execute(new InsertCommand(index, text, fireEvent, this));
        clearSelectRange();
    }

    public void insert(Point caretPoint, String text, boolean fireEvent) {
        // 验证输入点有效性
        if (caretPoint == null) {
            throw new IllegalArgumentException("Caret point cannot be null");
        }
        if (caretPoint.paragraph < 0 || caretPoint.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid paragraph index %d in caret point", caretPoint.paragraph)
            );
        }
        Paragraph targetPara = paragraphs.get(caretPoint.paragraph);
        if (caretPoint.offset < 0 || caretPoint.offset > targetPara.getLength()) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid offset %d in paragraph %d", caretPoint.offset, caretPoint.paragraph)
            );
        }

        // 计算全局插入位置
        int globalIndex = 0;
        for (int i = 0; i < caretPoint.paragraph; i++) {
            globalIndex += paragraphs.get(i).getLength() + 1; // +1 for newline
        }
        globalIndex += caretPoint.offset;

        // 调用现有的insert方法
        insert(globalIndex, text, fireEvent);
    }

    void insertAction(int index, String text, boolean fireEvent) {
        // 记录事件参数
        int startParaIndex;
        int endParaIndex;
        int startOffset;
        int endOffset;


        ensureAtLeastOneParagraph();
        List<String> lines = splitTextIntoLines(text);
        if (lines.isEmpty()) return;

        Point location = locatePosition(index);
        int paraIndex = location.paragraph;
        int offset = location.offset;
        Paragraph targetPara = paragraphs.get(paraIndex);

        if (lines.size() == 1) {
            targetPara.insertString(offset, lines.getFirst());
            // 设置事件参数（单行）
            startParaIndex = paraIndex;
            endParaIndex = paraIndex;
            startOffset = offset;
            endOffset = offset + lines.getFirst().length();
        } else {
            Paragraph endParagraph = targetPara.getParagraph(offset, targetPara.getLength());
            targetPara.replaceString(offset, targetPara.getLength(), lines.getFirst());

            List<Paragraph> newParagraphs = new ArrayList<>();
            for (int i = 1; i < lines.size() - 1; i++) {
                Paragraph p = createParagraphWithText(lines.get(i));
                newParagraphs.add(p);
            }

            Paragraph lastPara = createParagraphWithText(lines.getLast());
            lastPara.insertParagraph(lastPara.getLength(), endParagraph);
            newParagraphs.add(lastPara);

            paragraphs.addAll(paraIndex + 1, newParagraphs);

            // 设置事件参数（多行）
            startParaIndex = paraIndex;
            endParaIndex = paraIndex + lines.size() - 1;
            startOffset = offset;
            endOffset = lines.getLast().length();
        }
        fullContent.insert(index, text);
        invalidateIndex();
        setCaretPosition(new Point(endParaIndex, endOffset));
        clearSelectRange();
        if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (fireEvent && !listeners.isEmpty()) {
            List<Paragraph> tempParagraphs = new ArrayList<>();
            lines.forEach(line -> tempParagraphs.add(createParagraphWithText(line)));
            fireContentChangeEvent(ContentChangeEvent.ChangeType.INSERT,
                    startParaIndex, endParaIndex,
                    tempParagraphs, startOffset, endOffset);
        }
    }

    @Override
    public <T> void insert(int index, NodeSegment<T> segment, boolean fireEvent) {
        historyMemos.execute(new InsertCommand(index, segment, fireEvent, this));
    }

    public <T> void insert(Point caretPoint, NodeSegment<T> segment, boolean fireEvent) {
        // 验证输入点有效性
        if (caretPoint == null) {
            throw new IllegalArgumentException("Caret point cannot be null");
        }
        if (caretPoint.paragraph < 0 || caretPoint.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid paragraph index %d in caret point", caretPoint.paragraph)
            );
        }
        Paragraph targetPara = paragraphs.get(caretPoint.paragraph);
        if (caretPoint.offset < 0 || caretPoint.offset > targetPara.getLength()) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid offset %d in paragraph %d", caretPoint.offset, caretPoint.paragraph)
            );
        }

        // 计算全局插入位置
        int globalIndex = getGlobalPosition(caretPoint);

        // 调用现有的insert方法
        insert(globalIndex, segment, fireEvent);
    }

    <T> void insertAction(int index, NodeSegment<T> segment, boolean fireEvent) {
        Objects.requireNonNull(segment, "Segment cannot be null");
        if (index < 0 || index > length()) throw new IndexOutOfBoundsException("Index out of bounds");

        Point position = locatePosition(index);
        Paragraph targetParagraph = paragraphs.get(position.paragraph);
        targetParagraph.insertSegment(position.offset, segment);

        int endOffset = position.offset + segment.getLength();
        fullContent.insert(index, segment.getInfo());
        invalidateIndex();
        setCaretPosition(new Point(position.paragraph, endOffset));
        clearSelectRange();
        if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (fireEvent && !listeners.isEmpty()) {
            fireContentChangeEvent(ContentChangeEvent.ChangeType.INSERT,
                    position.paragraph, position.paragraph,
                    List.of(createParagraphWithText(segment.getInfo())),
                    position.offset, endOffset);
        }
    }

    @Override
    public void delete(int start, int end, boolean notify) {
        if (start < 0 || end > length() || start > end) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid delete Range [%d, %d] in content of length %d", start, end, length())
            );
        }
        if (start == end) return;
        historyMemos.execute(new DeleteCommand(start, end, getCaretPosition(), notify, this));
    }

    public void deleteSelect(boolean notify) {
        if (start != null && end != null)
            delete(start, end, notify);
    }

    public void delete(Point startPoint, Point endPoint, boolean notify) {
        // 验证输入点有效性
        if (startPoint == null || endPoint == null) {
            throw new IllegalArgumentException("Start and end points cannot be null");
        }
        if (startPoint.paragraph < 0 || startPoint.paragraph >= paragraphs.size() ||
                endPoint.paragraph < 0 || endPoint.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException("Invalid paragraph index in points");
        }

        // 计算全局位置
        int startIndex = getGlobalPosition(startPoint);
        int endIndex = getGlobalPosition(endPoint);

        // 确保开始位置小于结束位置
        if (startIndex > endIndex) {
            int temp = startIndex;
            startIndex = endIndex;
            endIndex = temp;
        }

        // 调用现有的delete方法
        delete(startIndex, endIndex, notify);
        clearSelectRange();
    }

    List<Paragraph> deleteAction(int start, int end, boolean notify) {
        if (start == end) return List.of();
        Point startLoc = locatePosition(start);
        int startParaIndex = startLoc.paragraph;
        int startOffset = startLoc.offset;

        Point endLoc = locatePosition(end);
        int endParaIndex = endLoc.paragraph;
        int endOffset = endLoc.offset;
        List<Paragraph> deleteParagraphs = getParagraphs(startParaIndex, endParaIndex, startOffset, endOffset);

        if (startParaIndex == endParaIndex) {
            Paragraph para = paragraphs.get(startParaIndex);
            para.remove(startOffset, endOffset);
        } else {
            /*删除开头与结尾*/
            Paragraph startPara = paragraphs.get(startParaIndex);
            startPara.remove(startOffset, startPara.getLength());

            Paragraph endPara = paragraphs.get(endParaIndex);
            endPara.remove(0, endOffset);
            /*删除中间段落*/
            if (endParaIndex > startParaIndex + 1) {
                paragraphs.subList(startParaIndex + 1, endParaIndex).clear();
            }
            /*合并结尾内容*/
            if (startParaIndex < paragraphs.size() - 1) {
                Paragraph nextPara = paragraphs.get(startParaIndex + 1);
                startPara.insertParagraph(startPara.getLength(), nextPara);
                paragraphs.remove(startParaIndex + 1);
            }
        }
        ensureAtLeastOneParagraph();
        fullContent.delete(start, end);
        invalidateIndex();
        setCaretPosition(new Point(startParaIndex, startOffset));
        clearSelectRange();
        if (notify && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (notify && !listeners.isEmpty()) {
            fireContentChangeEvent(ContentChangeEvent.ChangeType.DELETE,
                    startParaIndex, endParaIndex,
                    deleteParagraphs, startOffset, endOffset);
        }
        return deleteParagraphs;
    }

    @Override
    public <T> void replace(int start, int end, NodeSegment<T> segment, boolean fireEvent) {
        Objects.requireNonNull(segment, "Segment cannot be null");
        if (start < 0 || end > length() || start > end) throw new IndexOutOfBoundsException("Invalid Range");
        historyMemos.execute(new ReplaceCommand(start, end, segment, fireEvent, this));
    }

    public <T> void replace(Point startPoint, Point endPoint, NodeSegment<T> segment, boolean fireEvent) {
        // 验证输入点有效性
        if (startPoint == null || endPoint == null) {
            throw new IllegalArgumentException("Start and end points cannot be null");
        }
        if (startPoint.paragraph < 0 || startPoint.paragraph >= paragraphs.size() ||
                endPoint.paragraph < 0 || endPoint.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException("Invalid paragraph index in points");
        }

        // 计算全局位置
        int startIndex = getGlobalPosition(startPoint);
        int endIndex = getGlobalPosition(endPoint);

        // 确保开始位置小于结束位置
        if (startIndex > endIndex) {
            int temp = startIndex;
            startIndex = endIndex;
            endIndex = temp;
        }

        // 调用现有的replace方法
        replace(startIndex, endIndex, segment, fireEvent);
    }

    /**
     * 执行节点替换的原子操作。不记录历史，由 {@link ReplaceCommand} 调用。
     *
     * @return 被替换掉的旧段落副本（用于撤销）
     */
    <T> List<Paragraph> replaceAction(int start, int end, NodeSegment<T> segment, boolean fireEvent) {
        Objects.requireNonNull(segment, "Segment cannot be null");
        if (start < 0 || end > length() || start > end) throw new IndexOutOfBoundsException("Invalid Range");
        Point startLoc = locatePosition(start);
        // 先删除再插入，整个过程只触发一次 REPLACE 事件
        List<Paragraph> deleted = deleteAction(start, end, false);
        insertAction(start, segment, false);
        clearSelectRange();
        Point newEnd = getCaretPosition();
        if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (fireEvent && !listeners.isEmpty()) {
            fireContentChangeEvent(ContentChangeEvent.ChangeType.REPLACE,
                    startLoc.paragraph, newEnd.paragraph,
                    segment, deleted,
                    startLoc.offset, newEnd.offset);
        }
        return deleted;
    }

    @Override
    public void replace(int start, int end, String text, boolean fireEvent) {
        Objects.requireNonNull(text, "Text cannot be null");
        if (start < 0 || end > length() || start > end) throw new IndexOutOfBoundsException("Invalid Range");
        text = Content.filterInput(text, false, false);
        if (text.isEmpty()) {
            // 纯删除也走历史记录，避免 replace(..., "") 静默失效
            delete(start, end, fireEvent);
            return;
        }
        historyMemos.execute(new ReplaceCommand(start, end, text, fireEvent, this));
    }

    public void replace(Point start, Point end, String text, boolean fireEvent) {
        Objects.requireNonNull(text, "Text cannot be null");
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end points cannot be null");
        }
        if (start.paragraph < 0 || start.paragraph >= paragraphs.size() ||
                end.paragraph < 0 || end.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException("Invalid paragraph index in points");
        }

        // 计算全局位置
        int startIndex = getGlobalPosition(start);
        int endIndex = getGlobalPosition(end);

        // 确保开始位置小于结束位置
        if (startIndex > endIndex) {
            int temp = startIndex;
            startIndex = endIndex;
            endIndex = temp;
        }

        // 调用现有的replace方法
        replace(startIndex, endIndex, text, fireEvent);
    }

    /**
     * 执行文本替换的原子操作。不记录历史，由 {@link ReplaceCommand} 调用。
     *
     * @return 被替换掉的旧段落副本（用于撤销）
     */
    List<Paragraph> replaceAction(int start, int end, String text, boolean fireEvent) {
        Objects.requireNonNull(text, "Text cannot be null");
        if (start < 0 || end > length() || start > end) throw new IndexOutOfBoundsException("Invalid Range");
        Point startLoc = locatePosition(start);
        List<Paragraph> deleted = deleteAction(start, end, false);
        if (text.isEmpty()) {
            if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
            if (fireEvent && !listeners.isEmpty()) {
                Point endLoc = locatePosition(Math.min(end, length()));
                fireContentChangeEvent(ContentChangeEvent.ChangeType.DELETE,
                        startLoc.paragraph, endLoc.paragraph,
                        deleted, startLoc.offset, endLoc.offset);
            }
            return deleted;
        }
        insertAction(start, text, false);
        clearSelectRange();
        Point newEnd = getCaretPosition();
        if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (fireEvent && !listeners.isEmpty()) {
            fireContentChangeEvent(ContentChangeEvent.ChangeType.REPLACE,
                    startLoc.paragraph, newEnd.paragraph,
                    new TextSegment(text), deleted,
                    startLoc.offset, newEnd.offset);
        }
        return deleted;
    }

    void insertParagraphs(int index, List<Paragraph> paragraphs, boolean fireEvent) {
        if (index < 0 || index > length()) throw new IndexOutOfBoundsException("Invalid index index");
        if (paragraphs.isEmpty()) return;
        Point point = locatePosition(index);
        int lastOffset = paragraphs.getLast().getLength();
        if (paragraphs.size() == 1) {
            this.paragraphs.get(point.paragraph).insertParagraph(point.offset, paragraphs.getFirst());
            lastOffset = point.offset + paragraphs.getFirst().getLength();
        } else if (paragraphs.size() == 2) {
            Paragraph p1 = this.paragraphs.get(point.paragraph);
            Paragraph temp = p1.getParagraph(point.offset, p1.getLength());
            p1.remove(point.offset, p1.getLength());
            p1.insertParagraph(point.offset, paragraphs.getFirst());
            temp.insertParagraph(0, paragraphs.getLast());
            this.paragraphs.add(point.paragraph + 1, temp);
        } else {
            Paragraph p1 = this.paragraphs.get(point.paragraph);
            Paragraph temp = p1.getParagraph(point.offset, p1.getLength());
            p1.remove(point.offset, p1.getLength());
            p1.insertParagraph(point.offset, paragraphs.getFirst());
            temp.insertParagraph(0, paragraphs.getLast());
            // 中间段落必须克隆，避免历史记录中的段落对象与文档共享后被后续编辑修改
            List<Paragraph> middle = new ArrayList<>(paragraphs.size() - 2);
            for (int i = 1; i < paragraphs.size() - 1; i++) {
                middle.add(paragraphs.get(i).clone());
            }
            this.paragraphs.addAll(point.paragraph + 1, middle);
            this.paragraphs.add(point.paragraph + paragraphs.size() - 1, temp);
        }
        fullContent.insert(index, formatParagraphs(paragraphs));
        invalidateIndex();
        setCaretPosition(new Point(point.paragraph + paragraphs.size() - 1, lastOffset));
        clearSelectRange();
        if (fireEvent && !changeRunnable.isEmpty()) fireChangeRunnable();
        if (fireEvent && !listeners.isEmpty())
            fireContentChangeEvent(ContentChangeEvent.ChangeType.INSERT,
                    point.paragraph, point.paragraph + paragraphs.size() - 1, paragraphs, point.offset, lastOffset);
    }

    public void undo() {
        historyMemos.undo();
    }

    public void redo() {
        historyMemos.redo();
    }

    /**
     * 用新文本整体替换文档内容，并清空撤销历史。
     * <p>该操作会触发一次 {@link ContentChangeEvent.ChangeType#RESET} 事件，
     * 分析器应丢弃旧缓存并重新分析。</p>
     */
    public void setText(String text) {
        Objects.requireNonNull(text, "Text cannot be null");
        text = Content.filterInput(text, false, false);
        paragraphs.clear();
        paragraphs.add(new Paragraph());
        fullContent.setLength(0);
        invalidateIndex();
        historyMemos.clear();
        Point oldCaret = caretPosition;
        Point oldStart = start;
        Point oldEnd = end;
        caretPosition = new Point(0, 0);
        start = null;
        end = null;
        if (!Objects.equals(oldCaret, caretPosition)) fireCaretChangeEvent(oldCaret, caretPosition);
        if (oldStart != null || oldEnd != null) fireSelectRangeChangeEvent(oldStart, oldEnd, null, null);
        if (!text.isEmpty()) {
            insertAction(0, text, false);
        }
        // 整体替换后光标回到文档开头（与大多数编辑器 setText 语义一致）
        setCaretPosition(new Point(0, 0));
        if (!changeRunnable.isEmpty()) fireChangeRunnable();
        if (!listeners.isEmpty()) {
            fireContentChangeEvent(ContentChangeEvent.ChangeType.RESET,
                    0, Math.max(0, paragraphs.size() - 1), List.of(), 0, length());
        }
    }

    public void clear() {
        setText("");
    }

    public boolean canUndo() {
        return historyMemos.canUndo();
    }

    public boolean canRedo() {
        return historyMemos.canRedo();
    }

    /**
     * 清空撤销/重做历史，但不修改文档内容。
     */
    public void clearHistory() {
        historyMemos.clear();
    }

    public int linesNum() {
        return paragraphs.size();
    }

    public Paragraph getParagraph(int index) {
        return paragraphs.get(index);
    }

    @Override
    public int length() {
        return fullContent.length();
    }

    // 新增辅助方法：确保至少有一个段落
    private void ensureAtLeastOneParagraph() {
        if (paragraphs.isEmpty()) {
            paragraphs.add(new Paragraph());
        }
    }

// ================== 辅助方法 ==================

    // 新增辅助方法：创建包含文本的段落
    private Paragraph createParagraphWithText(String text) {
        Paragraph p = new Paragraph();
        if (!text.isEmpty()) {
            p.appendString(text);
        }
        return p;
    }

    /**
     * 将文本分割为段落列表
     */
    private List<String> splitTextIntoLines(String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        text = Content.filterInput(text, false, false);

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                lines.add(sb.toString());
                sb = new StringBuilder();
            } else {
                sb.append(c);
            }
        }

        // 添加最后一行（即使为空）
        lines.add(sb.toString());

        return lines;
    }

    /*
      定位文本位置对应的段落和偏移量

      @return [段落索引, 段落内偏移]
     */

    /**
     * 定位文本位置对应的段落和偏移量
     *
     * @return [段落索引, 段落内偏移]
     */
    public Point locatePosition(int pos) {
        final int length = length();
        if (pos < 0 || pos > length) {
            throw new IndexOutOfBoundsException("Position " + pos + " is out of bounds");
        }
        ensureParagraphStarts();
        if (pos == length) {
            Paragraph last = paragraphs.getLast();
            return new Point(paragraphs.size() - 1, last.getLength());
        }

        // paragraphStarts 的第 i 项是段落 i 的起点，第 n 项是全文长度
        int index = Arrays.binarySearch(paragraphStarts, 0, paragraphs.size() + 1, pos);
        if (index >= 0) {
            return new Point(index, 0);
        }
        int insertion = -index - 1;
        int paragraphIndex = insertion - 1;
        return new Point(paragraphIndex, pos - paragraphStarts[paragraphIndex]);
    }

    /**
     * 惰性重建段落起点索引。任何会改变段落长度或数量的操作都必须调用 {@link #invalidateIndex()}。
     */
    private void ensureParagraphStarts() {
        if (!paragraphStartsDirty && paragraphStarts != null && paragraphStarts.length == paragraphs.size() + 1) {
            return;
        }
        final int size = paragraphs.size();
        paragraphStarts = new int[size + 1];
        int pos = 0;
        for (int i = 0; i < size; i++) {
            paragraphStarts[i] = pos;
            pos += paragraphs.get(i).getLength();
            if (i < size - 1) pos++; // 段落间换行符
        }
        paragraphStarts[size] = pos;
        paragraphStartsDirty = false;
    }

    private void invalidateIndex() {
        paragraphStartsDirty = true;
        cachedText = null;
    }

    private List<Paragraph> getParagraphs(int startParagraph, int endParagraph, int startOff, int endOff) {
        List<Paragraph> result = new ArrayList<>();
        if (startParagraph == endParagraph) result.add(paragraphs.get(startParagraph).getParagraph(startOff, endOff));
        else {
            Paragraph start = paragraphs.get(startParagraph);
            result.add(start.getParagraph(startOff, start.getLength()));
            for (int i = startParagraph + 1; i < endParagraph; i++)
                result.add(paragraphs.get(i).clone());
            Paragraph end = paragraphs.get(endParagraph);
            result.add(end.getParagraph(0, endOff));

        }
        return result;
    }

    @Override
    public String toString() {
        // 大文档下 toString 会被分析器、搜索、保存等频繁调用，缓存到下次修改
        if (cachedText == null) {
            cachedText = fullContent.toString();
        }
        return cachedText;
    }

    // 新增监听器管理方法
    public void addContentChangeListener(ContentChangeListener listener) {
        listeners.add(listener);
    }

    public void removeContentChangeListener(ContentChangeListener listener) {
        listeners.remove(listener);
    }

    public void addChangeRunnable(Runnable runnable) {
        changeRunnable.add(runnable);
    }

    public void removeChangeRunnable(Runnable runnable) {
        changeRunnable.remove(runnable);
    }

    public void addCaretChangeListener(CaretChangeListener listener) {
        caretChangeListeners.add(listener);
    }

    public void removeCaretChangeListener(CaretChangeListener listener) {
        caretChangeListeners.remove(listener);
    }

    public void addSelectRangeChangeListener(SelectRangeChangeListener listener) {
        selectRangeChangeListeners.add(listener);
    }

    public void removeSelectRangeChangeListener(SelectRangeChangeListener listener) {
        selectRangeChangeListeners.remove(listener);
    }

    public Point getStart() {
        return start;
    }

    public Point getEnd() {
        return end;
    }

    public void setSelectRange(Point start, Point end) {
        if (start != null && (start.paragraph < 0 || start.paragraph >= paragraphs.size() || start.offset < 0 || start.offset > paragraphs.get(start.paragraph).getLength()))
            throw new IndexOutOfBoundsException("Invalid start position");
        if (end != null && (end.paragraph < 0 || end.paragraph >= paragraphs.size() || end.offset < 0 || end.offset > paragraphs.get(end.paragraph).getLength()))
            throw new IndexOutOfBoundsException("Invalid end position");
        // 统一在模型层规范化起止顺序，避免撤销/搜索等路径传入反向选区
        if (start != null && end != null && start.compareTo(end) > 0) {
            Point temp = start;
            start = end;
            end = temp;
        }
        // 选区未变化时不要触发事件，避免每个按键都刷新所有可见 cell
        if (Objects.equals(start, this.start) && Objects.equals(end, this.end)) return;
        Point oldStart = this.start;
        Point oldEnd = this.end;
        this.start = start;
        this.end = end;
        fireSelectRangeChangeEvent(oldStart, oldEnd, start, end);
    }

    public void clearSelectRange() {
        if (this.start == null && this.end == null) return;
        setSelectRange(null, null);
    }

    public Point getCaretPosition() {
        return caretPosition;
    }

    public void setCaretPosition(Point caretPosition) {
        Objects.requireNonNull(caretPosition, "Caret position cannot be null");
        if (caretPosition.paragraph < 0 || caretPosition.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException("Invalid paragraph index " + caretPosition.paragraph);
        }
        if (caretPosition.offset < 0 || caretPosition.offset > paragraphs.get(caretPosition.paragraph).getLength()) {
            throw new IndexOutOfBoundsException("Invalid offset " + caretPosition.offset);
        }
        if (Objects.equals(caretPosition, this.caretPosition)) return;
        Point old = this.caretPosition;
        this.caretPosition = caretPosition;
        fireCaretChangeEvent(old, caretPosition);
    }

    private int getGlobalPosition(Point point) {
        Objects.requireNonNull(point, "point cannot be null");
        if (point.paragraph < 0 || point.paragraph >= paragraphs.size()) {
            throw new IndexOutOfBoundsException("Invalid paragraph index " + point.paragraph);
        }
        int paragraphLength = paragraphs.get(point.paragraph).getLength();
        // offset 允许为 -1：编辑操作用它表示“段落前的换行符位置”，但不允许更大的越界
        if (point.offset < -1 || point.offset > paragraphLength) {
            throw new IndexOutOfBoundsException(
                    "Invalid offset " + point.offset + " in paragraph of length " + paragraphLength);
        }
        ensureParagraphStarts();
        return paragraphStarts[point.paragraph] + point.offset;
    }

    public void caretNext(int num) {
        if (num <= 0) throw new IllegalArgumentException("Number of lines to move must be positive");

        int currentGlobal = getGlobalPosition(caretPosition);
        int newGlobal = Math.min(currentGlobal + num, length());
        setCaretPosition(locatePosition(newGlobal));
        clearSelectRange();
    }

    public void caretPrevious(int num) {
        if (num <= 0) throw new IllegalArgumentException("Number of lines to move must be positive");

        int currentGlobal = getGlobalPosition(caretPosition);
        int newGlobal = Math.max(currentGlobal - num, 0);
        setCaretPosition(locatePosition(newGlobal));
        clearSelectRange();
    }

    public void caretUp(int num) {
        if (num <= 0) throw new IllegalArgumentException("Number of lines to move must be positive");

        int currentPara = caretPosition.paragraph;
        int currentOffset = caretPosition.offset;

        // 计算目标行（向上移动num行）
        int targetPara = Math.max(0, currentPara - num);

        // 获取目标行的段落对象
        Paragraph targetParagraph = paragraphs.get(targetPara);

        // 计算目标行中的偏移量：
        // 1. 如果目标行长度 >= 当前偏移量，保持原偏移量
        // 2. 如果目标行更短，将光标放在行末
        int targetOffset = Math.min(currentOffset, targetParagraph.getLength());

        // 设置新光标位置
        setCaretPosition(new Point(targetPara, targetOffset));
        clearSelectRange();
    }

    public void caretDown(int num) {
        if (num <= 0) throw new IllegalArgumentException("Number of lines to move must be positive");

        int currentPara = caretPosition.paragraph;
        int currentOffset = caretPosition.offset;

        // 计算目标行（向下移动num行）
        int targetPara = Math.min(paragraphs.size() - 1, currentPara + num);

        // 获取目标行的段落对象
        Paragraph targetParagraph = paragraphs.get(targetPara);

        // 计算目标行中的偏移量：
        // 1. 如果目标行长度 >= 当前偏移量，保持原偏移量
        // 2. 如果目标行更短，将光标放在行末
        int targetOffset = Math.min(currentOffset, targetParagraph.getLength());

        // 设置新光标位置
        setCaretPosition(new Point(targetPara, targetOffset));
        clearSelectRange();
    }

    public void caretStart() {
        setCaretPosition(new Point(getCaretPosition().paragraph, 0));
        clearSelectRange();
    }

    public void caretEnd() {
        setCaretPosition(new Point(getCaretPosition().paragraph, paragraphs.get(getCaretPosition().paragraph).getLength()));
        clearSelectRange();
    }

    private void fireCaretChangeEvent(Point oldPoint, Point newPoint) {
        if (caretChangeListeners.isEmpty()) return;
        CaretChangeEvent event = new CaretChangeEvent(this, oldPoint, newPoint);
        caretChangeListeners.forEach(listener -> {
            try {
                listener.caretChanged(event);
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "光标监听器执行失败", e);
            }
        });
    }

    /**
     * 触发内容变更事件
     */
    private void fireContentChangeEvent(ContentChangeEvent.ChangeType changeType,
                                        int startParaIndex, int endParaIndex, List<Paragraph> changedParagraphs, int startOffset, int endOffset) {
        ContentChangeEvent event = new ContentChangeEvent(
                this, changeType,
                startParaIndex, endParaIndex, changedParagraphs, startOffset, endOffset
        );

        for (ContentChangeListener listener : listeners) {
            try {
                listener.contentChanged(event);
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "内容监听器执行失败", e);
            }
        }
    }

    private void fireContentChangeEvent(ContentChangeEvent.ChangeType changeType,
                                        int startParaIndex, int endParaIndex, Segment<?> changedSegment, List<Paragraph> changedParagraphs, int startOffset, int endOffset) {
        ContentChangeEvent event = new ContentChangeEvent(
                this, changeType,
                startParaIndex, endParaIndex, changedSegment, changedParagraphs, startOffset, endOffset
        );

        for (ContentChangeListener listener : listeners) {
            try {
                listener.contentChanged(event);
            } catch (RuntimeException e) {
                // 与另一重载保持一致：单个监听器异常不能阻断其他监听器
                LOGGER.log(Level.WARNING, "内容监听器执行失败", e);
            }
        }
    }

    private void fireChangeRunnable() {
        for (Runnable runnable : changeRunnable) {
            try {
                runnable.run();
            } catch (RuntimeException e) {
                // 单个监听器异常不应阻断其他监听器（如行数刷新、语法分析）
                LOGGER.log(Level.WARNING, "内容变更回调执行失败", e);
            }
        }
    }

    private void fireSelectRangeChangeEvent(Point oldStart, Point oldEnd, Point newStart, Point newEnd) {
        if (selectRangeChangeListeners.isEmpty()) return;
        SelectRangeChangeEvent event = new SelectRangeChangeEvent(this, oldStart, oldEnd, newStart, newEnd);
        selectRangeChangeListeners.forEach(listener -> {
            try {
                listener.selectRangeChanged(event);
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "选区监听器执行失败", e);
            }
        });
    }

    /**
     * 以 UTF-8 保存到文件。保留旧签名；失败时抛出 {@link UncheckedIOException}，避免静默丢数据。
     */
    public void saveToFile(String path) {
        try {
            saveToFile(Path.of(path));
        } catch (IOException e) {
            throw new UncheckedIOException("保存文件失败: " + path, e);
        }
    }

    /**
     * 以 UTF-8 保存到文件，自动创建父目录。
     */
    public void saveToFile(Path path) throws IOException {
        Objects.requireNonNull(path, "path cannot be null");
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(path, toString(), StandardCharsets.UTF_8);
    }

    public record Point(int paragraph, int offset,
                        int virtualOffset) implements Serializable, Comparable<Point>, Cloneable {
        public Point(int paragraph, int offset) {
            this(paragraph, offset, 0);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Point(int paragraph1, int offset1, int virtualOffset1))
                return paragraph == paragraph1 && offset == offset1 && virtualOffset == virtualOffset1;
            return false;
        }

        //        不比较virtualOffset
        @Override
        public int compareTo(Point o) {
            if (paragraph < o.paragraph) return -1;
            if (paragraph > o.paragraph) return 1;
            return Integer.compare(offset, o.offset);
        }

        @Override
        public Point clone() {
            return new Point(paragraph, offset, virtualOffset);
        }

        public Point MovePrevious(String s) {
            // 空文本直接返回起始点
            if (s == null || s.isEmpty()) {
                return this.clone();
            }

            // 按换行符分割文本（保留末尾空行）
            String[] lines = s.split("\n", -1);
            int lineCount = lines.length;

            // 单行文本（无换行符）
            if (lineCount == 1) {
                return new BDTextAreaContent.Point(
                        paragraph,
                        Math.max(0, offset - s.length()),
                        0
                );
            }
            // 多行文本
            else {
                int lastLineLength = lines[lineCount - 1].length();
                int targetParagraph = paragraph - lineCount + 1;
                int targetOffset = offset - lastLineLength;
                if (targetOffset < 0) {
                    targetParagraph--;
                    targetOffset = 0;
                }
                return new BDTextAreaContent.Point(
                        Math.max(0, targetParagraph),
                        Math.max(0, targetOffset),
                        0
                );
            }
        }

        public Point moveNext(String s) {
            // 空文本直接返回起始点
            if (s == null || s.isEmpty()) {
                return this.clone();
            }

            // 按换行符分割文本（保留末尾空行）
            String[] lines = s.split("\n", -1);
            int lineCount = lines.length;

            // 单行文本（无换行符）
            if (lineCount == 1) {
                return new BDTextAreaContent.Point(
                        paragraph,
                        offset + s.length(),
                        0
                );
            }
            // 多行文本
            else {
                int lastLineLength = lines[lineCount - 1].length();
                return new BDTextAreaContent.Point(
                        paragraph + lineCount - 1,
                        lastLineLength,
                        0
                );
            }
        }
    }
}
