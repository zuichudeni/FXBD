package com.xx.UI.complex.textArea.view;

import com.xx.UI.complex.search.BDSearchBox;
import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.content.listener.ContentChangeListener;
import com.xx.UI.complex.textArea.content.listener.SelectRangeChangeListener;
import com.xx.UI.complex.textArea.content.segment.NodeSegment;
import com.xx.UI.complex.textArea.content.segment.Paragraph;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.*;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileTypes;
import com.xx.UI.complex.textArea.view.dataFormat.mark.MARK_DIRECTION;
import com.xx.UI.complex.textArea.view.dataFormat.mark.Mark;
import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import com.xx.UI.util.Util;
import javafx.beans.property.*;
import javafx.css.*;
import javafx.css.converter.InsetsConverter;
import javafx.css.converter.PaintConverter;
import javafx.css.converter.SizeConverter;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.IndexedCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;


@SuppressWarnings("unchecked")
public class BDTextArea extends BDControl {
    //    临时变量：记录本组件拖拽的内容。目的：区分拖拽的内容是否为本组件拖到本组件，如果是本组件拖到本组件，则会直接插入拖拽内容。主要是为了
    static final List<Paragraph> tempDragParagraphs = new ArrayList<>(10);
    private static final String CSS_CLASS_NAME = "bd-text-area";
    //    临时变量：记录是否为本组件拖拽。目的：区分拖拽的内容是否为本组件拖到本组件，如果是本组件拖到本组件，则会删除拖拽内容。
    static BDTextArea tempDragTextArea;
    protected final BDTextAreaContent content = new BDTextAreaContent();
    /** 行标记模型：书签、断点、错误等。 */
    protected final BDMarkerModel markerModel = new BDMarkerModel();
    protected final BDTextAreaListView listView = new BDTextAreaListView(this, content);
    private final BDTextAreaContextMenu contextMenu = new BDTextAreaContextMenu(this);
    /** 查找/替换扩展动作，由 BDTextAreaSearch 或外部宿主注册。 */
    private Consumer<String> onSearchRequested;
    private Consumer<String> onReplaceRequested;
    private Consumer<String> onSearchSelectedRequested;
    //    专门用作触发cell刷新的临时工具变量。
    final SimpleBooleanProperty refreshTempValue = new SimpleBooleanProperty(false);
    final Map<Integer, List<BDSearchBox.SearchResult>> searchResultMap = new HashMap<>();
    final List<BDSearchBox.SearchBlock> searchBlocks = new ArrayList<>();
    final SimpleIntegerProperty searchBlockIndex = new SimpleIntegerProperty(-1);
    private final SimpleBooleanProperty pannable = new SimpleBooleanProperty(false);
    private final SimpleObjectProperty<BDTextInitFactory<? extends Enum<? extends Analyse.BDTextEnum<?>>>> textInitFactory =
            new SimpleObjectProperty<>(new BDTextInitFactory<>(this, new BDAnalyse<DefaultEnum>() {

                @Override
                public List<BDToken<DefaultEnum>> getBDToken(String text) {
                    return List.of();
                }

                @Override
                public DefaultEnum getUndefinedType() {
                    return DefaultEnum.UNDEFINED;
                }
            }) {
                @Override
                public void renderingText(Text text, Region textPane, DataBlock<DefaultEnum, ?> dataBlock) {
                    text.getStyleClass().setAll("BDTextarea-java-text");
                }

                @Override
                public void renderingNode(Node node, Region nodePane, DataBlock<DefaultEnum, ?> dataBlock) {

                }
            });
    private final SimpleObjectProperty<BDTextAreaContent.Point> caretPosition = new SimpleObjectProperty<>(content.getCaretPosition());
    private final SimpleObjectProperty<HandleKeyEvent> handleKeyEvent = new SimpleObjectProperty<>(new HandleKeyEvent() {
    });
    private final SimpleObjectProperty<HandleMouseEvent> handleMouseEvent = new SimpleObjectProperty<>(new HandleMouseEvent() {
    });
    private final SimpleObjectProperty<HandleDragEvent> handleDragEvent = new SimpleObjectProperty<>(new HandleDragEvent() {
    });
    private final SimpleObjectProperty<SelectRange> selectRange = new SimpleObjectProperty<>();
    private final BooleanProperty focusedWith = Util.focusWithIn(this, mapping);
    private final SimpleBooleanProperty editable = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty displayCaret = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty canUndo = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty canRedo = new SimpleBooleanProperty(false);
    // ===== IDEA 风格编辑器外观配置 =====
    private final SimpleBooleanProperty lineNumberVisible = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty currentLineHighlight = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty indentGuidesVisible = new SimpleBooleanProperty(true);
    private final SimpleBooleanProperty bracketMatching = new SimpleBooleanProperty(true);
    /** 是否显示行号槽中的标记/书签。 */
    private final SimpleBooleanProperty gutterMarkersVisible = new SimpleBooleanProperty(true);
    private final SimpleDoubleProperty gutterWidth = new SimpleDoubleProperty(64);
    private final SimpleDoubleProperty indentGuideSpacing = new SimpleDoubleProperty(16);
    // ===== 文件类型 =====
    private final SimpleObjectProperty<BDTextFileType> fileType = new SimpleObjectProperty<>(BDTextFileType.PLAIN);
    private final SimpleObjectProperty<Path> currentFile = new SimpleObjectProperty<>();
    private final SimpleBooleanProperty modified = new SimpleBooleanProperty(false);
    private boolean fileTypeFactoryInstalled;
    /**
     * 语法样式版本。分析器完成一次（全量/增量）着色后递增，渲染层据此重建可见行。
     */
    private long styleVersion;
    private boolean disposed;
    //    用以记录上一次渲染的dataBlockEntry 部分的text，从而清除多余的渲染内容。
    private final Set<OldDataBlockEntry> oldDataBlockEntries = new HashSet<>();
    Runnable refreshScroll;
    //    触发选中内容的临时变量。
    SimpleBooleanProperty tempRefresh = new SimpleBooleanProperty(false);
    private ObjectProperty<Paint> selectedRangeFill;
    /** 失焦时的选区填充色。 */
    private ObjectProperty<Paint> unfocusedSelectedRangeFill;
    /** 选区中光标所在行的填充色，与其它选中行区分。 */
    private ObjectProperty<Paint> caretLineSelectionFill;
    private ObjectProperty<Insets> textFlowPadding;
    private DoubleProperty noneLineHeight;

    public BDTextArea() {
        getStyleClass().setAll(CSS_CLASS_NAME);
        init();
    }

    public BDTextArea(String text) {
        this();
        appendText(text);
        // 初始内容不属于用户编辑，不应占用撤销历史
        content.clearHistory();
        updateUndoRedoState();
        modified.set(false);
    }

    /**
     * 从文件打开内容并自动识别文件类型。
     */
    public BDTextArea(Path path) throws IOException {
        this();
        open(path);
    }

    //    根据传入的dataBlocks和point、dir，返回该point在位移后的值。
    static BDTextAreaContent.Point caretMove(List<DataBlock<?, ?>> dataBlocks, BDTextAreaContent.Point point, MARK_DIRECTION dir) {
        Objects.requireNonNull(dataBlocks, "dataBlocks cannot be null");
        Objects.requireNonNull(point, "point cannot be null");
        Objects.requireNonNull(dir, "dir cannot be null");
        if ((point.offset() == 0 && dir.equals(MARK_DIRECTION.LEFT)) || (point.offset() == dataBlocks.stream().mapToInt(block -> block.getSegment().getLength()).sum() && dir.equals(MARK_DIRECTION.RIGHT)))
            throw new IllegalArgumentException("point %s cannot be at the start or end of dataBlocks".formatted(point));
        AtomicInteger preLen = new AtomicInteger(0);
//        返回的是靠前一个datablock，即如果在两个datablock之间，则返回前一个。
        DataBlock<?, ?> dataBlock = Objects.requireNonNull(getDataBlock(dataBlocks, point, preLen), "dataBlock cannot be null");
        int i = dataBlocks.indexOf(dataBlock);
//        dataBlock内的offset
        int rLen = point.offset() - preLen.get();
//        光标向左位移
        if (dir.equals(MARK_DIRECTION.LEFT)) {
//            需要进行标记处理
            if (rLen == dataBlock.getSegment().getLength()) {
//                当前datablock的有标记节点且在右边。
                if (dataBlock.getMark() instanceof Mark mark && mark.getDirection().equals(MARK_DIRECTION.RIGHT)) {
//                    后一个datablock的有标记节点且在左边。
                    if (i < dataBlocks.size() - 1
                            && dataBlocks.get(i + 1).getMark() instanceof Mark nextMark
                            && nextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                        if (point.virtualOffset() == 0)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset(), -1);
                        else if (point.virtualOffset() == -1)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset(), -2);
                        else if (point.virtualOffset() == -2)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
                        else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                    }
//                    后一个datablock没有标记节点或者标记点不在左边。
                    else {
                        if (point.virtualOffset() == 0)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
                        else if (point.virtualOffset() == -1)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
                        else if (point.virtualOffset() == 1)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                        else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                    }
                }
//                当前datablock没有标记节点或者在左边。
                else {
//                    后一个datablock的有标记节点且在右边。
                    if (i < dataBlocks.size() - 1
                            && dataBlocks.get(i + 1).getMark() instanceof Mark nextMark
                            && nextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                        if (point.virtualOffset() == 0)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset(), -1);
                        else if (point.virtualOffset() == -1)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
                        else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                    }
//                    后一个没有标记节点或者不在右边。
                    else return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
                }
            } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() - 1, 0);
        }
