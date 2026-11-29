package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.Analyse;

import java.util.Locale;

/**
 * 通用语法高亮使用的 token 类型。
 *
 * <p>该枚举实现了 {@link Analyse.BDTextEnum}，因此可以直接交给
 * {@link com.xx.UI.complex.textArea.view.dataFormat.analyse.BDAnalyse} 使用。
 * 每个枚举项都对应一个 CSS 样式类名（小写，下划线转连字符），例如
 * {@code LINE_COMMENT -> "line-comment"}。</p>
 */
public enum CommonTokenType implements Analyse.BDTextEnum<CommonTokenType> {
    /** 未定义/普通文本，段落中未被 token 覆盖的部分会自动使用该类型。 */
    UNDEFINED,
    /** 空白字符（保留类型，默认不生成 token）。 */
    WHITESPACE,
    /** 普通标识符。 */
    IDENTIFIER,
    /** 语言关键字。 */
    KEYWORD,
    /** 类型名（String、int、std::string 等）。 */
    TYPE,
    /** 数字字面量。 */
    NUMBER,
    /** 字符串/字符字面量（包含定界符）。 */
    STRING,
    /** 注解/装饰器（@Override、@dataclass、@media 等）。 */
    ANNOTATION,
    /** 操作符与标点符号。 */
    OPERATOR,
    /** 行注释。 */
    LINE_COMMENT,
    /** 块注释（可能跨行）。 */
    BLOCK_COMMENT,
    /** XML/HTML 标签名。 */
    TAG,
    /** XML/HTML 属性名。 */
    ATTRIBUTE,
    /** 键值结构中的键（YAML/Properties/TOML/INI）。 */
    KEY,
    /** Shell/批处理变量。 */
    VARIABLE,
    /** 分隔符（CSV/TSV 的字段分隔符）。 */
    SEPARATOR,
    /** Markdown 标题。 */
    HEADING,
    /** Markdown 代码围栏定界符。 */
    CODE_FENCE,
    /** 代码片段内容（Markdown 围栏内部或行内代码）。 */
    CODE,
    /** 链接（Markdown 链接目标/自动链接）。 */
    LINK,
    /** Markdown/列表标记。 */
    LIST_MARKER,
    /** Diff 新增行。 */
    INSERTED,
    /** Diff 删除行。 */
    DELETED,
    /** Diff hunk 头（@@ ... @@）。 */
    HUNK;

    /**
     * 未定义类型。段落中没有被任何 token 覆盖的部分会使用该类型渲染。
     */
    @Override
    public CommonTokenType undefinedType() {
        return UNDEFINED;
    }

    /**
     * 返回可直接用于 JavaFX {@code StyleClass} 的小写样式类名。
     */
    public String styleClass() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
