import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.content.segment.NodeSegment;
import com.xx.UI.complex.textArea.content.segment.Paragraph;

import java.util.Objects;

public class ContentHarness {
    static int checks = 0;

    static void eq(Object expected, Object actual, String label) {
        checks++;
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + " expected=<" + expected + "> actual=<" + actual + ">");
        }
    }

    static void check(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        basicInsert();
        multiLine();
        delete();
        undoRedo();
        multilineUndo();
        historyRegression();
        boundaries();
        paragraphCopy();
        replaceText();
        replaceMultiLine();
        nodeSegment();
        selection();
        reset();
        caret();
        perf();
        System.out.println("CONTENT HARNESS OK, checks=" + checks);
    }

    static void basicInsert() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "Hello", true);
        eq(5, c.length(), "len");
        eq("Hello", c.get(0, 5), "get");
        eq("Hello", c.toString(), "toString");
        eq("He", c.get(0, 2), "sub");
        c.insert(5, " World", true);
        eq("Hello World", c.toString(), "append");
        c.insert(0, ">>", true);
        eq(">>Hello World", c.toString(), "prepend");
    }

    static void multiLine() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "First\nSecond\nThird", true);
        eq(18, c.length(), "multi len");
        eq(3, c.linesNum(), "lines");
        eq("Second", c.get(6, 12), "middle");
        BDTextAreaContent.Point p = c.locatePosition(7);
        eq(1, p.paragraph(), "locate para");
        eq(1, p.offset(), "locate off");
        p = c.locatePosition(5);
        eq(0, p.paragraph(), "newline para");
        eq(5, p.offset(), "newline off");
        p = c.locatePosition(18);
        eq(2, p.paragraph(), "end para");
        eq(5, p.offset(), "end off");
        p = c.locatePosition(6);
        eq(1, p.paragraph(), "start para2");
        eq(0, p.offset(), "start off2");
    }

    static void delete() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "First\nSecond\nThird", true);
        c.delete(6, 12, true); // "Second"
        eq("First\n\nThird", c.toString(), "delete middle line");
        eq(12, c.length(), "delete len");

        c = new BDTextAreaContent();
        c.insert(0, "First\nSecond", true);
        c.delete(5, 6, true); // newline
        eq("FirstSecond", c.toString(), "delete newline");
        eq(1, c.linesNum(), "merge lines");

        c = new BDTextAreaContent();
        c.insert(0, "abc\ndef\nghi", true);
        c.delete(2, 8, true); // "c\ndef\n"
        eq("abghi", c.toString(), "delete across");
        c.undo();
        eq("abc\ndef\nghi", c.toString(), "undo delete across");
        c.redo();
        eq("abghi", c.toString(), "redo delete across");

        c = new BDTextAreaContent();
        c.insert(0, "p0\np1\np2\np3\np4", true);
        c.delete(3, 11, true); // 删除 p1/p2 与 p3 内容，保留两侧换行
        eq("p0\n\np4", c.toString(), "delete four paragraphs");
        c.undo();
        eq("p0\np1\np2\np3\np4", c.toString(), "undo delete four paragraphs");

        c = new BDTextAreaContent();
        c.insert(0, "abc\ndef", true);
        c.delete(0, c.length(), true);
        eq("", c.toString(), "delete all");
        eq(1, c.linesNum(), "keep one paragraph");
    }

    static void undoRedo() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "a", true);
        c.insert(1, "b", true);
        c.insert(2, "c", true);
        eq("abc", c.toString(), "typing");
        c.undo();
        eq("", c.toString(), "undo merged typing");
        c.redo();
        eq("abc", c.toString(), "redo merged typing");
        c.undo();
        c.insert(0, "x", true);
        eq("x", c.toString(), "insert after undo clears redo");

        c = new BDTextAreaContent();
        c.insert(0, "abc\ndef", true);
        c.delete(2, 6, true);
        eq("abf", c.toString(), "delete before undo");
        c.undo();
        eq("abc\ndef", c.toString(), "undo cross delete");

        c = new BDTextAreaContent();
        c.insert(0, "abcdef", true);
        c.delete(1, 4, true);
        eq("aef", c.toString(), "delete mid");
        c.undo();
        eq("abcdef", c.toString(), "undo delete mid");
        c.redo();
        eq("aef", c.toString(), "redo delete mid");
    }

    static void multilineUndo() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "a\nb\nc", true);
        eq(3, c.linesNum(), "multi insert lines");
        c.undo();
        eq("", c.toString(), "undo multi insert");
        eq(1, c.linesNum(), "undo multi insert lines");
        c.redo();
        eq("a\nb\nc", c.toString(), "redo multi insert");
        eq(3, c.linesNum(), "redo multi insert lines");

        c = new BDTextAreaContent();
        c.insert(0, "12345", true);
        c.insert(2, "\nX\nY\n", true);
        eq("12\nX\nY\n345", c.toString(), "insert multiline middle");
        c.undo();
        eq("12345", c.toString(), "undo insert multiline middle");
        c.redo();
        eq("12\nX\nY\n345", c.toString(), "redo insert multiline middle");
    }

    static void historyRegression() {
        Long oldInterval = BDTextAreaContent.CHANGED__INTERVALS_TIME;
        try {
            // 强制每次输入成为独立历史项
            BDTextAreaContent.CHANGED__INTERVALS_TIME = 0L;
            BDTextAreaContent c = new BDTextAreaContent();
            c.insert(0, "a", true);
            c.insert(1, "b", true);
            c.undo();
            c.undo();
            eq("", c.toString(), "undo all");
            c.insert(0, "c", true);
            c.undo();
            eq("", c.toString(), "new edit after undo-all must clear redo branch");
        } finally {
            BDTextAreaContent.CHANGED__INTERVALS_TIME = oldInterval;
        }

        // 退格 + 大范围选区删除的合并不能把 start 减成负数
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "abcdef", true);
        c.delete(1, 2, true);
        c.delete(0, 4, true);
        eq("f", c.toString(), "delete merge guard");
        c.undo();
        eq("acdef", c.toString(), "undo selection delete");
        c.undo();
        eq("abcdef", c.toString(), "undo backspace delete");
    }

    static void boundaries() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "ab", true);
        c.insert(1, "X", true);
        eq("aXb", c.toString(), "insert middle");
        c.insert(0, "0", true);
        eq("0aXb", c.toString(), "insert start");
        c.insert(c.length(), "9", true);
        eq("0aXb9", c.toString(), "insert end");
        c.delete(1, 2, true);
        eq("0Xb9", c.toString(), "delete after start");
        c.delete(0, 1, true);
        eq("Xb9", c.toString(), "delete start");
        c.delete(2, 3, true);
        eq("Xb", c.toString(), "delete end");

        c = new BDTextAreaContent();
        c.insert(0, "ab\ncd", true);
        c.delete(2, 3, true); // newline
        eq("abcd", c.toString(), "delete newline");
        c.insert(2, "\n", true);
        eq("ab\ncd", c.toString(), "insert newline");
    }

    static void paragraphCopy() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "hello world", true);
        Paragraph source = c.getParagraph(0);
        int before = source.getSegments().size();
        Paragraph copy = source.getParagraph(0, 5);
        eq("hello", copy.toString(), "paragraph copy");
        eq(before, source.getSegments().size(), "source segments unchanged");
        eq("hello world", source.toString(), "source text unchanged");
        copy.appendString("!");
        eq("hello!", copy.toString(), "copy independent");
        eq("hello world", source.toString(), "source independent");
    }

    static void replaceText() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "Hello", true);
        c.replace(1, 4, "XYZ", true);
        eq("HXYZo", c.toString(), "replace");
        c.undo();
        eq("Hello", c.toString(), "undo replace");
        c.redo();
        eq("HXYZo", c.toString(), "redo replace");

        c = new BDTextAreaContent();
        c.insert(0, "Hello World", true);
        c.replace(5, 11, "", true);
        eq("Hello", c.toString(), "replace with empty deletes");
        c.undo();
        eq("Hello World", c.toString(), "undo empty replace");
    }

    static void replaceMultiLine() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "one\ntwo\nthree", true);
        c.replace(4, 7, "TWO\n2", true);
        eq("one\nTWO\n2\nthree", c.toString(), "replace multiline");
        c.undo();
        eq("one\ntwo\nthree", c.toString(), "undo multiline replace");
        c.redo();
        eq("one\nTWO\n2\nthree", c.toString(), "redo multiline replace");
    }

    static void nodeSegment() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "ab", true);
        c.insert(1, new NodeSegment<>("n", _ -> null), true);
        eq(3, c.length(), "node len");
        eq("a b", c.toString(), "node placeholder");
        c.delete(1, 2, true);
        eq("ab", c.toString(), "delete node");
        c.undo();
        eq("a b", c.toString(), "undo delete node");
    }

    static void selection() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "abc\ndef\nghi", true);
        c.setSelectRange(new BDTextAreaContent.Point(0, 1), new BDTextAreaContent.Point(2, 2));
        eq("bc\ndef\ngh", c.getSelectedText(), "selected multi");
        c.setSelectRange(new BDTextAreaContent.Point(1, 0), new BDTextAreaContent.Point(1, 3));
        eq("def", c.getSelectedText(), "selected single");
        c.clearSelectRange();
        eq("", c.getSelectedText(), "clear selection");
        c.setSelectRange(new BDTextAreaContent.Point(1, 1), new BDTextAreaContent.Point(1, 1));
        eq("", c.getSelectedText(), "empty selection");
    }

    static void reset() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "old", true);
        c.setText("new\ntext");
        eq("new\ntext", c.toString(), "setText");
        eq(2, c.linesNum(), "setText lines");
        check(!c.canUndo(), "setText clears undo");
        c.undo();
        eq("new\ntext", c.toString(), "undo after reset no-op");
    }

    static void caret() {
        BDTextAreaContent c = new BDTextAreaContent();
        c.insert(0, "abc\ndefgh", true);
        c.setCaretPosition(new BDTextAreaContent.Point(0, 2));
        c.caretDown(1);
        eq(1, c.getCaretPosition().paragraph(), "caret down para");
        eq(2, c.getCaretPosition().offset(), "caret down offset");
        c.caretEnd();
        eq(5, c.getCaretPosition().offset(), "caret end");
        c.caretStart();
        eq(0, c.getCaretPosition().offset(), "caret start");
    }

    static void perf() {
        BDTextAreaContent c = new BDTextAreaContent();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) sb.append("line ").append(i).append(" with some text\n");
        long t0 = System.nanoTime();
        c.insert(0, sb.toString(), false);
        long t1 = System.nanoTime();
        eq(5001, c.linesNum(), "perf lines");
        for (int i = 0; i < 2000; i++) {
            int idx = (i * 7919) % (c.length() + 1);
            c.insert(idx, "x", false);
        }
        long t2 = System.nanoTime();
        for (int i = 0; i < 500; i++) {
            int start = (i * 104729) % Math.max(1, c.length() - 10);
            c.delete(start, start + 5, false);
        }
        long t3 = System.nanoTime();
        System.out.printf("perf: bulkInsert=%.1fms typing2000=%.1fms delete500=%.1fms length=%d%n",
                (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6, c.length());
    }
}
