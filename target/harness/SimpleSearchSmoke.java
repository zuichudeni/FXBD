package com.xx.UI.complex;

import com.xx.UI.complex.list.BDListCellInitFactory;
import com.xx.UI.complex.list.BDListView;
import com.xx.UI.complex.list.BDListViewBySearch;
import com.xx.UI.complex.search.simple.box.BDSimpleSearchBox;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.concurrent.atomic.AtomicReference;

public class SimpleSearchSmoke extends Application {
    private static final AtomicReference<Throwable> failure = new AtomicReference<>();

    @Override
    public void start(Stage stage) {
        try {
            BDListView<String> list = new BDListView<>(new BDListCellInitFactory<>() {
                @Override
                public Node initGraphic(String s) {
                    return null;
                }

                @Override
                public void rendering(String s, Node graphic, Text text, Region pane) {
                }
            });
            list.getItems().addAll("alpha", "beta", "alphabet");
            BDListViewBySearch<String> pane = new BDListViewBySearch<>(list);
            pane.setShowSearchBox(true);
            stage.setScene(new Scene(pane, 700, 500));
            stage.show();

            pause(900, () -> {
                try {
                    BDSimpleSearchBox<String> box = pane.getSimpleSearchBox();
                    box.setSearchText("alpha");
                    pause(900, () -> {
                        try {
                            if (box.getSearchBlockCount() != 2)
                                throw new AssertionError("simple search count=" + box.getSearchBlockCount());
                            if (box.getSearchResult() == null
                                    || !"alpha".equals(box.getSearchResult().t()))
                                throw new AssertionError("simple search result=" + box.getSearchResult());
                            if (list.getSelectionModel().getSelectedItem() == null)
                                throw new AssertionError("list selection missing");

                            box.setSearchText("zzz");
                            pause(900, () -> {
                                try {
                                    if (box.getSearchBlockCount() != 0)
                                        throw new AssertionError("empty search count=" + box.getSearchBlockCount());
                                    if (box.getSearchResult() != null)
                                        throw new AssertionError("empty search result not null");
                                    System.out.println("SIMPLE SEARCH SMOKE OK");
                                    Platform.exit();
                                } catch (Throwable t) {
                                    fail(t);
                                }
                            });
                        } catch (Throwable t) {
                            fail(t);
                        }
                    });
                } catch (Throwable t) {
                    fail(t);
                }
            });
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void pause(double millis, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(_ -> action.run());
        pause.play();
    }

    private static void fail(Throwable t) {
        failure.set(t);
        t.printStackTrace();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
        if (failure.get() != null) {
            throw new AssertionError("SIMPLE SEARCH SMOKE FAILED", failure.get());
        }
    }
}
