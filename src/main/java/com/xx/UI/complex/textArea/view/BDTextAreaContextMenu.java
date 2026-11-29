package com.xx.UI.complex.textArea.view;

import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.Clipboard;
import javafx.scene.input.KeyCombination;

import java.util.Optional;

/**
 * 富文本编辑器的右键菜单。
 *
 * <p>包含文本编辑器常规能力（撤销/重做、剪切/复制/粘贴、删除、全选、查找/替换、转到行）
 * 以及富文本扩展能力（纯文本粘贴、日期时间、书签、断点、清除行标记、删除当前行）。</p>
 *
 * <p>菜单只在显示时更新可用状态，避免每次光标/选区变化都创建节点。</p>
 */
public class BDTextAreaContextMenu {

    private BDTextArea textArea;
    private final ContextMenu menu = new ContextMenu();
    /** 右键点击的行；用于书签/断点/删除行，避免选区跨行时误用光标行。 */
    private int contextLine = -1;

    private final MenuItem undo = item("撤销", "Ctrl+Z", () -> textArea.undo());
    private final MenuItem redo = item("重做", "Ctrl+Y", () -> textArea.redo());
    private final MenuItem cut = item("剪切", "Ctrl+X", () -> textArea.cut());
    private final MenuItem copy = item("复制", "Ctrl+C", () -> textArea.copy());
    private final MenuItem paste = item("粘贴", "Ctrl+V", () -> textArea.paste());
    private final MenuItem pastePlain = item("粘贴为纯文本", null, () -> textArea.pastePlainText());
    private final MenuItem delete = item("删除", "Delete", () -> textArea.deleteSelect());
    private final MenuItem selectAll = item("全选", "Ctrl+A", () -> textArea.selectAll());
    private final MenuItem find = item("查找", "Ctrl+F", () -> textArea.requestSearch(false, false));
    private final MenuItem replace = item("替换", "Ctrl+H", () -> textArea.requestSearch(true, false));
    private final MenuItem searchSelected = item("在所选内容中搜索", "Ctrl+Alt+E",
            () -> textArea.requestSearch(false, true));
    private final MenuItem goToLine = item("转到行…", "Ctrl+G", this::showGoToLineDialog);
    private final MenuItem deleteLine = item("删除当前行", "Ctrl+D", () -> textArea.deleteLine(line()));
    private final MenuItem insertDate = item("插入日期时间", "Ctrl+Alt+T", () -> textArea.insertDateTime());
    private final MenuItem bookmark = item("添加书签", "F11", () -> textArea.toggleBookmark(line()));
    private final MenuItem breakpoint = item("添加断点", null, this::toggleBreakpoint);
    private final MenuItem clearMarkers = item("清除本行标记", null, () -> textArea.clearMarkers(line()));

    public BDTextAreaContextMenu(BDTextArea textArea) {
        this.textArea = textArea;
        menu.getStyleClass().add("bd-text-context-menu");
        menu.getItems().addAll(
                undo, redo,
                new SeparatorMenuItem(),
                cut, copy, paste, pastePlain, delete,
                new SeparatorMenuItem(),
                selectAll,
                find, replace, searchSelected,
                new SeparatorMenuItem(),
                goToLine, deleteLine, insertDate,
                new SeparatorMenuItem(),
                bookmark, breakpoint, clearMarkers
        );
        menu.setOnShowing(_ -> updateState());
    }

    public void show(Node owner, double screenX, double screenY) {
        updateState();
        menu.show(owner, screenX, screenY);
    }

    /** 设置右键点击行；没有明确位置时使用光标行。 */
    void setContextLine(int line) {
        this.contextLine = line;
    }

    private int line() {
        int line = contextLine;
        return line >= 0 && line < textArea.getLineCount()
                ? line : textArea.getCaretPosition().paragraph();
    }

    public void dispose() {
        menu.hide();
        menu.getItems().clear();
    }

    private void updateState() {
        int line = line();
        boolean editable = textArea.isEditable();
        boolean hasSelection = textArea.hasSelection();

        undo.setDisable(!editable || !textArea.canUndo());
        redo.setDisable(!editable || !textArea.canRedo());
        cut.setDisable(!editable);
        copy.setDisable(false);
        paste.setDisable(!editable || !clipboardHasContent());
        pastePlain.setDisable(!editable || !Clipboard.getSystemClipboard().hasString());
        delete.setDisable(!editable || !hasSelection);
        selectAll.setDisable(textArea.getLineCount() <= 0);
        find.setDisable(!textArea.hasSearchRequested());
        replace.setDisable(!textArea.hasReplaceRequested());
        searchSelected.setDisable(!hasSelection || !textArea.hasSearchSelectedRequested());
        deleteLine.setDisable(!editable);
        insertDate.setDisable(!editable);

        boolean bookmarked = textArea.isBookmarked(line);
        bookmark.setText(bookmarked ? "移除书签" : "添加书签");
        boolean hasBreakpoint = textArea.hasMarker(line, BDMarkerType.BREAKPOINT);
        breakpoint.setText(hasBreakpoint ? "移除断点" : "添加断点");
        clearMarkers.setDisable(textArea.getMarkers(line).isEmpty());
    }

    private boolean clipboardHasContent() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        return clipboard.hasString() || clipboard.hasImage()
                || (clipboard.hasFiles() && !clipboard.getFiles().isEmpty());
    }

    private void toggleBreakpoint() {
        int line = line();
        if (textArea.hasMarker(line, BDMarkerType.BREAKPOINT)) {
            textArea.removeMarker(line, BDMarkerType.BREAKPOINT);
        } else {
            textArea.addMarker(line, BDMarkerType.BREAKPOINT);
        }
    }

    private void showGoToLineDialog() {
        int currentLine = textArea.getCaretPosition().paragraph() + 1;
        TextInputDialog dialog = new TextInputDialog(Integer.toString(currentLine));
        dialog.setTitle("转到行");
        dialog.setHeaderText("输入要跳转的行号（1 - " + textArea.getLineCount() + "）");
        dialog.setContentText("行号：");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(value -> {
            try {
                int line = Integer.parseInt(value.trim());
                if (line >= 1 && line <= textArea.getLineCount()) {
                    textArea.goToLine(line - 1);
                }
            } catch (NumberFormatException ignored) {
                // 非数字输入：保持原位置
            }
        });
    }

    private static MenuItem item(String text, String accelerator, Runnable action) {
        MenuItem item = new MenuItem(text);
        if (accelerator != null && !accelerator.isBlank()) {
            try {
                item.setAccelerator(KeyCombination.keyCombination(accelerator));
            } catch (RuntimeException ignored) {
                // 某些平台可能不支持该组合键，不影响菜单文本
            }
        }
        item.setOnAction(_ -> action.run());
        return item;
    }
}
