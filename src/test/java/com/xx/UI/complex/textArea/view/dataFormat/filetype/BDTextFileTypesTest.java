package com.xx.UI.complex.textArea.view.dataFormat.filetype;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BDTextFileType} / {@link BDTextFileTypes} 的单元测试。
 *
 * <p>不创建 JavaFX 控件，也不初始化 JavaFX Toolkit。</p>
 */
class BDTextFileTypesTest {

    @Test
    void detectsCommonExtensions() {
        assertEquals(BDTextFileType.JAVA, BDTextFileTypes.detect("Main.java"));
        assertEquals(BDTextFileType.JAVA, BDTextFileTypes.detect("Legacy.JAV"));
        assertEquals(BDTextFileType.JSON, BDTextFileTypes.detect("app.json"));
        assertEquals(BDTextFileType.XML, BDTextFileTypes.detect("pom.xml"));
        assertEquals(BDTextFileType.HTML, BDTextFileTypes.detect("index.html"));
        assertEquals(BDTextFileType.CSS, BDTextFileTypes.detect("style.scss"));
        assertEquals(BDTextFileType.JAVASCRIPT, BDTextFileTypes.detect("main.js"));
        assertEquals(BDTextFileType.TYPESCRIPT, BDTextFileTypes.detect("view.tsx"));
        assertEquals(BDTextFileType.PYTHON, BDTextFileTypes.detect("tool.py"));
        assertEquals(BDTextFileType.SQL, BDTextFileTypes.detect("schema.sql"));
        assertEquals(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("notes.md"));
        assertEquals(BDTextFileType.YAML, BDTextFileTypes.detect("config.yaml"));
        assertEquals(BDTextFileType.PROPERTIES, BDTextFileTypes.detect("messages.properties"));
        assertEquals(BDTextFileType.CSV, BDTextFileTypes.detect("data.csv"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect("run.sh"));
        assertEquals(BDTextFileType.C, BDTextFileTypes.detect("main.c"));
        assertEquals(BDTextFileType.CPP, BDTextFileTypes.detect("main.cpp"));
        assertEquals(BDTextFileType.CSHARP, BDTextFileTypes.detect("Program.cs"));
        assertEquals(BDTextFileType.GO, BDTextFileTypes.detect("main.go"));
        assertEquals(BDTextFileType.RUST, BDTextFileTypes.detect("lib.rs"));
        assertEquals(BDTextFileType.KOTLIN, BDTextFileTypes.detect("Main.kt"));
        assertEquals(BDTextFileType.PHP, BDTextFileTypes.detect("index.php"));
        assertEquals(BDTextFileType.RUBY, BDTextFileTypes.detect("task.rb"));
        assertEquals(BDTextFileType.LUA, BDTextFileTypes.detect("init.lua"));
        assertEquals(BDTextFileType.TOML, BDTextFileTypes.detect("Cargo.toml"));
        assertEquals(BDTextFileType.INI, BDTextFileTypes.detect("app.ini"));
        assertEquals(BDTextFileType.BATCH, BDTextFileTypes.detect("build.bat"));
        assertEquals(BDTextFileType.LOG, BDTextFileTypes.detect("server.log"));
        assertEquals(BDTextFileType.DIFF, BDTextFileTypes.detect("change.patch"));

        assertEquals(BDTextFileType.JAVA,
                BDTextFileTypes.detect(Path.of("src", "main", "java", "Demo.java")));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect(Path.of("Makefile")));
    }

