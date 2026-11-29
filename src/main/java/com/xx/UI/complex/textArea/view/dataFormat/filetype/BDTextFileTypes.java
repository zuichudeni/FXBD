package com.xx.UI.complex.textArea.view.dataFormat.filetype;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 文件类型识别工具。
 *
 * <p>识别顺序：</p>
 * <ol>
 *     <li>完整文件名（如 {@code pom.xml}、{@code Dockerfile}、{@code .gitignore}、{@code README}）；</li>
 *     <li>扩展名（大小写不敏感）；</li>
 *     <li>无扩展名文件的名称前缀规则（如 {@code Dockerfile.*}、{@code .env*}）；</li>
 *     <li>均未命中时返回 {@link BDTextFileType#PLAIN}。</li>
 * </ol>
 */
public final class BDTextFileTypes {

    private static final List<BDTextFileType> ALL = List.of(BDTextFileType.values());
    private static final Map<String, BDTextFileType> EXTENSION_INDEX = buildExtensionIndex();
    private static final Map<String, BDTextFileType> FILE_NAME_INDEX = buildFileNameIndex();
    private static final Set<String> SUPPORTED_EXTENSIONS = buildSupportedExtensions();

    private BDTextFileTypes() {
    }

    private static Map<String, BDTextFileType> buildExtensionIndex() {
        Map<String, BDTextFileType> index = new LinkedHashMap<>();
        for (BDTextFileType type : ALL) {
            for (String extension : type.extensions()) {
                // 枚举声明顺序即优先级；重复扩展名不会覆盖先声明的类型。
                index.putIfAbsent(extension, type);
            }
        }
        return Collections.unmodifiableMap(index);
    }

    private static Map<String, BDTextFileType> buildFileNameIndex() {
        Map<String, BDTextFileType> index = new LinkedHashMap<>();
        // XML 生态
        put(index, BDTextFileType.XML, "pom.xml", "build.xml", "ivy.xml", "web.xml", "settings.xml",
                "androidmanifest.xml", "manifest.mf");
        // 构建/容器脚本
        put(index, BDTextFileType.SHELL, "dockerfile", "containerfile", "makefile", "gnumakefile",
                "bsdmakefile", "makefile.am", "makefile.in", "cmakelists.txt", "cmakecache.txt",
                ".gitignore", ".gitattributes", ".dockerignore", ".npmignore", ".hgignore",
                ".bzrignore", ".bashrc", ".bash_profile", ".bash_login", ".bash_logout",
                ".zshrc", ".zprofile", ".zshenv", ".kshrc", ".cshrc", ".profile", ".htaccess");
        // INI 风格
        put(index, BDTextFileType.INI, ".gitmodules", ".editorconfig");
        // Properties 风格
        put(index, BDTextFileType.PROPERTIES, ".npmrc", ".yarnrc", ".env");
        // JSON 配置
        put(index, BDTextFileType.JSON, ".prettierrc", ".eslintrc", ".babelrc", ".jshintrc", ".swcrc");
        // Ruby 生态
        put(index, BDTextFileType.RUBY, "gemfile", "rakefile", "vagrantfile", "podfile", "brewfile");
        // TOML 锁文件
        put(index, BDTextFileType.TOML, "cargo.lock");
        // YAML 配置
        put(index, BDTextFileType.YAML, ".clang-format", ".clang-tidy", ".yamllint");
        // Markdown 文档
        put(index, BDTextFileType.MARKDOWN, "readme", "readme.md", "changelog");
        return Collections.unmodifiableMap(index);
    }

    private static void put(Map<String, BDTextFileType> index, BDTextFileType type, String... fileNames) {
        for (String fileName : fileNames) {
            index.putIfAbsent(fileName.toLowerCase(Locale.ROOT), type);
        }
    }

    private static Set<String> buildSupportedExtensions() {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (BDTextFileType type : ALL) {
            result.addAll(type.extensions());
        }
        return Collections.unmodifiableSet(result);
    }

    /**
     * 根据路径识别文件类型。仅使用文件名部分；未知或 null 返回 {@link BDTextFileType#PLAIN}。
     */
    public static BDTextFileType detect(Path path) {
        if (path == null) {
            return BDTextFileType.PLAIN;
        }
        Path fileName = path.getFileName();
        return detect(fileName != null ? fileName.toString() : path.toString());
    }

    /**
     * 根据文件名识别文件类型，可传入完整路径或仅文件名；未知或 null 返回
     * {@link BDTextFileType#PLAIN}。
     */
    public static BDTextFileType detect(String fileName) {
        if (fileName == null) {
            return BDTextFileType.PLAIN;
        }
        String name = fileName.trim();
        if (name.isEmpty()) {
            return BDTextFileType.PLAIN;
        }
        int separator = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (separator >= 0) {
            name = name.substring(separator + 1);
        }
        if (name.isEmpty()) {
            return BDTextFileType.PLAIN;
        }
        String lower = name.toLowerCase(Locale.ROOT);

        BDTextFileType byName = FILE_NAME_INDEX.get(lower);
        if (byName != null) {
            return byName;
        }

        int dot = lower.lastIndexOf('.');
        if (dot > 0 && dot < lower.length() - 1) {
            BDTextFileType byExtension = EXTENSION_INDEX.get(lower.substring(dot + 1));
            if (byExtension != null) {
                return byExtension;
            }
        }

        // 无扩展名或扩展名未知时的名称前缀规则。
        if (lower.startsWith("dockerfile") || lower.startsWith("containerfile") || lower.startsWith("makefile")) {
            return BDTextFileType.SHELL;
        }
        if (lower.startsWith(".env")) {
            return BDTextFileType.PROPERTIES;
        }
        if (lower.startsWith("readme") || lower.startsWith("changelog")) {
            return BDTextFileType.MARKDOWN;
        }
        return BDTextFileType.PLAIN;
    }

    /**
     * 根据扩展名识别文件类型。扩展名可以带前导点、大小写任意；
     * 未知或 null 返回 {@link BDTextFileType#PLAIN}。
     */
    public static BDTextFileType fromExtension(String extension) {
        if (extension == null) {
            return BDTextFileType.PLAIN;
        }
        String value = extension.trim();
        while (value.startsWith(".")) {
            value = value.substring(1);
        }
        if (value.isEmpty()) {
            return BDTextFileType.PLAIN;
        }
        return EXTENSION_INDEX.getOrDefault(value.toLowerCase(Locale.ROOT), BDTextFileType.PLAIN);
    }

    /**
     * 所有已注册的扩展名（小写、不含点、按枚举声明顺序），不可修改。
     */
    public static Set<String> supportedExtensions() {
        return SUPPORTED_EXTENSIONS;
    }

    /**
     * 判断路径是否属于某个有语法高亮的文件类型（{@link BDTextFileType#PLAIN} 视为不支持）。
     */
    public static boolean isSupported(Path path) {
        return detect(path) != BDTextFileType.PLAIN;
    }

    /**
     * 判断文件名是否属于某个有语法高亮的文件类型（{@link BDTextFileType#PLAIN} 视为不支持）。
     */
    public static boolean isSupported(String fileName) {
        return detect(fileName) != BDTextFileType.PLAIN;
    }

    /**
     * 所有文件类型（按枚举声明顺序），不可修改。
     */
    public static List<BDTextFileType> all() {
        return ALL;
    }
}
