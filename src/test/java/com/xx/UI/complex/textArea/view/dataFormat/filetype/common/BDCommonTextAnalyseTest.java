package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.Token;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.assertHas;
import static com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.assertHasContaining;
import static com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.assertValid;
import static com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.analyze;
import static com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightAssertions.flatten;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BDCommonTextAnalyse} / {@link SyntaxTokenizer} 的单元测试。
 *
 * <p>测试只调用后台可用的 {@code getBDToken}，不创建 JavaFX 控件，也不初始化 Toolkit。</p>
 */
class BDCommonTextAnalyseTest {

    private static List<Token> tokens(BDTextFileType fileType, String source) {
        List<Token> tokens = flatten(source, analyze(fileType, source));
        assertValid(source, tokens);
        return tokens;
    }

    @Test
    void highlightsJavaKeywordsTypesStringsCommentsAndNumbers() {
        String source = """
                package demo;

                @Override
                public class Demo {
                    // greet
                    private String name = "world";
                    /* block
                       comment */
                    public int add(int a, int b) {
                        return a + b + 42;
                    }
                }
                """;
        List<Token> tokens = tokens(BDTextFileType.JAVA, source);
        assertHas(tokens, CommonTokenType.KEYWORD, "public");
        assertHas(tokens, CommonTokenType.KEYWORD, "class");
        assertHas(tokens, CommonTokenType.KEYWORD, "return");
        assertHas(tokens, CommonTokenType.TYPE, "String");
        assertHas(tokens, CommonTokenType.STRING, "\"world\"");
        assertHasContaining(tokens, CommonTokenType.LINE_COMMENT, "// greet");
        assertHasContaining(tokens, CommonTokenType.BLOCK_COMMENT, "block");
        assertHasContaining(tokens, CommonTokenType.BLOCK_COMMENT, "comment");
        assertHas(tokens, CommonTokenType.NUMBER, "42");
        assertHas(tokens, CommonTokenType.ANNOTATION, "@Override");
    }

    @Test
    void highlightsPythonDecoratorsTripleStringsAndComments() {
        String source = String.join("\n",
                "@decorator",
                "def greet(name):",
                "    # say hi",
                "    message = \"\"\"hello",
                "world\"\"\"",
                "    count = 42",
                "    return message, count",
                "");
        List<Token> tokens = tokens(BDTextFileType.PYTHON, source);
        assertHas(tokens, CommonTokenType.KEYWORD, "def");
        assertHas(tokens, CommonTokenType.KEYWORD, "return");
        assertHasContaining(tokens, CommonTokenType.LINE_COMMENT, "# say hi");
        assertHasContaining(tokens, CommonTokenType.STRING, "\"\"\"hello");
        assertHas(tokens, CommonTokenType.NUMBER, "42");
        assertHas(tokens, CommonTokenType.ANNOTATION, "@decorator");
    }

    @Test
    void highlightsSqlKeywordsCommentsAndStringsCaseInsensitively() {
        String source = String.join("\n",
                "SELECT id, name",
                "FROM users -- active users",
                "WHERE id = 42 AND name LIKE 'A%';",
                "select count(*) from users;",
                "");
        List<Token> tokens = tokens(BDTextFileType.SQL, source);
        assertHas(tokens, CommonTokenType.KEYWORD, "SELECT");
        assertHas(tokens, CommonTokenType.KEYWORD, "select");
        assertHas(tokens, CommonTokenType.KEYWORD, "WHERE");
        assertHasContaining(tokens, CommonTokenType.LINE_COMMENT, "-- active users");
        assertHas(tokens, CommonTokenType.STRING, "'A%'");
        assertHas(tokens, CommonTokenType.NUMBER, "42");
    }

    @Test
    void highlightsXmlTagsAttributesAndComments() {
        String source = String.join("\n",
                "<?xml version=\"1.0\"?>",
                "<root id=\"1\">",
                "  <!-- comment -->",
                "  <child name='x'>text</child>",
                "</root>",
                "");
        List<Token> tokens = tokens(BDTextFileType.XML, source);
        assertHas(tokens, CommonTokenType.TAG, "root");
        assertHas(tokens, CommonTokenType.TAG, "child");
        assertHas(tokens, CommonTokenType.ATTRIBUTE, "id");
        assertHas(tokens, CommonTokenType.ATTRIBUTE, "name");
        assertHas(tokens, CommonTokenType.STRING, "\"1.0\"");
        assertHas(tokens, CommonTokenType.STRING, "'x'");
        assertHasContaining(tokens, CommonTokenType.BLOCK_COMMENT, "comment");
    }

    @Test
    void highlightsMarkdownHeadingsFencesListsAndLinks() {
        String source = String.join("\n",
                "# Title",
                "",
                "- item one",
                "",
                "```java",
                "int x = 1;",
                "```",
                "",
                "[link](https://example.com)",
                "");
        List<Token> tokens = tokens(BDTextFileType.MARKDOWN, source);
        assertHas(tokens, CommonTokenType.HEADING, "# Title");
        assertHas(tokens, CommonTokenType.LIST_MARKER, "-");
        assertHas(tokens, CommonTokenType.CODE_FENCE, "```");
        assertHasContaining(tokens, CommonTokenType.CODE_FENCE, "```java");
        assertHas(tokens, CommonTokenType.CODE, "int x = 1;");
        assertHas(tokens, CommonTokenType.LINK, "https://example.com");
    }

