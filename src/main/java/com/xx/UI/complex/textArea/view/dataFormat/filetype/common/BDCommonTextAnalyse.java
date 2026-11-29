package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;

import java.util.List;
import java.util.Objects;

/**
 * 通用语法分析器：使用 {@link SyntaxTokenizer} 对整篇文本做一次线性扫描，
 * 生成按段落分组的 {@link BDToken}。
 *
 * <p>不引用 JavaFX，也不依赖平台线程；{@link #getBDToken(String)} 可被后台线程调用。
 * 同一实例的 {@code getBDToken} 可以并发调用：每次调用都会创建独立的扫描器。</p>
 */
public final class BDCommonTextAnalyse extends BDAnalyse<CommonTokenType> {

    private final SyntaxDefinition definition;

    public BDCommonTextAnalyse(SyntaxDefinition definition) {
        this.definition = Objects.requireNonNull(definition, "definition cannot be null");
    }

    public BDCommonTextAnalyse(BDTextFileType fileType) {
        this(SyntaxDefinitions.of(fileType));
    }

    @Override
    public List<BDToken<CommonTokenType>> getBDToken(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        return new SyntaxTokenizer(definition).tokenize(text);
    }

    @Override
    public CommonTokenType getUndefinedType() {
        return CommonTokenType.UNDEFINED;
    }

    /** 当前使用的语法定义。 */
    public SyntaxDefinition getDefinition() {
        return definition;
    }

    /** 当前使用的文件类型（自定义定义可能为 null）。 */
    public BDTextFileType getFileType() {
        return definition.fileType();
    }
}
