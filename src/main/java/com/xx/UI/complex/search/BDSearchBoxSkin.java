package com.xx.UI.complex.search;

import com.xx.UI.basic.button.BDButton;
import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.ui.BDIcon;
import com.xx.UI.ui.BDSkin;
import com.xx.UI.util.Util;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.List;


public class BDSearchBoxSkin extends BDSkin<BDSearchBox> {
    private static final PseudoClass ERROR =
            PseudoClass.getPseudoClass("error");
    public ContextMenu searchFilterButtonContextMenu;
    private CheckMenuItem searchSelect;
    private CheckMenuItem wholeWord;
    private SplitPane splitPane;
    private StackPane retractContent;
    private BDButton retractButton;
    private VBox leftPane;
    private BDButton searchHistoryButton;
    private TextArea searchField;
    private BDButton searchCleanButton;
    private BDButton searchNewLineButton;
    private BDButton searchCaseButton;
    private BDButton searchRegularExpressionButton;
    private Text searchResultText;
    private BDButton searchPreviousButton;
    private BDButton searchNextButton;
    private BDButton searchFilterButton;
    private BDButton searchMorButton;
    private BDButton searchCloseButton;

    private VBox rightPane;
    private BDButton replaceHistoryButton;
    private TextArea replaceField;
    private BDButton replaceCleanButton;
    private BDButton replaceNewLineButton;
    private Button replaceButton;
    private Button replaceAllButton;
    private HBox content;
    private HBox leftTop;
    private HBox leftBottom;
    private HBox rightTop;
    private HBox rightBottom;

    protected BDSearchBoxSkin(BDSearchBox bdSearchBox) {
        super(bdSearchBox);
    }