    @Test
    void highlightsYamlKeysListsCommentsAndScalars() {
        String source = String.join("\n",
                "name: demo",
                "items:",
                "  - one",
                "  - two",
                "# comment",
                "enabled: true",
                "count: 3",
                "");
        List<Token> tokens = tokens(BDTextFileType.YAML, source);
        assertHas(tokens, CommonTokenType.KEY, "name");
        assertHas(tokens, CommonTokenType.KEY, "items");
        assertHas(tokens, CommonTokenType.KEY, "enabled");
        assertHas(tokens, CommonTokenType.KEY, "count");
        assertHas(tokens, CommonTokenType.LIST_MARKER, "-");
        assertHasContaining(tokens, CommonTokenType.LINE_COMMENT, "# comment");
        assertHas(tokens, CommonTokenType.KEYWORD, "true");
        assertHas(tokens, CommonTokenType.NUMBER, "3");
    }

    @Test
    void highlightsPropertiesAndIniKeyValues() {
        String properties = String.join("\n",
                "# comment",
                "server.port=8080",
                "name = \"demo\"",
                "path = C:\\\\temp",
                "");
        List<Token> propertyTokens = tokens(BDTextFileType.PROPERTIES, properties);
        assertHas(propertyTokens, CommonTokenType.KEY, "server.port");
        assertHas(propertyTokens, CommonTokenType.NUMBER, "8080");
        assertHas(propertyTokens, CommonTokenType.KEY, "name");
        assertHas(propertyTokens, CommonTokenType.STRING, "\"demo\"");
        assertHasContaining(propertyTokens, CommonTokenType.LINE_COMMENT, "# comment");

        String ini = String.join("\n",
                "[server]",
                "port = 8080",
                "; comment",
                "");
        List<Token> iniTokens = tokens(BDTextFileType.INI, ini);
        assertHas(iniTokens, CommonTokenType.KEY, "[server]");
        assertHas(iniTokens, CommonTokenType.KEY, "port");
        assertHasContaining(iniTokens, CommonTokenType.LINE_COMMENT, "; comment");
    }

    @Test
    void highlightsShellVariablesAndBatchComments() {
        String shell = String.join("\n",
                "#!/bin/bash",
                "NAME=\"world\"",
                "echo \"hello\" $NAME # comment",
                "");
        List<Token> shellTokens = tokens(BDTextFileType.SHELL, shell);
        assertHasContaining(shellTokens, CommonTokenType.LINE_COMMENT, "#!/bin/bash");
        assertHas(shellTokens, CommonTokenType.STRING, "\"world\"");
        assertHas(shellTokens, CommonTokenType.VARIABLE, "$NAME");
        assertHasContaining(shellTokens, CommonTokenType.LINE_COMMENT, "# comment");

        String batch = String.join("\n",
                "@echo off",
                "REM comment",
                "set NAME=world",
                "echo %NAME%",
                "");
        List<Token> batchTokens = tokens(BDTextFileType.BATCH, batch);
        assertHasContaining(batchTokens, CommonTokenType.LINE_COMMENT, "REM comment");
        assertHas(batchTokens, CommonTokenType.VARIABLE, "%NAME%");
        assertHas(batchTokens, CommonTokenType.KEYWORD, "echo");
    }

    @Test
    void highlightsCssAtRulesAndComments() {
        String source = String.join("\n",
                "/* theme */",
                "@media screen {",
                "  .card { color: #fff; }",
                "}",
                "");
        List<Token> tokens = tokens(BDTextFileType.CSS, source);
        assertHasContaining(tokens, CommonTokenType.BLOCK_COMMENT, "/* theme */");
        assertHas(tokens, CommonTokenType.ANNOTATION, "@media");
    }

    @Test
    void jsonFallbackHighlightsStringsNumbersAndLiterals() {
        String source = "{\"a\": 1, \"b\": true}";
        List<Token> tokens = tokens(BDTextFileType.JSON, source);
        assertHas(tokens, CommonTokenType.STRING, "\"a\"");
        assertHas(tokens, CommonTokenType.NUMBER, "1");
        assertHas(tokens, CommonTokenType.KEYWORD, "true");
    }

    @Test
    void plainTextProducesNoTokens() {
        List<BDToken<CommonTokenType>> tokens = analyze(BDTextFileType.PLAIN,
                "public class X { String s = \"value\"; }");
        assertTrue(tokens.isEmpty(), "PLAIN must not produce tokens");
    }

