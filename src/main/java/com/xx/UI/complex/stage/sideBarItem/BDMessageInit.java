package com.xx.UI.complex.stage.sideBarItem;

import javafx.scene.Node;
import javafx.scene.text.Text;

public interface BDMessageInit<T> {
    default Node Init(BDMessage<T> message) {
        Object content = message.getContent();
        Text text = new Text(content == null ? "" : content.toString());
        text.wrappingWidthProperty().bind(message.widthProperty().subtract(20));
        return text;
    }

    /** 规范命名别名，保留 {@link #Init(BDMessage)} 以兼容旧代码。 */
    default Node init(BDMessage<T> message) {
        return Init(message);
    }
}
