import com.xx.UI.complex.textArea.view.dataFormat.analyse.Analyse;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTokenEntry;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTokenEntryList;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileTypes;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.CommonTokenType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.SyntaxDefinitions;
import com.xx.UI.complex.textArea.view.BracketMatcher;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.BDAnalyseJava;
import com.xx.UI.complex.textArea.view.dataFormat.example.json.BDAnalyseJson;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SyntaxHarness {
    static int checks;

    static void eq(Object expected, Object actual, String label) {
        checks++;
        if (!Objects.equals(expected, actual)) throw new AssertionError(label + " expected=<" + expected + "> actual=<" + actual + ">");
    }

    static void check(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        fileTypes();
        commonTokens();
        antlrStillWorks();
        bracketMatcher();
        System.out.println("SYNTAX HARNESS OK, checks=" + checks);
    }

    static void fileTypes() {
        eq(BDTextFileType.JAVA, BDTextFileTypes.detect(Path.of("A.java")), "java");
        eq(BDTextFileType.JAVA, BDTextFileTypes.detect("a.JAVA"), "java upper");
        eq(BDTextFileType.JSON, BDTextFileTypes.detect("pom.json"), "json");
        eq(BDTextFileType.XML, BDTextFileTypes.detect("pom.xml"), "pom");
        eq(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("README.md"), "readme");
        eq(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("README"), "readme no ext");
        eq(BDTextFileType.SHELL, BDTextFileTypes.detect("Dockerfile"), "dockerfile");
        eq(BDTextFileType.SHELL, BDTextFileTypes.detect("Makefile"), "makefile");
        eq(BDTextFileType.PROPERTIES, BDTextFileTypes.detect(".env"), "env");
        eq(BDTextFileType.PLAIN, BDTextFileTypes.detect("unknown.zzz"), "unknown");
        eq(BDTextFileType.PLAIN, BDTextFileTypes.detect((String) null), "null");
        check(BDTextFileTypes.supportedExtensions().contains("java"), "supported ext");
        check(BDTextFileTypes.all().size() >= 25, "all types");
    }

    static void commonTokens() {
        checkTokens("java", """
                package demo;
                // comment
                public class A {
                    String s = "hello";
                    int n = 42;
                }
                """);
        checkTokens("python", """
                # comment
                def f(x: int) -> str:
                    s = "hi"
                    return s
                """);
        checkTokens("sql", """
                -- comment
                SELECT id, name FROM users WHERE id = 42 AND name = 'x';
                """);
        checkTokens("xml", """
                <?xml version="1.0"?>
                <root attr="value"><child>text</child></root>
                """);
        checkTokens("markdown", """
                # Title
                Some **bold** and `code` and [link](https://example.com)

                ```java
                int x = 1;
                ```
                """);
        checkTokens("yaml", """
                name: demo
                enabled: true
                items:
                  - one
                  - two
                """);
        checkTokens("css", """
                .a { color: #fff; /* comment */ }
                """);
        checkTokens("diff", """
                @@ -1,2 +1,2 @@
                -old
                +new
                """);

        // 空文本、未闭合字符串、超长行不能抛异常
        for (String language : List.of("java", "python", "xml", "markdown", "yaml", "sql")) {
            BDCommonTextAnalyse analyse = analyseFor(language);
            check(analyse.getBDToken("").isEmpty(), language + " empty");
            analyse.getBDToken("\"unclosed string");
            analyse.getBDToken("# unclosed\n'''unclosed");
            StringBuilder longLine = new StringBuilder("\"").append("x".repeat(10000));
            analyse.getBDToken(longLine.toString());
            checks += 3;
        }
    }

    static BDCommonTextAnalyse analyseFor(String language) {
        String extension = switch (language) {
            case "python" -> "py";
            case "markdown" -> "md";
            case "yaml" -> "yml";
            case "shell" -> "sh";
            default -> language;
        };
        BDTextFileType type = BDTextFileTypes.fromExtension(extension);
        return new BDCommonTextAnalyse(SyntaxDefinitions.of(type));
    }

    static void checkTokens(String language, String text) {
        BDCommonTextAnalyse analyse = analyseFor(language);
        List<BDToken<CommonTokenType>> tokens = analyse.getBDToken(text);
        check(!tokens.isEmpty(), language + " tokens non-empty");
        String[] lines = text.split("\n", -1);
        for (BDToken<CommonTokenType> token : tokens) {
            check(token.getParagraphIndex() >= 0 && token.getParagraphIndex() < lines.length, language + " paragraph index");
            int lineLength = lines[token.getParagraphIndex()].length();
            int lastEnd = -1;
            for (BDToken.Range<CommonTokenType> range : token.getRanges()) {
                check(range.start() >= 0 && range.end() >= range.start() && range.end() <= lineLength,
                        language + " range " + range.start() + "-" + range.end() + " lineLen=" + lineLength);
                check(range.start() >= lastEnd, language + " overlap " + lastEnd + " -> " + range.start());
                check(range.type() != null, language + " type");
                lastEnd = range.end();
            }
        }
    }

    static void bracketMatcher() {
        int[] pair = BracketMatcher.findMatchInLine("foo(bar)", 4);
        check(pair != null && pair[0] == 3 && pair[1] == 7, "paren pair");
        pair = BracketMatcher.findMatchInLine("foo(bar)", 3);
        check(pair != null && pair[1] == 7, "paren pair before");
        pair = BracketMatcher.findMatchInLine("a[1]", 1);
        check(pair != null && pair[1] == 3, "bracket pair");
        pair = BracketMatcher.findMatchInLine("x{ }", 1);
        check(pair != null && pair[1] == 3, "brace pair");
        check(BracketMatcher.findMatchInLine("foo(\"(\")", 5) == null, "ignore string open");
        check(BracketMatcher.findMatchInLine("// (", 3) == null, "ignore line comment");
        check(BracketMatcher.findMatchInLine("/* ( */", 4) == null, "ignore block comment");
        check(BracketMatcher.findMatchInLine("(a", 0) == null, "unclosed");
        check(BracketMatcher.findMatchInLine("", 0) == null, "empty");
    }

    static void antlrStillWorks() {
        BDAnalyseJava java = new BDAnalyseJava();
        List<BDToken<com.xx.UI.complex.textArea.view.dataFormat.example.java.JavaImp.BlockEnumJava>> javaTokens =
                java.getBDToken("class A { int x = 1; String s = \"a\"; }");
        check(!javaTokens.isEmpty(), "java antlr tokens");

        BDAnalyseJson json = new BDAnalyseJson();
        List<BDToken<com.xx.UI.complex.textArea.view.dataFormat.example.json.imp.BlockEnumJson>> jsonTokens =
                json.getBDToken("{\"a\": 1, \"b\": [true, null]}");
        check(!jsonTokens.isEmpty(), "json antlr tokens");
    }
}
