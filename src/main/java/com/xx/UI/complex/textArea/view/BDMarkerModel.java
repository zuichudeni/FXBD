package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.textArea.content.listener.ContentChangeEvent;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 行标记模型：维护“行号 → 标记类型集合”的映射，并在文本结构变化时同步移动/删除标记。
 *
 * <p>行号使用文档段落索引（0-based）。所有方法应在 JavaFX 线程调用。</p>
 */
public class BDMarkerModel {

    private final Map<Integer, EnumSet<BDMarkerType>> markers = new HashMap<>();
    private final ReadOnlyIntegerWrapper version = new ReadOnlyIntegerWrapper();

    /** 添加标记；已存在则忽略。 */
    public void add(int line, BDMarkerType type) {
        if (line < 0 || type == null) return;
        EnumSet<BDMarkerType> set = markers.computeIfAbsent(line, _ -> EnumSet.noneOf(BDMarkerType.class));
        if (set.add(type)) touch();
    }

    /** 移除标记；返回是否确实移除了。 */
    public boolean remove(int line, BDMarkerType type) {
        EnumSet<BDMarkerType> set = markers.get(line);
        if (set == null) return false;
        boolean removed = set.remove(type);
        if (set.isEmpty()) markers.remove(line);
        if (removed) touch();
        return removed;
    }

    /** 切换标记；返回切换后是否存在。 */
    public boolean toggle(int line, BDMarkerType type) {
        if (has(line, type)) {
            remove(line, type);
            return false;
        }
        add(line, type);
        return true;
    }

    /** 是否包含指定标记。 */
    public boolean has(int line, BDMarkerType type) {
        EnumSet<BDMarkerType> set = markers.get(line);
        return set != null && set.contains(type);
    }

    /** 返回某行的标记集合（只读）。 */
    public Set<BDMarkerType> getMarkers(int line) {
        EnumSet<BDMarkerType> set = markers.get(line);
        return set == null ? Collections.emptySet() : Collections.unmodifiableSet(set);
    }

    /** 返回某行“优先级最高”的标记（用于行号槽只显示一个图标）。 */
    public BDMarkerType getPrimaryMarker(int line) {
        EnumSet<BDMarkerType> set = markers.get(line);
        if (set == null || set.isEmpty()) return null;
        // 枚举声明顺序即优先级：BREAKPOINT/ERROR > WARNING > BOOKMARK > INFO
        for (BDMarkerType type : set) {
            return type;
        }
        return null;
    }

    /** 清空某行标记。 */
    public void clear(int line) {
        if (markers.remove(line) != null) touch();
    }

    /** 清空全部标记。 */
    public void clearAll() {
        if (!markers.isEmpty()) {
            markers.clear();
            touch();
        }
    }

    /** 返回包含指定类型标记的所有行（升序）。 */
    public Set<Integer> linesWith(BDMarkerType type) {
        java.util.TreeSet<Integer> result = new java.util.TreeSet<>();
        markers.forEach((line, set) -> {
            if (set.contains(type)) result.add(line);
        });
        return Collections.unmodifiableSet(result);
    }

    /** 版本属性：标记变化时递增，渲染层据此刷新。 */
    public ReadOnlyIntegerProperty versionProperty() {
        return version.getReadOnlyProperty();
    }

    public int getVersion() {
        return version.get();
    }

    /**
     * 根据内容变更事件同步标记行号：
     * <ul>
     *     <li>插入新行：插入点之后的标记整体下移；</li>
     *     <li>删除行：被删除行上的标记移除，之后的标记上移；</li>
     *     <li>替换：被替换掉的中间行标记移除，之后的标记按净行数移动；</li>
     *     <li>整体重置：清空所有标记。</li>
     * </ul>
     */
    public void applyContentChange(ContentChangeEvent event) {
        if (event == null) return;
        switch (event.getChangeType()) {
            case RESET -> clearAll();
            case INSERT -> shiftAfter(event.getStartParaIndex(), event.getEndParaIndex() - event.getStartParaIndex());
            case DELETE -> {
                int start = event.getStartParaIndex();
                int end = event.getEndParaIndex();
                int delta = end - start;
                removeRange(start, end);
                if (delta > 0) shiftAfter(end, -delta);
            }
            case REPLACE -> {
                int start = event.getStartParaIndex();
                // endParaIndex 是替换后的结束行；被删除的行数由 changedParagraphs 推算。
                int removedLines = event.getChangedParagraphs() == null ? 0
                        : Math.max(0, event.getChangedParagraphs().size() - 1);
                int insertedLines = event.getChangedSegment() == null ? 0
                        : countNewlines(event.getChangedSegment().getInfo());
                int originalEnd = start + removedLines;
                removeRange(start, originalEnd);
                if (insertedLines != removedLines) shiftAfter(originalEnd, insertedLines - removedLines);
            }
        }
    }

    private static int countNewlines(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') count++;
        }
        return count;
    }

    private void removeRange(int startLine, int endLine) {
        boolean changed = markers.keySet().removeIf(line -> line > startLine && line <= endLine);
        if (changed) touch();
    }

    private void shiftAfter(int line, int delta) {
        if (delta == 0) return;
        Map<Integer, EnumSet<BDMarkerType>> shifted = new HashMap<>(markers.size());
        markers.forEach((key, value) -> {
            int newKey = key > line ? key + delta : key;
            if (newKey >= 0) shifted.put(newKey, value);
        });
        markers.clear();
        markers.putAll(shifted);
        touch();
    }

    private void touch() {
        version.set(version.get() + 1);
    }
}
