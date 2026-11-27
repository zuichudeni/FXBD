package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.search.BDSearchBox;
import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.content.BDTextAreaContent.Point;
import com.xx.UI.complex.textArea.content.listener.SelectRangeChangeListener;
import com.xx.UI.complex.textArea.content.segment.NodeSegment;
import com.xx.UI.complex.textArea.content.segment.Paragraph;
import com.xx.UI.complex.textArea.content.segment.Segment;
import com.xx.UI.complex.textArea.content.segment.TextSegment;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.Analyse;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.DataBlock;
import com.xx.UI.complex.textArea.view.dataFormat.mark.MARK_DIRECTION;
import com.xx.UI.complex.textArea.view.dataFormat.mark.Mark;
import com.xx.UI.complex.textArea.view.dataFormat.mark.MarkNode;
import com.xx.UI.ui.BDUI;
import com.xx.UI.ui.BDVirtualUI;
import com.xx.UI.util.BDMapping;
import com.xx.UI.util.BDScheduler;
import com.xx.UI.util.Util;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.HitInfo;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@SuppressWarnings("unchecked")
public class BDTextCell extends ListCell<Object> implements BDUI, BDVirtualUI {
    private static final PseudoClass SELECT = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass CARET_LINE = PseudoClass.getPseudoClass("caret-line");
    private static final PseudoClass UNFOCUSED = PseudoClass.getPseudoClass("unfocused");
    protected final BDMapping mapping = new BDMapping();
    protected final BDMapping virtualMapping = new BDMapping();
    protected final BDTextAreaListView listView;
    protected final BDTextAreaContent content;
    protected final BDTextArea textArea;
    /* 专门负责放置文本节点的容器 */
    protected final HBox flowPane = new HBox();
    /* 光标 */
    private final Rectangle caretPath = new Rectangle();
    /* 专门负责放置高亮节点的容器 */
    private final AnchorPane selectionRange = new AnchorPane();
    private final AnchorPane tempSelectionRange = new BDTempFillPane();
    /* 专门储存搜索到的高亮节点容器 */
    private final AnchorPane searchResultLayout = new AnchorPane();
    private final AnchorPane fillLayout = new AnchorPane(selectionRange);
    // ===== IDEA 风格编辑器外观 =====
    private final Rectangle currentLine = new Rectangle();
    private final Pane indentGuides = new Pane();
    private final HBox gutter = new HBox();
    /** 书签/断点等标记区域（固定在行号左侧，不随水平滚动）。 */
    private final StackPane markerPane = new StackPane();
    private final Label lineNumber = new Label();
    private final Rectangle bracketCurrent = new Rectangle();
    private final Rectangle bracketMatch = new Rectangle();
    /**
     * 内容层：包含文本、选区、光标、括号高亮等。
     * 水平滚动时只平移这一层，行号槽（gutter）保持固定。
     */
    protected final AnchorPane contentLayer = new AnchorPane(
            indentGuides, fillLayout, flowPane, searchResultLayout, tempSelectionRange,
            bracketCurrent, bracketMatch, caretPath);
    protected final AnchorPane root = new AnchorPane(currentLine, contentLayer, gutter);
    // 带平滑动画的滚动
    private final Timeline scrollTimeline = new Timeline();
    Object lastEvent = null;
    private BDScheduler refreshCaretTask;
    private BDScheduler refreshSelectRangeTask;
    private BDScheduler refreshSearchResultTask;
    private List<DataBlock<?, ?>> tempDataBlocks;
    /**
     * 当前已渲染的段落及其版本，用于跳过无变化的节点重建。
     */
    private Paragraph renderedParagraph;
    private long renderedParagraphVersion = -1;
    private long renderedStyleVersion = -1;

    public BDTextCell(BDTextAreaListView listView) {
        this.listView = listView;
        this.content = listView.content;
        this.textArea = listView.textArea;
        listView.mapping.addChildren(mapping);
        mapping.addChildren(virtualMapping);
        mapping.addDisposeEvent(() -> {
            scrollTimeline.getKeyFrames().clear();
            scrollTimeline.stop();
        });
        initUI();
        initEvent();
        initProperty();
    }

    @Override
    public void initUI() {
        setGraphic(root);
        setCursor(Cursor.TEXT);
        setPadding(Insets.EMPTY);
        setBorder(Border.EMPTY);
        setFont(Font.font(0));
        setAlignment(Pos.CENTER_LEFT);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        // 文本区自己绘制当前行/选区，禁用 ListView 选中行的整行背景，避免覆盖选区样式
        setBackground(Background.EMPTY);
        setStyle("-fx-background-color: transparent;");

        selectionRange.setFocusTraversable(false);
        selectionRange.setMouseTransparent(true);
        selectionRange.getStyleClass().setAll("bd-selection");
        AnchorPane.setBottomAnchor(selectionRange, 0.0);
        AnchorPane.setTopAnchor(selectionRange, 0.0);

        searchResultLayout.setFocusTraversable(false);
        searchResultLayout.setOpacity(.5);
        AnchorPane.setBottomAnchor(searchResultLayout, 0.0);
        AnchorPane.setTopAnchor(searchResultLayout, 0.0);
        AnchorPane.setLeftAnchor(searchResultLayout, 0.0);
        AnchorPane.setRightAnchor(searchResultLayout, 0.0);

        tempSelectionRange.setFocusTraversable(false);
        tempSelectionRange.setMouseTransparent(true);
        tempSelectionRange.setCursor(Cursor.DEFAULT);
        AnchorPane.setBottomAnchor(tempSelectionRange, 0.0);
        AnchorPane.setTopAnchor(tempSelectionRange, 0.0);

        caretPath.setWidth(2.0);
        caretPath.setMouseTransparent(true);
        caretPath.setFocusTraversable(false);
        caretPath.getStyleClass().setAll("bd-caret");

        currentLine.setFill(Color.TRANSPARENT);
        currentLine.setMouseTransparent(true);
        currentLine.getStyleClass().setAll("bd-current-line");
        currentLine.widthProperty().bind(root.widthProperty());
        currentLine.heightProperty().bind(root.heightProperty());
        AnchorPane.setTopAnchor(currentLine, 0.0);
        AnchorPane.setLeftAnchor(currentLine, 0.0);

        indentGuides.setMouseTransparent(true);
        indentGuides.setPickOnBounds(false);
        AnchorPane.setTopAnchor(indentGuides, 0.0);
        AnchorPane.setBottomAnchor(indentGuides, 0.0);
        AnchorPane.setLeftAnchor(indentGuides, 0.0);
        AnchorPane.setRightAnchor(indentGuides, 0.0);

        AnchorPane.setTopAnchor(contentLayer, 0.0);
        AnchorPane.setRightAnchor(contentLayer, 0.0);
        AnchorPane.setBottomAnchor(contentLayer, 0.0);
        AnchorPane.setLeftAnchor(contentLayer, 0.0);
        contentLayer.setPickOnBounds(false);
        // 只平移内容层：行号槽不随水平滚动条移动
        contentLayer.translateXProperty().bind(Bindings.createDoubleBinding(
                () -> -listView.getHorizontalScroll(), listView.horizontalScrollProperty()));

        gutter.getStyleClass().setAll("bd-gutter");
        gutter.setAlignment(Pos.TOP_RIGHT);
        gutter.setSpacing(2);
        gutter.setMouseTransparent(false);
        AnchorPane.setTopAnchor(gutter, 0.0);
        AnchorPane.setBottomAnchor(gutter, 0.0);
        AnchorPane.setLeftAnchor(gutter, 0.0);

        markerPane.getStyleClass().setAll("bd-gutter-markers");
        markerPane.setMinWidth(14);
        markerPane.setPrefWidth(14);
        markerPane.setMaxWidth(14);
        markerPane.setAlignment(Pos.CENTER);
        markerPane.setPickOnBounds(true);

        lineNumber.getStyleClass().setAll("bd-line-number");
        lineNumber.setPadding(new Insets(3, 8, 0, 0));
        lineNumber.setAlignment(Pos.TOP_RIGHT);
        lineNumber.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(lineNumber, Priority.ALWAYS);

        gutter.getChildren().setAll(markerPane, lineNumber);
        gutter.prefWidthProperty().bind(textArea.gutterWidthProperty());
        gutter.visibleProperty().bind(textArea.lineNumberVisibleProperty());

        bracketCurrent.setFill(Color.TRANSPARENT);
        bracketMatch.setFill(Color.TRANSPARENT);
        bracketCurrent.setMouseTransparent(true);
        bracketMatch.setMouseTransparent(true);
        bracketCurrent.getStyleClass().setAll("bd-bracket-highlight");
        bracketMatch.getStyleClass().setAll("bd-bracket-highlight");
        bracketCurrent.setVisible(false);
        bracketMatch.setVisible(false);

        root.setPadding(Insets.EMPTY);
        root.setBorder(Border.EMPTY);
        root.setBackground(Background.EMPTY);

        flowPane.getStyleClass().setAll("bd-text-flow");
        flowPane.setAlignment(Pos.CENTER_LEFT);
        flowPane.setBorder(Border.EMPTY);
        flowPane.setBackground(Background.EMPTY);
        flowPane.setPrefWidth(Region.USE_COMPUTED_SIZE);
        flowPane.setMaxWidth(Double.MAX_VALUE);
        flowPane.setPrefHeight(Region.USE_COMPUTED_SIZE);
        flowPane.setMaxHeight(Region.USE_PREF_SIZE);
        flowPane.setFillHeight(false);

        fillLayout.setMouseTransparent(true);
        fillLayout.setFocusTraversable(false);
        fillLayout.setBackground(Background.EMPTY);
        fillLayout.setBorder(Border.EMPTY);
        fillLayout.setPadding(Insets.EMPTY);
        fillLayout.setPrefWidth(Region.USE_COMPUTED_SIZE);
        fillLayout.setMaxWidth(Double.MAX_VALUE);
        fillLayout.setPrefHeight(Region.USE_COMPUTED_SIZE);
        fillLayout.setMaxHeight(Region.USE_PREF_SIZE);
        AnchorPane.setTopAnchor(fillLayout, 0.0);
        AnchorPane.setBottomAnchor(fillLayout, 0.0);
    }

