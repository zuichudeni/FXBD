package com.xx.UI.complex.textArea.view.dataFormat.filetype;

import com.xx.UI.complex.textArea.view.BDTextArea;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.BDJavaTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.example.json.BDJsonTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.SyntaxDefinitions;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 文本编辑器支持的文件类型。
 *
 * <p>每个枚举项包含：显示名、扩展名集合（不含点，均为小写）、是否使用内置 ANTLR
 * 精确分析（目前仅 {@link #JAVA} 与 {@link #JSON}），以及创建对应高亮工厂的方法。</p>
 *
 * <p>文件类型识别请使用 {@link BDTextFileTypes}。</p>
 */
public enum BDTextFileType {

    /** 纯文本：不做任何语法着色。 */
    PLAIN("Plain Text", false),

    /** Java：复用现有的 ANTLR 分析器（{@code BDAnalyseJava}）。 */
    JAVA("Java", true, "java", "jav"),

    /** JSON：复用现有的 ANTLR 分析器（{@code BDAnalyseJson}）。 */
    JSON("JSON", true, "json", "json5", "jsonc", "geojson", "webmanifest"),

    XML("XML", false, "xml", "xsd", "xsl", "xslt", "svg", "wsdl", "plist", "rss", "atom"),
    HTML("HTML", false, "html", "htm", "shtml", "xhtml"),
    CSS("CSS", false, "css", "scss", "sass", "less", "styl"),
    JAVASCRIPT("JavaScript", false, "js", "mjs", "cjs", "jsx"),
    TYPESCRIPT("TypeScript", false, "ts", "mts", "cts", "tsx"),
    PYTHON("Python", false, "py", "pyw", "pyi"),
    SQL("SQL", false, "sql", "ddl", "dml", "pgsql", "psql", "mysql", "plsql", "tsql"),
    MARKDOWN("Markdown", false, "md", "markdown", "mdx", "mkd", "mdwn"),
    YAML("YAML", false, "yml", "yaml"),
    PROPERTIES("Properties", false, "properties", "props", "env"),
    CSV("CSV", false, "csv", "tsv"),
    SHELL("Shell", false, "sh", "bash", "zsh", "ksh", "fish", "ash", "dash", "mk"),
    C("C", false, "c", "h"),
    CPP("C++", false, "cpp", "cxx", "cc", "c++", "hpp", "hxx", "hh", "h++", "ipp", "tpp", "inl"),
    CSHARP("C#", false, "cs", "csx", "cake"),
    GO("Go", false, "go"),
    RUST("Rust", false, "rs"),
    KOTLIN("Kotlin", false, "kt", "kts"),
    PHP("PHP", false, "php", "php3", "php4", "php5", "phtml", "phps"),
    RUBY("Ruby", false, "rb", "rake", "gemspec", "ru"),
    LUA("Lua", false, "lua"),
    TOML("TOML", false, "toml"),
    INI("INI", false, "ini", "cfg", "conf"),
    BATCH("Batch", false, "bat", "cmd", "btm"),
    LOG("Log", false, "log", "logs", "out", "err"),
    DIFF("Diff", false, "diff", "patch");

    private final String displayName;
    private final boolean antlrBacked;
    private final Set<String> extensions;

    BDTextFileType(String displayName, boolean antlrBacked, String... extensions) {
        this.displayName = displayName;
        this.antlrBacked = antlrBacked;
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String extension : extensions) {
            if (extension == null) {
                continue;
            }
            String value = extension.trim();
            while (value.startsWith(".")) {
                value = value.substring(1);
            }
            if (!value.isEmpty()) {
                normalized.add(value.toLowerCase(Locale.ROOT));
            }
        }
        this.extensions = Collections.unmodifiableSet(normalized);
    }

    /** 显示名（用于 UI/菜单）。 */
    public String displayName() {
        return displayName;
    }

    /** 是否使用内置 ANTLR 精确分析（JAVA/JSON 为 true）。 */
    public boolean antlrBacked() {
        return antlrBacked;
    }

    /** 小写扩展名集合（不含点），不可修改。 */
    public Set<String> extensions() {
        return extensions;
    }

    /** 判断给定扩展名（可带点、大小写任意）是否属于该文件类型。 */
    public boolean hasExtension(String extension) {
        if (extension == null) {
            return false;
        }
        String value = extension.trim();
        while (value.startsWith(".")) {
            value = value.substring(1);
        }
        return !value.isEmpty() && extensions.contains(value.toLowerCase(Locale.ROOT));
    }

    /**
     * 为指定文本编辑器创建高亮工厂。
     *
     * <p>JAVA/JSON 复用现有 ANTLR 工厂；PLAIN 返回不着色的通用工厂；其余类型返回
     * {@link BDCommonTextInitFactory}。注意：该工厂会向 {@code area} 注册监听器，
     * 因此 {@code area} 不能为 null，且应在 JavaFX UI 线程创建。</p>
     */
    public BDTextInitFactory<?> createTextInitFactory(BDTextArea area) {
        Objects.requireNonNull(area, "area cannot be null");
        return switch (this) {
            case JAVA -> new BDJavaTextInitFactory(area);
            case JSON -> new BDJsonTextInitFactory(area);
            case PLAIN -> new BDCommonTextInitFactory(area, SyntaxDefinitions.plain());
            default -> new BDCommonTextInitFactory(area, SyntaxDefinitions.of(this));
        };
    }
}