    @Test
    void emptyAndWhitespaceOnlyTextIsSafe() {
        for (BDTextFileType type : BDTextFileType.values()) {
            assertTrue(analyze(type, "").isEmpty(), () -> "empty text: " + type);
            assertTrue(analyze(type, "\n\n\n").isEmpty(), () -> "blank lines: " + type);
            String tabs = "\t \t";
            if (type == BDTextFileType.CSV) {
                // TSV 中制表符是字段分隔符，因此这里只要求 token 合法，不要求为空。
                List<Token> tabTokens = flatten(tabs, analyze(type, tabs));
                assertValid(tabs, tabTokens);
            } else {
                assertTrue(analyze(type, tabs).isEmpty(), () -> "tabs/spaces: " + type);
            }
        }
    }

    @Test
    void unclosedConstructsDoNotThrowAndKeepRangesValid() {
        Map<BDTextFileType, String> samples = new LinkedHashMap<>();
        samples.put(BDTextFileType.JAVA, "String s = \"abc\nint x = 1;");
        samples.put(BDTextFileType.PYTHON, "s = '''abc\ndef f():");
        samples.put(BDTextFileType.SQL, "/* unclosed\nSELECT 1;");
        samples.put(BDTextFileType.MARKDOWN, "```java\nint x = 1;");
        samples.put(BDTextFileType.YAML, "key: |\n  line1\n  line2");
        samples.put(BDTextFileType.PROPERTIES, "a=1\\\nb=2");
        samples.put(BDTextFileType.CSV, "\"unclosed,field\nnext,line");
        samples.put(BDTextFileType.XML, "<!-- unclosed\n<root>");
        samples.put(BDTextFileType.C, "#include <stdio.h>\n/* x");
        samples.put(BDTextFileType.JAVASCRIPT, "const s = `abc\nint x = 1;");

        for (Map.Entry<BDTextFileType, String> entry : samples.entrySet()) {
            String source = entry.getValue();
            List<Token> tokens = flatten(source, analyze(entry.getKey(), source));
            assertValid(source, tokens);
        }

        // 未闭合的单行字符串不能吞掉下一行：下一行的数字仍然应被识别。
        List<Token> javaTokens = tokens(BDTextFileType.JAVA, samples.get(BDTextFileType.JAVA));
        assertHas(javaTokens, CommonTokenType.NUMBER, "1");
    }

    @Test
    void handlesCrlfAndTabsWithoutEmittingCarriageReturns() {
        String source = "public class A {\r\n\tint x = 1;\r\n}";
        List<Token> tokens = tokens(BDTextFileType.JAVA, source);
        assertHas(tokens, CommonTokenType.KEYWORD, "class");
        assertHas(tokens, CommonTokenType.NUMBER, "1");
        assertTrue(tokens.stream().noneMatch(token -> token.text().contains("\r")),
                "no token may include CR");
    }

    @Test
    void everyFileTypeProducesOnlyValidNonOverlappingTokens() {
        String sample = String.join("\n",
                "# Heading",
                "key: value",
                "<tag attr=\"v\">text</tag>",
                "SELECT * FROM t; // comment",
                "\"quoted\" 42",
                "- item",
                "");
        for (BDTextFileType type : BDTextFileType.values()) {
            List<Token> tokens = flatten(sample, analyze(type, sample));
            assertValid(sample, tokens);
            if (type == BDTextFileType.PLAIN) {
                assertTrue(tokens.isEmpty(), "PLAIN must not produce tokens");
            }
        }
    }

    @Test
    void syntaxDefinitionsCoverEveryFileType() {
        for (BDTextFileType type : BDTextFileType.values()) {
            SyntaxDefinition definition = SyntaxDefinitions.of(type);
            assertNotNull(definition, () -> "missing definition for " + type);
            assertEquals(type, definition.fileType());
            if (type == BDTextFileType.PLAIN) {
                assertEquals(SyntaxDefinition.Structure.PLAIN, definition.structure());
            } else {
                assertTrue(!definition.displayName().isBlank(), () -> "blank display name: " + type);
            }
        }
        assertSame(SyntaxDefinitions.plain(), SyntaxDefinitions.of(BDTextFileType.PLAIN));
        assertThrows(UnsupportedOperationException.class,
                () -> SyntaxDefinitions.of(BDTextFileType.JAVA).keywords().add("oops"));
    }

    @Test
    void getBdTokenIsSafeForConcurrentBackgroundCalls() throws Exception {
        String source = "public class A { String s = \"x\"; int n = 42; }";
        BDCommonTextAnalyse analyse = new BDCommonTextAnalyse(BDTextFileType.JAVA);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            List<Future<List<BDToken<CommonTokenType>>>> futures = new java.util.ArrayList<>();
            for (int i = 0; i < 8; i++) {
                futures.add(pool.submit(() -> analyse.getBDToken(source)));
            }
            int expectedSize = -1;
            for (Future<List<BDToken<CommonTokenType>>> future : futures) {
                List<BDToken<CommonTokenType>> result = future.get();
                List<Token> tokens = flatten(source, result);
                assertValid(source, tokens);
                if (expectedSize < 0) {
                    expectedSize = tokens.size();
                }
                assertEquals(expectedSize, tokens.size(), "concurrent results must be deterministic");
            }
        } finally {
            pool.shutdownNow();
            analyse.shutdownNow();
        }
    }
}
