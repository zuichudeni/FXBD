package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 通用逐字符语法扫描器。
 *
 * <p>整个文本只扫描一次（O(n)），按行生成非重叠的 {@link BDToken.Range}。
 * 跨行结构（块注释、三引号字符串、代码围栏、YAML 块标量、CSV 引号字段等）
 * 通过 {@link LexState} 在行之间传递状态。</p>
 *
 * <p>本类不引用任何 JavaFX API，也不使用平台线程，可被后台线程安全调用：
 * 每个实例只服务一次 {@link #tokenize(String)} 调用，共享的
 * {@link SyntaxDefinition} 是不可变对象。</p>
 */
final class SyntaxTokenizer {

    private static final String OPERATOR_CHARS = "+-*/%=<>!&|^~?:;,.()[]{}@#\\";
    private static final Set<String> RAW_TEXT_TAGS = Set.of("script", "style", "textarea", "title");

    private final SyntaxDefinition definition;

    SyntaxTokenizer(SyntaxDefinition definition) {
        this.definition = definition;
    }

    List<BDToken<CommonTokenType>> tokenize(String text) {
        if (text == null || text.isEmpty() || definition.structure() == SyntaxDefinition.Structure.PLAIN) {
            return List.of();
        }
        List<BDToken<CommonTokenType>> result = new ArrayList<>();
        LexState state = new LexState();
        if (definition.structure() == SyntaxDefinition.Structure.CSV) {
            state.csvDelimiter = detectCsvDelimiter(text);
        }
        int length = text.length();
        int lineStart = 0;
        int paragraphIndex = 0;
        while (true) {
            int newline = text.indexOf('\n', lineStart);
            int lineEnd = newline < 0 ? length : newline;
            int contentEnd = lineEnd;
            if (contentEnd > lineStart && text.charAt(contentEnd - 1) == '\r') {
                contentEnd--;
            }
            List<TokenSpan> spans = new ArrayList<>();
            try {
                scan(text, lineStart, contentEnd, state, new Sink(spans, lineStart, contentEnd - lineStart));
            } catch (RuntimeException ignored) {
                // 高亮只是辅助功能：任何意外输入都不应影响编辑器主流程。
                spans.clear();
            }
            List<TokenSpan> normalized = normalize(spans, contentEnd - lineStart);
            if (!normalized.isEmpty()) {
                BDToken<CommonTokenType> token = new BDToken<>(paragraphIndex);
                for (TokenSpan span : normalized) {
                    token.addRange(span.type(), span.start(), span.end(), null);
                }
                result.add(token);
            }
            if (newline < 0) {
                break;
            }
            lineStart = newline + 1;
            paragraphIndex++;
        }
        return result;
    }

    private static List<TokenSpan> normalize(List<TokenSpan> spans, int limit) {
        if (spans.isEmpty()) {
            return List.of();
        }
        List<TokenSpan> sorted = new ArrayList<>(spans);
        sorted.sort(Comparator.comparingInt(TokenSpan::start));
        List<TokenSpan> result = new ArrayList<>(sorted.size());
        int lastEnd = 0;
        for (TokenSpan span : sorted) {
            int start = Math.max(span.start(), lastEnd);
            int end = Math.min(span.end(), limit);
            if (start < end) {
                result.add(new TokenSpan(span.type(), start, end));
                lastEnd = end;
            }
        }
        return result;
    }

    private void scan(String text, int start, int end, LexState state, Sink sink) {
        switch (definition.structure()) {
            case PLAIN -> {
                // 不做任何着色
            }
            case CODE -> scanCode(text, start, end, state, sink);
            case XML -> scanXml(text, start, end, state, sink);
            case MARKDOWN -> scanMarkdown(text, start, end, state, sink);
            case YAML -> scanYaml(text, start, end, state, sink);
            case PROPERTIES -> scanProperties(text, start, end, state, sink);
            case CSV -> scanCsv(text, start, end, state, sink);
            case DIFF -> scanDiff(text, start, end, sink);
            case LOG -> scanLog(text, start, end, sink);
        }
    }

    // ==================================================================
    // 通用代码
    // ==================================================================

    private void scanCode(String text, int start, int end, LexState state, Sink sink) {
        int i = start;
        if (state.inBlockComment) {
            int close = indexOf(text, start, end, definition.blockCommentEnd());
            if (close < 0) {
                sink.add(CommonTokenType.BLOCK_COMMENT, start, end);
                return;
            }
            int commentEnd = close + definition.blockCommentEnd().length();
            sink.add(CommonTokenType.BLOCK_COMMENT, start, commentEnd);
            state.inBlockComment = false;
            i = commentEnd;
        }
        if (state.multilineQuote != null) {
            QuoteScan scan = scanQuoteContent(text, start, end, state.multilineQuote);
            sink.add(CommonTokenType.STRING, start, scan.end());
            if (!scan.closed()) {
                return;
            }
            state.multilineQuote = null;
            i = scan.end();
        }

        while (i < end) {
            char c = text.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            if (definition.hasBlockComment() && matchesAt(text, i, end, definition.blockCommentStart())) {
                int commentStart = i + definition.blockCommentStart().length();
                int close = indexOf(text, commentStart, end, definition.blockCommentEnd());
                if (close < 0) {
                    sink.add(CommonTokenType.BLOCK_COMMENT, i, end);
                    state.inBlockComment = true;
                    return;
                }
                int commentEnd = close + definition.blockCommentEnd().length();
                sink.add(CommonTokenType.BLOCK_COMMENT, i, commentEnd);
                i = commentEnd;
                continue;
            }

            if (!definition.lineCommentWords().isEmpty() && isWordBoundaryBefore(text, i, start)
                    && matchesCommentWord(text, i, end)) {
                sink.add(CommonTokenType.LINE_COMMENT, i, end);
                return;
            }

            String lineComment = matchLineCommentInternal(text, i, end);
            if (lineComment != null) {
                sink.add(CommonTokenType.LINE_COMMENT, i, end);
                return;
            }
            if (definition.preprocessorDirectives() && c == '#' && onlySpacesBefore(text, start, i)) {
                int j = i + 1;
                int wordStart = j;
                while (j < end && isIdentPart(text.charAt(j))) {
                    j++;
                }
                if (j > wordStart) {
                    sink.add(CommonTokenType.KEYWORD, i, j);
                } else {
                    sink.add(CommonTokenType.OPERATOR, i, i + 1);
                }
                int next = skipSpaces(text, j, end);
                if (next < end && text.charAt(next) == '<') {
                    int close = text.indexOf('>', next + 1);
                    if (close >= 0 && close < end) {
                        sink.add(CommonTokenType.STRING, next, close + 1);
                        j = close + 1;
                    }
                }
                i = j;
                continue;
            }

            if (c == '$' || c == '%') {
                int variableEnd = scanVariable(text, i, end, sink);
                if (variableEnd > i) {
                    i = variableEnd;
                    continue;
                }
            }

            if (definition.annotationPrefix() != 0 && c == definition.annotationPrefix()
                    && i + 1 < end && isIdentStart(text.charAt(i + 1))) {
                int j = scanWord(text, i + 1, end, false);
                sink.add(CommonTokenType.ANNOTATION, i, j);
                i = j;
                continue;
            }

            SyntaxDefinition.Quote quote = matchQuote(text, i, end);
            if (quote != null) {
                QuoteScan scan = scanQuote(text, i, end, quote);
                if (scan.closed()) {
                    sink.add(CommonTokenType.STRING, i, scan.end());
                    i = scan.end();
                } else if (quote.multiline()) {
                    sink.add(CommonTokenType.STRING, i, end);
                    state.multilineQuote = quote;
                    return;
                } else {
                    sink.add(CommonTokenType.STRING, i, end);
                    return;
                }
                continue;
            }

            if (Character.isDigit(c)
                    || (c == '.' && i + 1 < end && Character.isDigit(text.charAt(i + 1)))) {
                int j = scanNumber(text, i, end);
                sink.add(CommonTokenType.NUMBER, i, j);
                i = j;
                continue;
            }

            if (isIdentStart(c)
                    || (definition.dollarIdentifiers() && c == '$'
                    && i + 1 < end && isIdentStart(text.charAt(i + 1)))) {
                int j = scanWord(text, i, end, definition.dollarIdentifiers());
                String word = text.substring(i, j);
                sink.add(classify(word), i, j);
                i = j;
                continue;
            }

            if (isOperatorChar(c)) {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }

            // 未知字符保持普通文本。
            i++;
        }
    }

    /**
     * 尝试在位置 {@code i} 扫描变量，返回扫描结束位置；未识别时返回 {@code i}。
     */
    private int scanVariable(String text, int i, int end, Sink sink) {
        char c = text.charAt(i);
        if (definition.variableStyle() == SyntaxDefinition.VariableStyle.DOLLAR && c == '$') {
            if (i + 1 >= end) {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                return i + 1;
            }
            char next = text.charAt(i + 1);
            if (next == '{') {
                int j = i + 2;
                int depth = 1;
                while (j < end) {
                    char ch = text.charAt(j);
                    if (ch == '{') {
                        depth++;
                    } else if (ch == '}') {
                        depth--;
                        if (depth == 0) {
                            j++;
                            break;
                        }
                    }
                    j++;
                }
                sink.add(CommonTokenType.VARIABLE, i, j);
                return j;
            }
            if (isIdentStart(next) || Character.isDigit(next)) {
                int j = i + 1;
                while (j < end && (Character.isLetterOrDigit(text.charAt(j)) || text.charAt(j) == '_')) {
                    j++;
                }
                sink.add(CommonTokenType.VARIABLE, i, j);
                return j;
            }
            if ("?#@*$!-".indexOf(next) >= 0) {
                sink.add(CommonTokenType.VARIABLE, i, i + 2);
                return i + 2;
            }
            sink.add(CommonTokenType.OPERATOR, i, i + 1);
            return i + 1;
        }

        if (definition.variableStyle() == SyntaxDefinition.VariableStyle.PERCENT && c == '%') {
            if (i + 1 >= end) {
                return i;
            }
            char next = text.charAt(i + 1);
            if (next == '%' || next == '*' || Character.isDigit(next)) {
                sink.add(CommonTokenType.VARIABLE, i, i + 2);
                return i + 2;
            }
            if (isIdentStart(next) || next == '~') {
                int j = i + 1;
                while (j < end && (Character.isLetterOrDigit(text.charAt(j)) || text.charAt(j) == '_'
                        || text.charAt(j) == '~' || text.charAt(j) == ',' || text.charAt(j) == ';'
                        || text.charAt(j) == '.')) {
                    j++;
                }
                if (j < end && text.charAt(j) == '%') {
                    sink.add(CommonTokenType.VARIABLE, i, j + 1);
                    return j + 1;
                }
            }
        }
        return i;
    }

    private CommonTokenType classify(String word) {
        if (definition.isKeyword(word)) {
            return CommonTokenType.KEYWORD;
        }
        if (definition.isType(word) || definition.looksLikeCapitalizedType(word)) {
            return CommonTokenType.TYPE;
        }
        return CommonTokenType.IDENTIFIER;
    }

    // ==================================================================
    // XML / HTML
    // ==================================================================

    private void scanXml(String text, int start, int end, LexState state, Sink sink) {
        int i = start;
        if (state.xmlComment) {
            int close = indexOf(text, start, end, "-->");
            if (close < 0) {
                sink.add(CommonTokenType.BLOCK_COMMENT, start, end);
                return;
            }
            sink.add(CommonTokenType.BLOCK_COMMENT, start, close + 3);
            state.xmlComment = false;
            i = close + 3;
        }
        if (state.xmlCdata) {
            int close = indexOf(text, start, end, "]]>");
            if (close < 0) {
                sink.add(CommonTokenType.STRING, start, end);
                return;
            }
            sink.add(CommonTokenType.STRING, start, close + 3);
            state.xmlCdata = false;
            i = close + 3;
        }
        if (state.xmlQuote != 0) {
            int close = indexOfChar(text, start, end, state.xmlQuote);
            if (close < 0) {
                sink.add(CommonTokenType.STRING, start, end);
                return;
            }
            sink.add(CommonTokenType.STRING, start, close + 1);
            state.xmlQuote = 0;
            state.xmlInTag = true;
            i = close + 1;
        }
        if (state.xmlInTag && i < end) {
            i = scanTagBody(text, i, end, state, sink);
        }

        while (i < end) {
            if (state.rawTextTag != null) {
                int close = indexOfIgnoreCase(text, i, end, "</" + state.rawTextTag);
                if (close < 0) {
                    return;
                }
                state.rawTextTag = null;
                i = close;
                continue;
            }
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (matchesAt(text, i, end, "<!--")) {
                int close = indexOf(text, i + 4, end, "-->");
                if (close < 0) {
                    sink.add(CommonTokenType.BLOCK_COMMENT, i, end);
                    state.xmlComment = true;
                    return;
                }
                sink.add(CommonTokenType.BLOCK_COMMENT, i, close + 3);
                i = close + 3;
                continue;
            }
            if (matchesAt(text, i, end, "<![CDATA[")) {
                int close = indexOf(text, i + 9, end, "]]>");
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    state.xmlCdata = true;
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 3);
                i = close + 3;
                continue;
            }
            if (matchesAt(text, i, end, "<?")) {
                sink.add(CommonTokenType.OPERATOR, i, i + 2);
                int j = i + 2;
                int nameStart = j;
                while (j < end && isTagNameChar(text.charAt(j))) {
                    j++;
                }
                if (j > nameStart) {
                    sink.add(CommonTokenType.TAG, nameStart, j);
                }
                state.xmlTagName = text.substring(nameStart, j);
                state.xmlClosingTag = false;
                state.xmlInTag = true;
                i = scanTagBody(text, j, end, state, sink);
                continue;
            }
            if (matchesAt(text, i, end, "<!")) {
                sink.add(CommonTokenType.OPERATOR, i, i + 2);
                int j = i + 2;
                int wordStart = j;
                while (j < end && Character.isLetter(text.charAt(j))) {
                    j++;
                }
                if (j > wordStart) {
                    sink.add(CommonTokenType.KEYWORD, wordStart, j);
                }
                state.xmlTagName = "";
                state.xmlClosingTag = false;
                state.xmlInTag = true;
                i = scanTagBody(text, j, end, state, sink);
                continue;
            }
            if (c == '<') {
                int j = i + 1;
                boolean closing = false;
                if (j < end && text.charAt(j) == '/') {
                    closing = true;
                    j++;
                }
                sink.add(CommonTokenType.OPERATOR, i, j);
                int nameStart = j;
                while (j < end && isTagNameChar(text.charAt(j))) {
                    j++;
                }
                if (j > nameStart) {
                    sink.add(CommonTokenType.TAG, nameStart, j);
                }
                state.xmlTagName = text.substring(nameStart, j);
                state.xmlClosingTag = closing;
                state.xmlInTag = true;
                i = scanTagBody(text, j, end, state, sink);
                continue;
            }
            // 标签之间的文本保持普通文本。
            i++;
        }
    }

    private int scanTagBody(String text, int start, int end, LexState state, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (matchesAt(text, i, end, "/>")) {
                sink.add(CommonTokenType.OPERATOR, i, i + 2);
                state.xmlInTag = false;
                // 自闭合标签不进入 raw text 模式（例如 <script src="x"/>）。
                state.xmlClosingTag = true;
                finishTag(state);
                return i + 2;
            }
            if (c == '?' && i + 1 < end && text.charAt(i + 1) == '>') {
                sink.add(CommonTokenType.OPERATOR, i, i + 2);
                state.xmlInTag = false;
                finishTag(state);
                return i + 2;
            }
            if (c == '>') {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                state.xmlInTag = false;
                finishTag(state);
                return i + 1;
            }
            if (c == '=') {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    state.xmlQuote = c;
                    return end;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            if (isTagNameChar(c)) {
                int j = i + 1;
                while (j < end && isTagNameChar(text.charAt(j))) {
                    j++;
                }
                sink.add(CommonTokenType.ATTRIBUTE, i, j);
                i = j;
                continue;
            }
            sink.add(CommonTokenType.OPERATOR, i, i + 1);
            i++;
        }
        return i;
    }

    private static void finishTag(LexState state) {
        if (!state.xmlClosingTag) {
            String name = state.xmlTagName == null ? "" : state.xmlTagName.toLowerCase(Locale.ROOT);
            if (RAW_TEXT_TAGS.contains(name)) {
                state.rawTextTag = name;
            }
        }
        state.xmlTagName = "";
        state.xmlClosingTag = false;
    }

    // ==================================================================
    // Markdown
    // ==================================================================

    private void scanMarkdown(String text, int start, int end, LexState state, Sink sink) {
        int p = skipSpaces(text, start, end);
        if (state.markdownFence != null) {
            int run = countRun(text, p, end, state.markdownFence.charAt(0));
            if (run >= state.markdownFence.length()) {
                sink.add(CommonTokenType.CODE_FENCE, p, p + run);
                state.markdownFence = null;
            } else {
                sink.add(CommonTokenType.CODE, start, end);
            }
            return;
        }
        if (p >= end) {
            return;
        }
        int hashes = countRun(text, p, end, '#');
        if (hashes >= 1 && hashes <= 6 && (p + hashes >= end || Character.isWhitespace(text.charAt(p + hashes)))) {
            sink.add(CommonTokenType.HEADING, p, end);
            return;
        }
        char first = text.charAt(p);
        if (first == '`' || first == '~') {
            int run = countRun(text, p, end, first);
            if (run >= 3) {
                sink.add(CommonTokenType.CODE_FENCE, p, end);
                state.markdownFence = String.valueOf(first).repeat(run);
                return;
            }
        }
        if ((first == '-' || first == '*' || first == '+')
                && p + 1 < end && Character.isWhitespace(text.charAt(p + 1))) {
            sink.add(CommonTokenType.LIST_MARKER, p, p + 1);
            scanMarkdownInline(text, skipSpaces(text, p + 1, end), end, sink);
            return;
        }
        if (Character.isDigit(first)) {
            int j = p;
            while (j < end && Character.isDigit(text.charAt(j))) {
                j++;
            }
            if (j < end && (text.charAt(j) == '.' || text.charAt(j) == ')')
                    && j + 1 < end && Character.isWhitespace(text.charAt(j + 1))) {
                sink.add(CommonTokenType.LIST_MARKER, p, j + 1);
                scanMarkdownInline(text, skipSpaces(text, j + 1, end), end, sink);
                return;
            }
        }
        scanMarkdownInline(text, start, end, sink);
    }

    private void scanMarkdownInline(String text, int start, int end, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (c == '`') {
                int run = countRun(text, i, end, '`');
                int close = findRun(text, i + run, end, '`', run);
                if (close >= 0) {
                    sink.add(CommonTokenType.CODE, i, close + run);
                    i = close + run;
                } else {
                    sink.add(CommonTokenType.OPERATOR, i, i + run);
                    i += run;
                }
                continue;
            }
            if (c == '!' && i + 1 < end && text.charAt(i + 1) == '[') {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '[') {
                int close = text.indexOf(']', i + 1);
                if (close >= 0 && close < end) {
                    sink.add(CommonTokenType.OPERATOR, i, i + 1);
                    sink.add(CommonTokenType.OPERATOR, close, close + 1);
                    int after = close + 1;
                    if (after < end && text.charAt(after) == '(') {
                        int closeParen = findClosingParen(text, after + 1, end);
                        if (closeParen >= 0) {
                            sink.add(CommonTokenType.LINK, after + 1, closeParen);
                            i = closeParen + 1;
                            continue;
                        }
                    } else if (after < end && text.charAt(after) == '[') {
                        int refClose = text.indexOf(']', after + 1);
                        if (refClose >= 0 && refClose < end) {
                            sink.add(CommonTokenType.LINK, after + 1, refClose);
                            i = refClose + 1;
                            continue;
                        }
                    }
                    i = close + 1;
                    continue;
                }
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '<') {
                int close = text.indexOf('>', i + 1);
                if (close >= 0 && close < end) {
                    sink.add(CommonTokenType.LINK, i, close + 1);
                    i = close + 1;
                    continue;
                }
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '*' || c == '_' || c == '~' || c == '>' || c == '=') {
                int run = countRun(text, i, end, c);
                sink.add(CommonTokenType.OPERATOR, i, i + run);
                i += run;
                continue;
            }
            if (c == '\\' && i + 1 < end) {
                sink.add(CommonTokenType.OPERATOR, i, i + 2);
                i += 2;
                continue;
            }
            i++;
        }
    }

    // ==================================================================
    // YAML
    // ==================================================================

    private void scanYaml(String text, int start, int end, LexState state, Sink sink) {
        int p = skipSpaces(text, start, end);
        int indent = p - start;
        if (state.yamlBlockScalar) {
            if (p >= end || indent > state.yamlBlockScalarIndent) {
                sink.add(CommonTokenType.CODE, p, end);
                return;
            }
            state.yamlBlockScalar = false;
        }
        if (p >= end) {
            return;
        }
        char c = text.charAt(p);
        if (c == '#') {
            sink.add(CommonTokenType.LINE_COMMENT, p, end);
            return;
        }
        if ((matchesAt(text, p, end, "---") || matchesAt(text, p, end, "..."))
                && isYamlDocumentMarkerTail(text, p + 3, end)) {
            sink.add(CommonTokenType.KEYWORD, p, p + 3);
            int after = skipSpaces(text, p + 3, end);
            if (after < end && text.charAt(after) == '#') {
                sink.add(CommonTokenType.LINE_COMMENT, after, end);
            }
            return;
        }
        int i = p;
        while (i < end && text.charAt(i) == '-'
                && (i + 1 >= end || Character.isWhitespace(text.charAt(i + 1)))) {
            sink.add(CommonTokenType.LIST_MARKER, i, i + 1);
            i = skipSpaces(text, i + 1, end);
        }
        if (i >= end) {
            return;
        }
        if (text.charAt(i) == '#') {
            sink.add(CommonTokenType.LINE_COMMENT, i, end);
            return;
        }
        int colon = findYamlKeyColon(text, i, end);
        if (colon >= 0) {
            int keyEnd = trimEnd(text, i, colon);
            if (keyEnd > i) {
                sink.add(CommonTokenType.KEY, i, keyEnd);
            }
            sink.add(CommonTokenType.OPERATOR, colon, colon + 1);
            scanYamlValue(text, skipSpaces(text, colon + 1, end), end, indent, state, sink);
            return;
        }
        scanYamlValue(text, i, end, indent, state, sink);
    }

    private static int findYamlKeyColon(String text, int from, int end) {
        int i = from;
        char first = text.charAt(i);
        if (first == '"' || first == '\'') {
            int close = indexOfChar(text, i + 1, end, first);
            if (close < 0) {
                return -1;
            }
            int p = skipSpaces(text, close + 1, end);
            return (p < end && text.charAt(p) == ':') ? p : -1;
        }
        while (i < end) {
            char c = text.charAt(i);
            if (c == '#') {
                if (i == from || Character.isWhitespace(text.charAt(i - 1))) {
                    return -1;
                }
            }
            if (c == '[' || c == ']' || c == '{' || c == '}') {
                return -1;
            }
            if (c == ':' && (i + 1 >= end || Character.isWhitespace(text.charAt(i + 1)))) {
                return i;
            }
            i++;
        }
        return -1;
    }

    private void scanYamlValue(String text, int start, int end, int indent, LexState state, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (c == '#') {
                sink.add(CommonTokenType.LINE_COMMENT, i, end);
                return;
            }
            if (c == '|' || c == '>') {
                int j = i + 1;
                while (j < end && (text.charAt(j) == '+' || text.charAt(j) == '-'
                        || Character.isDigit(text.charAt(j)))) {
                    j++;
                }
                sink.add(CommonTokenType.OPERATOR, i, j);
                state.yamlBlockScalar = true;
                state.yamlBlockScalarIndent = indent;
                return;
            }
            if (c == '&' || c == '*' || c == '!') {
                int j = i + 1;
                while (j < end && (isIdentPart(text.charAt(j)) || text.charAt(j) == '!'
                        || text.charAt(j) == '.' || text.charAt(j) == '-')) {
                    j++;
                }
                sink.add(CommonTokenType.ATTRIBUTE, i, j);
                i = j;
                continue;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            if (c == '[' || c == '{') {
                scanYamlFlow(text, i, end, sink);
                return;
            }
            int comment = findYamlComment(text, i, end);
            int valueEnd = comment < 0 ? end : comment;
            int trimmed = trimEnd(text, i, valueEnd);
            if (trimmed > i) {
                String scalar = text.substring(i, trimmed);
                CommonTokenType type = yamlScalarType(scalar);
                if (type != null) {
                    sink.add(type, i, trimmed);
                }
            }
            if (comment >= 0) {
                sink.add(CommonTokenType.LINE_COMMENT, comment, end);
            }
            return;
        }
    }

    private CommonTokenType yamlScalarType(String scalar) {
        if (definition.isKeyword(scalar) || "~".equals(scalar)) {
            return CommonTokenType.KEYWORD;
        }
        return isNumberLiteral(scalar) ? CommonTokenType.NUMBER : null;
    }

    private static int findYamlComment(String text, int from, int end) {
        int i = from;
        while (i < end) {
            if (text.charAt(i) == '#' && (i == from || Character.isWhitespace(text.charAt(i - 1)))) {
                return i;
            }
            i++;
        }
        return -1;
    }

    private void scanYamlFlow(String text, int start, int end, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (c == '#') {
                sink.add(CommonTokenType.LINE_COMMENT, i, end);
                return;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            if (c == ',') {
                sink.add(CommonTokenType.SEPARATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '[' || c == ']' || c == '{' || c == '}' || c == ':') {
                sink.add(CommonTokenType.OPERATOR, i, i + 1);
                i++;
                continue;
            }
            if (Character.isDigit(c)
                    || (c == '-' && i + 1 < end && Character.isDigit(text.charAt(i + 1)))) {
                int j = scanNumber(text, i, end);
                sink.add(CommonTokenType.NUMBER, i, j);
                i = j;
                continue;
            }
            if (isIdentStart(c)) {
                int j = scanWord(text, i, end, false);
                String word = text.substring(i, j);
                if (definition.isKeyword(word)) {
                    sink.add(CommonTokenType.KEYWORD, i, j);
                }
                i = j;
                continue;
            }
            i++;
        }
    }

    // ==================================================================
    // Properties / INI / TOML
    // ==================================================================

    private void scanProperties(String text, int start, int end, LexState state, Sink sink) {
        int p = skipSpaces(text, start, end);
        if (state.propertiesContinuation) {
            scanPropertyValue(text, p, end, sink);
            state.propertiesContinuation = definition.backslashContinuation()
                    && endsWithOddBackslash(text, start, end);
            return;
        }
        if (p >= end) {
            return;
        }
        char c = text.charAt(p);
        if (isPropertyComment(c)) {
            sink.add(CommonTokenType.LINE_COMMENT, p, end);
            return;
        }
        if (definition.iniSections() && c == '[') {
            int close = text.indexOf(']', p + 1);
            if (close >= 0 && close < end) {
                sink.add(CommonTokenType.KEY, p, close + 1);
                int after = skipSpaces(text, close + 1, end);
                if (after < end && isPropertyComment(text.charAt(after))) {
                    sink.add(CommonTokenType.LINE_COMMENT, after, end);
                }
                return;
            }
        }
        int separator = findPropertySeparator(text, p, end);
        if (separator < 0) {
            return;
        }
        int keyEnd = trimEnd(text, p, separator);
        if (keyEnd > p) {
            sink.add(CommonTokenType.KEY, p, keyEnd);
        }
        sink.add(CommonTokenType.OPERATOR, separator, separator + 1);
        scanPropertyValue(text, skipSpaces(text, separator + 1, end), end, sink);
        if (definition.backslashContinuation() && endsWithOddBackslash(text, start, end)) {
            state.propertiesContinuation = true;
        }
    }

    private boolean isPropertyComment(char c) {
        if (c == '#') {
            return true;
        }
        for (String prefix : definition.lineComments()) {
            if (prefix.length() == 1 && prefix.charAt(0) == c) {
                return true;
            }
        }
        return false;
    }

    private static int findPropertySeparator(String text, int from, int end) {
        int i = from;
        while (i < end) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
                continue;
            }
            if ((c == '#' || c == '!' || c == ';')
                    && (i == from || Character.isWhitespace(text.charAt(i - 1)))) {
                return -1;
            }
            if (c == '=' || c == ':') {
                return i;
            }
            i++;
        }
        return -1;
    }

    private void scanPropertyValue(String text, int start, int end, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if ((c == '#' || c == '!' || c == ';')
                    && (i == start || Character.isWhitespace(text.charAt(i - 1)))) {
                sink.add(CommonTokenType.LINE_COMMENT, i, end);
                return;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            if (c == ',') {
                sink.add(CommonTokenType.SEPARATOR, i, i + 1);
                i++;
                continue;
            }
            if (Character.isDigit(c)
                    || (c == '-' && i + 1 < end && Character.isDigit(text.charAt(i + 1)))) {
                int j = scanNumber(text, i, end);
                sink.add(CommonTokenType.NUMBER, i, j);
                i = j;
                continue;
            }
            if (isIdentStart(c)) {
                int j = scanWord(text, i, end, false);
                if (definition.isKeyword(text.substring(i, j))) {
                    sink.add(CommonTokenType.KEYWORD, i, j);
                }
                i = j;
                continue;
            }
            i++;
        }
    }

    private static boolean endsWithOddBackslash(String text, int start, int end) {
        int count = 0;
        for (int i = end - 1; i >= start && text.charAt(i) == '\\'; i--) {
            count++;
        }
        return (count & 1) == 1;
    }

    // ==================================================================
    // CSV / TSV
    // ==================================================================

    private static char detectCsvDelimiter(String text) {
        int end = text.length();
        int newline = text.indexOf('\n');
        if (newline >= 0) {
            end = newline;
        }
        int commas = 0;
        int tabs = 0;
        int semicolons = 0;
        boolean quoted = false;
        for (int i = 0; i < end; i++) {
            char c = text.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (!quoted) {
                if (c == ',') {
                    commas++;
                } else if (c == '\t') {
                    tabs++;
                } else if (c == ';') {
                    semicolons++;
                }
            }
        }
        if (tabs > commas && tabs >= semicolons) {
            return '\t';
        }
        if (semicolons > commas && semicolons > tabs) {
            return ';';
        }
        return ',';
    }

    private void scanCsv(String text, int start, int end, LexState state, Sink sink) {
        char delimiter = state.csvDelimiter == 0 ? definition.csvDelimiter() : state.csvDelimiter;
        int i = start;
        while (i < end) {
            if (state.csvInQuote) {
                int j = i;
                boolean closed = false;
                char quote = state.csvQuote;
                while (j < end) {
                    char c = text.charAt(j);
                    if (c == quote) {
                        if (j + 1 < end && text.charAt(j + 1) == quote) {
                            j += 2;
                            continue;
                        }
                        j++;
                        closed = true;
                        break;
                    }
                    j++;
                }
                sink.add(CommonTokenType.STRING, i, j);
                if (!closed) {
                    return;
                }
                state.csvInQuote = false;
                i = j;
                continue;
            }
            char c = text.charAt(i);
            if (c == delimiter) {
                sink.add(CommonTokenType.SEPARATOR, i, i + 1);
                i++;
                continue;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    state.csvInQuote = true;
                    state.csvQuote = c;
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            i++;
        }
    }

    // ==================================================================
    // Diff
    // ==================================================================

    private static void scanDiff(String text, int start, int end, Sink sink) {
        int p = skipSpaces(text, start, end);
        if (p >= end) {
            return;
        }
        if (matchesAt(text, p, end, "@@")) {
            sink.add(CommonTokenType.HUNK, p, end);
            return;
        }
        if (matchesAt(text, p, end, "+++") || matchesAt(text, p, end, "---")) {
            sink.add(CommonTokenType.KEY, p, end);
            return;
        }
        if (matchesAt(text, p, end, "diff ") || matchesAt(text, p, end, "index ")
                || matchesAt(text, p, end, "new file") || matchesAt(text, p, end, "deleted file")
                || matchesAt(text, p, end, "rename ") || matchesAt(text, p, end, "similarity ")) {
            sink.add(CommonTokenType.KEY, p, end);
            return;
        }
        char c = text.charAt(p);
        if (c == '+') {
            sink.add(CommonTokenType.INSERTED, p, end);
        } else if (c == '-' || c == '!') {
            sink.add(CommonTokenType.DELETED, p, end);
        }
    }

    // ==================================================================
    // 日志
    // ==================================================================

    private void scanLog(String text, int start, int end, Sink sink) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (Character.isDigit(c)) {
                int j = scanNumber(text, i, end);
                sink.add(CommonTokenType.NUMBER, i, j);
                i = j;
                continue;
            }
            if (isIdentStart(c)) {
                int j = scanWord(text, i, end, false);
                if (definition.isKeyword(text.substring(i, j))) {
                    sink.add(CommonTokenType.KEYWORD, i, j);
                }
                i = j;
                continue;
            }
            if (c == '"' || c == '\'') {
                int close = indexOfChar(text, i + 1, end, c);
                if (close < 0) {
                    sink.add(CommonTokenType.STRING, i, end);
                    return;
                }
                sink.add(CommonTokenType.STRING, i, close + 1);
                i = close + 1;
                continue;
            }
            i++;
        }
    }

    // ==================================================================
    // 字符工具
    // ==================================================================

    private static boolean isIdentStart(char c) {
        return Character.isLetter(c) || c == '_';
    }

    private static boolean isIdentPart(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static boolean isTagNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == ':' || c == '-' || c == '.';
    }

    private static boolean isOperatorChar(char c) {
        return OPERATOR_CHARS.indexOf(c) >= 0;
    }

    private static boolean isWordBoundaryBefore(String text, int index, int lineStart) {
        return index <= lineStart || !isIdentPart(text.charAt(index - 1));
    }

    private static int scanWord(String text, int start, int end, boolean dollar) {
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_' || (dollar && c == '$')) {
                i++;
            } else {
                break;
            }
        }
        return i;
    }

    private static int scanNumber(String text, int start, int end) {
        int i = start;
        if (text.charAt(i) == '0' && i + 1 < end) {
            char next = Character.toLowerCase(text.charAt(i + 1));
            if (next == 'x' || next == 'b' || next == 'o') {
                i += 2;
                while (i < end && (Character.isLetterOrDigit(text.charAt(i)) || text.charAt(i) == '_')) {
                    i++;
                }
                return i;
            }
        }
        while (i < end && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '_')) {
            i++;
        }
        if (i < end && text.charAt(i) == '.' && i + 1 < end && Character.isDigit(text.charAt(i + 1))) {
            i++;
            while (i < end && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '_')) {
                i++;
            }
        }
        if (i < end) {
            char exponent = text.charAt(i);
            if (exponent == 'e' || exponent == 'E' || exponent == 'p' || exponent == 'P') {
                int j = i + 1;
                if (j < end && (text.charAt(j) == '+' || text.charAt(j) == '-')) {
                    j++;
                }
                if (j < end && Character.isDigit(text.charAt(j))) {
                    i = j;
                    while (i < end && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '_')) {
                        i++;
                    }
                }
            }
        }
        // 数字后缀：42L、1.0f、10u、0xFFL 等
        while (i < end && (Character.isLetter(text.charAt(i)) || text.charAt(i) == '_')) {
            i++;
        }
        return i;
    }

    private static boolean isNumberLiteral(String value) {
        if (value.isEmpty()) {
            return false;
        }
        int i = 0;
        char first = value.charAt(0);
        if (first == '+' || first == '-') {
            i = 1;
        }
        boolean digit = false;
        boolean dot = false;
        for (; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isDigit(c)) {
                digit = true;
            } else if (c == '.' && !dot) {
                dot = true;
            } else if (c == 'e' || c == 'E') {
                // 允许科学计数法
            } else if ((c == '+' || c == '-') && i > 0
                    && (value.charAt(i - 1) == 'e' || value.charAt(i - 1) == 'E')) {
                // 指数符号
            } else {
                return false;
            }
        }
        return digit;
    }

    private SyntaxDefinition.Quote matchQuote(String text, int index, int end) {
        for (SyntaxDefinition.Quote quote : definition.quotes()) {
            if (matchesAt(text, index, end, quote.open())) {
                return quote;
            }
        }
        return null;
    }

    private static QuoteScan scanQuote(String text, int quoteStart, int end, SyntaxDefinition.Quote quote) {
        return scanQuoteContent(text, quoteStart + quote.open().length(), end, quote);
    }

    private static QuoteScan scanQuoteContent(String text, int from, int end, SyntaxDefinition.Quote quote) {
        int i = from;
        while (i < end) {
            char c = text.charAt(i);
            if (quote.escapes() && c == '\\') {
                i += 2;
                continue;
            }
            if (matchesAt(text, i, end, quote.close())) {
                return new QuoteScan(i + quote.close().length(), true);
            }
            i++;
        }
        return new QuoteScan(end, false);
    }

    private String matchLineCommentInternal(String text, int index, int end) {
        for (String prefix : definition.lineComments()) {
            if (!prefix.isEmpty() && matchesAt(text, index, end, prefix)) {
                return prefix;
            }
        }
        return null;
    }

    private boolean matchesCommentWord(String text, int index, int end) {
        for (String word : definition.lineCommentWords()) {
            if (matchesAtIgnoreCase(text, index, end, word)) {
                int after = index + word.length();
                if (after >= end || !isIdentPart(text.charAt(after))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesAt(String text, int index, int end, String needle) {
        return needle != null && index >= 0 && index + needle.length() <= end
                && text.regionMatches(false, index, needle, 0, needle.length());
    }

    private static boolean matchesAtIgnoreCase(String text, int index, int end, String needle) {
        return needle != null && index >= 0 && index + needle.length() <= end
                && text.regionMatches(true, index, needle, 0, needle.length());
    }

    private static int indexOf(String text, int from, int end, String needle) {
        if (needle == null || needle.isEmpty() || from >= end) {
            return -1;
        }
        int found = text.indexOf(needle, Math.max(0, from));
        return found >= 0 && found + needle.length() <= end ? found : -1;
    }

    private static int indexOfChar(String text, int from, int end, char c) {
        if (from >= end) {
            return -1;
        }
        int found = text.indexOf(c, Math.max(0, from));
        return found >= 0 && found < end ? found : -1;
    }

    private static int indexOfIgnoreCase(String text, int from, int end, String needle) {
        int limit = end - needle.length();
        for (int i = Math.max(0, from); i <= limit; i++) {
            if (text.regionMatches(true, i, needle, 0, needle.length())) {
                return i;
            }
        }
        return -1;
    }

    private static int skipSpaces(String text, int from, int end) {
        int i = from;
        while (i < end && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
            i++;
        }
        return i;
    }

    private static boolean onlySpacesBefore(String text, int start, int index) {
        for (int i = start; i < index; i++) {
            char c = text.charAt(i);
            if (c != ' ' && c != '\t') {
                return false;
            }
        }
        return true;
    }

    /** YAML 文档标记（---/...）之后只允许空白或注释。 */
    private static boolean isYamlDocumentMarkerTail(String text, int from, int end) {
        int i = skipSpaces(text, from, end);
        return i >= end || text.charAt(i) == '#';
    }

    private static int trimEnd(String text, int start, int end) {
        int i = end;
        while (i > start && Character.isWhitespace(text.charAt(i - 1))) {
            i--;
        }
        return i;
    }

    private static int countRun(String text, int from, int end, char c) {
        int i = from;
        while (i < end && text.charAt(i) == c) {
            i++;
        }
        return i - from;
    }

    private static int findRun(String text, int from, int end, char c, int length) {
        int i = from;
        while (i < end) {
            if (text.charAt(i) == c) {
                int run = countRun(text, i, end, c);
                if (run == length) {
                    return i;
                }
                i += run;
            } else {
                i++;
            }
        }
        return -1;
    }

    private static int findClosingParen(String text, int from, int end) {
        int depth = 1;
        int i = from;
        while (i < end) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
                continue;
            }
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
            i++;
        }
        return -1;
    }

    // ==================================================================
    // 内部类型
    // ==================================================================

    private record TokenSpan(CommonTokenType type, int start, int end) {
    }

    private record QuoteScan(int end, boolean closed) {
    }

    private static final class Sink {
        private final List<TokenSpan> spans;
        private final int base;
        private final int limit;

        private Sink(List<TokenSpan> spans, int base, int limit) {
            this.spans = spans;
            this.base = base;
            this.limit = limit;
        }

        private void add(CommonTokenType type, int absStart, int absEnd) {
            if (type == null) {
                return;
            }
            int start = Math.max(base, absStart);
            int end = Math.min(base + limit, absEnd);
            if (start < end) {
                spans.add(new TokenSpan(type, start - base, end - base));
            }
        }
    }

    private static final class LexState {
        private boolean inBlockComment;
        private SyntaxDefinition.Quote multilineQuote;

        private boolean xmlComment;
        private boolean xmlCdata;
        private boolean xmlInTag;
        private char xmlQuote;
        private String xmlTagName = "";
        private boolean xmlClosingTag;
        private String rawTextTag;

        private String markdownFence;

        private boolean yamlBlockScalar;
        private int yamlBlockScalarIndent;

        private boolean propertiesContinuation;

        private boolean csvInQuote;
        private char csvQuote = '"';
        private char csvDelimiter;
    }
}
