package com.xx.demo;

import com.dlsc.fxmlkit.fxml.FxmlKit;
import com.xx.UI.complex.table.BDTableColumn;
import com.xx.UI.complex.table.BDTableColumnInitFactory;
import com.xx.UI.complex.table.BDTableView;
import com.xx.UI.complex.table.BDTableViewBySearch;
import com.xx.UI.ui.BDIcon;
import com.xx.UI.util.Util;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class BDTableViewDemo extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FxmlKit.enableDevelopmentMode();
        FxmlKit.setApplicationUserAgentStylesheet(Util.getResourceUrl("/css/cupertino-light.css"));

//        table<T> T为行数据对象。
//        column<T,S> S为T这个行数据对象在这一列的数据。
        BDTableView<Person> tableView = new BDTableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (int i = 0; i < 100; i++)
            tableView.getItems().add(new Person("测试" + i, "12121057878" + i, i % 2 == 0));
        BDTableColumn<Person, String> nameColumn = new BDTableColumn<>(tableView, new BDTableColumnInitFactory<>() {
            @Override
            public Node initGraphic(Person person, String s) {
                return Util.getImageView(25, BDIcon.NAME);
            }

            @Override
            public void rendering(Person person, String s, Node graphic, Text text, Region pane) {

            }

            @Override
            public String getInfo(Person person, String s) {
                if (s == null) return "";
                return s;
            }

            @Override
            public String init(Person person) {
                if (person == null)
                    return "";
                return person.name;
            }
        });
        nameColumn.setText("姓名");
        nameColumn.setGraphic(Util.getImageView(25, BDIcon.NAME));
        BDTableColumn<Person, String> phoneColumn = new BDTableColumn<>(tableView, new BDTableColumnInitFactory<>() {
            @Override
            public Node initGraphic(Person person, String s) {
                return Util.getImageView(25, BDIcon.I_PHONE_DEVICE);
            }

            @Override
            public void rendering(Person person, String s, Node graphic, Text text, Region pane) {

            }

            @Override
            public String getInfo(Person person, String s) {
                if (s == null) return "";
                return s;
            }

            @Override
            public String init(Person person) {
                if (person == null) return "";
                return person.phone;
            }
        });
        phoneColumn.setText("电话号码1");
        phoneColumn.setGraphic(Util.getImageView(25, BDIcon.I_PHONE_DEVICE));
        BDTableColumn<Person, String> phoneColumn1 = new BDTableColumn<>(tableView, new BDTableColumnInitFactory<>() {
            @Override
            public Node initGraphic(Person person, String s) {
                return Util.getImageView(25, BDIcon.I_PHONE_DEVICE);
            }

            @Override
            public void rendering(Person person, String s, Node graphic, Text text, Region pane) {

            }

            @Override
            public String getInfo(Person person, String s) {
                if (s == null) return "";
                return s;
            }

            @Override
            public String init(Person person) {
                if (person == null) return "";
                return person.phone;
            }
        });
        phoneColumn1.setText("电话号码2");
        phoneColumn1.setGraphic(Util.getImageView(25, BDIcon.I_PHONE_DEVICE));
        BDTableColumn<Person, Boolean> genderColumn = new BDTableColumn<>(tableView, new BDTableColumnInitFactory<>() {
            @Override
            public Node initGraphic(Person person, Boolean s) {
                return null;
            }

            @Override
            public void rendering(Person person, Boolean s, Node graphic, Text text, Region pane) {

            }

            @Override
            public String getInfo(Person person, Boolean aBoolean) {
                if (aBoolean == null) return "男";
                return aBoolean ? "男" : "女";
            }

            @Override
            public Boolean init(Person person) {
                if (person == null) return true;
                return person.gender;
            }
        });
        genderColumn.setText("性别");
        genderColumn.setGraphic(Util.getImageView(25, BDIcon.GENERATED));
        tableView.getColumns().addAll(nameColumn, phoneColumn, phoneColumn1, genderColumn);

        Scene scene = new Scene(new BDTableViewBySearch<>(tableView), 800, 600);
        stage.setTitle("BDTableView 测试");
        stage.setScene(scene);
        stage.show();
        stage.setAlwaysOnTop(true);
    }

    private record Person(String name, String phone, boolean gender) {
    }
}
