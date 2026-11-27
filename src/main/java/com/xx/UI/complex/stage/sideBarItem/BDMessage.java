package com.xx.UI.complex.stage.sideBarItem;

import com.xx.UI.complex.stage.BDDialog;
import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;

import java.util.Date;
import java.util.Objects;

public class BDMessage<T> extends BDControl {
    private final BDDialog.BD_DIALOG_TYPE type;
    private final String title;
    private final Date date;
    private final T content;
    private final BDMessageInit<T> messageInit;
    private final SimpleBooleanProperty uncheck = new SimpleBooleanProperty(true);
    BDMessageItem messageItem;

    public BDMessage(BDDialog.BD_DIALOG_TYPE type, String title, Date date, T content) {
        this(type, title, date, content, null);
    }

    public BDMessage(BDDialog.BD_DIALOG_TYPE type, String title, Date date, T content, BDMessageInit<T> messageInit) {
        this.type = Objects.requireNonNull(type, "type不能为null");
        this.title = title;
        this.date = Objects.requireNonNull(date, "date不能为null");
        this.content = content;
        this.messageInit = messageInit != null ? messageInit : new BDMessageInit<>() {
            @Override
            public Node Init(BDMessage<T> message) {
                return BDMessageInit.super.Init(message);
            }
        };
    }

    public T getContent() {
        return content;
    }

    public Date getDate() {
        return date;
    }

    public BDMessageInit<T> getMessageInit() {
        return messageInit;
    }

    public String getTitle() {
        return title;
    }

    public BDDialog.BD_DIALOG_TYPE getType() {
        return type;
    }

    public boolean isUncheck() {
        return uncheck.get();
    }

    /**
     * @deprecated 布尔属性请使用 {@link #isUncheck()}。
     */
    @Deprecated(since = "1.0", forRemoval = false)
    public boolean getUncheck() {
        return isUncheck();
    }

    public void setUncheck(boolean uncheck) {
        this.uncheck.set(uncheck);
    }

    public SimpleBooleanProperty uncheckProperty() {
        return uncheck;
    }

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDMessageSkin<>(this);
    }
}
