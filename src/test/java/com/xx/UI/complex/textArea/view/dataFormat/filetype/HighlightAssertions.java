package com.xx.UI.complex.textArea.view.dataFormat.filetype;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.CommonTokenType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试辅助方法。只依赖通用分析器，不创建 JavaFX 控件、不初始化 JavaFX Toolkit。
 */
public final class HighlightAssertions {

    private HighlightAssertions() {
    }

    /** 一条带原文的 token 范围，方便断言 token 文本。 */
    public record Token(int paragraph, int start, int end, CommonTokenType type, String text) {
    }

    /** 使用通用分析器（不是 ANTLR）分析文本。 */
    public static List<BDToken<CommonTokenType>> analyze(BDTextFileType fileType, String source) {
        assertNotNull(fileType, "fileType");
        assertNotNull(source, "source");
        return new BDCommonTextAnalyse(fileType).getBDToken(source);
    }

    /** 把 BDToken 展开为带原文的 token 列表。 */
    public static List<Token> flatten(String source, List<BDToken<CommonTokenType>> tokens) {
        String[] lines = source.split("\n", -1);
        List<Token> result = new ArrayList<>();
        for (BDToken<CommonTokenType> token : tokens) {
            assertNotNull(token, "token");
            int paragraph = token.getParagraphIndex();
            assertTrue(paragraph >= 0 && paragraph < lines.length,
                    () -> "paragraph index out of bounds: " + paragraph + ", lines=" + lines.length);
            String line = lines[paragraph];
            for (BDToken.Range<CommonTokenType> range : token.getRanges()) {
                assertNotNull(range.type(), "range type");
                assertTrue(range.start() >= 0, "range start must be >= 0");
                assertTrue(range.end() <= line.length(), "range end exceeds line length");
                assertTrue(range.start() < range.end(), "range must not be empty");
                result.add(new Token(paragraph, range.start(), range.end(), range.type(),
                        line.substring(range.start(), range.end())));
            }
        }
        return result;
    }

    /**
     * 断言 token 全部落在对应行内、非空、互不重叠，并且不包含 CRLF 的 {@code \r}。
     */
    public static void assertValid(String source, List<Token> tokens) {
        String[] lines = source.split("\n", -1);
        Map<Integer, List<Token>> byParagraph = new HashMap<>();
        for (Token token : tokens) {
            assertTrue(token.paragraph() >= 0 && token.paragraph() < lines.length,
                    () -> "paragraph index out of range: " + token.paragraph());
            String line = lines[token.paragraph()];
            int contentLength = line.length();
            if (contentLength > 0 && line.charAt(contentLength - 1) == '\r') {
                contentLength--;
            }
            final int maxContentLength = contentLength;
            assertTrue(token.start() >= 0, () -> "negative start: " + token);
            assertTrue(token.end() <= maxContentLength,
                    () -> "token ends past line content: " + token + " (content length " + maxContentLength + ")");
            assertTrue(token.start() < token.end(), () -> "empty token: " + token);
            assertEquals(line.substring(token.start(), token.end()), token.text(),
                    () -> "token text does not match source: " + token);
            assertTrue(!token.text().contains("\r"), "token must not contain CR");
            byParagraph.computeIfAbsent(token.paragraph(), ignored -> new ArrayList<>()).add(token);
        }
        for (Map.Entry<Integer, List<Token>> entry : byParagraph.entrySet()) {
            List<Token> list = new ArrayList<>(entry.getValue());
            list.sort(Comparator.comparingInt(Token::start));
            int previousEnd = 0;
            for (Token token : list) {
                assertTrue(token.start() >= previousEnd,
                        () -> "overlapping tokens in paragraph " + entry.getKey() + ": " + list);
                previousEnd = token.end();
            }
        }
    }

    /** 断言存在指定类型且文本完全相同的 token。 */
    public static void assertHas(List<Token> tokens, CommonTokenType type, String expectedText) {
        assertTrue(tokens.stream().anyMatch(t -> t.type() == type && t.text().equals(expectedText)),
                () -> "expected token " + type + " \"" + expectedText + "\", got: " + tokens);
    }

    /** 断言存在指定类型且文本包含给定片段的 token。 */
    public static void assertHasContaining(List<Token> tokens, CommonTokenType type, String fragment) {
        assertTrue(tokens.stream().anyMatch(t -> t.type() == type && t.text().contains(fragment)),
                () -> "expected token " + type + " containing \"" + fragment + "\", got: " + tokens);
    }

    /** 断言不存在指定类型的 token。 */
    public static void assertNoType(List<Token> tokens, CommonTokenType type) {
        assertTrue(tokens.stream().noneMatch(t -> t.type() == type),
                () -> "did not expect token type " + type + ", got: " + tokens);
    }
}
