package com.xx.UI.complex.textArea.content.segment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * 段落容器 (管理多个内容段)。
 *
 * <p>该类同时维护两份等价数据：</p>
 * <ul>
 *     <li>{@link #segments}：按顺序排列的文本段/节点段，用于渲染；</li>
 *     <li>{@link #fullContent}：段落的纯文本缓存，用于 O(1) 长度查询和 O(1) 全文拼接。</li>
 * </ul>
 *
 * <p>所有修改方法都会同步维护这两份数据。除 {@link #remove(int, int)} 等删除操作外，
 * 编辑路径都尽量只修改命中的段，避免对整段做重建。</p>
 */
public final class Paragraph implements Serializable, Cloneable {
    private final List<Segment<?>> segments = new ArrayList<>();
    private final StringBuilder fullContent = new StringBuilder(); // 文本缓存
    /**
     * 段落内容版本号。渲染层用它判断某个可见行是否需要重建节点，
     * 避免每次按键都重建所有可见 cell。
     */
    private transient long version;

    public long getVersion() {
        return version;
    }

    private void touch() {
        version++;
    }

    public Paragraph() {
    }

    /**
     * 合并相邻文本段，并移除空段。
     *
     * <p>该方法会直接修改传入的列表，仅供段落内部及渲染层在完成批量修改后调用。</p>
     */
    public static void refreshGraphics(List<Segment<?>> segments) {
        clearEmptySegment(segments);
        if (segments.size() < 2) return;

        Iterator<Segment<?>> it = segments.iterator();
        Segment<?> prev = it.next();

        while (it.hasNext()) {
            Segment<?> curr = it.next();
            if (prev instanceof TextSegment prevText && curr instanceof TextSegment currText) {
                // 合并文本段：直接复用前一个 StringBuilder，避免创建新对象
                prevText.getVar().append(currText.getVar());
                it.remove();
            } else {
                prev = curr;
            }
        }
    }

    public static void clearEmptySegment(List<Segment<?>> segments) {
        segments.removeIf(segment -> segment.getLength() == 0);
    }

    /**
     * 添加文本内容 (自动合并相邻文本段)。
     */
    public void appendString(String s) {
        Objects.requireNonNull(s, "Text cannot be null");
        if (s.isEmpty()) return;

        fullContent.append(s);
        if (!segments.isEmpty() && segments.getLast() instanceof TextSegment lastText) {
            lastText.getVar().append(s);
        } else {
            segments.add(new TextSegment(s));
        }
        touch();
    }

    /**
     * 在指定索引位置插入字符串。
     */
    public void insertString(int index, String text) {
        Objects.requireNonNull(text, "Text cannot be null");
        if (text.isEmpty()) return;

        final int length = getLength();
        if (index < 0 || index > length) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid index %d in paragraph of length %d", index, length));
        }

        // 尾部插入是最常见路径
        if (index == length) {
            appendString(text);
            return;
        }

        fullContent.insert(index, text);
        int currentPos = 0;
        for (int i = 0; i < segments.size(); i++) {
            Segment<?> seg = segments.get(i);
            final int segLength = seg.getLength();
            final int segEnd = currentPos + segLength;

            if (index < segEnd) {
                final int segOffset = index - currentPos;
                if (seg instanceof TextSegment textSeg) {
                    // 文本段内部插入：直接改 StringBuilder，避免拆分产生碎片
                    textSeg.getVar().insert(segOffset, text);
                } else if (segOffset == 0) {
                    segments.add(i, new TextSegment(text));
                } else {
                    segments.add(i + 1, new TextSegment(text));
                }
                touch();
                return;
            }
            currentPos = segEnd;
        }
    }

    /**
     * 在指定位置插入一个新段。
     *
     * <p>如果插入点落在文本段内部，会将该文本段拆分为左右两部分。</p>
     */
    public void insertSegment(int index, Segment<?> newSegment) {
        Objects.requireNonNull(newSegment, "New segment cannot be null");
        final int length = getLength();
        if (index < 0 || index > length) throw new IndexOutOfBoundsException();

        fullContent.insert(index, newSegment.getInfo());

        if (segments.isEmpty()) {
            segments.add(newSegment);
            return;
        }

        int currentPos = 0;
        for (int i = 0; i < segments.size(); i++) {
            Segment<?> segment = segments.get(i);
            final int segLength = segment.getLength();

            if (index < currentPos + segLength) {
                final int segOffset = index - currentPos;
                if (segment instanceof TextSegment textSegment) {
                    String all = textSegment.getVar().toString();
                    String left = all.substring(0, segOffset);
                    String right = all.substring(segOffset);
                    if (left.isEmpty()) {
                        segments.remove(i);
                    } else {
                        segments.set(i, new TextSegment(left));
                    }
                    int insertAt = i + (left.isEmpty() ? 0 : 1);
                    segments.add(insertAt, newSegment);
                    if (!right.isEmpty()) {
                        segments.add(insertAt + 1, new TextSegment(right));
                    }
                } else if (segOffset == 0) {
                    segments.add(i, newSegment);
                } else {
                    segments.add(i + 1, newSegment);
                }
                touch();
                return;
            }
            if (index == currentPos + segLength) {
                // 正好落在两段之间：插到当前段后面
                segments.add(i + 1, newSegment);
                touch();
                return;
            }
            currentPos += segLength;
        }
        // index == length 且当前段刚好结束
        segments.add(newSegment);
        touch();
    }

    public void insertSegment(int start, int end, Segment<?> newSegment) {
        Objects.requireNonNull(newSegment, "New segment cannot be null");
        if (start < 0 || end > getLength() || start > end) throw new IndexOutOfBoundsException();
        remove(start, end);
        insertSegment(start, newSegment);
    }

    /**
     * 把另一个段落的全部内容插入到本段落的指定位置。
     *
     * <p>注意：本方法只插入段内容，不插入段落分隔符；段落分隔由
     * {@code BDTextAreaContent} 负责。</p>
     */
    public void insertParagraph(int index, Paragraph paragraph) {
        Objects.requireNonNull(paragraph, "Paragraph cannot be null");
        if (index < 0 || index > getLength()) throw new IndexOutOfBoundsException();
        if (paragraph == this) paragraph = paragraph.clone();

        int insertPos = index;
        for (Segment<?> segment : new ArrayList<>(paragraph.segments)) {
            Segment<?> copy = segment.clone();
            insertSegment(insertPos, copy);
            insertPos += copy.getLength();
        }
        refreshGraphics(segments);
    }

    /**
     * 替换指定范围的文本。这是删除与替换操作的统一入口。
     */
    public void replaceString(int start, int end, String text) {
        Objects.requireNonNull(text, "Replacement text cannot be null");
        final int length = getLength();
        if (start < 0 || end > length || start > end) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid Range [%d, %d] in paragraph of length %d", start, end, length));
        }
        if (start == end) {// 零长度操作
            insertString(start, text);
            return;
        }

        fullContent.replace(start, end, text);

        List<Segment<?>> result = new ArrayList<>(segments.size() + 2);
        int currentPos = 0;
        boolean inserted = false;

        for (Segment<?> segment : segments) {
            final int segLength = segment.getLength();
            final int segEnd = currentPos + segLength;

            if (segEnd <= start) {
                // 完全在替换范围之前
                result.add(segment);
            } else if (currentPos >= end) {
                // 完全在替换范围之后：第一次到达时先放入替换文本
                if (!inserted && !text.isEmpty()) {
                    result.add(new TextSegment(text));
                    inserted = true;
                }
                result.add(segment);
            } else {
                // 与替换范围相交
                if (currentPos < start) {
                    int prefixEnd = start - currentPos;
                    if (segment instanceof TextSegment textSegment) {
                        result.add(new TextSegment(textSegment.getVar().substring(0, prefixEnd)));
                    }
                }
                if (!inserted && !text.isEmpty()) {
                    result.add(new TextSegment(text));
                    inserted = true;
                }
                if (segEnd > end) {
                    int suffixStart = end - currentPos;
                    if (segment instanceof TextSegment textSegment) {
                        result.add(new TextSegment(textSegment.getVar().substring(suffixStart)));
                    }
                }
            }
            currentPos = segEnd;
        }

        if (!inserted && !text.isEmpty()) {
            result.add(new TextSegment(text));
        }

        segments.clear();
        segments.addAll(result);
        refreshGraphics(segments);
        touch();
    }

    /**
     * 移除指定范围的段。
     */
    public void remove(int start, int end) {
        replaceString(start, end, "");
        refreshGraphics(segments);
    }

    /**
     * 返回段列表的只读视图。调用方不得假定可以修改该列表。
     */
    public List<Segment<?>> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    public String getText(int start, int end) {
        if (start < 0 || end > getLength() || start > end) throw new IndexOutOfBoundsException();
        return fullContent.substring(start, end);
    }

    /**
     * 获取指定范围的段落副本。
     *
     * @param start 起始位置（包含）
     * @param end   结束位置（不包含）
     * @return 新段落
     */
    public Paragraph getParagraph(int start, int end) {
        final int length = getLength();
        if (start < 0 || end > length || start > end) {
            throw new IndexOutOfBoundsException(
                    String.format("Invalid Range [%d, %d] in paragraph of length %d", start, end, length));
        }

        Paragraph newPara = new Paragraph();
        int currentPos = 0;
        for (Segment<?> seg : segments) {
            if (currentPos >= end) break;

            final int segLength = seg.getLength();
            final int segEnd = currentPos + segLength;

            if (segEnd <= start) {
                currentPos = segEnd;
                continue;
            }

            final int from = Math.max(start - currentPos, 0);
            final int to = Math.min(end - currentPos, segLength);

            if (from < to) {
                newPara.appendSegment(seg.getSegment(from, to));
            }
            currentPos = segEnd;
        }
        newPara.fullContent.setLength(0);
        newPara.fullContent.append(this.fullContent, start, end);
        refreshGraphics(newPara.segments);
        return newPara;
    }

    /**
     * 直接添加段对象（不合并）。仅供本类与复制路径使用。
     */
    private void appendSegment(Segment<?> segment) {
        segments.add(segment);
    }

    @Override
    public String toString() {
        return fullContent.toString();
    }

    public int getLength() {
        return fullContent.length();
    }

    @Override
    public Paragraph clone() {
        Paragraph paragraph = new Paragraph();
        paragraph.segments.addAll(this.segments.stream().map(Segment::clone).toList());
        paragraph.fullContent.append(this.fullContent);
        return paragraph;
    }
}