    @Override
    public void initEvent() {
        KeyCombination newLine = KeyCombination.keyCombination("Ctrl+Shift+Enter");
        KeyCombination caseKey = KeyCombination.keyCombination("Alt+C");
        KeyCombination regularExpression = KeyCombination.keyCombination("Alt+X");
        KeyCombination wholeWordKey = KeyCombination.keyCombination("Alt+W");
        KeyCombination filterKey = KeyCombination.keyCombination("Ctrl+Alt+F");
        KeyCombination historyKey = KeyCombination.keyCombination("Alt+Down");
        KeyCombination searchSelectText = KeyCombination.keyCombination("Ctrl+Alt+E");
        searchSelect.setAccelerator(searchSelectText);
        mapping
                .addEventHandler(searchPreviousButton, ActionEvent.ACTION, _ -> control.previousSearchBlock())
                .addEventHandler(searchNextButton, ActionEvent.ACTION, _ -> control.nextSearchBlock())
                .addEventHandler(searchHistoryButton, ActionEvent.ACTION, _ -> showSearchHistory())
                .addEventHandler(replaceHistoryButton, ActionEvent.ACTION, _ -> showReplaceHistory())
                .addEventHandler(searchMorButton, ActionEvent.ACTION, _ -> showMoreMenu())
                .addEventHandler(searchFilterButton, ActionEvent.ACTION, _ -> {
                    searchFilterButtonContextMenu.show(searchFilterButton, Side.BOTTOM, 0, 0);
                })
                .addEventHandler(searchCloseButton, ActionEvent.ACTION, _ -> control.searchPane.setShowSearchBox(false))
                .addEventFilter(control, KeyEvent.KEY_PRESSED, event -> {
                    if (caseKey.match(event))
                        searchCaseButton.fire();
                    if (regularExpression.match(event))
                        searchRegularExpressionButton.fire();
                    if (wholeWordKey.match(event))
                        wholeWord.setSelected(!wholeWord.isSelected());
                    if (filterKey.match(event))
                        searchFilterButtonContextMenu.show(searchFilterButton, Side.BOTTOM, 0, 0);
                    if (searchFilterButtonContextMenu.isShowing() && searchSelectText.match(event))
                        searchSelect.setSelected(!searchSelect.isSelected());
                })
                .addEventFilter(searchField, KeyEvent.KEY_PRESSED, event -> {
                    if (historyKey.match(event)) {
                        event.consume();
                        showSearchHistory();
                        return;
                    }
                    if (newLine.match(event)) {
                        event.consume();
                        searchNewLineButton.fire();
                        return;
                    }
                    if (event.getCode().equals(KeyCode.ENTER)) {
                        event.consume();
                        control.addSearchHistory(searchField.getText());
                        if (event.isShiftDown()) control.previousSearchBlock();
                        else control.nextSearchBlock();
                    }
                })
                .addEventFilter(replaceField, KeyEvent.KEY_PRESSED, event -> {
                    if (historyKey.match(event)) {
                        event.consume();
                        showReplaceHistory();
                        return;
                    }
                    if (newLine.match(event)) {
                        event.consume();
                        replaceNewLineButton.fire();
                        return;
                    }
                    if (event.getCode().equals(KeyCode.ENTER)) {
                        event.consume();
                        replaceButton.fire();
                    }
                })
                .addEventHandler(retractButton, ActionEvent.ACTION, _ -> control.setRetract(!control.isRetract()))
                .addEventHandler(searchCleanButton, ActionEvent.ACTION, _ -> {
                    searchField.clear();
                    searchField.requestFocus();
                })
                .addEventHandler(replaceCleanButton, ActionEvent.ACTION, _ -> {
                    replaceField.clear();
                    replaceField.requestFocus();
                })
                .addEventHandler(replaceNewLineButton, ActionEvent.ACTION, _ -> {
                    replaceField.appendText("\n");
                    replaceField.requestFocus();
                })
                .addEventHandler(searchNewLineButton, ActionEvent.ACTION, _ -> {
                    searchField.appendText("\n");
                    searchField.requestFocus();
                })
                .addEventHandler(searchCaseButton, ActionEvent.ACTION, _ -> searchField.requestFocus())
                .addEventHandler(searchRegularExpressionButton, ActionEvent.ACTION, _ -> searchField.requestFocus())
                .addEventHandler(replaceButton, ActionEvent.ACTION, _ -> {
                    int index = control.getSearchBlockIndex();
                    List<BDSearchBox.SearchBlock> blocks = control.getSearchBlocks();
                    if (index < 0 || index >= blocks.size()) return;
                    List<BDSearchBox.SearchResult> list = blocks.get(index).getResults();
                    if (list.isEmpty()) return;
                    BDTextAreaContent.Point start = new BDTextAreaContent.Point(
                            list.getFirst().line(), list.getFirst().startOffset());
                    BDTextAreaContent.Point end = new BDTextAreaContent.Point(
                            list.getLast().line(), list.getLast().endOffset());
                    String replacement = replaceField.getText();
                    control.addReplaceHistory(replacement);
                    control.searchPane.replace(start, end, replacement);
                    Platform.runLater(control::refresh);
                })
                .addEventHandler(replaceAllButton, ActionEvent.ACTION, _ -> {
                    String pattern = control.getRegularExpression();
                    if (pattern.isEmpty()) return;
                    String resource = control.isSearchSelected()
                            ? control.searchPane.bdSearchResource.getSelectedResource()
                            : control.searchPane.bdSearchResource.getResource();
                    String replaceStr = replaceField.getText();
                    try {
                        if (!control.isSearchRegex()
                                && control.searchPane.replaceAllMatches(
                                        control.getSearchBlocks(), replaceStr)) {
                            // 字面量逐块替换，保留未命中区域的节点/样式
                            control.addReplaceHistory(replaceStr);
                            Platform.runLater(control::refresh);
                            return;
                        }
                        String replaced = replaceAllMatches(resource, pattern, replaceStr,
                                control.isWholeWord());
                        control.addReplaceHistory(replaceStr);
                        control.searchPane.replaceAll().replace(resource, replaced, replaceStr, control.isSearchSelected());
                        Platform.runLater(control::refresh);
                    } catch (IllegalArgumentException ex) {
                        // 非法正则或非法分组引用：保留原内容并清空结果
                        control.searchPane.clearSearch();
                    }
                });
    }

