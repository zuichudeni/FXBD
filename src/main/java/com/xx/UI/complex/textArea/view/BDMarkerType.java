package com.xx.UI.complex.textArea.view;

import javafx.scene.paint.Color;

/**
 * 行标记类型。用于行号槽中的书签、断点、错误等提示。
 *
 * <p>每种类型都带一个 CSS 样式类和一个颜色。</p>
 */
public enum BDMarkerType {

    /** 断点（IDEA 的 Breakpoint）。 */
    BREAKPOINT("bd-marker-breakpoint", Color.web("#E5484D")),

    /** 错误标记。 */
    ERROR("bd-marker-error", Color.web("#E5484D")),

    /** 警告标记。 */
    WARNING("bd-marker-warning", Color.web("#F5A623")),

    /** 书签（IDEA 的 Bookmark）。 */
    BOOKMARK("bd-marker-bookmark", Color.web("#3B82F6")),

    /** 普通信息标记。 */
    INFO("bd-marker-info", Color.web("#3B82F6"));

    private final String styleClass;
    private final Color color;

    BDMarkerType(String styleClass, Color color) {
        this.styleClass = styleClass;
        this.color = color;
    }

    /** 行号槽中使用的 CSS 类名。 */
    public String getStyleClass() {
        return styleClass;
    }

    /** 标记颜色（供扩展渲染使用）。 */
    public Color getColor() {
        return color;
    }
}