    @Test
    void detectsFileNamesWithoutExtension() {
        assertEquals(BDTextFileType.XML, BDTextFileTypes.detect("pom.xml"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect("Dockerfile"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect("Makefile"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect(".gitignore"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect("Dockerfile.dev"));
        assertEquals(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("README"));
        assertEquals(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("CHANGELOG"));
        assertEquals(BDTextFileType.RUBY, BDTextFileTypes.detect("Gemfile"));
        assertEquals(BDTextFileType.TOML, BDTextFileTypes.detect("Cargo.lock"));
        assertEquals(BDTextFileType.PROPERTIES, BDTextFileTypes.detect(".env"));
        assertEquals(BDTextFileType.PROPERTIES, BDTextFileTypes.detect(".env.local"));
        assertEquals(BDTextFileType.INI, BDTextFileTypes.detect(".editorconfig"));
        assertEquals(BDTextFileType.JSON, BDTextFileTypes.detect(".prettierrc"));
    }

    @Test
    void detectionIsCaseInsensitive() {
        assertEquals(BDTextFileType.JAVA, BDTextFileTypes.detect("DEMO.JAVA"));
        assertEquals(BDTextFileType.XML, BDTextFileTypes.detect("POM.XML"));
        assertEquals(BDTextFileType.MARKDOWN, BDTextFileTypes.detect("ReadMe"));
        assertEquals(BDTextFileType.SHELL, BDTextFileTypes.detect(".GITIGNORE"));
        assertEquals(BDTextFileType.CPP, BDTextFileTypes.detect("MAIN.CPP"));
    }

    @Test
    void unknownAndEmptyInputsFallBackToPlain() {
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect("unknownfile"));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect("archive.tar.gz"));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect("script.weirdext"));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect(""));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect((String) null));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.detect((Path) null));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.fromExtension(null));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.fromExtension(""));
        assertEquals(BDTextFileType.PLAIN, BDTextFileTypes.fromExtension("unknownext"));
    }

    @Test
    void fromExtensionNormalizesDotAndCase() {
        assertEquals(BDTextFileType.JAVA, BDTextFileTypes.fromExtension(".java"));
        assertEquals(BDTextFileType.JAVA, BDTextFileTypes.fromExtension("JAVA"));
        assertEquals(BDTextFileType.PYTHON, BDTextFileTypes.fromExtension(" Py "));
        assertEquals(BDTextFileType.CPP, BDTextFileTypes.fromExtension("c++"));
        assertEquals(BDTextFileType.CSHARP, BDTextFileTypes.fromExtension("cs"));
    }

    @Test
    void supportedExtensionsAndIsSupported() {
        Set<String> extensions = BDTextFileTypes.supportedExtensions();
        assertTrue(extensions.contains("java"));
        assertTrue(extensions.contains("py"));
        assertTrue(extensions.contains("ts"));
        assertTrue(extensions.contains("rs"));
        assertTrue(extensions.contains("sql"));
        assertTrue(extensions.contains("md"));
        assertTrue(extensions.contains("yaml"));
        assertTrue(extensions.contains("properties"));
        assertTrue(extensions.contains("bat"));
        assertTrue(extensions.contains("diff"));
        assertFalse(extensions.contains("exe"));
        assertThrows(UnsupportedOperationException.class, () -> extensions.add("oops"));

        assertTrue(BDTextFileTypes.isSupported(Path.of("a.py")));
        assertTrue(BDTextFileTypes.isSupported(Path.of("Makefile")));
        assertTrue(BDTextFileTypes.isSupported("README"));
        assertFalse(BDTextFileTypes.isSupported(Path.of("a.unknownext")));
        assertFalse(BDTextFileTypes.isSupported((Path) null));
    }

    @Test
    void allTypesHaveMetadataAndExtensionsRoundTrip() {
        List<BDTextFileType> all = BDTextFileTypes.all();
        assertEquals(List.of(BDTextFileType.values()), all);

        Set<String> seenExtensions = new HashSet<>();
        for (BDTextFileType type : all) {
            assertFalse(type.displayName().isBlank(), () -> "blank display name: " + type);
            if (type == BDTextFileType.PLAIN) {
                assertTrue(type.extensions().isEmpty(), "PLAIN should not declare extensions");
            } else {
                assertFalse(type.extensions().isEmpty(), () -> "missing extensions: " + type);
            }
            for (String extension : type.extensions()) {
                assertEquals(extension.toLowerCase(java.util.Locale.ROOT), extension,
                        () -> "extension must be lower case: " + extension);
                assertFalse(extension.startsWith("."), () -> "extension must not contain dot: " + extension);
                assertTrue(seenExtensions.add(extension), () -> "duplicate extension: " + extension);
                assertEquals(type, BDTextFileTypes.fromExtension(extension),
                        () -> "fromExtension round trip failed for " + extension);
                assertEquals(type, BDTextFileTypes.detect("file." + extension),
                        () -> "detect round trip failed for " + extension);
            }
        }
        assertEquals(seenExtensions, BDTextFileTypes.supportedExtensions());
    }

    @Test
    void onlyJavaAndJsonUseAntlr() {
        for (BDTextFileType type : BDTextFileTypes.all()) {
            boolean expected = type == BDTextFileType.JAVA || type == BDTextFileType.JSON;
            assertEquals(expected, type.antlrBacked(), () -> "unexpected antlr flag for " + type);
        }
    }
}