    @Override
    public void initEvent() {
        mapping.addEventFilter(this, MouseEvent.MOUSE_PRESSED, event -> {
                    lastEvent = MouseEvent.MOUSE_PRESSED;
                    // 点击落在固定行号槽（书签/行号）时交给 gutter 自己的处理器，
                    // 不能按文本坐标计算光标，否则会落到被遮挡的内容上。
                    Point2D rootLocal = root.sceneToLocal(event.getSceneX(), event.getSceneY());
                    if (rootLocal != null && gutter.isVisible() && rootLocal.getX() < gutter.getWidth()) {
                        return;
                    }
                    if (!listView.isFocused()) listView.requestFocus();
                    if (isEmpty() || textArea.getHandleMouseEvent().filterMousePressed(textArea, event))
                        return;
                    Point point = getPoint(event.getSceneX(), event.getSceneY());
                    if (point == null) return;
                    textArea.getHandleMouseEvent().handleMousePressed(textArea, event, point);
                })
                .addEventFilter(this, MouseEvent.MOUSE_CLICKED, e -> {
                    Object tempLastEvent = lastEvent;
                    if (tempLastEvent == null) return;
                    Point2D rootLocal = root.sceneToLocal(e.getSceneX(), e.getSceneY());
                    if (rootLocal != null && gutter.isVisible() && rootLocal.getX() < gutter.getWidth()) {
                        return;
                    }
                    lastEvent = MouseEvent.MOUSE_CLICKED;
                    if (textArea.getHandleMouseEvent().filterMouseClicked(textArea, e)) return;
                    if (!tempLastEvent.equals(MouseDragEvent.MOUSE_DRAG_OVER) && !e.isShiftDown())
                        textArea.content.clearSelectRange();
                    textArea.getHandleMouseEvent().handleMouseClicked(textArea, e, isEmpty() ? new Point(textArea.getLineNum(), 0) : textArea.getCaretPosition());
                })
                .addEventFilter(this, MouseDragEvent.DRAG_DETECTED, event -> {
                    lastEvent = MouseDragEvent.DRAG_DETECTED;
                    if (isEmpty() || textArea.getHandleDragEvent().filterMouseDragDetected(textArea, event) || Objects.equals(tempSelectionRange, Util.searchEventTargetNode(event.getTarget(), BDTempFillPane.class)))
                        return;
                    startFullDrag();
                    listView.selectStart = textArea.getCaretPosition();
                })
                .addEventFilter(this, MouseDragEvent.MOUSE_DRAG_OVER, event -> {
                    lastEvent = MouseDragEvent.MOUSE_DRAG_OVER;
                    if (!listView.isFocused()) listView.requestFocus();
                    if (isEmpty() || textArea.getHandleDragEvent().filterMouseDragOver(textArea, event)) return;
                    // 使用更精确的坐标转换（内容层可能被水平滚动平移）
                    Point2D paneLocal = flowPane.sceneToLocal(event.getSceneX(), event.getSceneY());
                    if (paneLocal == null) return;
                    double mouseX = paneLocal.getX();
                    boolean findNode = false;
                    // 只根据 X 坐标判断命中节点
                    for (Node node : flowPane.getChildren()) {
                        double nodeStartX = node.getLayoutX();
                        double nodeEndX = nodeStartX + node.getBoundsInParent().getWidth();

                        // 只检查 X 坐标范围，忽略 Y 坐标
                        if (mouseX >= nodeStartX && mouseX <= nodeEndX) {

                            findNode = true;

                            // 转换到节点局部坐标系（只使用 X 坐标）
                            Point2D nodeLocal = flowPane.sceneToLocal(event.getSceneX(), event.getSceneY());
                            if (nodeLocal == null) break;

                            if (node instanceof BDTempTextPane textPane) {
                                BDText text = textPane.getContent();
                                // 转换到文本节点坐标系（只使用 X 坐标）
                                Point2D textLocal = text.sceneToLocal(event.getSceneX(), event.getSceneY());
                                if (textLocal != null) {
                                    Point end = calculatePointForNode(text, event.getSceneX(), mouseX, nodeStartX, nodeEndX, flowPane.getChildren().indexOf(node));
                                    textArea.setCaretPosition(end);
                                    textArea.setSelectRange(new BDTextArea.SelectRange(listView.selectStart, end));
                                }
                            } else if (node instanceof BDNodeTempPane nodeTempPane) {
                                Point end = calculatePointForNode(nodeTempPane.getContent(), event.getSceneX(), mouseX, nodeStartX, nodeEndX, flowPane.getChildren().indexOf(node));
                                textArea.setCaretPosition(end);
                                textArea.setSelectRange(new BDTextArea.SelectRange(listView.selectStart, end));
                            } else {
                                Point end = calculatePointForNode(node, event.getSceneX(), mouseX, nodeStartX, nodeEndX, flowPane.getChildren().indexOf(node));
                                textArea.setCaretPosition(end);
                                textArea.setSelectRange(new BDTextArea.SelectRange(listView.selectStart, end));
                            }
                            return;
                        }
                    }
                    // 未命中任何节点，将光标放在段落末尾
                    if (!findNode) {
                        Point end = createEndOfParagraphPoint();
                        textArea.setCaretPosition(end);
                        textArea.setSelectRange(new BDTextArea.SelectRange(listView.selectStart, end));
                    }
                })
                .addEventFilter(tempSelectionRange, MouseDragEvent.DRAG_DETECTED, event -> {
                    lastEvent = MouseDragEvent.DRAG_DETECTED;
                    if (textArea.getHandleDragEvent().filterMouseDragContentDetected(textArea, event)) return;
                    startFullDrag();
                    Dragboard dragboard = this.startDragAndDrop(TransferMode.MOVE);
                    HashMap<DataFormat, Object> map = new HashMap<>(1);
                    String selectedText = textArea.getSelectedText();
                    map.put(DataFormat.PLAIN_TEXT, selectedText);
                    dragboard.setContent(map);
                    BDTextArea.tempDragTextArea = textArea;
                    BDTextArea.SelectRange range = textArea.getSelectRange();
                    BDTextArea.tempDragParagraphs.clear();
                    if (range.start().paragraph() == range.end().paragraph()) {
                        BDTextArea.tempDragParagraphs.add(textArea.content.getParagraph(range.start().paragraph()).getParagraph(range.start().offset(), range.end().offset()));
                    } else {
                        BDTextArea.tempDragParagraphs.add(textArea.content.getParagraph(range.start().paragraph()).getParagraph(range.start().offset(), textArea.content.getParagraph(range.start().paragraph()).getLength()));
                        for (int i = range.start().paragraph() + 1; i < range.end().paragraph() - 1; i++)
                            // 必须克隆：拖拽源删除后原段落会被修改，直接引用会导致拖拽内容丢失
                            BDTextArea.tempDragParagraphs.add(textArea.content.getParagraph(i).clone());
                        BDTextArea.tempDragParagraphs.add(textArea.content.getParagraph(range.end().paragraph()).getParagraph(0, range.end().offset()));
                    }
                })
                .addEventFilter(this, DragEvent.DRAG_OVER, event -> {
                    lastEvent = DragEvent.DRAG_OVER;
                    if (!listView.getScene().getWindow().isFocused()) listView.getScene().getWindow().requestFocus();
                    if (!listView.isFocused()) listView.requestFocus();
                    if (isEmpty() || textArea.getHandleDragEvent().filterDragOver(textArea, event)) return;
                    event.acceptTransferModes(event.getTransferMode());
                    Point point = getPoint(event.getSceneX(), event.getSceneY());
                    textArea.setCaretPosition(point);
                })
                .addEventFilter(this, DragEvent.DRAG_DROPPED, event -> {
                    lastEvent = DragEvent.DRAG_DROPPED;
                    if (isEmpty() || !textArea.isEditable() || textArea.getHandleDragEvent().filterDragDropped(textArea, event))
                        return;
                    Point point = textArea.getCaretPosition();
                    if (Objects.equals(BDTextArea.tempDragTextArea, textArea)
                            && textArea.getSelectRange() instanceof BDTextArea.SelectRange(Point start, Point end)
                            && point.compareTo(start) >= 0) {
                        if (point.compareTo(end) > 0) {
                            String selectedText = textArea.getSelectedText();
                            if (point.paragraph() == end.paragraph())
                                point = new Point(end.paragraph(), point.offset() - selectedText.length());
                            else
                                point = new Point(point.paragraph() - (end.paragraph() - start.paragraph()), point.offset());
                            textArea.deleteSelect();
                            if (!BDTextArea.tempDragParagraphs.isEmpty() && hasNodeSegment())
                                insertTempParagraphs(point);
                            else insertDragboardContent(event, point);
                        }
                    } else {
                        if (BDTextArea.tempDragTextArea != null)
                            BDTextArea.tempDragTextArea.deleteSelect();
                        if (!BDTextArea.tempDragParagraphs.isEmpty() && hasNodeSegment())
                            insertTempParagraphs(point);
                        else insertDragboardContent(event, point);
                    }
                })
                .addEventFilter(this, DragEvent.DRAG_DONE, _ -> {
                    BDTextArea.tempDragTextArea = null;
                    BDTextArea.tempDragParagraphs.clear();
                })
                .addBDScheduler(refreshCaretTask = new BDScheduler(() -> refreshCaret(textArea.getCaretPosition()), 20))
                .addBDScheduler(refreshSelectRangeTask = new BDScheduler(() -> {
                    BDTextArea.SelectRange selectRange = textArea.getSelectRange();
                    if (selectRange != null)
                        refreshSelectRange(selectRange.start(), selectRange.end());
                    else refreshSelectRange(null, null);
                }, 30))
                .addBDScheduler(refreshSearchResultTask = new BDScheduler(() -> refreshSearchedRange(textArea.searchResultMap.get(getIndex())), 40));
        // 行号槽：单击定位、双击选中整行。使用 addEventHandler 让子控件（书签图标）
        // 先处理并 consume 事件，避免点击图标时又触发行号逻辑。
        mapping.addEventHandler(gutter, MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            if (isEmpty() || getIndex() < 0) return;
            listView.requestFocus();
            int line = getIndex();
            if (event.getClickCount() >= 2) {
                // 双击行号选中整行
                if (line < content.linesNum() - 1) {
                    textArea.setSelectRange(new BDTextArea.SelectRange(
                            new Point(line, 0), new Point(line + 1, 0)));
                } else {
                    textArea.setSelectRange(new BDTextArea.SelectRange(
                            new Point(line, 0), new Point(line, content.getParagraph(line).getLength())));
                }
            } else {
                textArea.setCaretPosition(new Point(line, 0));
            }
            event.consume();
        });
        // 点击书签区域：切换当前行书签
        mapping.addEventHandler(markerPane, MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            if (isEmpty() || getIndex() < 0) return;
            listView.requestFocus();
            textArea.toggleBookmark(getIndex());
            event.consume();
        });
        // 行号槽右键菜单：书签、断点、清除标记
        ContextMenu gutterMenu = new ContextMenu();
        MenuItem bookmarkItem = new MenuItem("切换书签");
        bookmarkItem.setOnAction(_ -> {
            int line = getIndex();
            if (line >= 0) textArea.toggleBookmark(line);
        });
        MenuItem breakpointItem = new MenuItem("切换断点");
        breakpointItem.setOnAction(_ -> {
            int line = getIndex();
            if (line < 0) return;
            if (textArea.hasMarker(line, BDMarkerType.BREAKPOINT))
                textArea.removeMarker(line, BDMarkerType.BREAKPOINT);
            else textArea.addMarker(line, BDMarkerType.BREAKPOINT);
        });
        MenuItem clearItem = new MenuItem("清除本行标记");
        clearItem.setOnAction(_ -> {
            int line = getIndex();
            if (line >= 0) textArea.clearMarkers(line);
        });
        gutterMenu.getItems().addAll(bookmarkItem, breakpointItem, clearItem);
        gutterMenu.setOnShowing(_ -> {
            int line = getIndex();
            boolean valid = line >= 0;
            bookmarkItem.setDisable(!valid);
            breakpointItem.setDisable(!valid);
            clearItem.setDisable(!valid);
        });
        mapping.addEventHandler(gutter, ContextMenuEvent.CONTEXT_MENU_REQUESTED, event -> {
            if (isEmpty() || getIndex() < 0) return;
            gutterMenu.show(gutter, event.getScreenX(), event.getScreenY());
            event.consume();
        });
        // 文本区域右键菜单
        mapping.addEventHandler(this, ContextMenuEvent.CONTEXT_MENU_REQUESTED, event -> {
            if (isEmpty()) return;
            Point point = getPoint(event.getSceneX(), event.getSceneY());
            textArea.showContextMenu(this, event.getScreenX(), event.getScreenY(), point);
            event.consume();
        });
    }

    private void insertDragboardContent(DragEvent event, Point point) {
        Dragboard dragboard = event.getDragboard();
        if (dragboard.hasString()) {
            String s = dragboard.getString();
            textArea.insertText(point, s);
            textArea.setSelectRange(new BDTextArea.SelectRange(point, point.moveNext(s)));
        }
        if (dragboard.hasUrl() && dragboard.hasFiles()) {
            Object content = dragboard.getContent(DataFormat.URL);
            textArea.insertNode(point, new NodeSegment<>(" ", _ -> new ImageView(new Image(content.toString()))));
            textArea.setSelectRange(new BDTextArea.SelectRange(point, new Point(point.paragraph(), point.offset() + 1)));
        }
    }

    private void insertTempParagraphs(Point point) {
        Point tempPoint = point.clone();
        StringBuilder temp = new StringBuilder();
        Paragraph last = BDTextArea.tempDragParagraphs.getLast();
        for (Paragraph tempDragParagraph : BDTextArea.tempDragParagraphs) {
            for (Segment<?> segment : tempDragParagraph.getSegments()) {
                if (segment instanceof TextSegment)
                    temp.append(segment);
                else if (segment instanceof NodeSegment<?> nodeSegment) {
                    if (!temp.isEmpty()) {
                        textArea.insertText(point, temp.toString());
                        // insertText 之后光标已经后移，必须重新取 point，否则节点会插到文本前面
                        point = textArea.getCaretPosition();
                    }
                    textArea.insertNode(point, nodeSegment);
                    point = textArea.getCaretPosition();
                    temp.setLength(0);
                } else
                    throw new IllegalStateException("unknown segment type: " + segment.getClass());
            }
            if (last != tempDragParagraph) {
                temp.append("\n");
            }
        }
        if (!temp.isEmpty()) textArea.insertText(point, temp.toString());
        textArea.setSelectRange(new BDTextArea.SelectRange(tempPoint, textArea.getCaretPosition()));
        BDTextArea.tempDragParagraphs.clear();
    }

    private boolean hasNodeSegment() {
        for (Paragraph paragraph : BDTextArea.tempDragParagraphs)
            if (hasNodeSegment(paragraph)) return true;
        return false;
    }

    private boolean hasNodeSegment(Paragraph paragraph) {
        for (Segment<?> segment : paragraph.getSegments()) {
            if (segment instanceof NodeSegment<?>) return true;
        }
        return false;
    }

    private Point getPoint(double sceneX, double sceneY) {
        // 内容层可能被水平平移，必须用 flowPane 的局部坐标做命中测试
        Point2D paneLocal = flowPane.sceneToLocal(sceneX, sceneY);
        if (paneLocal == null) return null;
        double mouseX = paneLocal.getX();
        Point point = null;
        List<Node> children = flowPane.getChildren();
        for (int i = 0; i < children.size(); i++) {
            Node node = children.get(i);
            double nodeStartX = node.getLayoutX();
            double nodeEndX = nodeStartX + node.getBoundsInParent().getWidth();
            if (node instanceof BDTempPane<?> tempPane)
                node = tempPane.getContent();
            if (mouseX < nodeStartX || mouseX > nodeEndX) continue;
            point = calculatePointForNode(node, sceneX, mouseX, nodeStartX, nodeEndX, i);
            if (point != null) break;
        }
        if (point == null) return createEndOfParagraphPoint();
        return point;
    }

    @Override
    public void initProperty() {
        mapping
                .bindProperty(caretPath.opacityProperty(), Bindings.createIntegerBinding(() -> listView.caretVisible.get() && textArea.getCaretPosition().paragraph() == getIndex() ? 1 : 0, listView.caretVisible, textArea.caretPositionProperty(), indexProperty()))
                .bindProperty(tempSelectionRange.prefWidthProperty(), selectionRange.prefWidthProperty())
                .bindProperty(tempSelectionRange.visibleProperty(), selectionRange.visibleProperty())
                .bindProperty(currentLine.visibleProperty(), Bindings.createBooleanBinding(
                        () -> textArea.isCurrentLineHighlight()
                                && textArea.isFocusedWith()
                                && !isEmpty()
                                && getIndex() == textArea.getCaretPosition().paragraph(),
                        textArea.currentLineHighlightProperty(),
                        textArea.focusedWithProperty(),
                        textArea.caretPositionProperty(),
                        emptyProperty(),
                        indexProperty()))
                .bindProperty(flowPane.translateYProperty(), root.heightProperty().subtract(flowPane.heightProperty()).divide(2))
                .bindProperty(flowPane.paddingProperty(), Bindings.createObjectBinding(() -> {
                    Insets padding = textArea.getTextFlowPadding();
                    double gutterWidth = textArea.isLineNumberVisible() ? textArea.getGutterWidth() : 0;
                    return new Insets(padding.getTop(), padding.getRight(), padding.getBottom(),
                            padding.getLeft() + gutterWidth);
                }, textArea.textFlowPaddingProperty(), textArea.gutterWidthProperty(),
                        textArea.lineNumberVisibleProperty()))
                .addListener(() -> {
                    refreshCaretTask.run();
                    // 光标所在行变化时，选区中该行的高亮颜色也要切换
                    refreshSelectRangeTask.run();
                }, true, textArea.caretPositionProperty(), textArea.refreshTempValue)
                .addListener(() -> refreshSelectRangeTask.run(), true,
                        textArea.selectedRangeFillProperty(),
                        textArea.unfocusedSelectedRangeFillProperty(),
                        textArea.focusedWithProperty())
                .addListener(textArea.refreshTempValue, (_, _, _) -> initVirtualUI())
                .addListener(textArea.tempRefresh, (_, _, _) -> refreshSearchedRange(textArea.searchResultMap.get(getIndex())))
                .addListener(textArea.searchBlockIndex, (_, _, _) -> refreshSearchResultTask.run())
                .addListener(selectionRange.layoutXProperty(), (_, _, nv) -> tempSelectionRange.setLayoutX(nv.doubleValue()));
        SelectRangeChangeListener selectRangeChangeListener = event -> {
            Point newEndPoint = event.getNewEndPoint();
            Point newStartPoint = event.getNewStartPoint();
            refreshSelectRange(newStartPoint, newEndPoint);
        };
        textArea.addSelectRangeChangeListener(selectRangeChangeListener);
        mapping.addDisposeEvent(() -> textArea.removeSelectRangeChangeListener(selectRangeChangeListener));
    }

    private void refreshSelectRange(Point newStartPoint, Point newEndPoint) {
        selectionRange.prefWidthProperty().unbind();
        selectionRange.setPrefWidth(0);
        selectionRange.setVisible(false);
        if (isEmpty() || newStartPoint == null || newEndPoint == null
                || newStartPoint.equals(newEndPoint)
                || getIndex() < newStartPoint.paragraph() || getIndex() > newEndPoint.paragraph()) {
            selectionRange.setVisible(false);
            return;
        }
        // 光标所在行不再整行覆盖选区；选中内容统一使用 selectedRangeFill，
        // 当前行只通过 currentLine 背景和 caret-line 底边强调线区分。
        applySelectionBackground();
        if (getIndex() == newEndPoint.paragraph() && getIndex() == newStartPoint.paragraph())
            computeSelectionRange(newStartPoint.offset(), newEndPoint.offset(), false);
        else if (getIndex() == newStartPoint.paragraph())
            computeSelectionRange(newStartPoint.offset(), -1, true);
        else if (getIndex() == newEndPoint.paragraph())
            computeSelectionRange(0, newEndPoint.offset(), false);
        else
            computeSelectionRange(0, -1, true);
    }

    private void applySelectionBackground() {
        boolean caretLine = getIndex() == textArea.getCaretPosition().paragraph();
        boolean focused = textArea.isFocusedWith();
        selectionRange.pseudoClassStateChanged(CARET_LINE, caretLine);
        // 失焦时使用灰度选区并弱化强调边线
        selectionRange.pseudoClassStateChanged(UNFOCUSED, !focused);
        Paint fill = focused ? textArea.getSelectedRangeFill() : textArea.getUnfocusedSelectedRangeFill();
        selectionRange.setBackground(new Background(
                new BackgroundFill(fill, CornerRadii.EMPTY, Insets.EMPTY)));
    }

    private void refreshSearchedRange(List<BDSearchBox.SearchResult> searchResults) {
        searchResultLayout.getChildren().forEach(e -> ((BDSearchHighLightLayout) e).dispose());
        searchResultLayout.getChildren().clear();
        if (searchResults == null || searchResults.isEmpty()) {
            searchResultLayout.setVisible(false);
            return;
        }
        searchResults.forEach(result -> {
            BDSearchHighLightLayout lightLayout = computeSearchRange(result.startOffset(), result.endOffset(), result.resultIndex(), result.fullLine());
            searchResultLayout.getChildren().add(lightLayout);
            boolean b = result.resultIndex() == textArea.searchBlockIndex.get();
            lightLayout.pseudoClassStateChanged(SELECT, b);
        });
        searchResultLayout.setVisible(!searchResultLayout.getChildren().isEmpty());
    }

    @Override
    protected void updateItem(Object o, boolean b) {
        super.updateItem(o, b);
        disposeVirtual();
        int paragraphIndex = getIndex();
        if (isEmpty() || paragraphIndex < 0 || paragraphIndex >= content.linesNum()) {
            // 清空 graphic，避免 ListView 复用空 cell 时显示上一行的行号/光标
            setGraphic(null);
            lineNumber.setText("");
            markerPane.getChildren().clear();
            return;
        }
        setGraphic(root);
        initVirtualUI();
    }

    @Override
    public void initVirtualUI() {
        int paragraphIndex = getIndex();
        if (isEmpty() || paragraphIndex < 0 || paragraphIndex >= content.linesNum()) return;
        // 行号槽每次都刷新（书签/断点状态可能变化），文本节点则按版本跳过重建
        updateGutter(paragraphIndex);
        Paragraph paragraph = content.getParagraph(paragraphIndex);
        long styleVersion = textArea.getStyleVersion();
        boolean unchanged = renderedParagraph == paragraph
                && renderedParagraphVersion == paragraph.getVersion()
                && renderedStyleVersion == styleVersion;
        if (unchanged && tempDataBlocks != null) {
            // 内容与语法样式都没变，只刷新光标/选区/搜索高亮，避免重建 Text 节点
            refreshCaretTask.run();
            refreshSelectRangeTask.run();
            refreshSearchResultTask.run();
            return;
        }
        flowPane.getChildren().setAll(initParagraph(paragraphIndex));
        updateIndentGuides(paragraph);
        root.applyCss();
        root.layout();
        if (flowPane.getChildren().isEmpty()) setPrefHeight(textArea.getNoneLineHeight());
        renderedParagraph = paragraph;
        renderedParagraphVersion = paragraph.getVersion();
        renderedStyleVersion = styleVersion;
        initVirtualEvent();
        initVirtualProperty();
        refreshCaretTask.run();
        refreshSelectRangeTask.run();
        refreshSearchResultTask.run();
        // 记录内容宽度，供水平滚动条计算滚动范围
        Insets padding = textArea.getTextFlowPadding();
        double gutter = textArea.isLineNumberVisible() ? textArea.getGutterWidth() : 0;
        double contentWidth = gutter + padding.getLeft() + padding.getRight()
                + flowPane.prefWidth(-1) + 16;
        listView.updateContentWidth(contentWidth);
    }

    /** 刷新行号与书签/断点标记。 */
    private void updateGutter(int paragraphIndex) {
        lineNumber.setText(Integer.toString(paragraphIndex + 1));
        markerPane.getChildren().clear();
        if (textArea.isGutterMarkersVisible()) {
            BDMarkerType primary = textArea.getMarkerModel().getPrimaryMarker(paragraphIndex);
            if (primary != null) {
                Region dot = new Region();
                dot.getStyleClass().addAll("bd-gutter-marker", primary.getStyleClass());
                dot.setMinSize(8, 8);
                dot.setPrefSize(8, 8);
                dot.setMaxSize(8, 8);
                markerPane.getChildren().add(dot);
            }
        }
    }

    @Override
    public void disposeVirtual() {
        caretPath.setHeight(0);
        virtualMapping.dispose();
        flowPane.getChildren().clear();
        searchResultLayout.getChildren().forEach(node -> {
            if (node instanceof BDSearchHighLightLayout layout) layout.dispose();
        });
        searchResultLayout.getChildren().clear();
        searchResultLayout.setVisible(false);
        tempDataBlocks = null;
        renderedParagraph = null;
        renderedParagraphVersion = -1;
        renderedStyleVersion = -1;
    }

    private void refreshCaret(Point caret) {
        Objects.requireNonNull(caret, "caret cannot be null");
        refreshCaretDataBlockEntry(caret);
        /* 保证为空时正常显示*/
        if (flowPane.getPadding() != null)
            caretPath.setHeight(getHeight() - flowPane.getPadding().getTop() - flowPane.getPadding().getBottom());
        else
            caretPath.setHeight(getHeight());
        caretPath.setTranslateY((getHeight() - caretPath.getHeight()) / 2);
        if (caret.paragraph() != getIndex() || tempDataBlocks == null || tempDataBlocks.isEmpty() || (tempDataBlocks.size() == 1 && Objects.equals(tempDataBlocks.getFirst().getSegment().getInfo(), ""))) {
            caretPath.setTranslateX(0);
            return;
        }
        if (flowPane.getChildren().isEmpty()) return;
        int caretOffset = caret.offset();
        int currentLen = 0;
        int blockIndex = -1;
        int offset = 0;
        // 遍历数据块定位光标所在块
        for (int i = 0; i < tempDataBlocks.size(); i++) {
            int blockLength = tempDataBlocks.get(i).getSegment().getLength();
            if (currentLen <= caretOffset && caretOffset < currentLen + blockLength) {
                blockIndex = i;
                offset = caretOffset - currentLen;
                break;
            }
            currentLen += blockLength;
        }
        // 处理光标在所有块之后的情况
        if (blockIndex < 0) {
            blockIndex = tempDataBlocks.size() - 1;
            offset = tempDataBlocks.get(blockIndex).getSegment().getLength();
        }
//        计算光标位置。
        Node node = getCaretNode(blockIndex);


//        光标virtualOffset不为0的情况。
        if (caret.virtualOffset() != 0) {
            int i = flowPane.getChildren().indexOf(node);
            Point caretPosition = new Point(caret.paragraph(), caret.offset(), 0);
            if (caret.virtualOffset() == -1) {
                if (i > 0 && flowPane.getChildren().get(i - 1) instanceof MarkNode markNode)
                    node = markNode;
                else {
                    textArea.setCaretPosition(caretPosition);
                    return;
                }
            } else if (caret.virtualOffset() == -2) {
                if (i > 1 && flowPane.getChildren().get(i - 2) instanceof MarkNode markNode)
                    node = markNode;
                else {
                    textArea.setCaretPosition(caretPosition);
                    return;
                }
            } else if (caret.virtualOffset() == 1) {
                if (i < flowPane.getChildren().size() - 1 && flowPane.getChildren().get(i + 1) instanceof MarkNode markNode)
                    node = markNode;
                else {
                    textArea.setCaretPosition(caretPosition);
                    return;
                }
            } else throw new UnsupportedOperationException("Unsupported virtualOffset: " + caret.virtualOffset());
        }

        double layoutX = node.getLayoutX();
        Bounds nodeBounds = node.getLayoutBounds();
        double height = nodeBounds.getHeight();
        if (node instanceof BDTempPane<?> tempPane)
            node = tempPane.getContent();
        if (blockIndex != 0 && !(node instanceof BDText))
            height = getCaretNode(blockIndex - 1).getLayoutBounds().getHeight();
        caretPath.setHeight(height);
        if (node instanceof BDText text) {
            PathElement[] pathElements = text.caretShape(offset, true);
            if (pathElements != null && pathElements.length > 0)
                caretPath.setTranslateX(((MoveTo) pathElements[0]).getX() + layoutX);
        } else caretPath.setTranslateX(layoutX + (offset > 0 ? nodeBounds.getWidth() : 0));
        caretPath.setTranslateY((getHeight() - height) / 2);

        refreshBracketHighlight(caret);
        smoothScrollToCaret();
    }

    /**
     * 绘制当前行引导缩进参考线（IDEA 的 indent guide）。
     */
    private void updateIndentGuides(Paragraph paragraph) {
        // 先解绑旧节点的 height，避免父节点 heightProperty 永久持有已移除的 Rectangle
        for (Node old : indentGuides.getChildren()) {
            if (old instanceof Rectangle rectangle) rectangle.heightProperty().unbind();
        }
        indentGuides.getChildren().clear();
        if (!textArea.isIndentGuidesVisible()) return;
        String line = paragraph.toString();
        int indent = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ' ') indent++;
            else if (c == '\t') indent += 4;
            else break;
        }
        int levels = Math.min(50, indent / 4);
        if (levels == 0) return;
        double start = (textArea.isLineNumberVisible() ? textArea.getGutterWidth() : 0)
                + textArea.getTextFlowPadding().getLeft();
        double spacing = textArea.getIndentGuideSpacing();
        for (int i = 1; i <= levels; i++) {
            Rectangle guide = new Rectangle();
            guide.setWidth(1);
            guide.setLayoutX(start + i * spacing);
            guide.heightProperty().bind(indentGuides.heightProperty());
            guide.setMouseTransparent(true);
            guide.getStyleClass().setAll("bd-indent-guide");
            indentGuides.getChildren().add(guide);
        }
    }

    /**
     * 高亮光标附近的括号及同行的配对括号。
     */
    private void refreshBracketHighlight(Point caret) {
        if (!bracketCurrent.isVisible() && !bracketMatch.isVisible()
                && (!textArea.isBracketMatching() || isEmpty() || caret.paragraph() != getIndex())) {
            return;
        }
        bracketCurrent.setVisible(false);
        bracketMatch.setVisible(false);
        if (!textArea.isBracketMatching() || isEmpty() || caret.paragraph() != getIndex()) return;
        String line = content.getParagraph(getIndex()).toString();
        int[] pair = BracketMatcher.findMatchInLine(line, caret.offset());
        if (pair == null) return;
        double[] first = computeRangeX(pair[0], pair[0] + 1, false, caret);
        double[] second = computeRangeX(pair[1], pair[1] + 1, false, caret);
        if (first[0] < 0 || second[0] < 0) return;
        double height = Math.max(12, getHeight() - 6);
        styleBracket(bracketCurrent, first, height);
        styleBracket(bracketMatch, second, height);
    }

    private void styleBracket(Rectangle rectangle, double[] xs, double height) {
        rectangle.setLayoutX(xs[0]);
        rectangle.setLayoutY((getHeight() - height) / 2);
        rectangle.setWidth(Math.max(2, xs[1] - xs[0]));
        rectangle.setHeight(height);
        rectangle.setVisible(true);
    }

    private void smoothScrollToCaret() {
        double caretX = caretPath.getTranslateX();
        double currentScrollX = textArea.listView.getHorizontalScroll();
        double viewportWidth = textArea.listView.getWidth();
        if (viewportWidth <= 0) return;
        // 水平滚动范围为 0 时不做无意义的动画
        if (textArea.listView.horizontalScrollMax.get() <= 0) return;

        double leftMargin = viewportWidth * 0.05;
        double rightMargin = viewportWidth * 0.95;

        double caretScreenX = caretX - currentScrollX;

        // 计算目标滚动位置
        double targetScrollX;
        if (caretScreenX < leftMargin) {
            // 光标在左边界区域，滚动使光标位于左边界
            targetScrollX = caretX - leftMargin;
        } else if (caretScreenX > rightMargin) {
            // 光标在右边界区域，滚动使光标位于右边界
            targetScrollX = caretX - rightMargin;
        } else {
            // 光标在可见区域内，不需要滚动
            return;
        }

        // 限制滚动范围
        targetScrollX = Math.max(0, Math.min(targetScrollX, textArea.listView.horizontalScrollMax.get()));

        // 如果目标位置与当前位置差异很小，不执行动画
        if (Math.abs(targetScrollX - currentScrollX) < 2) {
            textArea.listView.horizontalScroll.set(targetScrollX);
            return;
        }

        // 停止之前的动画
        scrollTimeline.stop();

        // 创建平滑滚动动画
        scrollTimeline.getKeyFrames().clear();
        scrollTimeline.getKeyFrames().add(
                new KeyFrame(Duration.millis(200),
                        new KeyValue(textArea.listView.horizontalScroll, targetScrollX, Interpolator.EASE_BOTH)
                )
        );

        scrollTimeline.play();
    }

    private void refreshCaretDataBlockEntry(Point caret) {
        if (tempDataBlocks == null || flowPane.getChildren().isEmpty()) return;
        if (caret.paragraph() == getIndex()) {
            BDAnalyse.DataBlockEntry<?> dataBlockEntry = textArea.getTextInitFactory().getAnalyse().getDataBlockEntry(caret);
            if (dataBlockEntry != null) {
                Node left = null;
                Node right = null;
                BDText leftText = null;
                BDText rightText = null;
                Region leftRegion = null;
                Region rightRegion = null;
                if (dataBlockEntry.left() != null) {
                    int index = tempDataBlocks.indexOf(dataBlockEntry.left());
                    if (index >= 0) left = getCaretNode(index);
                    if (left instanceof BDTempTextPane textPane) {
                        leftText = textPane.getContent();
                        leftRegion = textPane;
                    }
                }
                if (dataBlockEntry.right() != null) {
                    int index = tempDataBlocks.indexOf(dataBlockEntry.right());
                    if (index >= 0) right = getCaretNode(index);
                    if (right instanceof BDTempTextPane textPane) {
                        rightText = textPane.getContent();
                        rightRegion = textPane;
                    }
                }
                textArea.addDataBlockEntryText(leftText, leftRegion, rightText, rightRegion);
                if (leftText == null && rightText == null) {
                    textArea.getTextInitFactory().renderingDataBlockEntryNode(dataBlockEntry, left, right);
                    textArea.getTextInitFactory().renderingDataBlockEntryText(dataBlockEntry, null, null, null, null);
                } else if (leftText == null) {
                    String tempString = rightText.getText();
                    textArea.getTextInitFactory().renderingDataBlockEntryNode(dataBlockEntry, left, right);
                    textArea.getTextInitFactory().renderingDataBlockEntryText(dataBlockEntry, null, null, rightText, rightRegion);
                    if (!Objects.equals(tempString, rightText.getText()))
                        throw new IllegalStateException("渲染后的文本内容不一致");
                } else if (rightText == null) {
                    String tempString = leftText.getText();
                    textArea.getTextInitFactory().renderingDataBlockEntryNode(dataBlockEntry, left, right);
                    textArea.getTextInitFactory().renderingDataBlockEntryText(dataBlockEntry, leftText, leftRegion, null, null);
                    if (!Objects.equals(tempString, leftText.getText()))
                        throw new IllegalStateException("渲染后的文本内容不一致");
                } else {
                    String leftTempString = leftText.getText();
                    String rightTempString = rightText.getText();
                    textArea.getTextInitFactory().renderingDataBlockEntryNode(dataBlockEntry, left, right);
                    textArea.getTextInitFactory().renderingDataBlockEntryText(dataBlockEntry, leftText, leftRegion, rightText, rightRegion);
                    if (!Objects.equals(leftTempString, leftText.getText()) || !Objects.equals(rightTempString, rightText.getText()))
                        throw new IllegalStateException("渲染后的文本内容不一致");
                }
            }
        }
    }

    private void computeSelectionRange(int start, int end, boolean fillRight) {
        BDTextArea.SelectRange range = textArea.getSelectRange();
        if (range == null || range.start() == null) {
            selectionRange.setVisible(false);
            return;
        }
        // 空白行没有文本节点，必须整行填充，否则选区会“断开”；
        // 但选区结束在空白行行首时，该行并没有真正被选中，不应填充。
        if (getIndex() >= 0 && getIndex() < content.linesNum()
                && content.getParagraph(getIndex()).toString().isBlank()
                && (fillRight || start != end)) {
            selectionRange.prefWidthProperty().unbind();
            selectionRange.setLayoutX(0);
            // 内容层会随水平滚动平移，补上滚动量保证右侧仍铺满
            selectionRange.prefWidthProperty().bind(
                    widthProperty().add(listView.horizontalScrollProperty()));
            selectionRange.setVisible(true);
            return;
        }
        if (start == end) {
            // 选区结束在行首时该行没有真正被选中，不填充。
            selectionRange.setVisible(false);
            return;
        }
        double[] xs = computeRangeX(start, end, fillRight, range.start());
        selectionRange.prefWidthProperty().unbind();
        if (xs[0] < 0) {
            selectionRange.setVisible(false);
            return;
        }
        selectionRange.setLayoutX(xs[0]);
        if (fillRight) selectionRange.prefWidthProperty().bind(
                widthProperty().add(listView.horizontalScrollProperty()).subtract(xs[0] + 2));
        else selectionRange.setPrefWidth(Math.max(0, xs[1] - xs[0]));
        selectionRange.setVisible(true);
    }

    private BDSearchHighLightLayout computeSearchRange(int start, int end, int resultIndex, boolean fillRight) {
        double[] xs = computeRangeX(start, end, fillRight, textArea.getCaretPosition());
        BDSearchHighLightLayout lightLayout = new BDSearchHighLightLayout(resultIndex, textArea.searchBlockIndex);
        if (xs[0] < 0) {
            lightLayout.setVisible(false);
            lightLayout.setPrefWidth(0);
            lightLayout.setLayoutX(0);
            return lightLayout;
        }
        lightLayout.setLayoutX(xs[0]);
        if (fillRight) lightLayout.prefWidthProperty().bind(widthProperty().subtract(xs[0] + 2));
        else lightLayout.setPrefWidth(Math.max(0, xs[1] - xs[0]));
        return lightLayout;
    }

    /**
     * 把段落内的字符区间换算成像素区间。返回 {startX, endX}；startX 为 -1 表示未命中。
     * 选区与搜索高亮共用这一套坐标计算，避免两份实现产生偏差。
     */
    private double[] computeRangeX(int start, int end, boolean fillRight, Point markAnchor) {
        int currentLen = 0;
        double startX = -1;
        double endX = -1;
        List<Node> children = flowPane.getChildren();
        for (int i = 0; i < children.size(); i++) {
            Node node = children.get(i);
            double layoutX = node.getLayoutX();
            switch (node) {
                case BDTempTextPane textPane -> {
                    BDText text = textPane.getContent();
                    int textLength = text.getText().length();
                    if (start < currentLen + textLength && startX == -1) {
                        PathElement[] pathElements = text.caretShape(start - currentLen, true);
                        if (pathElements != null && pathElements.length > 0)
                            startX = ((MoveTo) pathElements[0]).getX() + layoutX;
                    } else if (start == currentLen + textLength && startX == -1) {
                        if (i >= children.size() - 1 || !(children.get(i + 1) instanceof MarkNode)) {
                            PathElement[] pathElements = text.caretShape(start - currentLen, true);
                            if (pathElements != null && pathElements.length > 0)
                                startX = ((MoveTo) pathElements[0]).getX() + layoutX;
                        }
                    }
                    if (end <= currentLen + textLength && endX == -1 && !fillRight) {
                        PathElement[] pathElements = text.caretShape(end - currentLen, true);
                        if (pathElements != null && pathElements.length > 0)
                            endX = ((MoveTo) pathElements[0]).getX() + layoutX;
                        else endX = layoutX + node.getLayoutBounds().getWidth();
                    }
                    currentLen += textLength;
                }
                case MarkNode _ -> {
                    if (markAnchor != null && markAnchor.paragraph() == getIndex()) {
                        if (start <= currentLen && markAnchor.virtualOffset() == -1 && startX == -1 && i == 0)
                            startX = layoutX;
                    } else if (i == 0 && start <= currentLen && startX == -1)
                        startX = layoutX;
                }
                case BDTempPane<?> tempPane -> {
                    if (start <= currentLen && startX == -1)
                        startX = layoutX;
                    if (end <= currentLen + 1 && endX == -1 && !fillRight) {
                        endX = layoutX + tempPane.getContent().getLayoutBounds().getWidth();
                    }
                    currentLen++;
                    if (start <= currentLen && startX == -1)
                        startX = layoutX + tempPane.getContent().getLayoutBounds().getWidth();
                }
                default -> {
                }
            }
            if (startX != -1 && (endX != -1 || fillRight)) break;
        }
        return new double[]{startX, endX};
    }

    // 新增辅助方法
    private Point calculatePointForNode(Node node, double sceneX, double mouseX, double nodeStartX, double nodeEndX, int index) {
        if (node instanceof BDText text) {
            return handleTextNode(text, sceneX, index);
        } else if (node instanceof MarkNode markNode) {
            return handleMarkNode(markNode, mouseX, nodeStartX, nodeEndX, index);
        } else {
            return handleOtherNode(node, mouseX, nodeStartX, nodeEndX, index);
        }
    }

    private Point handleTextNode(BDText text, double sceneX, int index) {
        Point2D textLocal = text.sceneToLocal(sceneX, 0);
        if (textLocal == null) return null;

        HitInfo hitInfo = text.hitTest(new Point2D(textLocal.getX(), 0));
        int offsetInBlock = hitInfo.getCharIndex() + (hitInfo.isLeading() ? 0 : 1);
        int virtualOffset = calculateVirtualOffsetForText(index, offsetInBlock, text);

        return new Point(getIndex(), getOffset(text, offsetInBlock), virtualOffset);
    }

    private int calculateVirtualOffsetForText(int index, int offsetInBlock, BDText text) {
        if (offsetInBlock != text.getText().length()) return 0;

        int remaining = flowPane.getChildren().size() - index - 1;
        if (remaining >= 2 &&
                flowPane.getChildren().get(index + 1) instanceof MarkNode &&
                flowPane.getChildren().get(index + 2) instanceof MarkNode) {
            return -2;
        } else if (remaining >= 1 &&
                flowPane.getChildren().get(index + 1) instanceof MarkNode markNode &&
                flowPane.getChildren().getLast() != markNode
        ) {
            return -1;
        }
        return 0;
    }

    private Point handleMarkNode(MarkNode markNode, double mouseX, double nodeStartX, double nodeEndX, int index) {
        boolean hitLeft = mouseX < (nodeStartX + nodeEndX) / 2;
        MARK_DIRECTION direction = markNode.getMark().getDirection();
        int virtualOffset = 0;

        if (direction == MARK_DIRECTION.LEFT && hitLeft) {
            virtualOffset = -1;
        } else if (direction == MARK_DIRECTION.RIGHT) {
            int nextIndex = index + 1;
            boolean hasNext = nextIndex < flowPane.getChildren().size();
            boolean nextIsMark = hasNext && flowPane.getChildren().get(nextIndex) instanceof MarkNode;

            if (!hitLeft) {
                virtualOffset = nextIsMark ? -1 : 1;
            } else {
                virtualOffset = nextIsMark ? -2 : -1;
            }
            if (flowPane.getChildren().indexOf(markNode) == flowPane.getChildren().size() - 1 && hitLeft)
                virtualOffset = 0;
        }
        return new Point(getIndex(), getOffset(markNode, 0), virtualOffset);
    }

    private Point handleOtherNode(Node node, double mouseX, double nodeStartX, double nodeEndX, int index) {
        boolean hitLeft = mouseX < (nodeStartX + nodeEndX) / 2;
        int offsetInNode = hitLeft ? 0 : 1;
        int virtualOffset = hitLeft ? 0 : calculateVirtualOffsetForOtherNode(index);

        return new Point(getIndex(), getOffset(node, offsetInNode), virtualOffset);
    }

    private int calculateVirtualOffsetForOtherNode(int index) {
        int remaining = flowPane.getChildren().size() - index - 1;
        if (remaining >= 2 &&
                flowPane.getChildren().get(index + 1) instanceof MarkNode &&
                flowPane.getChildren().get(index + 2) instanceof MarkNode) {
            return -2;
        } else if (remaining >= 1 &&
                flowPane.getChildren().get(index + 1) instanceof MarkNode markNode &&
                flowPane.getChildren().getLast() != markNode) {
            return -1;
        }
        return 0;
    }

    private Point createEndOfParagraphPoint() {
        if (tempDataBlocks == null || tempDataBlocks.isEmpty()) {
            return new Point(getIndex(), 0);
        }
        int virtualOffset = 0;
        if (!tempDataBlocks.isEmpty()) {
            Mark lastMark = tempDataBlocks.getLast().getMark();
            if (lastMark != null && lastMark.getDirection() == MARK_DIRECTION.RIGHT) {
                virtualOffset = 1;
            }
        }

        int totalLength = tempDataBlocks.stream()
                .mapToInt(block -> block.getSegment().getLength())
                .sum();

        return new Point(getIndex(), totalLength, virtualOffset);
    }

    @SuppressWarnings("unchecked")
    protected final List<Node> initParagraph(int paragraphIndex) {
        tempDataBlocks = textArea.getTextInitFactory().splitDataBlocks(paragraphIndex, content.getParagraph(paragraphIndex));
        List<Node> nodes = new ArrayList<>();
        for (DataBlock<?, ?> block : tempDataBlocks) {
            Node node = viewDataBlock(block);
            if (block.getMark() != null) {
                if (block.getMark().getDirection() == MARK_DIRECTION.LEFT) {
                    nodes.add(block.getMark().getNode());
                    nodes.add(node);
                } else if (block.getMark().getDirection() == MARK_DIRECTION.RIGHT) {
                    nodes.add(node);
                    nodes.add(block.getMark().getNode());
                } else
                    throw new UnsupportedOperationException("Unsupported mark direction: " + block.getMark().getDirection());
            } else nodes.add(node);
        }
        return nodes;
    }

    /** 仅用于同包测试/皮肤：内容层（随水平滚动平移）。 */
    AnchorPane getContentLayer() {
        return contentLayer;
    }

    /** 仅用于同包测试/皮肤：固定行号槽。 */
    HBox getGutter() {
        return gutter;
    }

    private int getOffset(Node node, int offsetInNode) {
        int totalOffset = 0;
        for (Node n : flowPane.getChildren()) {
            if (n == node || n instanceof BDTempPane<?> tempPane && tempPane.getContent() == node) {
                // 到达目标节点，添加节点内偏移
                return totalOffset + offsetInNode;
            }
            if (n instanceof MarkNode) continue;
            // 累计前面节点的长度
            if (n instanceof BDTempTextPane textPane) {
                totalOffset += textPane.getContent().getText().length();
            } else {
                totalOffset += 1; // NodeSegment视为长度1
            }
        }
        return totalOffset; // 未找到时返回
    }

    @SuppressWarnings("unchecked")
    private <T extends Enum<?> & Analyse.BDTextEnum<T>> Node viewDataBlock(DataBlock<T, ?> dataBlock) {
        if (dataBlock.getSegment() instanceof TextSegment) {
            BDText text = new BDText(dataBlock.getSegment().getInfo());
            String content = text.getText();
            BDTempTextPane textPane = new BDTempTextPane(text);
            textArea.getTextInitFactory().renderingText(text, textPane, dataBlock);
            if (!Objects.equals(content, text.getText()))
                throw new IllegalStateException("renderingText() should not modify the text content");
            return textPane;
        } else if (dataBlock.getSegment() instanceof NodeSegment<?> nodeSegment) {
            Node node = nodeSegment.getNode();
            BDNodeTempPane nodePane = new BDNodeTempPane(node);
            textArea.getTextInitFactory().renderingNode(node, nodePane, dataBlock);
            return nodePane;
        }
        throw new UnsupportedOperationException("Unsupported segment type: " + dataBlock.getSegment().getClass());
    }

    private Node getCaretNode(int blockIndex) {
        int index = 0;
        for (Node node : flowPane.getChildren()) {
            if (node instanceof MarkNode) continue;
            if (index == blockIndex) return node;
            index++;
        }
        throw new IllegalStateException("flowPane is empty");
    }

    /**
     * BDText 类，用于包装 Text 节点, 目的是与 Text 节点分离，以便在 BDTextCell 中使用
     */
    static final class BDText extends Text {
        public BDText(String text) {
            super(text);
        }
    }

    /**
     * BDTempFillPane 类，用于包装 AnchorPane 节点, 目的是与 AnchorPane 节点分离，以便在 BDTextCell 中使用
     *
     */
    static final class BDTempFillPane extends AnchorPane {
    }

    /**
     * BDTempTextPane 专门用来包装Text节点，目的是保证Text的背景色
     */
    static final class BDTempTextPane extends BDTempPane<BDText> {
        public BDTempTextPane(BDText content) {
            super(content);
        }
    }

    /**
     * BDSearchHighLightLayout 类，目的是实现搜索高亮效果
     *
     */
    static final class BDSearchHighLightLayout extends Pane {
        private final static String STYLE_CLASS = "search-highlight-layout";

        public BDSearchHighLightLayout(int index, IntegerProperty integerProperty) {
            addEventFilter(MouseEvent.MOUSE_PRESSED, _ -> integerProperty.set(index));
            AnchorPane.setTopAnchor(this, .0);
            AnchorPane.setBottomAnchor(this, .0);
            getStyleClass().setAll(STYLE_CLASS);
        }

        public void dispose() {
            prefWidthProperty().unbind();
        }
    }
}
