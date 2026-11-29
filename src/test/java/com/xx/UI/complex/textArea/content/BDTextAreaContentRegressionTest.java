package com.xx.UI.complex.textArea.content;

import com.xx.UI.complex.textArea.content.segment.Paragraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 内容模型回归测试：覆盖多行编辑、跨段删除、撤销/重做、选区、索引与历史分支。
 */
class BDTextAreaContentRegressionTest {

    @Test
    void insertAndReadMultiLine() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "First\nSecond\nThird", true);
        assertEquals(18, content.length());
        assertEquals(3, content.linesNum());
        assertEquals("Second", content.get(6, 12));
        assertEquals("Second", content.getParagraph(1).toString());

        BDTextAreaContent.Point middle = content.locatePosition(7);
        assertEquals(1, middle.paragraph());
        assertEquals(1, middle.offset());

        BDTextAreaContent.Point newline = content.locatePosition(5);
        assertEquals(0, newline.paragraph());
        assertEquals(5, newline.offset());

        BDTextAreaContent.Point end = content.locatePosition(18);
        assertEquals(2, end.paragraph());
        assertEquals(5, end.offset());
    }

    @Test
    void deleteAcrossParagraphsAndUndo() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "abc\ndef\nghi", true);
        content.delete(2, 8, true);
        assertEquals("abghi", content.toString());
        content.undo();
        assertEquals("abc\ndef\nghi", content.toString());
        content.redo();
        assertEquals("abghi", content.toString());
    }

    @Test
    void undoRedoMultiLineInsert() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "a\nb\nc", true);
        content.undo();
        assertEquals("", content.toString());
        assertEquals(1, content.linesNum());
        content.redo();
        assertEquals("a\nb\nc", content.toString());
        assertEquals(3, content.linesNum());
    }

    @Test
    void replaceAndUndo() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "one\ntwo\nthree", true);
        content.replace(4, 7, "TWO\n2", true);
        assertEquals("one\nTWO\n2\nthree", content.toString());
        content.undo();
        assertEquals("one\ntwo\nthree", content.toString());
        content.redo();
        assertEquals("one\nTWO\n2\nthree", content.toString());
    }

    @Test
    void replaceZeroRangeInserts() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "ac", true);
        content.replace(1, 1, "b", true);
        assertEquals("abc", content.toString());
        content.undo();
        assertEquals("ac", content.toString());
        content.redo();
        assertEquals("abc", content.toString());
    }

    @Test
    void replaceWithEmptyDeletes() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "Hello World", true);
        content.replace(5, 11, "", true);
        assertEquals("Hello", content.toString());
        content.undo();
        assertEquals("Hello World", content.toString());
    }

    @Test
    void typingIsMergedIntoOneUndoStep() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "a", true);
        content.insert(1, "b", true);
        content.insert(2, "c", true);
        assertEquals("abc", content.toString());
        content.undo();
        assertEquals("", content.toString());
    }

    @Test
    void newEditAfterUndoAllDropsRedoBranch() {
        Long oldInterval = BDTextAreaContent.CHANGED__INTERVALS_TIME;
        BDTextAreaContent.CHANGED__INTERVALS_TIME = 0L;
        try {
            BDTextAreaContent content = new BDTextAreaContent();
            content.insert(0, "a", true);
            content.insert(1, "b", true);
            content.undo();
            content.undo();
            assertEquals("", content.toString());

            content.insert(0, "c", true);
            content.undo();
            // 旧实现会在这时继续 unexecute 已撤销的 b/a，产生数据错乱或越界
            assertEquals("", content.toString());
            assertFalse(content.canUndo());
            assertTrue(content.canRedo());
        } finally {
            BDTextAreaContent.CHANGED__INTERVALS_TIME = oldInterval;
        }
    }

    @Test
    void deleteMergeDoesNotUnderflow() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "abcdef", true);
        content.delete(1, 2, true);
        content.delete(0, 4, true);
        assertEquals("f", content.toString());
        content.undo();
        assertEquals("acdef", content.toString());
        content.undo();
        assertEquals("abcdef", content.toString());
    }

    @Test
    void selectionTextAcrossParagraphs() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "abc\ndef\nghi", true);
        content.setSelectRange(new BDTextAreaContent.Point(0, 1), new BDTextAreaContent.Point(2, 2));
        assertEquals("bc\ndef\ngh", content.getSelectedText());
        content.setSelectRange(new BDTextAreaContent.Point(1, 0), new BDTextAreaContent.Point(1, 3));
        assertEquals("def", content.getSelectedText());
        content.clearSelectRange();
        assertEquals("", content.getSelectedText());
    }

    @Test
    void paragraphCopyDoesNotMutateSource() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "hello world", true);
        Paragraph source = content.getParagraph(0);
        int segmentCount = source.getSegments().size();
        Paragraph copy = source.getParagraph(0, 5);
        assertEquals("hello", copy.toString());
        assertEquals("hello world", source.toString());
        assertEquals(segmentCount, source.getSegments().size());

        copy.appendString("!");
        assertEquals("hello!", copy.toString());
        assertEquals("hello world", source.toString());
    }

    @Test
    void setTextResetsHistoryAndCaret() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "old", true);
        content.setText("new\ntext");
        assertEquals("new\ntext", content.toString());
        assertEquals(2, content.linesNum());
        assertFalse(content.canUndo());
        assertEquals(0, content.getCaretPosition().paragraph());
        assertEquals(0, content.getCaretPosition().offset());
    }

    @Test
    void invalidPositionsAreRejected() {
        BDTextAreaContent content = new BDTextAreaContent();
        content.insert(0, "abc", true);
        assertThrows(IndexOutOfBoundsException.class, () -> content.locatePosition(4));
        assertThrows(IndexOutOfBoundsException.class, () -> content.get(0, 4));
        assertThrows(IndexOutOfBoundsException.class, () -> content.insert(4, "x", true));
        assertThrows(IndexOutOfBoundsException.class, () -> content.delete(2, 1, true));
    }
}
