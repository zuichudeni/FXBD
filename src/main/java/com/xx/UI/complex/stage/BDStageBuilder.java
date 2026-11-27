package com.xx.UI.complex.stage;

import com.xx.UI.basic.button.BDButton;
import com.xx.UI.ui.BDIcon;
import com.xx.UI.util.BDMapping;
import com.xx.UI.util.Util;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;

import java.util.Objects;

/**
 * BDStage 构建器，用于构建带自定义标题栏的 JavaFX 窗口。
 *
 * <p>典型的链式用法：</p>
 * <pre>{@code
 * Stage stage = new BDStageBuilder()
 *         .setHeaderBar(new BDHeaderBarBuilder().addTitle("标题").addCloseButton())
 *         .setContent(contentNode)
 *         .setSize(800, 600)
 *         .build();
 * }</pre>
 */
public class BDStageBuilder {
    /** 用于管理标题栏与窗口之间绑定的映射，窗口关闭时随 close() 一并释放。 */
    private final BDMapping mapping = new BDMapping();
    private final VBox root = new VBox();

    // 记录 hide() 时的位置/尺寸，便于再次 show() 时还原。
    double x = Double.MIN_VALUE;
    double y = Double.MIN_VALUE;
    double w = Double.MIN_VALUE;
    double h = Double.MIN_VALUE;

    /**
     * 目标窗口。重写 close/hide 以便释放绑定并记录窗口几何信息。
     */
    private final Stage stage = new Stage() {
        @Override
        public void close() {
            mapping.dispose();
            super.close();
        }

        @Override
        public void hide() {
            x = getX();
            y = getY();
            w = getWidth();
            h = getHeight();
            super.hide();
        }
    };

    /**
     * 构造函数。注册窗口显示后还原位置/尺寸的回调。
     */
    public BDStageBuilder() {
        mapping.addEventHandler(stage, WindowEvent.WINDOW_SHOWN, _ -> {
            if (x != Double.MIN_VALUE)
                stage.setX(x);
            if (y != Double.MIN_VALUE)
                stage.setY(y);
            if (w != Double.MIN_VALUE)
                stage.setWidth(w);
            if (h != Double.MIN_VALUE)
                stage.setHeight(h);
        });
        root.getStyleClass().add("bd-stage");
    }

    /** 给窗口根节点追加样式类。 */
    public BDStageBuilder addStyleClass(String styleClass) {
        Objects.requireNonNull(styleClass, "styleClass不能为null");
        root.getStyleClass().add(styleClass);
        return this;
    }

    /**
     * 设置标题栏。使用 {@link StageStyle#EXTENDED} 扩展样式并绑定窗口标题。
     *
     * @param headerBarBuilder 标题栏构建器
     * @return 当前构建器实例，支持链式调用
     */
    public BDStageBuilder setHeaderBar(BDHeaderBarBuilder headerBarBuilder) {
        Objects.requireNonNull(headerBarBuilder, "headerBarBuilder不能为null");
        stage.initStyle(StageStyle.EXTENDED);
        root.getChildren().addFirst(headerBarBuilder.build());
        HeaderBar.setPrefButtonHeight(stage, 0);
        if (headerBarBuilder.title instanceof Text title)
            mapping.bindBidirectional(stage.titleProperty(), title.textProperty());
        if (headerBarBuilder.maximizeButton instanceof BDButton maximizeButton)
            mapping.addListener(() -> {
                if (stage.isMaximized()) {
                    maximizeButton.setDefaultGraphic(Util.getImageView(15, BDIcon.RESTORE_DARK));
                    maximizeButton.setPressGraphic(Util.getImageView(15, BDIcon.RESTORE_INACTIVE_DARK));
                } else {
                    maximizeButton.setDefaultGraphic(Util.getImageView(15, BDIcon.MAXIMIZE_DARK));
                    maximizeButton.setPressGraphic(Util.getImageView(15, BDIcon.MAXIMIZE_INACTIVE_DARK));
                }
            }, true, stage.maximizedProperty());
        return this;
    }

    /**
     * 设置窗口内容。
     *
     * @param content 内容节点
     * @return 当前构建器实例，支持链式调用
     */
    public BDStageBuilder setContent(Node content) {
        Objects.requireNonNull(content, "content不能为null");
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().add(content);
        return this;
    }

    /**
     * 设置全局用户代理样式表。
     *
     * <p>注意：该方法调用 {@link Application#setUserAgentStylesheet}，属于全局副作用，
     * 会应用到本进程所有 Scene。多窗口需要不同主题时应谨慎使用。</p>
     *
     * @param path 样式文件路径
     * @return 当前构建器实例，支持链式调用
     */
    public BDStageBuilder setStyle(String path) {
        Application.setUserAgentStylesheet(path);
        return this;
    }

    /** 设置窗口初始尺寸。 */
    public BDStageBuilder setSize(double width, double height) {
        stage.setWidth(width);
        stage.setHeight(height);
        return this;
    }

    /**
     * 构建窗口，可附带预设样式。
     *
     * @return 配置好的 Stage 实例
     */
    public Stage build(BD_STAGE_STYLE style) {
        addStyleClass(style.getStyle());
        return build();
    }

    /**
     * 构建窗口。
     *
     * @return 配置好的 Stage 实例
     */
    public Stage build() {
        // 重复调用 build 时复用已有 Scene，避免 Node already in Scene 异常
        if (stage.getScene() == null) {
            Scene scene = new Scene(root);
            stage.setScene(scene);
        }
        return stage;
    }

    /** 返回构建出的 Stage（在 build 之前即已存在，可用于提前绑定）。 */
    public Stage getStage() {
        return stage;
    }

    /** 返回本构建器用于释放绑定/事件的映射。 */
    public BDMapping getMapping() {
        return mapping;
    }

    /** 预设的窗口样式。 */
    public enum BD_STAGE_STYLE {
        NORMAL(""),
        STYLE1("style1");

        private final String style;

        BD_STAGE_STYLE(String s) {
            this.style = s;
        }

        public String getStyle() {
            return style;
        }
    }
}
