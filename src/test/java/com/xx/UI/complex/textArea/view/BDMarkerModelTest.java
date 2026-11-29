package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.content.listener.ContentChangeEvent;
import com.xx.UI.complex.textArea.content.segment.TextSegment;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BDMarkerModelTest {

    @Test
    void addToggleAndPrimaryMarker() {
        BDMarkerModel model = new BDMarkerModel();
        assertTrue(model.getMarkers(3).isEmpty());
        assertNull(model.getPrimaryMarker(3));

        model.add(3, BDMarkerType.BOOKMARK);
        model.add(3, BDMarkerType.BREAKPOINT);
        assertTrue(model.has(3, BDMarkerType.BOOKMARK));
        assertEquals(BDMarkerType.BREAKPOINT, model.getPrimaryMarker(3));

        assertFalse(model.toggle(3, BDMarkerType.BOOKMARK));
        assertFalse(model.has(3, BDMarkerType.BOOKMARK));
        assertTrue(model.has(3, BDMarkerType.BREAKPOINT));

        model.clear(3);
        assertTrue(model.getMarkers(3).isEmpty());
    }

    @Test
    void linesWithReturnsSortedLines() {
        BDMarkerModel model = new BDMarkerModel();
        model.add(8, BDMarkerType.BOOKMARK);
        model.add(2, BDMarkerType.BOOKMARK);
        model.add(5, BDMarkerType.ERROR);
        assertEquals(List.of(2, 8), List.copyOf(model.linesWith(BDMarkerType.BOOKMARK)));
    }

    @Test
    void insertShiftFollowingMarkers() {
        BDTextAreaContent content = new BDTextAreaContent();
        BDMarkerModel model = new BDMarkerModel();
        model.add(1, BDMarkerType.BOOKMARK);
        model.add(4, BDMarkerType.BOOKMARK);

        content.insert(0, "a\nb\n", false);
        // 在第 0 行之后插入 2 行：原 1/4 行应变为 3/6
        model.applyContentChange(new ContentChangeEvent(content,
                ContentChangeEvent.ChangeType.INSERT, 0, 2, List.of(), 0, 0));
        assertTrue(model.has(3, BDMarkerType.BOOKMARK));
        assertTrue(model.has(6, BDMarkerType.BOOKMARK));
        assertFalse(model.has(1, BDMarkerType.BOOKMARK));
    }

    @Test
    void deleteRemovesRangeAndShifts() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "abcdef", false);
        BDMarkerModel model = new BDMarkerModel();
        model.add(0, BDMarkerType.BOOKMARK);
        model.add(2, BDMarkerType.BOOKMARK);
        model.add(5, BDMarkerType.BOOKMARK);
        content.delete(1, 3, false);
        model.applyContentChange(new ContentChangeEvent(content,
                ContentChangeEvent.ChangeType.DELETE, 1, 3, List.of(), 0, 0));
        assertTrue(model.has(0, BDMarkerType.BOOKMARK));
        assertFalse(model.has(2, BDMarkerType.BOOKMARK));
        assertTrue(model.has(3, BDMarkerType.BOOKMARK));
    }

    @Test
    void replaceAcrossLinesRemovesAndShiftsMarkers() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "a\nb\nc\nd\ne\nf", false);
        BDMarkerModel model = new BDMarkerModel();
        for (int line : List.of(0, 1, 2, 4, 5)) model.add(line, BDMarkerType.BOOKMARK);

        // 替换第 0..2 行（移除 2 个换行），插入单行 "x"
        model.applyContentChange(new ContentChangeEvent(content,
                ContentChangeEvent.ChangeType.REPLACE, 0, 0, new TextSegment("x"),
                List.of(content.getParagraph(0), content.getParagraph(0), content.getParagraph(0)),
                0, 1));
        assertTrue(model.has(0, BDMarkerType.BOOKMARK));
        assertFalse(model.has(1, BDMarkerType.BOOKMARK));
        assertTrue(model.has(2, BDMarkerType.BOOKMARK), "line 4 should shift to 2");
        assertTrue(model.has(3, BDMarkerType.BOOKMARK), "line 5 should shift to 3");
    }

    @Test
    void replaceWithNewlineShiftsFollowingMarkers() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "a\nb\nc", false);
        BDMarkerModel model = new BDMarkerModel();
        model.add(0, BDMarkerType.BOOKMARK);
        model.add(2, BDMarkerType.BOOKMARK);

        model.applyContentChange(new ContentChangeEvent(content,
                ContentChangeEvent.ChangeType.REPLACE, 0, 1, new TextSegment("\n"),
                List.of(content.getParagraph(0)), 0, 0));
        assertTrue(model.has(0, BDMarkerType.BOOKMARK));
        assertTrue(model.has(3, BDMarkerType.BOOKMARK));
    }
}
