package com.xx.UI.basic.progressBar;

import com.xx.UI.complex.stage.BDDialog;
import com.xx.UI.complex.stage.BDHeaderBarBuilder;
import com.xx.UI.complex.stage.BDStageBuilder;
import com.xx.UI.ui.BDIcon;
import com.xx.UI.ui.BDSkin;
import com.xx.UI.util.BDMapping;
import com.xx.UI.util.LazyValue;
import com.xx.UI.util.Util;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class BDTaskControlCenterSkin extends BDSkin<BDTaskControlCenter> {
    private final HBox root;
    private final Label title;
    private final Label title1;
    private final ProgressBar bar;
    private final Text size;
    private final VBox contentList;
    private final Tooltip tooltip;
    private final BDMapping taskBindingMapping;   // 负责第一个任务的属性绑定
    private LazyValue<Stage> stage;
    private LazyValue<Node> success;

    protected BDTaskControlCenterSkin(BDTaskControlCenter bdTaskControlCenter) {
        root = new HBox();
        title = new Label();
        title1 = new Label();
        bar = new ProgressBar();
        size = new Text();
        contentList = new VBox(5);
        tooltip = new Tooltip();
        taskBindingMapping = new BDMapping();
        super(bdTaskControlCenter);
    }

    @Override
    public void initEvent() {
        mapping.addEventFilter(control, MouseEvent.MOUSE_CLICKED, _ -> {
            Stage stageObj = stage.get();
            // 每次显示前动态设置 owner，避免 control 未加入场景时 owner 为 null
            if (control.getScene() != null && control.getScene().getWindow() != null && stageObj.getOwner() == null) {
                stageObj.initOwner(control.getScene().getWindow());
            }
            if (stageObj.isShowing())
                stageObj.close();
            else
                stageObj.show();
        });
    }

    @Override
    public void initProperty() {
        // 监听任务列表变化，更新顶部进度条和标题，同时刷新弹窗内列表
        mapping.addListener(() -> {
            ObservableList<BDProgressContent> list = control.contents.get();
            // 清除旧的绑定（重要，防止内存泄漏和错误绑定）
            taskBindingMapping.dispose();
            contentList.getChildren().clear();

            if (list.isEmpty()) {
                // 解绑后手动设置空状态
                title.textProperty().unbind();
                bar.progressProperty().unbind();
                title.setText("--");
                bar.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
                size.setText("");
                contentList.getChildren().addAll(success.get());
            } else {
                BDProgressContent first = list.getFirst();
                // 绑定到第一个任务的 message 和 progress
                taskBindingMapping.bindProperty(title.textProperty(), first.getTask().messageProperty())
                        .bindProperty(bar.progressProperty(), first.getTask().progressProperty());
                size.setText(list.size() > 1 ? "+" + (list.size() - 1) : "");
                for (BDProgressContent content : list)
                    contentList.getChildren().add(content);
            }
        }, true, (ObservableList<?>) control.contents);

        // tooltip 跟随标题，只绑定一次
        tooltip.textProperty().bind(title.textProperty());
        title1.textProperty().bind(title.textProperty());
        mapping.addDisposeEvent(taskBindingMapping::dispose);
        mapping.addDisposeEvent(() -> stage.applyIfNotNone(Stage::close));
    }

    @Override
    public void initUI() {
        title.setMouseTransparent(true);
        title1.setMouseTransparent(true);
        control.setTooltip(tooltip);
        success = new LazyValue<>(() -> {
            HBox hBox = new HBox();
            Text emptyText = new Text("所有任务后台已完成");
            emptyText.getStyleClass().add("bd-control-center-stage-empty-text");
            hBox.getStyleClass().add("bd-control-center-stage-empty-content");
            hBox.getChildren().addAll(Util.getImageView(25, BDIcon.SUCCESS_DIALOG), emptyText);
            return hBox;
        });

        stage = new LazyValue<>(() -> {
            contentList.getStyleClass().add("bd-task-control-center-stage-content");
            BDHeaderBarBuilder header = new BDHeaderBarBuilder()
                    .addCenter(title1)
                    .addTitle("进程")
                    .setStyleClass(BDStageBuilder.BD_STAGE_STYLE.STYLE1.getStyle())
                    .addCloseButton();
            ScrollPane content = new ScrollPane(contentList);
            content.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            mapping.bindProperty(contentList.prefWidthProperty(), content.widthProperty());
            Stage build = new BDDialog()
                    .setDialogType(BDDialog.BD_DIALOG_TYPE.NONE)
                    .setHeader(header)
                    .setContent(content)
                    .setSize(600, 400)
                    .build(control, false);
            build.setAlwaysOnTop(true);
            // 不在构造时设置 owner，留到显示前动态设置
            return build;
        });

        root.getStyleClass().add("bd-task-control-center");
        title.getStyleClass().add("bd-task-control-center-title");
        title1.getStyleClass().add("bd-task-control-center-title");
        bar.getStyleClass().add("bd-task-control-center-bar");
        size.getStyleClass().add("bd-task-control-center-size");

        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        root.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(title, bar, size);
        getChildren().setAll(root);
    }
}