    /**
     * 替换全部匹配；与搜索保持一致，wholeWord 为 true 时只替换完整单词。
     */
    private static String replaceAllMatches(String source, String regex, String replacement,
                                            boolean wholeWord) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(source);
        StringBuilder result = new StringBuilder(source.length());
        while (matcher.find()) {
            if (matcher.start() == matcher.end()) continue;
            if (wholeWord && !isWholeWord(source, matcher.start(), matcher.end())) continue;
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static boolean isWholeWord(String text, int start, int end) {
        boolean left = start <= 0 || !isWordChar(text.charAt(start - 1));
        boolean right = end >= text.length() || !isWordChar(text.charAt(end));
        return left && right;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private void showSearchHistory() {
        showHistoryMenu(searchHistoryButton, control.getSearchHistory(), searchField);
    }

    private void showReplaceHistory() {
        showHistoryMenu(replaceHistoryButton, control.getReplaceHistory(), replaceField);
    }

    private void showHistoryMenu(javafx.scene.Node owner, List<String> history, TextArea field) {
        ContextMenu menu = new ContextMenu();
        if (history.isEmpty()) {
            MenuItem empty = new MenuItem("暂无历史");
            empty.setDisable(true);
            menu.getItems().add(empty);
        } else {
            for (String text : history) {
                MenuItem item = new MenuItem(text);
                item.setOnAction(_ -> {
                    field.setText(text);
                    field.positionCaret(text.length());
                    field.requestFocus();
                });
                menu.getItems().add(item);
            }
            menu.getItems().add(new SeparatorMenuItem());
            MenuItem clear = new MenuItem("清空历史");
            clear.setOnAction(_ -> {
                if (field == searchField) control.clearSearchHistory();
                else control.clearReplaceHistory();
            });
            menu.getItems().add(clear);
        }
        menu.show(owner, Side.BOTTOM, 0, 0);
    }

    private void showMoreMenu() {
        ContextMenu menu = new ContextMenu();
        MenuItem clearSearch = new MenuItem("清空搜索历史");
        clearSearch.setOnAction(_ -> control.clearSearchHistory());
        MenuItem clearReplace = new MenuItem("清空替换历史");
        clearReplace.setOnAction(_ -> control.clearReplaceHistory());
        MenuItem focusField = new MenuItem("聚焦搜索框");
        focusField.setOnAction(_ -> {
            searchField.requestFocus();
            searchField.selectAll();
        });
        menu.getItems().addAll(focusField, new SeparatorMenuItem(), clearSearch, clearReplace);
        menu.show(searchMorButton, Side.BOTTOM, 0, 0);
    }

    @Override
    public void initProperty() {
        if (searchFilterButtonContextMenu != null) {
            mapping.addDisposeEvent(searchFilterButtonContextMenu::hide);
        }
        mapping.binding(searchResultText.textProperty(), Bindings.createStringBinding(() -> {
                    if (control.isSearching()) {
                        searchResultText.pseudoClassStateChanged(ERROR, false);
                        return "搜索中…";
                    }
                    String error = control.getSearchError();
                    if (error != null && !error.isEmpty()) {
                        searchResultText.pseudoClassStateChanged(ERROR, true);
                        return error;
                    }
                    boolean noResult = searchField.getText() != null
                            && !searchField.getText().isEmpty() && control.getSearchBlockCount() == 0;
                    searchResultText.pseudoClassStateChanged(ERROR, noResult);
                    if (control.getSearchBlockCount() == 0) return "0 个结果";
                    return control.getSearchBlockIndex() + 1 + " / " + control.getSearchBlockCount();
                }, control.searchBlockCountProperty(), control.searchBlockIndexProperty(),
                        control.searchingProperty(), control.searchErrorProperty(), searchField.textProperty()))
                .bindProperty(rightTop.prefHeightProperty(), leftTop.heightProperty())
                .bindProperty(rightBottom.prefHeightProperty(), leftBottom.heightProperty())
                .bindBidirectional(searchField.textProperty(), control.searchTextProperty())
                .bindBidirectional(searchSelect.selectedProperty(), control.searchSelectedProperty())
                .bindBidirectional(wholeWord.selectedProperty(), control.wholeWordProperty())
                .bindBidirectional(control.searchCaseProperty(), searchCaseButton.selectedProperty())
                .bindBidirectional(control.searchRegexProperty(), searchRegularExpressionButton.selectedProperty())
                .bindProperty(retractButton.rotateProperty(), control.retractProperty().map(r -> r ? 180 : -90))
                .bindProperty(searchCleanButton.visibleProperty(), searchField.textProperty().isNotEmpty())
                .bindProperty(replaceCleanButton.visibleProperty(), replaceField.textProperty().isNotEmpty())
                .bindProperty(replaceButton.disableProperty(), control.searchBlockCountProperty().lessThan(1))
                .bindProperty(replaceAllButton.disableProperty(), control.searchBlockCountProperty().lessThan(1))
                .addListener(() -> {
                    String s = "搜索";
                    if (searchRegularExpressionButton.isSelected() && searchCaseButton.isSelected())
                        s = "区分大小写(c) 和 正则表达式(x)";
                    else if (searchCaseButton.isSelected())
                        s = "区分大小写(c)";
                    else if (searchRegularExpressionButton.isSelected())
                        s = "正则表达式(x)";
                    searchField.setPromptText(s);
                }, true, searchCaseButton.selectedProperty(), searchRegularExpressionButton.selectedProperty())
                .addListener(() -> {
                    if (retractButton.getTooltip() == null)
                        retractButton.setTooltip(new Tooltip());
                    retractButton.getTooltip().setText((control.isRetract() ? "显示" : "隐藏") + "替换字段  Ctrl+" + (control.isRetract() ? "R" : "F"));
                    if (control.isRetract()) {
                        leftPane.getChildren().remove(leftBottom);
                        rightPane.getChildren().remove(rightBottom);
                    } else {
                        leftPane.getChildren().add(leftBottom);
                        rightPane.getChildren().add(rightBottom);
                    }
                }, true, control.retractProperty());
    }


    @Override
    public void initUI() {
        content = new HBox(retractContent = new StackPane(retractButton = new BDButton()), splitPane = new SplitPane());
        content.setFillHeight(true);
        HBox.setHgrow(splitPane, Priority.ALWAYS);
        content.getStyleClass().add("content");
        retractContent.setMinHeight(Region.USE_PREF_SIZE);
        retractContent.setMaxHeight(Region.USE_PREF_SIZE);
        retractContent.getStyleClass().add("retract-content");
        retractButton.setSelectable(false);
        retractButton.setDefaultGraphic(Util.getImageView(20, BDIcon.PLAY_BACK));
        splitPane.setOrientation(Orientation.HORIZONTAL);
        initLeftPane();
        initRightPane();
        getChildren().setAll(content);

        control.setPrefWidth(Region.USE_COMPUTED_SIZE);
        control.setMaxWidth(Double.MAX_VALUE);
        control.setPrefHeight(Region.USE_COMPUTED_SIZE);
        control.setMaxHeight(Region.USE_PREF_SIZE);
    }

    private void initLeftPane() {
        leftPane = new VBox();
        leftPane.setMinSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        leftPane.setMaxSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        leftPane.getStyleClass().add("left-pane");
        splitPane.getItems().add(leftPane);
        searchHistoryButton = new BDButton();
        searchHistoryButton.setSelectable(false);
        searchHistoryButton.setDefaultGraphic(Util.getImageView(20, BDIcon.SEARCH_HISTORY));
        searchHistoryButton.setTooltip(new Tooltip("搜索历史记录  Alt+向下箭头"));
        searchField = Util.getInputContent(3);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchCleanButton = new BDButton();
        searchCleanButton.setSelectable(false);
        searchCleanButton.getStyleClass().add("circle");
        searchCleanButton.setDefaultGraphic(Util.getImageView(20, BDIcon.CLOSE_SMALL));
        searchNewLineButton = new BDButton();
        searchNewLineButton.setSelectable(false);
        searchNewLineButton.setDefaultGraphic(Util.getImageView(20, BDIcon.NEW_LINE));
        searchNewLineButton.setTooltip(new Tooltip("新行  Ctrl+Shift+Enter"));
        searchCaseButton = new BDButton();
        searchCaseButton.setDefaultGraphic(Util.getImageView(20, BDIcon.MATCH_CASE));
        searchCaseButton.setTooltip(new Tooltip("区分大小写  Alt+C"));
        searchRegularExpressionButton = new BDButton();
        searchRegularExpressionButton.setDefaultGraphic(Util.getImageView(20, BDIcon.REGEX));
        searchRegularExpressionButton.setTooltip(new Tooltip("正则表达式  Alt+X"));

        replaceHistoryButton = new BDButton();
        replaceHistoryButton.setSelectable(false);
        replaceHistoryButton.setDefaultGraphic(Util.getImageView(20, BDIcon.SEARCH_HISTORY));
        replaceHistoryButton.setTooltip(new Tooltip("替换历史记录  Alt+向下箭头"));
        replaceField = Util.getInputContent(3);
        replaceField.setPromptText("替换");
        HBox.setHgrow(replaceField, Priority.ALWAYS);
        replaceCleanButton = new BDButton();
        replaceCleanButton.getStyleClass().add("circle");
        replaceCleanButton.setSelectable(false);
        replaceCleanButton.setDefaultGraphic(Util.getImageView(20, BDIcon.CLOSE_SMALL));
        replaceNewLineButton = new BDButton();
        replaceNewLineButton.setSelectable(false);
        replaceNewLineButton.setDefaultGraphic(Util.getImageView(20, BDIcon.NEW_LINE));
        replaceNewLineButton.setTooltip(new Tooltip("新行  Ctrl+Shift+Enter"));
        replaceButton = new Button();

        leftTop = new HBox(searchHistoryButton, searchField, searchCleanButton, searchNewLineButton, searchCaseButton, searchRegularExpressionButton);
        leftTop.getStyleClass().add("top-pane");
        leftBottom = new HBox(replaceHistoryButton, replaceField, replaceCleanButton, replaceNewLineButton);
        leftBottom.getStyleClass().add("bottom-pane");
        leftPane.getChildren().add(leftTop);

        leftPane.setPrefHeight(Region.USE_COMPUTED_SIZE);
        leftPane.setMaxHeight(Region.USE_COMPUTED_SIZE);
        leftPane.setMinHeight(Region.USE_COMPUTED_SIZE);
    }

    private void initRightPane() {
        rightPane = new VBox();
        rightPane.setMinSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        rightPane.setMaxSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        rightPane.getStyleClass().add("right-pane");
        splitPane.getItems().add(rightPane);
        searchResultText = new Text();
        searchResultText.getStyleClass().add("result");
        searchPreviousButton = new BDButton();
        searchPreviousButton.setSelectable(false);
        searchPreviousButton.setDefaultGraphic(Util.getImageView(20, BDIcon.UP));
        searchPreviousButton.setTooltip(new Tooltip("上一个匹配项  Shift+F3"));
        searchNextButton = new BDButton();
        searchNextButton.setSelectable(false);
        searchNextButton.setDefaultGraphic(Util.getImageView(20, BDIcon.DOWN));
        searchNextButton.setTooltip(new Tooltip("下一个匹配项  F3"));
        searchFilterButton = new BDButton();
        searchFilterButton.setSelectable(false);
        searchFilterButton.setDefaultGraphic(Util.getImageView(20, BDIcon.FILTER));
        searchFilterButton.setTooltip(new Tooltip("筛选搜索结果  Ctrl+Alt+F"));
        searchFilterButtonContextMenu = new ContextMenu();
        searchSelect = new CheckMenuItem("在所选内容中搜索");
        wholeWord = new CheckMenuItem("全字匹配  Alt+W");
        searchFilterButtonContextMenu.getItems().addAll(searchSelect, wholeWord);
        searchMorButton = new BDButton();
        searchMorButton.setSelectable(false);
        searchMorButton.setDefaultGraphic(Util.getImageView(20, BDIcon.MORE_VERTICAL));
        searchMorButton.setTooltip(new Tooltip("更多搜索操作"));
        searchCloseButton = new BDButton();
        searchCloseButton.setSelectable(false);
        searchCloseButton.getStyleClass().add("circle");
        searchCloseButton.setDefaultGraphic(Util.getImageView(20, BDIcon.CLOSE_SMALL));
        searchCloseButton.setTooltip(new Tooltip("关闭搜索  Esc"));

        replaceButton = new Button("替换(P)");
        replaceAllButton = new Button("全部替换(A)");

        rightTop = new HBox(searchResultText, searchPreviousButton, searchNextButton, searchFilterButton, searchMorButton, Util.getHBoxSpring(), searchCloseButton);
        rightTop.setMinHeight(Region.USE_PREF_SIZE);
        rightTop.setMaxHeight(Region.USE_PREF_SIZE);
        rightTop.getStyleClass().add("top-pane");
        rightBottom = new HBox(replaceButton, replaceAllButton);
        rightBottom.setMinHeight(Region.USE_PREF_SIZE);
        rightBottom.setMaxHeight(Region.USE_PREF_SIZE);
        rightBottom.getStyleClass().add("bottom-pane");
        rightPane.getChildren().add(rightTop);
    }
}
