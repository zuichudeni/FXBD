package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.BDTextArea;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.DataBlock;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;

import java.util.Objects;

/**
 * 通用语法高亮的渲染工厂。
 *
 * <p>{@link #renderingText} 只设置样式类，不修改 {@link Text} 的内容：
 * 基础类为 {@value #BASE_TEXT_STYLE_CLASS}，再附加 token 类型对应的小写样式类
 * （如 {@code keyword}、{@code line-comment}、{@code heading}）。</p>
 *
 * <p>Plain Text 定义不产生 token，因此只附加基础类，不做任何着色。</p>
 *
 * <p>{@link #renderingNode} 有意留空：通用高亮不渲染额外节点。</p>
 */
public class BDCommonTextInitFactory extends BDTextInitFactory<CommonTokenType> {

    /** 所有通用高亮文本共享的基础样式类。 */
    public static final String BASE_TEXT_STYLE_CLASS = "BDTextarea-common-text";

    private final SyntaxDefinition definition;

    public BDCommonTextInitFactory(BDTextArea textArea, SyntaxDefinition definition) {
        super(textArea, new BDCommonTextAnalyse(definition));
        this.definition = Objects.requireNonNull(definition, "definition cannot be null");
    }

    public BDCommonTextInitFactory(BDTextArea textArea, BDTextFileType fileType) {
        this(textArea, SyntaxDefinitions.of(fileType));
    }

    @Override
    public void renderingText(Text text, Region textPane, DataBlock<CommonTokenType, ?> dataBlock) {
        text.getStyleClass().setAll(BASE_TEXT_STYLE_CLASS);
        CommonTokenType type = dataBlock.getType();
        if (type == null) {
            return;
        }
        // Plain Text：不附加任何类型样式，保持纯文本外观。
        if (type == CommonTokenType.UNDEFINED
                && definition.structure() == SyntaxDefinition.Structure.PLAIN) {
            return;
        }
        text.getStyleClass().add(type.styleClass());
    }

    @Override
    public void renderingNode(Node node, Region nodePane, DataBlock<CommonTokenType, ?> dataBlock) {
        // 通用高亮不渲染额外节点。
    }

    /** 当前使用的语法定义。 */
    public SyntaxDefinition getDefinition() {
        return definition;
    }
}
