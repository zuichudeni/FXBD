package com.xx.UI.basic.progressBar;

import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import com.xx.UI.util.BDMapping;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyListProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Worker;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BDTaskControlCenter extends BDControl {
    final SimpleListProperty<BDProgressContent> contents = new SimpleListProperty<>(FXCollections.observableArrayList());
    final List<BDProgressContent> tempContents = new ArrayList<>();
    final BDMapping tempMapping = new BDMapping();
    private final SimpleBooleanProperty show = new SimpleBooleanProperty();

    public BDTaskControlCenter() {
        mapping.addChildren(tempMapping);
    }

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDTaskControlCenterSkin(this);
    }

    public void pushTask(BDTask<?> task, boolean pausable, boolean closeable) {
        Objects.requireNonNull(task, "task不能为null");
        // 确保所有 UI 操作在 JavaFX 线程
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> pushTask(task, pausable, closeable));
            return;
        }
        // 已完成任务不再加入列表
        if (task.isDone()) return;
        BDProgressContent content = utilize();
        content.setTask(task);
        content.setPausable(pausable);
        content.setClosable(closeable);
        contents.add(content);

        // 监听任务状态变化
        tempMapping.addListener(task.stateProperty(), (_, oldState, newState) -> {
            if (newState == Worker.State.CANCELLED ||
                    newState == Worker.State.FAILED ||
                    newState == Worker.State.SUCCEEDED) {
                Platform.runLater(() -> recycle(content));
            }
        });
        // 监听器注册前任务可能已经完成
        if (task.isDone()) {
            Platform.runLater(() -> recycle(content));
        }
    }

    private BDProgressContent utilize() {
        if (!tempContents.isEmpty()) {
            BDProgressContent content = tempContents.removeFirst();
            content.setTask(null);
            return content;
        } else {
            return new BDProgressContent();
        }
    }

    private void recycle(BDProgressContent contentToRecycle) {
        // 已在 JavaFX 线程
        if (!contents.contains(contentToRecycle)) {
            return;
        }
        BDTask<?> task = contentToRecycle.getTask();
        if (task != null) {
            Worker.State state = task.getState();
            if (state != Worker.State.CANCELLED &&
                    state != Worker.State.FAILED &&
                    state != Worker.State.SUCCEEDED) {
                return;
            }
            tempMapping.disposeListener(task.stateProperty());
            contentToRecycle.setTask(null);
        }
        contents.remove(contentToRecycle);
        tempContents.add(contentToRecycle);
    }

    public boolean isShow() {
        return show.get();
    }

    public SimpleBooleanProperty showProperty() {
        return show;
    }

    public void show() {
        this.show.set(true);
    }

    public void hide() {
        this.show.set(false);
    }

    public ReadOnlyListProperty<BDProgressContent> contentsProperty() {
        return contents;
    }
}