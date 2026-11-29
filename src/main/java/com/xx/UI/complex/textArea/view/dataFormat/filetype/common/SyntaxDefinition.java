package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 通用语法高亮的声明式配置。
 *
 * <p>一个 {@code SyntaxDefinition} 描述一种语言的：注释、字符串定界符、关键字、
 * 类型名、注解前缀、变量风格以及结构模式（代码/XML/Markdown/...）。
 * 实例不可变，可被多个线程共享；{@link BDCommonTextAnalyse} 只读取该配置，
 * 因此可以安全地在后台线程中调用。</p>
 */
public final class SyntaxDefinition {

    /**
     * 高亮所使用的结构模式。大部分语言使用 {@link #CODE}；
     * XML/HTML、Markdown、YAML、Properties/INI/TOML、CSV、Diff、日志各有专用扫描器。
     */
    public enum Structure {
        /** 不做任何着色（Plain Text）。 */
        PLAIN,
        /** 通用代码：关键字/字符串/注释/数字/操作符。 */
        CODE,
        /** XML/HTML 标签、属性。 */
        XML,
        /** Markdown 标题、代码围栏、链接、列表。 */
        MARKDOWN,
        /** YAML 键值、列表、注释。 */
        YAML,
        /** Properties/INI/TOML 键值、注释、节。 */
        PROPERTIES,
        /** CSV/TSV 字段与分隔符。 */
        CSV,
        /** unified diff。 */
        DIFF,
        /** 日志文本（级别关键字、数字、字符串）。 */
        LOG
    }

    /** 变量风格。 */
    public enum VariableStyle {
        /** 不识别变量。 */
        NONE,
        /** {@code $NAME} / {@code ${NAME}} / {@code $1}（Shell、PHP、Properties）。 */
        DOLLAR,
        /** {@code %NAME%}（Windows 批处理）。 */
        PERCENT
    }

    /**
     * 字符串定界符配置。{@code open}/{@code close} 可以不同（如 Lua 的 {@code [[...]]}），
     * {@code escapes} 表示反斜杠转义，{@code multiline} 表示允许跨行（未闭合时会延续到下一行）。
     */
    public record Quote(String open, String close, boolean escapes, boolean multiline) {
        public Quote {
            if (open == null || open.isEmpty()) {
                throw new IllegalArgumentException("quote open cannot be null or empty");
            }
            if (close == null || close.isEmpty()) {
                throw new IllegalArgumentException("quote close cannot be null or empty");
            }
        }

        public static Quote of(String open, String close, boolean escapes, boolean multiline) {
            return new Quote(open, close, escapes, multiline);
        }

        public static Quote of(char delimiter) {
            String text = String.valueOf(delimiter);
            return new Quote(text, text, true, false);
        }
    }

    private final BDTextFileType fileType;
    private final String displayName;
    private final Structure structure;
    private final List<String> lineComments;
    private final Set<String> lineCommentWords;
    private final String blockCommentStart;
    private final String blockCommentEnd;
    private final List<Quote> quotes;
    private final Set<String> keywords;
    private final Set<String> types;
    private final char annotationPrefix;
    private final VariableStyle variableStyle;
    private final boolean caseInsensitiveKeywords;
    private final boolean capitalizedTypes;
    private final boolean preprocessorDirectives;
    private final boolean dollarIdentifiers;
    private final boolean iniSections;
    private final boolean backslashContinuation;
    private final char csvDelimiter;

    private SyntaxDefinition(Builder builder) {
        this.fileType = builder.fileType;
        this.displayName = builder.displayName != null
                ? builder.displayName
                : (builder.fileType != null ? builder.fileType.displayName() : "Custom");
        this.structure = builder.structure;
        this.lineComments = List.copyOf(builder.lineComments);
        this.lineCommentWords = Collections.unmodifiableSet(new LinkedHashSet<>(builder.lineCommentWords));
        this.blockCommentStart = builder.blockCommentStart;
        this.blockCommentEnd = builder.blockCommentEnd;
        if ((blockCommentStart == null) != (blockCommentEnd == null)) {
            throw new IllegalStateException("blockCommentStart and blockCommentEnd must be both set or both null");
        }
        this.quotes = List.copyOf(builder.quotes);
        this.caseInsensitiveKeywords = builder.caseInsensitiveKeywords;
        this.keywords = normalizeWords(builder.keywords, caseInsensitiveKeywords);
        this.types = normalizeWords(builder.types, caseInsensitiveKeywords);
        this.annotationPrefix = builder.annotationPrefix;
        this.variableStyle = builder.variableStyle;
        this.capitalizedTypes = builder.capitalizedTypes;
        this.preprocessorDirectives = builder.preprocessorDirectives;
        this.dollarIdentifiers = builder.dollarIdentifiers;
        this.iniSections = builder.iniSections;
        this.backslashContinuation = builder.backslashContinuation;
        this.csvDelimiter = builder.csvDelimiter;
    }