//        光标向右位移
        else {
//            需要进行标记处理
            if (rLen == dataBlock.getSegment().getLength() || rLen == dataBlock.getSegment().getLength() - 1) {
//                当前datablock的有标记节点且在右边。
                if (dataBlock.getMark() instanceof Mark mark
                        && mark.getDirection().equals(MARK_DIRECTION.RIGHT)) {
//                    后一个datablock的有标记节点。
                    if (i < dataBlocks.size() - 1
                            && dataBlocks.get(i + 1).getMark() instanceof Mark nextMark) {
//                        后一个datablock的标记节点在左边。
                        if (nextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                            if (point.virtualOffset() == -2)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), -1);
                            else if (point.virtualOffset() == -1)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
//                        即将跳到下一个datablock,且下一个datablock的长度为1，并且下下个datablock有左的标记节点。
                            else if (point.virtualOffset() == 0) {
                                if (rLen == dataBlock.getSegment().getLength()) {
                                    if (dataBlocks.get(i + 1).getSegment().getLength() == 1
                                            && i < dataBlocks.size() - 2
                                            && dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                            && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                                        return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -1);
                                    } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                                }
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -2);
                            } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                        }
//                    后一个datablock的标记节点在右边。
                        else {
                            if (point.virtualOffset() == -1)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                            else if (point.virtualOffset() == 0) {
                                if (dataBlocks.get(i + 1).getSegment().getLength() == 1) {
                                    if (i < dataBlocks.size() - 2
                                            && dataBlocks.get(i + 1).getSegment().getLength() == 1
                                            && dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                            && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT))
                                        return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -2);
                                    else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -1);
                                } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                            } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                        }
                    }
//                    后一个datablock没有标记节点。
                    else {
                        if (point.virtualOffset() == -1)
                            return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                        else if (point.virtualOffset() == 0) {
                            if (i < dataBlocks.size() - 2 &&
                                    dataBlocks.get(i + 1).getSegment().getLength() == 1 &&
                                    dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                    && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT))
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -1);
                            else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                        } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                    }
                }
//                当前datablock没有标记节点或者在左边。
                else {
                    //                    后一个datablock的有标记节点。
                    if (i < dataBlocks.size() - 1
                            && dataBlocks.get(i + 1).getMark() instanceof Mark nextMark) {
//                        后一个datablock的标记节点在左边。
                        if (nextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                            if (point.virtualOffset() == -1)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
//                        即将跳到下一个datablock,且下一个datablock的长度为1，并且下下个datablock有左的标记节点。
                            else if (point.virtualOffset() == 0) {
                                if (i < dataBlocks.size() - 2
                                        && dataBlocks.get(i + 1).getSegment().getLength() == 1
                                        && dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                        && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                                    return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -1);
                                } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                            } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                        }
//                    后一个datablock的标记节点在右边。
                        else {
                            if (rLen == dataBlock.getSegment().getLength()) {
                                if (point.virtualOffset() == 0) {
                                    if (dataBlocks.get(i + 1).getSegment().getLength() == 1) {
                                        if (i < dataBlocks.size() - 2
                                                && dataBlocks.get(i + 1).getSegment().getLength() == 1
                                                && dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                                && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT))
                                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -2);
                                        else
                                            return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                                    } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                                } else if (point.virtualOffset() == -1) {
                                    return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                                } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                            } else {
                                if (dataBlock.getMark() instanceof Mark mark && mark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                                    if (point.virtualOffset() == -1)
                                        return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                                    else if (point.virtualOffset() == 0)
                                        return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                                    else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                                }
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                            }
                        }
                    }
