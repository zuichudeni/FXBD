package com.xx.UI.basic;

import com.xx.UI.basic.button.BDButton;
import com.xx.UI.basic.progressBar.BDLoadPane;
import com.xx.UI.basic.progressBar.BDProgressContent;
import com.xx.UI.basic.progressBar.BDTask;
import com.xx.UI.complex.stage.BDStageBuilder;
import com.xx.UI.complex.stage.sideBarItem.BDMessage;
import com.xx.UI.complex.stage.BDDialog;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

public class BasicSmoke extends Application {
    private static final AtomicReference<Throwable> failure = new AtomicReference<>();

    @Override
    public void start(Stage stage) {
        try {
            BDButton button = new BDButton("执行");
            button.setLoad(true);
            BDLoadPane loadPane = new BDLoadPane(new Label("内容"));
            loadPane.setLoad(true);
            BDProgressContent progress = new BDProgressContent();
            BDTask<Integer> task = new BDTask<>() {
                @Override
                protected Integer work() {
                    return 1;
                }
            };
            progress.setTask(task);
            BDMessage<String> message = new BDMessage<>(
                    BDDialog.BD_DIALOG_TYPE.INFORMATION, null, new Date(), null);
            VBox root = new VBox(button, loadPane, progress, message);
            stage.setScene(new Scene(root, 500, 400));
            stage.show();

            PauseTransition pause = new PauseTransition(Duration.millis(500));
            pause.setOnFinished(_ -> {
                try {
                    if (!button.getPseudoClassStates().contains(PseudoClass.getPseudoClass("load")))
                        throw new AssertionError("button load pseudo missing");
                    if (!button.isMouseTransparent())
                        throw new AssertionError("button should be mouse transparent while loading");
                    button.setLoad(false);
                    if (button.getPseudoClassStates().contains(PseudoClass.getPseudoClass("load")))
                        throw new AssertionError("button load pseudo not cleared");
                    if (button.isMouseTransparent())
                        throw new AssertionError("button mouse transparent not restored");

                    loadPane.setLoadAnimatable(false);
                    if (loadPane.lookup(".bd-load-vbox") == null)
                        throw new AssertionError("load pane content hidden when animation disabled");

                    BDStageBuilder builder = new BDStageBuilder();
                    Stage built = builder.build();
                    Scene first = built.getScene();
                    if (first == null) throw new AssertionError("stage scene missing");
                    if (builder.build().getScene() != first)
                        throw new AssertionError("build is not idempotent");

                    System.out.println("BASIC SMOKE OK");
                    Platform.exit();
                } catch (Throwable t) {
                    fail(t);
                }
            });
            pause.play();
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void fail(Throwable t) {
        failure.set(t);
        t.printStackTrace();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
        if (failure.get() != null) throw new AssertionError("BASIC SMOKE FAILED", failure.get());
    }
}