    private static Set<String> normalizeWords(Set<String> words, boolean lowerCase) {
        if (words.isEmpty()) {
            return Set.of();
        }
        LinkedHashSet<String> result = new LinkedHashSet<>(words.size());
        for (String word : words) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            result.add(lowerCase ? word.toLowerCase(Locale.ROOT) : word);
        }
        return Collections.unmodifiableSet(result);
    }

    public static Builder builder(BDTextFileType fileType) {
        return new Builder(fileType);
    }

    public BDTextFileType fileType() {
        return fileType;
    }

    public String displayName() {
        return displayName;
    }

    public Structure structure() {
        return structure;
    }

    public List<String> lineComments() {
        return lineComments;
    }

    /** 以单词形式出现的行注释（例如批处理中的 {@code REM}）。 */
    public Set<String> lineCommentWords() {
        return lineCommentWords;
    }

    public String blockCommentStart() {
        return blockCommentStart;
    }

    public String blockCommentEnd() {
        return blockCommentEnd;
    }

    public boolean hasBlockComment() {
        return blockCommentStart != null && blockCommentEnd != null;
    }

    public List<Quote> quotes() {
        return quotes;
    }

    public Set<String> keywords() {
        return keywords;
    }

    public Set<String> types() {
        return types;
    }

    public char annotationPrefix() {
        return annotationPrefix;
    }

    public VariableStyle variableStyle() {
        return variableStyle;
    }

    public boolean caseInsensitiveKeywords() {
        return caseInsensitiveKeywords;
    }

    public boolean capitalizedTypes() {
        return capitalizedTypes;
    }

    public boolean preprocessorDirectives() {
        return preprocessorDirectives;
    }

    public boolean dollarIdentifiers() {
        return dollarIdentifiers;
    }

    public boolean iniSections() {
        return iniSections;
    }

    public boolean backslashContinuation() {
        return backslashContinuation;
    }

    public char csvDelimiter() {
        return csvDelimiter;
    }

    /** 判断一个单词是否为关键字（大小写规则由定义决定）。 */
    public boolean isKeyword(String word) {
        if (word == null || word.isEmpty() || keywords.isEmpty()) {
            return false;
        }
        return keywords.contains(caseInsensitiveKeywords ? word.toLowerCase(Locale.ROOT) : word);
    }

    /** 判断一个单词是否为类型名（大小写规则由定义决定）。 */
    public boolean isType(String word) {
        if (word == null || word.isEmpty() || types.isEmpty()) {
            return false;
        }
        return types.contains(caseInsensitiveKeywords ? word.toLowerCase(Locale.ROOT) : word);
    }

    /** 是否应把首字母大写的标识符当作类型名。 */
    public boolean looksLikeCapitalizedType(String word) {
        return capitalizedTypes && word != null && !word.isEmpty() && Character.isUpperCase(word.charAt(0));
    }

    @Override
    public String toString() {
        return "SyntaxDefinition{" + displayName + ", structure=" + structure + ", fileType=" + fileType + '}';
    }

    /**
     * {@link SyntaxDefinition} 构建器。
     */
    public static final class Builder {
        private final BDTextFileType fileType;
        private String displayName;
        private Structure structure = Structure.CODE;
        private List<String> lineComments = List.of();
        private Set<String> lineCommentWords = Set.of();
        private String blockCommentStart;
        private String blockCommentEnd;
        private List<Quote> quotes = List.of();
        private Set<String> keywords = Set.of();
        private Set<String> types = Set.of();
        private char annotationPrefix;
        private VariableStyle variableStyle = VariableStyle.NONE;
        private boolean caseInsensitiveKeywords;
        private boolean capitalizedTypes;
        private boolean preprocessorDirectives;
        private boolean dollarIdentifiers;
        private boolean iniSections;
        private boolean backslashContinuation;
        private char csvDelimiter = ',';

        private Builder(BDTextFileType fileType) {
            this.fileType = fileType;
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder structure(Structure structure) {
            this.structure = Objects.requireNonNull(structure, "structure");
            return this;
        }

        public Builder lineComments(String... prefixes) {
            this.lineComments = List.of(prefixes);
            return this;
        }

        public Builder lineCommentWords(String... words) {
            this.lineCommentWords = new LinkedHashSet<>(List.of(words));
            return this;
        }

        public Builder blockComment(String start, String end) {
            this.blockCommentStart = start;
            this.blockCommentEnd = end;
            return this;
        }

        public Builder quotes(Quote... quotes) {
            this.quotes = List.of(quotes);
            return this;
        }

        public Builder keywords(String... keywords) {
            this.keywords = new LinkedHashSet<>(List.of(keywords));
            return this;
        }

        public Builder types(String... types) {
            this.types = new LinkedHashSet<>(List.of(types));
            return this;
        }

        public Builder annotationPrefix(char annotationPrefix) {
            this.annotationPrefix = annotationPrefix;
            return this;
        }

        public Builder variableStyle(VariableStyle variableStyle) {
            this.variableStyle = Objects.requireNonNull(variableStyle, "variableStyle");
            return this;
        }

        public Builder caseInsensitiveKeywords(boolean caseInsensitiveKeywords) {
            this.caseInsensitiveKeywords = caseInsensitiveKeywords;
            return this;
        }

        public Builder capitalizedTypes(boolean capitalizedTypes) {
            this.capitalizedTypes = capitalizedTypes;
            return this;
        }

        public Builder preprocessorDirectives(boolean preprocessorDirectives) {
            this.preprocessorDirectives = preprocessorDirectives;
            return this;
        }

        public Builder dollarIdentifiers(boolean dollarIdentifiers) {
            this.dollarIdentifiers = dollarIdentifiers;
            return this;
        }

        public Builder iniSections(boolean iniSections) {
            this.iniSections = iniSections;
            return this;
        }

        public Builder backslashContinuation(boolean backslashContinuation) {
            this.backslashContinuation = backslashContinuation;
            return this;
        }

        public Builder csvDelimiter(char csvDelimiter) {
            this.csvDelimiter = csvDelimiter;
            return this;
        }

        public SyntaxDefinition build() {
            return new SyntaxDefinition(this);
        }
    }
}