//                    后一个datablock没有标记节点。
                    else {
                        if (rLen == dataBlock.getSegment().getLength()) {
                            if (point.virtualOffset() == 0) {
                                if (i < dataBlocks.size() - 2
                                        && dataBlocks.get(i + 1).getSegment().getLength() == 1
                                        && dataBlocks.get(i + 2).getMark() instanceof Mark nextNextMark
                                        && nextNextMark.getDirection().equals(MARK_DIRECTION.LEFT))
                                    return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, -1);
                                else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                            } else if (point.virtualOffset() == -1) {
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                            } else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                        } else {
                            if (point.virtualOffset() == -1)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset(), 0);
                            else if (point.virtualOffset() == 0)
                                return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
                            else throw new RuntimeException("invalid virtualOffset " + point.virtualOffset());
                        }
                    }
                }
            } else return new BDTextAreaContent.Point(point.paragraph(), point.offset() + 1, 0);
        }
    }

    private static DataBlock<?, ?> getDataBlock(List<DataBlock<?, ?>> dataBlocks, BDTextAreaContent.Point point, AtomicInteger preLen) {
        int tempLen = 0;
        for (DataBlock<?, ?> dataBlock : dataBlocks) {
            if (tempLen + dataBlock.getSegment().getLength() >= point.offset()) return dataBlock;
            int len = dataBlock.getSegment().getLength();
            tempLen += len;
            preLen.addAndGet(len);
        }
        throw new RuntimeException("not find dataBlock in this dataBlocks at point " + point.toString());
    }

    public static List<CssMetaData<? extends Styleable, ?>> getClassCssMetaData() {
        return StyleableProperties.STYLEABLES;
    }

    public Range getShowRange() {
        IndexedCell<?> firstVisibleCell = listView.getFirstVisibleCell();
        IndexedCell<?> lastVisibleCell = listView.getLastVisibleCell();
        if (firstVisibleCell == null || lastVisibleCell == null) return new Range(0, 0);
        return new Range(firstVisibleCell.getIndex(), lastVisibleCell.getIndex());
    }

    public void scrollTo(int index) {
        if (index < 0 || index >= content.linesNum()) return;
        listView.scrollTo(index);
    }

    private void init() {
        content.addCaretChangeListener(event -> caretPosition.set(event.getNewPoint()));
        content.addSelectRangeChangeListener(event -> selectRange.set(new SelectRange(event.getNewStartPoint(), event.getNewEndPoint())));
        content.addChangeRunnable(this::updateUndoRedoState);
        content.addContentChangeListener(event -> {
            // 标记随文档结构同步移动
            markerModel.applyContentChange(event);
            if (event.getChangeType() != com.xx.UI.complex.textArea.content.listener.ContentChangeEvent.ChangeType.RESET) {
                modified.set(true);
            }
        });
        // 标记变化时刷新行号槽
        mapping.addListener(this::refresh, true, markerModel.versionProperty());
        mapping.addDisposeEvent(contextMenu::dispose);
        setCaretPosition(new BDTextAreaContent.Point(0, 0));
        mapping.addChildren(listView.mapping);
    }

    private void updateUndoRedoState() {
        canUndo.set(content.canUndo());
        canRedo.set(content.canRedo());
    }

    public void caretUp() {
        content.caretUp(1);
    }

    public void caretDown() {
        content.caretDown(1);
    }

    public void caretRight() {
        //        位于段落结尾时，光标右移到下一段且下一段开头为标记节点。
        if (getCaretPosition().offset() == content.getParagraph(getCaretPosition().paragraph()).getLength()) {
            if (getCaretPosition().paragraph() < content.linesNum() - 1) {
                List<?> dataBlocks = getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph(), content.getParagraph(getCaretPosition().paragraph()));
                if (!dataBlocks.isEmpty()
                        && dataBlocks.getLast() instanceof DataBlock<?, ?> dataBlock
                        && dataBlock.getMark() instanceof Mark mark
                        && mark.getDirection().equals(MARK_DIRECTION.RIGHT)) {
                    if (getCaretPosition().virtualOffset() == 0) {
                        setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph(), getCaretPosition().offset(), 1));
                        return;
                    }
                }
                dataBlocks = getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph() + 1, content.getParagraph(getCaretPosition().paragraph() + 1));
                if (!dataBlocks.isEmpty() &&
                        dataBlocks.getFirst() instanceof DataBlock<?, ?> dataBlock &&
                        dataBlock.getMark() instanceof Mark mark &&
                        mark.getDirection().equals(MARK_DIRECTION.LEFT))
                    setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph() + 1, 0, -1));
                else setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph() + 1, 0, 0));
            } else
                setCaretPosition(new BDTextAreaContent.Point(content.linesNum() - 1, content.getParagraph(content.linesNum() - 1).getLength(), 0));
            return;
        }
        setCaretPosition(caretMove(getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph(), content.getParagraph(getCaretPosition().paragraph())), getCaretPosition(), MARK_DIRECTION.RIGHT));
    }

    //    注意光标的offset为0时，还要考虑是否有标记节点。
    public void caretLeft() {
//        位于段落开头时，光标左移到上一段且上一段末尾为标记节点。
        if (getCaretPosition().offset() == 0) {
            List<?> dataBlocks = getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph(), content.getParagraph(getCaretPosition().paragraph()));
            if (getCaretPosition().virtualOffset() == 0
                    && !dataBlocks.isEmpty()
                    && dataBlocks.getFirst() instanceof DataBlock<?, ?> dataBlock
                    && dataBlock.getMark() instanceof Mark mark
                    && mark.getDirection().equals(MARK_DIRECTION.LEFT))
                setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph(), getCaretPosition().offset(), -1));
            else if (getCaretPosition().paragraph() > 0) {
                dataBlocks = getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph() - 1, content.getParagraph(getCaretPosition().paragraph() - 1));
                if (!dataBlocks.isEmpty() &&
                        dataBlocks.getLast() instanceof DataBlock<?, ?> dataBlock &&
                        dataBlock.getMark() instanceof Mark mark &&
                        mark.getDirection().equals(MARK_DIRECTION.RIGHT)) {
                    setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph() - 1,
                            content.getParagraph(getCaretPosition().paragraph() - 1).getLength(),
                            1));
                } else setCaretPosition(new BDTextAreaContent.Point(getCaretPosition().paragraph() - 1,
                        content.getParagraph(getCaretPosition().paragraph() - 1).getLength(),
                        0));
            } else {
                if (!dataBlocks.isEmpty()
                        && dataBlocks.getFirst() instanceof DataBlock<?, ?> dataBlock
                        && dataBlock.getMark() instanceof Mark mark
                        && mark.getDirection().equals(MARK_DIRECTION.LEFT))
                    setCaretPosition(new BDTextAreaContent.Point(0, 0, -1));
                else setCaretPosition(new BDTextAreaContent.Point(0, 0, 0));
            }
            return;
        }
        setCaretPosition(caretMove(
                getTextInitFactory().splitDataBlocks(getCaretPosition().paragraph(), content.getParagraph(getCaretPosition().paragraph())),
                getCaretPosition(),
                MARK_DIRECTION.LEFT));
    }

    public void caretEnd() {
        content.caretEnd();
    }

    public void caretStart() {
        content.caretStart();
    }

    /**
     * 光标移动到文档开头（Ctrl+Home）。
     */
    public void caretDocumentStart() {
        content.setCaretPosition(new BDTextAreaContent.Point(0, 0));
        content.clearSelectRange();
    }

    /**
     * 光标移动到文档末尾（Ctrl+End）。
     */
    public void caretDocumentEnd() {
        int lastLine = content.linesNum() - 1;
        content.setCaretPosition(new BDTextAreaContent.Point(lastLine, content.getParagraph(lastLine).getLength()));
        content.clearSelectRange();
    }

    public void undo() {
        content.undo();
        updateUndoRedoState();
        if (refreshScroll != null) {
            refreshScroll.run();
        }
    }

    public void redo() {
        content.redo();
        updateUndoRedoState();
        if (refreshScroll != null) {
            refreshScroll.run();
        }
    }

    public boolean canUndo() {
        return content.canUndo();
    }

    public boolean canRedo() {
        return content.canRedo();
    }

    /**
     * 清空撤销/重做历史（例如把编辑器内容标记为“已保存基线”）。
     */
    public void clearHistory() {
        content.clearHistory();
        updateUndoRedoState();
    }

    public ReadOnlyBooleanProperty canUndoProperty() {
        return canUndo;
    }

    public ReadOnlyBooleanProperty canRedoProperty() {
        return canRedo;
    }

    /**
     * 整体替换编辑器文本，并清空撤销历史、把光标移到文档开头。
     */
    public void setText(String text) {
        Objects.requireNonNull(text, "Text cannot be null");
        content.setText(text);
        content.setCaretPosition(new BDTextAreaContent.Point(0, 0));
        selectRange.set(null);
        oldDataBlockEntries.clear();
        modified.set(true);
        updateUndoRedoState();
        listView.scrollTo(0);
        listView.recalculateContentWidth();
        refresh();
    }

    /**
     * 返回编辑器全文。
     */
    public String getText() {
        return content.getText();
    }

    // ===================== 文件 / 文件类型 API =====================

    public BDTextFileType getFileType() {
        return fileType.get();
    }

    /**
     * 切换语法高亮类型。会立即重建分析器并异步分析当前文本。
     */
    public void setFileType(BDTextFileType type) {
        Objects.requireNonNull(type, "fileType cannot be null");
        if (fileTypeFactoryInstalled && fileType.get() == type) return;
        fileType.set(type);
        installTextInitFactory(type.createTextInitFactory(this));
        fileTypeFactoryInstalled = true;
    }

    public ReadOnlyObjectProperty<BDTextFileType> fileTypeProperty() {
        return fileType;
    }

    public Path getCurrentFile() {
        return currentFile.get();
    }

    public ReadOnlyObjectProperty<Path> currentFileProperty() {
        return currentFile;
    }

    public boolean isModified() {
        return modified.get();
    }

    public ReadOnlyBooleanProperty modifiedProperty() {
        return modified;
    }

    /**
     * 从文件读取文本（UTF-8，自动去掉 BOM），自动识别文件类型并重置撤销历史。
     */
    public void open(Path path) throws IOException {
        Objects.requireNonNull(path, "path cannot be null");
        String text = Files.readString(path, StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            text = text.substring(1);
        }
        setFileType(BDTextFileTypes.detect(path));
        setText(text);
        currentFile.set(path);
        modified.set(false);
    }

    /**
     * 保存到指定文件（UTF-8），并更新当前文件路径和修改状态。
     */
    public void save(Path path) throws IOException {
        Objects.requireNonNull(path, "path cannot be null");
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(path, getText(), StandardCharsets.UTF_8);
        currentFile.set(path);
        modified.set(false);
    }

    /**
     * 保存到当前文件；如果没有关联文件则抛出异常。
     */
    public void save() throws IOException {
        Path path = currentFile.get();
        if (path == null) throw new IllegalStateException("No current file; use save(Path) first");
        save(path);
    }

    /**
     * 丢弃未保存修改，重新从当前文件加载。
     */
    public void reload() throws IOException {
        Path path = currentFile.get();
        if (path == null) throw new IllegalStateException("No current file to reload");
        open(path);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void installTextInitFactory(BDTextInitFactory<?> factory) {
        setTextInitFactory((BDTextInitFactory) factory);
    }

    public void clear() {
        setText("");
    }

    public boolean isEmpty() {
        return content.length() == 0;
    }

    /**
     * 返回指定行（段落）的文本。
     */
    public String getLineText(int lineIndex) {
        return content.getParagraph(lineIndex).toString();
    }

    public int getLineCount() {
        return content.linesNum();
    }

    /**
     * 暴露文档模型，供高级用法（自定义分析、批量操作）使用。
     */
    public BDTextAreaContent getDocument() {
        return content;
    }

    public void refresh() {
        refreshTempValue.set(!refreshTempValue.get());
    }

    /**
     * 语法/样式发生变化（例如异步分析完成）时调用：让所有可见行丢弃旧的节点缓存并重新着色。
     */
    public void invalidateStyles() {
        styleVersion++;
        refresh();
    }

    public long getStyleVersion() {
        return styleVersion;
    }

    public void insertText(BDTextAreaContent.Point point, String text) {
        content.insert(point, text, true);
    }

    public void insertText(int index, String text) {
        content.insert(index, text, true);
    }

    public void appendText(String text) {
        insertText(getLength(), text);
    }

    public void insertNode(BDTextAreaContent.Point point, NodeSegment<?> nodeSegment) {
        content.insert(point, nodeSegment, true);
    }

    public void insertNode(int index, NodeSegment<?> nodeSegment) {
        content.insert(index, nodeSegment, true);
    }

    public void appendNode(NodeSegment<?> nodeSegment) {
        insertNode(getLength(), nodeSegment);
    }

    public void deleteSelect() {
        content.deleteSelect(true);
    }

    public void delete(BDTextAreaContent.Point start, BDTextAreaContent.Point end) {
        content.delete(start, end, true);
    }

    public void delete(int start, int end) {
        content.delete(start, end, true);
    }

    public void replace(BDTextAreaContent.Point start, BDTextAreaContent.Point end, String text) {
        content.replace(start, end, text, true);
    }

    /**
     * 用新文本替换 [start, end)，作为一次可撤销操作。
     */
    public void replaceText(int start, int end, String text) {
        content.replace(start, end, text, true);
    }

    public BDTextInitFactory getTextInitFactory() {
        return textInitFactory.get();
    }

    public <T extends Enum<?> & Analyse.BDTextEnum<T>> void setTextInitFactory(BDTextInitFactory<T> textInitFactory) {
        Objects.requireNonNull(textInitFactory, "TextInitFactory cannot be null");
        BDTextInitFactory<?> old = this.textInitFactory.get();
        if (old == textInitFactory) return;
        if (old != null) old.dispose();
        oldDataBlockEntries.clear();
        this.textInitFactory.set((BDTextInitFactory<? extends Enum<? extends Analyse.BDTextEnum<?>>>) textInitFactory);
        // 立即刷新一次以清除旧样式，再异步分析现有文本
        invalidateStyles();
        textInitFactory.getAnalyse().setTextAsync(getText(), this::invalidateStyles);
    }

    public ReadOnlyObjectProperty<BDTextInitFactory<? extends Enum<? extends Analyse.BDTextEnum<?>>>> textInitFactoryProperty() {
        return textInitFactory;
    }

    public SelectRange getSelectRange() {
        return selectRange.get();
    }

    public void setSelectRange(SelectRange range) {
        if (range == null || range.start == null || range.end == null) {
            content.clearSelectRange();
            return;
        }
        BDTextAreaContent.Point start = range.start;
        BDTextAreaContent.Point end = range.end;
        if (start.compareTo(end) > 0) {
            BDTextAreaContent.Point temp = start;
            start = end;
            end = temp;
        }
        if (start.paragraph() == end.paragraph() && start.offset() == end.offset()) {
            content.clearSelectRange();
            return;
        }
        content.setSelectRange(start, end);
    }

    public ReadOnlyObjectProperty<SelectRange> selectRangeProperty() {
        return selectRange;
    }

    public BDTextAreaContent.Point getCaretPosition() {
        return caretPosition.get();
    }

    public void setCaretPosition(BDTextAreaContent.Point caretPosition) {
        content.setCaretPosition(caretPosition);
    }

    /**
     * 把光标移动到指定行/列的便捷方法。
     */
    public void moveCaretTo(int lineIndex, int offset) {
        setCaretPosition(new BDTextAreaContent.Point(lineIndex, offset));
    }

    public boolean hasSelection() {
        BDTextAreaContent.Point start = content.getStart();
        BDTextAreaContent.Point end = content.getEnd();
        return start != null && end != null && !start.equals(end);
    }

    public BDTextAreaContent.Point getSelectionStart() {
        return content.getStart();
    }

    public BDTextAreaContent.Point getSelectionEnd() {
        return content.getEnd();
    }

    /**
     * 选中指定范围。参数顺序不敏感。
     */
    public void select(int startLine, int startOffset, int endLine, int endOffset) {
        setSelectRange(new SelectRange(
                new BDTextAreaContent.Point(startLine, startOffset),
                new BDTextAreaContent.Point(endLine, endOffset)));
    }

    public void addSelectRangeChangeListener(SelectRangeChangeListener listener) {
        content.addSelectRangeChangeListener(listener);
    }

    public void removeSelectRangeChangeListener(SelectRangeChangeListener listener) {
        content.removeSelectRangeChangeListener(listener);
    }

    public void addContentChangeListener(ContentChangeListener listener) {
        content.addContentChangeListener(listener);
    }

    public void removeContentChangeListener(ContentChangeListener listener) {
        content.removeContentChangeListener(listener);
    }

    public void addChangeRunnable(Runnable runnable) {
        content.addChangeRunnable(runnable);
    }

    public void removeChangeRunnable(Runnable runnable) {
        content.removeChangeRunnable(runnable);
    }

    public ReadOnlyObjectProperty<BDTextAreaContent.Point> caretPositionProperty() {
        return caretPosition;
    }

    public boolean isFocusedWith() {
        return focusedWith.get();
    }

    public ReadOnlyBooleanProperty focusedWithProperty() {
        return focusedWith;
    }

    public boolean isPannable() {
        return pannable.get();
    }

    public void setPannable(boolean pannable) {
        this.pannable.set(pannable);
    }

    public SimpleBooleanProperty pannableProperty() {
        return pannable;
    }

    public boolean isDisplayCaret() {
        return displayCaret.get();
    }

    public void setDisplayCaret(boolean displayCaret) {
        this.displayCaret.set(displayCaret);
    }

    public SimpleBooleanProperty displayCaretProperty() {
        return displayCaret;
    }

    public boolean isEditable() {
        return editable.get();
    }

    public void setEditable(boolean editable) {
        this.editable.set(editable);
    }

    public SimpleBooleanProperty editableProperty() {
        return editable;
    }

    public boolean isLineNumberVisible() {
        return lineNumberVisible.get();
    }

    public void setLineNumberVisible(boolean visible) {
        lineNumberVisible.set(visible);
        invalidateStyles();
        listView.recalculateContentWidth();
    }

    public SimpleBooleanProperty lineNumberVisibleProperty() {
        return lineNumberVisible;
    }

    public boolean isCurrentLineHighlight() {
        return currentLineHighlight.get();
    }

    public void setCurrentLineHighlight(boolean highlight) {
        currentLineHighlight.set(highlight);
    }

    public SimpleBooleanProperty currentLineHighlightProperty() {
        return currentLineHighlight;
    }

    public boolean isIndentGuidesVisible() {
        return indentGuidesVisible.get();
    }

    public void setIndentGuidesVisible(boolean visible) {
        indentGuidesVisible.set(visible);
        invalidateStyles();
    }

    public SimpleBooleanProperty indentGuidesVisibleProperty() {
        return indentGuidesVisible;
    }

    public boolean isBracketMatching() {
        return bracketMatching.get();
    }

    public void setBracketMatching(boolean enabled) {
        bracketMatching.set(enabled);
        refresh();
    }

    public SimpleBooleanProperty bracketMatchingProperty() {
        return bracketMatching;
    }

    public double getGutterWidth() {
        return gutterWidth.get();
    }

    public void setGutterWidth(double width) {
        if (width < 0) throw new IllegalArgumentException("gutterWidth must be >= 0");
        gutterWidth.set(width);
        invalidateStyles();
        listView.recalculateContentWidth();
    }

    public SimpleDoubleProperty gutterWidthProperty() {
        return gutterWidth;
    }

    public double getIndentGuideSpacing() {
        return indentGuideSpacing.get();
    }

    public void setIndentGuideSpacing(double spacing) {
        if (spacing <= 0) throw new IllegalArgumentException("indentGuideSpacing must be > 0");
        indentGuideSpacing.set(spacing);
        invalidateStyles();
    }

    public SimpleDoubleProperty indentGuideSpacingProperty() {
        return indentGuideSpacing;
    }

    // ===================== 行号槽标记 =====================

    /** 是否显示行号槽中的书签/断点等标记。 */
    public boolean isGutterMarkersVisible() {
        return gutterMarkersVisible.get();
    }

    public void setGutterMarkersVisible(boolean visible) {
        gutterMarkersVisible.set(visible);
        refresh();
    }

    public SimpleBooleanProperty gutterMarkersVisibleProperty() {
        return gutterMarkersVisible;
    }

    /** 标记模型（高级用法：可直接批量操作书签/断点，标记变化会自动刷新行号槽）。 */
    public BDMarkerModel getMarkerModel() {
        return markerModel;
    }

    // ===================== 书签 / 行标记 =====================

    public boolean isBookmarked(int line) {
        return isValidLine(line) && markerModel.has(line, BDMarkerType.BOOKMARK);
    }

    /** 切换指定行书签。 */
    public void toggleBookmark(int line) {
        if (!isValidLine(line)) return;
        markerModel.toggle(line, BDMarkerType.BOOKMARK);
        refresh();
    }

    /** 切换光标所在行书签。 */
    public void toggleBookmark() {
        toggleBookmark(getCaretPosition().paragraph());
    }

    public void addBookmark(int line) {
        if (!isValidLine(line)) return;
        markerModel.add(line, BDMarkerType.BOOKMARK);
        refresh();
    }

    public void removeBookmark(int line) {
        if (!isValidLine(line)) return;
        markerModel.remove(line, BDMarkerType.BOOKMARK);
        refresh();
    }

    /** 返回所有书签行号（升序）。 */
    public Set<Integer> getBookmarkLines() {
        return markerModel.linesWith(BDMarkerType.BOOKMARK);
    }

    /** 添加任意类型标记。 */
    public void addMarker(int line, BDMarkerType type) {
        if (!isValidLine(line)) return;
        markerModel.add(line, type);
        refresh();
    }

    public void removeMarker(int line, BDMarkerType type) {
        if (!isValidLine(line)) return;
        markerModel.remove(line, type);
        refresh();
    }

    public boolean hasMarker(int line, BDMarkerType type) {
        return isValidLine(line) && markerModel.has(line, type);
    }

    public Set<BDMarkerType> getMarkers(int line) {
        return isValidLine(line) ? markerModel.getMarkers(line) : Set.of();
    }

    /** 清空指定行的全部标记。 */
    public void clearMarkers(int line) {
        if (!isValidLine(line)) return;
        markerModel.clear(line);
        refresh();
    }

    private boolean isValidLine(int line) {
        return line >= 0 && line < content.linesNum();
    }

    /** 跳转到下一个书签（循环）。 */
    public void nextBookmark() {
        navigateBookmark(true);
    }

    /** 跳转到上一个书签（循环）。 */
    public void previousBookmark() {
        navigateBookmark(false);
    }

    private void navigateBookmark(boolean forward) {
        Set<Integer> bookmarks = markerModel.linesWith(BDMarkerType.BOOKMARK);
        if (bookmarks.isEmpty()) return;
        int current = getCaretPosition().paragraph();
        Integer target = null;
        if (forward) {
            for (int line : bookmarks) {
                if (line > current) {
                    target = line;
                    break;
                }
            }
            if (target == null) target = bookmarks.iterator().next();
        } else {
            for (int line : bookmarks) {
                if (line < current) target = line;
                else break;
            }
            if (target == null) {
                int last = -1;
                for (int line : bookmarks) last = line;
                target = last;
            }
        }
        if (target == null || target < 0) return;
        goToLine(target);
    }

    /** 跳转到指定行。 */
    public void goToLine(int line) {
        if (line < 0 || line >= content.linesNum()) return;
        setCaretPosition(new BDTextAreaContent.Point(line, 0));
        scrollTo(line);
    }

    // ===================== 右键菜单 / 编辑扩展动作 =====================

    /**
     * 在指定节点上显示右键菜单。
     *
     * @param owner   菜单宿主
     * @param screenX 屏幕坐标 X
     * @param screenY 屏幕坐标 Y
     * @param point   右键位置对应的文档位置；为 null 时沿用当前光标的选区状态
     */
    void showContextMenu(javafx.scene.Node owner, double screenX, double screenY,
                         BDTextAreaContent.Point point) {
        if (point != null) {
            SelectRange range = getSelectRange();
            boolean insideSelection = range != null && range.start != null && range.end != null
                    && point.compareTo(range.start) >= 0 && point.compareTo(range.end) <= 0;
            if (!insideSelection) {
                setCaretPosition(point);
                content.clearSelectRange();
            }
        }
        contextMenu.setContextLine(point != null ? point.paragraph() : getCaretPosition().paragraph());
        contextMenu.show(owner, screenX, screenY);
    }

    /**
     * 请求宿主打开查找/替换。没有注册扩展动作时静默忽略。
     *
     * @param replace  是否打开替换栏
     * @param selected 是否限定在所选内容中搜索
     */
    public void requestSearch(boolean replace, boolean selected) {
        Consumer<String> action = selected ? onSearchSelectedRequested
                : replace ? onReplaceRequested : onSearchRequested;
        if (action == null && selected) action = onSearchRequested;
        if (action != null) action.accept(getSelectedText());
    }

    public void setOnSearchRequested(Consumer<String> action) {
        this.onSearchRequested = action;
    }

    public void setOnReplaceRequested(Consumer<String> action) {
        this.onReplaceRequested = action;
    }

    public void setOnSearchSelectedRequested(Consumer<String> action) {
        this.onSearchSelectedRequested = action;
    }

    public boolean hasSearchRequested() {
        return onSearchRequested != null;
    }

    public boolean hasReplaceRequested() {
        return onReplaceRequested != null;
    }

    public boolean hasSearchSelectedRequested() {
        return onSearchSelectedRequested != null;
    }

    /** 粘贴系统剪贴板中的纯文本（保留编辑器现有节点/样式策略）。 */
    public void pastePlainText() {
        if (!isEditable()) return;
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (!clipboard.hasString()) return;
        deleteSelectionIfAny();
        insertText(getCaretPosition(), clipboard.getString());
    }

    /** 在光标处插入当前日期时间。 */
    public void insertDateTime() {
        if (!isEditable()) return;
        deleteSelectionIfAny();
        insertText(getCaretPosition(),
                java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    /** 删除光标所在行。 */
    public void deleteCurrentLine() {
        if (!isEditable()) return;
        deleteLine(getCaretPosition().paragraph());
    }

    /** 删除指定文档行。 */
    public void deleteLine(int line) {
        if (!isEditable() || line < 0 || line >= content.linesNum()) return;
        deleteCurrentLineInternal(line);
    }

    private void deleteCurrentLineInternal(int line) {
        int lastLine = content.linesNum() - 1;
        int lineLength = content.getParagraph(line).getLength();
        if (content.linesNum() == 1) {
            delete(new BDTextAreaContent.Point(0, 0), new BDTextAreaContent.Point(0, lineLength));
        } else if (line < lastLine) {
            delete(new BDTextAreaContent.Point(line, 0), new BDTextAreaContent.Point(line + 1, 0));
        } else {
            int prevLength = content.getParagraph(line - 1).getLength();
            delete(new BDTextAreaContent.Point(line - 1, prevLength), new BDTextAreaContent.Point(line, lineLength));
        }
    }

    public HandleKeyEvent getHandleKeyEvent() {
        return handleKeyEvent.get();
    }

    public void setHandleKeyEvent(HandleKeyEvent handleKeyEvent) {
        this.handleKeyEvent.set(handleKeyEvent);
    }

    public SimpleObjectProperty<HandleKeyEvent> handleKeyEventProperty() {
        return handleKeyEvent;
    }

    public HandleMouseEvent getHandleMouseEvent() {
        return handleMouseEvent.get();
    }

    public void setHandleMouseEvent(HandleMouseEvent handleMouseEvent) {
        this.handleMouseEvent.set(handleMouseEvent);
    }

    public SimpleObjectProperty<HandleMouseEvent> handleMouseEventProperty() {
        return handleMouseEvent;
    }

    public HandleDragEvent getHandleDragEvent() {
        return handleDragEvent.get();
    }

    public void setHandleDragEvent(HandleDragEvent handleDragEvent) {
        this.handleDragEvent.set(handleDragEvent);
    }

    public SimpleObjectProperty<HandleDragEvent> handleDragEventProperty() {
        return handleDragEvent;
    }

    public final Paint getSelectedRangeFill() {
        return this.selectedRangeFill == null ? Color.web("#A6D2FF") : this.selectedRangeFill.get();
    }

    public final void setSelectedRangeFill(Paint var1) {
        this.selectedRangeFillProperty().set(var1);
    }

    public final ObjectProperty<Paint> selectedRangeFillProperty() {
        if (this.selectedRangeFill == null) {
            this.selectedRangeFill = new StyleableObjectProperty<>(Color.web("#A6D2FF")) {
                public CssMetaData<BDTextArea, Paint> getCssMetaData() {
                    return StyleableProperties.SELECTED_RANGE_FILL;
                }

                public Object getBean() {
                    return BDTextArea.this;
                }

                public String getName() {
                    return "selectedRangeFill";
                }
            };
        }

        return this.selectedRangeFill;
    }

    /** 失焦时的选区填充色，默认浅灰；各主题可通过 CSS 覆盖。 */
    public final Paint getUnfocusedSelectedRangeFill() {
        return this.unfocusedSelectedRangeFill == null
                ? Color.web("#D0D0D0") : this.unfocusedSelectedRangeFill.get();
    }

    public final void setUnfocusedSelectedRangeFill(Paint paint) {
        this.unfocusedSelectedRangeFillProperty().set(paint);
    }

    public final ObjectProperty<Paint> unfocusedSelectedRangeFillProperty() {
        if (this.unfocusedSelectedRangeFill == null) {
            this.unfocusedSelectedRangeFill = new StyleableObjectProperty<>(Color.web("#D0D0D0")) {
                @Override
                public CssMetaData<BDTextArea, Paint> getCssMetaData() {
                    return StyleableProperties.UNFOCUSED_SELECTED_RANGE_FILL;
                }

                @Override
                public Object getBean() {
                    return BDTextArea.this;
                }

                @Override
                public String getName() {
                    return "unfocusedSelectedRangeFill";
                }
            };
        }
        return this.unfocusedSelectedRangeFill;
    }

    /**
     * @deprecated 选区中光标行不再整行覆盖，选中内容统一使用 {@link #getSelectedRangeFill()}。
     * 该方法仅为兼容旧代码保留。
     */
    @Deprecated(since = "1.0", forRemoval = false)
    public final Paint getCaretLineSelectionFill() {
        return this.caretLineSelectionFill == null
                ? Color.web("#5E9FE6") : this.caretLineSelectionFill.get();
    }

    /**
     * @deprecated 选区中光标行不再整行覆盖，选中内容统一使用 {@link #setSelectedRangeFill(Paint)}。
     */
    @Deprecated(since = "1.0", forRemoval = false)
    public final void setCaretLineSelectionFill(Paint paint) {
        this.caretLineSelectionFillProperty().set(paint);
    }

    /**
     * @deprecated 选区中光标行不再整行覆盖，选中内容统一使用 {@link #selectedRangeFillProperty()}。
     */
    @Deprecated(since = "1.0", forRemoval = false)
    public final ObjectProperty<Paint> caretLineSelectionFillProperty() {
        if (this.caretLineSelectionFill == null) {
            this.caretLineSelectionFill = new SimpleObjectProperty<>(Color.web("#5E9FE6"));
        }
        return this.caretLineSelectionFill;
    }

    public final DoubleProperty noneLineHeightProperty() {
        if (this.noneLineHeight == null) {
            this.noneLineHeight = new StyleableDoubleProperty(35.0F) {
                public CssMetaData<BDTextArea, Number> getCssMetaData() {
                    return StyleableProperties.NONE_LINE_HEIGHT;
                }

                public Object getBean() {
                    return BDTextArea.this;
                }

                public String getName() {
                    return "noneLineHeight";
                }
            };
        }

        return this.noneLineHeight;
    }

    public final double getNoneLineHeight() {
        return this.noneLineHeight == null ? (double) 35.0F : this.noneLineHeight.getValue();
    }

    public final void setNoneLineHeight(double var1) {
        this.noneLineHeightProperty().setValue(var1);
    }

    public final ObjectProperty<Insets> textFlowPaddingProperty() {
        if (this.textFlowPadding == null) {
            this.textFlowPadding = new StyleableObjectProperty<>(new Insets(5, 0, 5, 0)) {
                public CssMetaData<BDTextArea, Insets> getCssMetaData() {
                    return StyleableProperties.TEXT_FLOW_PADDING;
                }

                public Object getBean() {
                    return BDTextArea.this;
                }

                public String getName() {
                    return "textFlowPadding";
                }
            };
        }

        return this.textFlowPadding;
    }

    public final Insets getTextFlowPadding() {
        return this.textFlowPadding == null ? new Insets(5, 0, 5, 0) : this.textFlowPadding.get();
    }

    public final void setTextFlowPadding(Insets var1) {
        this.textFlowPaddingProperty().set(var1);
    }

    @Override
    public void requestFocus() {
        super.requestFocus();
        if (listView != null) listView.requestFocus();
    }

    /**
     * 释放分析线程、绑定和监听器。组件从界面永久移除后调用。
     */
    public void dispose() {
        if (disposed) return;
        disposed = true;
        BDTextInitFactory<?> factory = textInitFactory.get();
        if (factory != null) factory.dispose();
        mapping.dispose();
    }

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDTextAreaSkin(this);
    }

    @Override
    public String toString() {
        return content.toString();
    }

    public String getText(int start, int end) {
        return content.get(start, end);
    }

    public String getSelectedText() {
        return content.getSelectedText();
    }

    @Override
    public List<CssMetaData<? extends Styleable, ?>> getControlCssMetaData() {
        return getClassCssMetaData();
    }

    public boolean isPointInSelectRange(BDTextAreaContent.Point caretPosition) {
        Objects.requireNonNull(caretPosition, "caretPosition cannot be null");
        if (getSelectRange() == null || getSelectRange().start == null || getSelectRange().end == null) return false;
        if (getSelectRange().start.paragraph() == caretPosition.paragraph() && getSelectRange().end.paragraph() == caretPosition.paragraph())
            return getSelectRange().start.offset() <= caretPosition.offset() && getSelectRange().end.offset() >= caretPosition.offset();
        else if (getSelectRange().start.paragraph() == caretPosition.paragraph())
            return getSelectRange().start.offset() <= caretPosition.offset();
        else if (getSelectRange().end.paragraph() == caretPosition.paragraph())
            return getSelectRange().end.offset() >= caretPosition.offset();
        else
            return getSelectRange().start.paragraph() < caretPosition.paragraph() && getSelectRange().end.paragraph() > caretPosition.paragraph();
    }

    public int getLength() {
        return content.length();
    }

    public int getLineNum() {
        return content.linesNum();
    }

    void addDataBlockEntryText(Text leftText, Region leftRegion, Text rightText, Region rightRegion) {
        if (Objects.equals(leftText, rightText))
            leftText = null;

        // 准备要保留的条目
        Set<OldDataBlockEntry> toKeep = new HashSet<>();

        for (OldDataBlockEntry entry : oldDataBlockEntries) {
            boolean isLeft = Objects.equals(entry.text, leftText);
            boolean isRight = Objects.equals(entry.text, rightText);
            if (!isLeft && !isRight) {
                getTextInitFactory().removeCaretDataBlockEntryText(entry.text, entry.region);
            } else {
                toKeep.add(entry);
                if (isLeft) leftText = null;  // 标记已存在
                if (isRight) rightText = null; // 标记已存在
            }
        }

        // 更新集合
        oldDataBlockEntries.clear();
        oldDataBlockEntries.addAll(toKeep);

        // 添加新条目
        if (leftText != null && leftRegion != null)
            oldDataBlockEntries.add(new OldDataBlockEntry(leftText, leftRegion));
        if (rightText != null && rightRegion != null)
            oldDataBlockEntries.add(new OldDataBlockEntry(rightText, rightRegion));
    }

    public void selectAll() {
        int lastLine = content.linesNum() - 1;
        setSelectRange(new SelectRange(
                new BDTextAreaContent.Point(0, 0),
                new BDTextAreaContent.Point(lastLine, content.getParagraph(lastLine).getLength())));
    }

    /**
     * 粘贴系统剪贴板内容。支持文本、图片和文件（图片文件按图片插入，其他文件插入 URI 文本）。
     */
    public void paste() {
        if (!isEditable()) return;
        Clipboard clipboard = Clipboard.getSystemClipboard();
        // 先确认剪贴板有可消费内容，再删除选区，避免“删了但没粘贴”造成数据丢失
        if (!clipboard.hasString() && !clipboard.hasImage()
                && !(clipboard.hasFiles() && !clipboard.getFiles().isEmpty())) {
            return;
        }
        deleteSelectionIfAny();
        BDTextAreaContent.Point caret = getCaretPosition();
        if (clipboard.hasString()) {
            insertText(caret, clipboard.getString());
        } else if (clipboard.hasImage()) {
            insertImage(caret, clipboard.getImage());
        } else if (clipboard.hasFiles()) {
            for (File file : clipboard.getFiles()) {
                if (isImageFile(file)) {
                    insertImage(caret, new Image(file.toURI().toString()));
                    caret = getCaretPosition();
                } else {
                    insertText(caret, file.toURI().toString());
                    caret = getCaretPosition();
                }
            }
        }
    }

    /**
     * 复制选区；没有选区时复制当前行（不改变现有选区，符合 IDEA 习惯）。
     */
    public void copy() {
        String text = getSelectedText();
        if (text.isEmpty()) {
            text = getCurrentLineForClipboard();
        }
        ClipboardContent clipboardContent = new ClipboardContent();
        clipboardContent.putString(text);
        Clipboard.getSystemClipboard().setContent(clipboardContent);
    }

    /**
     * 剪切选区；没有选区时剪切当前行。
     */
    public void cut() {
        if (!isEditable()) return;
        if (hasSelection()) {
            copy();
            deleteSelectionIfAny();
        } else {
            copy();
            deleteCurrentLine();
        }
    }

    private void deleteSelectionIfAny() {
        BDTextAreaContent.Point start = content.getStart();
        BDTextAreaContent.Point end = content.getEnd();
        if (start != null && end != null && !start.equals(end)) {
            content.delete(start, end, true);
        }
    }

    private String getCurrentLineForClipboard() {
        BDTextAreaContent.Point caret = getCaretPosition();
        int line = caret.paragraph();
        String text = content.getParagraph(line).toString();
        return line < content.linesNum() - 1 ? text + "\n" : text;
    }

    private static boolean isImageFile(File file) {
        if (file == null || !file.isFile()) return false;
        String name = file.getName().toLowerCase(Locale.ROOT);
        return name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")
                || name.endsWith(".gif") || name.endsWith(".bmp") || name.endsWith(".webp");
    }

    public void insertImage(BDTextAreaContent.Point point, Image image) {
        Objects.requireNonNull(image, "image cannot be null");
        insertNode(point, new NodeSegment<>(image, img -> {
            ImageView imageView = new ImageView(img);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(420);
            return imageView;
        }));
    }

    public void appendImage(Image image) {
        insertImage(getCaretPosition(), image);
    }

    public interface HandleDragEvent {
        /**
         * 是否过滤MouseDragDetected事件，如果返回true，则该事件将被忽略
         */
        default boolean filterMouseDragDetected(BDTextArea textArea, MouseEvent event) {
            return false;
        }

        default boolean filterMouseDragContentDetected(BDTextArea textArea, MouseEvent event) {
            return textArea.getSelectRange() == null ||
                    textArea.getSelectRange().start == null ||
                    textArea.getSelectRange().end == null;
        }

        default boolean filterDragOver(BDTextArea textArea, DragEvent event) {
            return false;
        }

        /**
         * 是否过滤MouseDragOver事件，如果返回true，则该事件将被忽略
         */
        default boolean filterMouseDragOver(BDTextArea textArea, MouseDragEvent event) {
            return false;
        }

        /**
         * 是否过滤DragDone事件，如果返回true，则该事件将被忽略
         */
        default boolean filterDragDone(BDTextArea textArea, DragEvent event) {
            return false;
        }

        default boolean filterDragDropped(BDTextArea textArea, DragEvent event) {
            return false;
        }

        ;
    }

    public interface HandleKeyEvent {
        /**
         *
         * 处理KeyPressed事件
         */
        KeyCombination copy = KeyCombination.keyCombination("Ctrl+C");
        KeyCombination paste = KeyCombination.keyCombination("Ctrl+V");
        KeyCombination cut = KeyCombination.keyCombination("Ctrl+X");
        KeyCombination selectAll = KeyCombination.keyCombination("Ctrl+A");
        KeyCombination undo = KeyCombination.keyCombination("Ctrl+Z");
        KeyCombination redo = KeyCombination.keyCombination("Ctrl+Y");
        /** 切换当前行书签（IDEA 默认 Ctrl+F11）。 */
        KeyCombination toggleBookmark = KeyCombination.keyCombination("Ctrl+F11");
        /** 跳到下一个书签（IDEA 默认 F11）。 */
        KeyCombination nextBookmark = KeyCombination.keyCombination("F11");

        /**
         * 是否过滤KeyTyped事件，如果返回true，则该事件将被忽略
         */
        default boolean filterKeyTyped(BDTextArea textArea, KeyEvent event) {
            return event.getCharacter() == null
                    || event.getCharacter().isEmpty()
                    || event.getCharacter().isBlank()
                    || event.getCharacter().charAt(0) <= 26;
        }

        /**
         * 是否过滤KeyPressed事件，如果返回true，则该事件将被忽略
         */
        default boolean filterKeyPressed(BDTextArea textArea, KeyEvent event) {
            return false;
        }

        /**
         * 处理KeyTyped事件
         */
        default void handleKeyTyped(BDTextArea area, KeyEvent event) {
            if (!area.isEditable()) return;
            SelectRange range = area.getSelectRange();
            if (range != null && range.start != null && range.end != null) {
                area.delete(range.start, range.end);
            }
            area.insertText(area.getCaretPosition(), event.getCharacter());
        }

        default void handleKeyPressed(BDTextArea textArea, KeyEvent event) {
            if (copy.match(event)) {
                event.consume();
                textArea.copy();
            } else if (paste.match(event)) {
                event.consume();
                textArea.paste();
            } else if (cut.match(event)) {
                event.consume();
                textArea.cut();
            } else if (selectAll.match(event)) {
                event.consume();
                textArea.selectAll();
            } else if (undo.match(event)) {
                event.consume();
                if (!textArea.isEditable()) return;
                textArea.undo();
            } else if (redo.match(event)) {
                event.consume();
                if (!textArea.isEditable()) return;
                textArea.redo();
            } else if (toggleBookmark.match(event)) {
                event.consume();
                textArea.toggleBookmark();
            } else if (nextBookmark.match(event)) {
                event.consume();
                textArea.nextBookmark();
            } else switch (event.getCode()) {
                case UP:
                    event.consume();
                    BDTextAreaContent.Point temp = null;
                    if (event.isShiftDown()) {
                        if (textArea.getSelectRange() == null || textArea.getSelectRange().start == null || textArea.getSelectRange().end == null)
                            temp = textArea.getCaretPosition();
                        else if (textArea.getCaretPosition().equals(textArea.getSelectRange().end))
                            temp = textArea.getSelectRange().start;
                        else temp = textArea.getSelectRange().end;
                    }
                    textArea.caretUp();
                    if (event.isShiftDown() && temp != null)
                        textArea.setSelectRange(new SelectRange(temp, textArea.getCaretPosition()));
                    break;
                case DOWN:
                    event.consume();
                    temp = null;
                    if (event.isShiftDown()) {
                        if (textArea.getSelectRange() == null || textArea.getSelectRange().start == null || textArea.getSelectRange().end == null)
                            temp = textArea.getCaretPosition();
                        else if (textArea.getCaretPosition().equals(textArea.getSelectRange().end))
                            temp = textArea.getSelectRange().start;
                        else temp = textArea.getSelectRange().end;
                    }
                    textArea.caretDown();
                    if (event.isShiftDown() && temp != null)
                        textArea.setSelectRange(new SelectRange(temp, textArea.getCaretPosition()));
                    break;
                case LEFT:
                    event.consume();
                    temp = null;
                    if (event.isShiftDown()) {
                        if (textArea.getSelectRange() == null || textArea.getSelectRange().start == null || textArea.getSelectRange().end == null)
                            temp = textArea.getCaretPosition();
                        else if (textArea.getCaretPosition().equals(textArea.getSelectRange().end))
                            temp = textArea.getSelectRange().start;
                        else temp = textArea.getSelectRange().end;
                    }
                    textArea.caretLeft();
                    if (event.isShiftDown() && temp != null)
                        textArea.setSelectRange(new SelectRange(temp, textArea.getCaretPosition()));
                    if (!event.isShiftDown()) textArea.content.clearSelectRange();
                    break;
                case RIGHT:
                    event.consume();
                    temp = null;
                    if (event.isShiftDown()) {
                        if (textArea.getSelectRange() == null || textArea.getSelectRange().start == null || textArea.getSelectRange().end == null)
                            temp = textArea.getCaretPosition();
                        else if (textArea.getCaretPosition().equals(textArea.getSelectRange().end))
                            temp = textArea.getSelectRange().start;
                        else temp = textArea.getSelectRange().end;
                    }
                    textArea.caretRight();
                    if (event.isShiftDown() && temp != null)
                        textArea.setSelectRange(new SelectRange(temp, textArea.getCaretPosition()));
                    if (!event.isShiftDown()) textArea.content.clearSelectRange();
                    break;
                case ENTER:
                    event.consume();
                    if (!textArea.isEditable()) return;
                    SelectRange range = textArea.getSelectRange();
                    if (range != null && range.start != null && range.end != null)
                        textArea.delete(range.start, range.end);
                    textArea.insertText(textArea.getCaretPosition(), "\n");
                    break;

                case SPACE:
                    event.consume();
                    if (!textArea.isEditable()) return;
                    range = textArea.getSelectRange();
                    if (range != null && range.start != null && range.end != null)
                        textArea.delete(range.start, range.end);
                    textArea.insertText(textArea.getCaretPosition(), " ");
                    break;

                case TAB:
                    event.consume();
                    if (!textArea.isEditable()) return;
                    range = textArea.getSelectRange();
                    if (range != null && range.start != null && range.end != null)
                        textArea.delete(range.start, range.end);
                    textArea.insertText(textArea.getCaretPosition(), "\t");
                    event.consume();
                    break;

                case END:
                    if (event.isControlDown()) textArea.caretDocumentEnd();
                    else textArea.caretEnd();
                    event.consume();
                    break;
                case HOME:
                    if (event.isControlDown()) textArea.caretDocumentStart();
                    else textArea.caretStart();
                    event.consume();
                    break;
                case BACK_SPACE:
                    event.consume();
                    if (!textArea.isEditable()) return;
                    if (textArea.getSelectRange() != null
                            && textArea.getSelectRange().start != null
                            && textArea.getSelectRange().end != null)
                        textArea.delete(textArea.getSelectRange().start, textArea.getSelectRange().end);
                    else {
                        BDTextAreaContent.Point caretPoint = textArea.getCaretPosition();
                        if (caretPoint.offset() == 0) {
                            List<?> dataBlocks = textArea.getTextInitFactory().splitDataBlocks(caretPoint.paragraph(), textArea.content.getParagraph(caretPoint.paragraph()));
                            if (caretPoint.virtualOffset() == 0
                                    && !dataBlocks.isEmpty()
                                    && dataBlocks.getFirst() instanceof DataBlock<?, ?> dataBlock
                                    && dataBlock.getMark() instanceof Mark mark
                                    && mark.getDirection().equals(MARK_DIRECTION.LEFT)) {
                                textArea.setCaretPosition(new BDTextAreaContent.Point(caretPoint.paragraph(), 0, -1));
                                return;
                            }
                            if (caretPoint.paragraph() > 0)
                                textArea.delete(new BDTextAreaContent.Point(caretPoint.paragraph(),
                                                -1),
                                        caretPoint);
                            return;
                        }
                        BDTextAreaContent.Point point = caretMove(textArea.getTextInitFactory().splitDataBlocks(caretPoint.paragraph(), textArea.content.getParagraph(caretPoint.paragraph())), caretPoint, MARK_DIRECTION.LEFT);
                        if (caretPoint.offset() != point.offset() || caretPoint.paragraph() != point.paragraph())
                            textArea.delete(new BDTextAreaContent.Point(caretPoint.paragraph(),
                                            caretPoint.offset() - 1),
                                    caretPoint);
                        else textArea.setCaretPosition(point);
                    }
                    break;
                case DELETE:
                    event.consume();
                    if (!textArea.isEditable()) return;
                    if (textArea.getSelectRange() != null && textArea.getSelectRange().start != null && textArea.getSelectRange().end != null)
                        textArea.delete(textArea.getSelectRange().start, textArea.getSelectRange().end);
                    else {
                        BDTextAreaContent.Point caretPoint = textArea.getCaretPosition();
                        int lineLength = textArea.content.getParagraph(caretPoint.paragraph()).getLength();
                        if (caretPoint.offset() == lineLength) {
                            // 文档末尾按 Delete 无操作
                            if (caretPoint.paragraph() >= textArea.content.linesNum() - 1) return;
                            List<?> dataBlocks = textArea.getTextInitFactory().splitDataBlocks(caretPoint.paragraph(), textArea.content.getParagraph(caretPoint.paragraph()));
                            if (!dataBlocks.isEmpty()
                                    && dataBlocks.getLast() instanceof DataBlock<?, ?> dataBlock
                                    && dataBlock.getMark() instanceof Mark mark
                                    && mark.getDirection().equals(MARK_DIRECTION.RIGHT)) {
                                if (caretPoint.virtualOffset() == 0) {
                                    textArea.setCaretPosition(new BDTextAreaContent.Point(caretPoint.paragraph(), caretPoint.offset(), 1));
                                    return;
                                }
                            }
                            // 行尾 Delete 删除换行符，合并下一行
                            textArea.delete(caretPoint, new BDTextAreaContent.Point(caretPoint.paragraph() + 1, 0));
                            return;
                        }
                        BDTextAreaContent.Point point = caretMove(
                                textArea.getTextInitFactory().splitDataBlocks(caretPoint.paragraph(),
                                        textArea.content.getParagraph(caretPoint.paragraph())),
                                caretPoint, MARK_DIRECTION.RIGHT);
                        if (caretPoint.offset() != point.offset() || caretPoint.paragraph() != point.paragraph())
                            textArea.delete(textArea.getCaretPosition(), new BDTextAreaContent.Point(textArea.getCaretPosition().paragraph(), textArea.getCaretPosition().offset() + 1));
                        else textArea.setCaretPosition(point);
                    }
                    break;
            }
        }
    }

    public interface HandleMouseEvent {
        /* 过滤鼠标点击事件，如果返回true，则该事件将被忽略 */
        default boolean filterMousePressed(BDTextArea textArea, MouseEvent event) {
            // 右键只负责弹出上下文菜单，不在这里移动光标/清空选区
            return event.getButton() != MouseButton.PRIMARY;
        }

        default void handleMousePressed(BDTextArea textArea, MouseEvent event, BDTextAreaContent.Point pressedPoint) {
            if (pressedPoint != null) {
                SelectRange tempRange = textArea.getSelectRange();
                BDTextAreaContent.Point tempPoint = textArea.getCaretPosition();
                if (!event.isShiftDown()) textArea.setCaretPosition(pressedPoint);
                else if (tempRange != null && tempRange.start != null && tempRange.end != null) {
                    textArea.setCaretPosition(pressedPoint);
                    if (tempPoint.equals(tempRange.start))
                        textArea.setSelectRange(new SelectRange(tempRange.end, pressedPoint));
                    else if (tempPoint.equals(tempRange.end))
                        textArea.setSelectRange(new SelectRange(tempRange.start, pressedPoint));
                } else {
                    textArea.setCaretPosition(pressedPoint);
                    textArea.setSelectRange(new SelectRange(tempPoint, pressedPoint));
                }
            }
        }

        default boolean filterMouseClicked(BDTextArea textArea, MouseEvent event) {
            return event.getButton() != MouseButton.PRIMARY;
        }

        default void handleMouseClicked(BDTextArea textArea, MouseEvent event, BDTextAreaContent.Point clickedPoint) {
            if (clickedPoint.paragraph() < textArea.getLineNum()) {
                if (event.getClickCount() == 3) {
                    if (clickedPoint.paragraph() != textArea.content.linesNum() - 1)
                        textArea.setSelectRange(new SelectRange(new BDTextAreaContent.Point(clickedPoint.paragraph(), 0), new BDTextAreaContent.Point(clickedPoint.paragraph() + 1, 0)));
                    else textArea.setSelectRange(new SelectRange(
                            new BDTextAreaContent.Point(clickedPoint.paragraph(), 0),
                            new BDTextAreaContent.Point(clickedPoint.paragraph(),
                                    textArea.content.getParagraph(clickedPoint.paragraph()).getLength())));
                }
            }
        }
    }

    record OldDataBlockEntry(Text text, Region region) {
    }

    @SuppressWarnings("unchecked")
    private static final class StyleableProperties {
        private static final CssMetaData<BDTextArea, Paint> SELECTED_RANGE_FILL;
        private static final CssMetaData<BDTextArea, Paint> UNFOCUSED_SELECTED_RANGE_FILL;
        private static final CssMetaData<BDTextArea, Insets> TEXT_FLOW_PADDING;
        private static final CssMetaData<BDTextArea, Number> NONE_LINE_HEIGHT;
        private static final List<CssMetaData<? extends Styleable, ?>> STYLEABLES;

        static {
            SELECTED_RANGE_FILL = new CssMetaData<>("-bd-selected-range-fill", PaintConverter.getInstance(), Color.web("#A6D2FF")) {
                @Override
                public boolean isSettable(BDTextArea textArea) {
                    return textArea.selectedRangeFill == null || !textArea.selectedRangeFill.isBound();
                }

                @Override
                public StyleableProperty<Paint> getStyleableProperty(BDTextArea textArea) {
                    return (StyleableProperty<Paint>) textArea.selectedRangeFillProperty();
                }
            };
            UNFOCUSED_SELECTED_RANGE_FILL = new CssMetaData<>("-bd-unfocused-selected-range-fill", PaintConverter.getInstance(), Color.web("#D0D0D0")) {
                @Override
                public boolean isSettable(BDTextArea textArea) {
                    return textArea.unfocusedSelectedRangeFill == null || !textArea.unfocusedSelectedRangeFill.isBound();
                }

                @Override
                public StyleableProperty<Paint> getStyleableProperty(BDTextArea textArea) {
                    return (StyleableProperty<Paint>) textArea.unfocusedSelectedRangeFillProperty();
                }
            };
            TEXT_FLOW_PADDING = new CssMetaData<>("-bd-text-flow-padding", InsetsConverter.getInstance(), new Insets(5, 0, 5, 0)) {
                @Override
                public boolean isSettable(BDTextArea textArea) {
                    return textArea.textFlowPadding == null || !textArea.textFlowPadding.isBound();
                }

                @Override
                public StyleableProperty<Insets> getStyleableProperty(BDTextArea textArea) {
                    return (StyleableProperty<Insets>) textArea.textFlowPaddingProperty();
                }
            };
            NONE_LINE_HEIGHT = new CssMetaData<>("-bd-text-flow-none-line-height", SizeConverter.getInstance(), 35.) {
                @Override
                public boolean isSettable(BDTextArea textArea) {
                    return textArea.noneLineHeight == null || !textArea.noneLineHeight.isBound();
                }

                @Override
                public StyleableProperty<Number> getStyleableProperty(BDTextArea textArea) {
                    return (StyleableProperty<Number>) textArea.noneLineHeightProperty();
                }
            };
            // 只复制一次 Control 的 CSS 元数据，再追加自定义项；
            // 旧实现把 Control 的元数据重复加入两次，会导致 CSS 查找重复。
            final List<CssMetaData<? extends Styleable, ?>> styleables =
                    new ArrayList<>(Control.getClassCssMetaData());
            styleables.add(SELECTED_RANGE_FILL);
            styleables.add(UNFOCUSED_SELECTED_RANGE_FILL);
            styleables.add(TEXT_FLOW_PADDING);
            styleables.add(NONE_LINE_HEIGHT);
            STYLEABLES = Collections.unmodifiableList(styleables);
        }
    }

    public record SelectRange(BDTextAreaContent.Point start, BDTextAreaContent.Point end) {
    }

    public record Range(int start, int end) {
    }

    ;
}
