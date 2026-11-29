package com.xx.UI.complex;

import com.xx.UI.complex.list.BDListCellInitFactory;
import com.xx.UI.complex.list.BDListView;
import com.xx.UI.complex.table.BDTableColumn;
import com.xx.UI.complex.table.BDTableColumnInitFactory;
import com.xx.UI.complex.table.BDTableView;
import com.xx.UI.complex.tree.BDTreeCellInitFactory;
import com.xx.UI.complex.tree.BDTreeView;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class CollectionsSmoke extends Application {
    private static final AtomicReference<Throwable> failure = new AtomicReference<>();

    private BDListView<String> list;
    private BDTreeView<String> tree;
    private BDTableView<String> table;

    @Override
    public void start(Stage stage) {
        try {
            list = new BDListView<>(new BDListCellInitFactory<>() {
                @Override
                public Node initGraphic(String s) {
                    return new Label("G");
                }

                @Override
                public void rendering(String s, Node graphic, Text text, Region pane) {
                }
            });
            list.getItems().addAll("alpha", "beta");
            list.setPrefHeight(150);

            tree = new BDTreeView<>(new BDTreeCellInitFactory<>() {
                @Override
                public Node initGraphic(String s) {
                    return new Label("G");
                }

                @Override
                public void rendering(String s, Node graphic, Text text, Region pane) {
                }

                @Override
                public int compare(String o1, String o2) {
                    return String.valueOf(o1).compareTo(String.valueOf(o2));
                }
            });
            TreeItem<String> rootItem = new TreeItem<>("root");
            rootItem.getChildren().addAll(new TreeItem<>("child1"), new TreeItem<>("child2"));
            rootItem.setExpanded(true);
            tree.setRoot(rootItem);
            tree.setPrefHeight(150);

            table = new BDTableView<>();
            table.getItems().addAll("row1", "row2");
            BDTableColumn<String, String> column = new BDTableColumn<>(table, new BDTableColumnInitFactory<>() {
                @Override
                public Node initGraphic(String row, String value) {
                    return new Label("G");
                }

                @Override
                public void rendering(String row, String value, Node graphic, Text text, Region pane) {
                }

                @Override
                public String init(String row) {
                    return row;
                }

                @Override
                public String getInfo(String row, String value) {
                    return value == null ? "" : value;
                }
            });
            column.setText("value");
            table.getColumns().add(column);
            table.setPrefHeight(150);

            VBox root = new VBox(8, list, tree, table);
            root.setPrefSize(700, 500);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

            delay(600, () -> {
                try {
                    assertTexts(list, "alpha", "beta");
                    assertTexts(tree, "root", "child1", "child2");
                    assertTexts(table, "row1", "row2");
                    list.getItems().set(0, "changed");
                    tree.getRoot().getChildren().get(0).setValue("changedChild");
                    table.getItems().set(0, "changedRow");
                    delay(600, () -> {
                        try {
                            assertTexts(list, "changed", "beta");
                            assertTexts(tree, "root", "changedChild", "child2");
                            assertTexts(table, "changedRow", "row2");
                            System.out.println("COLLECTIONS SMOKE OK");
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
    }

    private static void assertTexts(javafx.scene.Parent parent, String... expected) {
        parent.applyCss();
        parent.layout();
        List<String> actual = parent.lookupAll("*").stream()
                .filter(Text.class::isInstance)
                .map(n -> ((Text) n).getText())
                .filter(s -> s != null && !s.isBlank())
                .toList();
        for (String s : expected) {
            if (actual.stream().noneMatch(s::equals)) {
                throw new AssertionError("missing text '" + s + "' in " + actual);
            }
        }
    }

    private static void delay(double millis, Runnable action) {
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
            throw new AssertionError("COLLECTIONS SMOKE FAILED", failure.get());
        }
    }
}
