# FXBD简介：一些有趣的JavaFX自定义组件集合

## 目前有的内容

### 1. BDMapping

- **功能**：为了方便管理property的绑定、监听、解绑、移除以及event的注册与删除而创建的工具类BDMapping。
- **特点**：
    - 可以调用`dispose`方法一键清除所有property与event
    - 也可指定清除某一类property或者event
    - 可以使代码更加简洁

#### 示例对比

**传统方式**：

```java
Text t = new Text();
Text t1 = new Text();
Text t2 = new Text();

// 绑定属性    监听属性变化    添加事件
t2.textProperty().bindBidirectional(t.textProperty());
t1.textProperty().bind(t2.textProperty());
ChangeListener<String> stringChangeListener = (obs, oldVal, newVal) -> System.out.println("监听到属性变化：" + newVal);
t2.textProperty().addListener(stringChangeListener);
EventHandler<MouseEvent> eventHandler = _ -> System.out.println("点击了t");
t.addEventHandler(MouseEvent.MOUSE_CLICKED, eventHandler);

// 解绑，移除等一切操作
t2.textProperty().unbindBidirectional(t.textProperty());
t1.textProperty().unbind();
t2.textProperty().removeListener(stringChangeListener);
t.removeEventHandler(MouseEvent.MOUSE_CLICKED, eventHandler);
```

**使用BDMapping**：

```java
Text t = new Text();
Text t1 = new Text();
Text t2 = new Text();
BDMapping mapping = new BDMapping();

// 绑定属性    监听属性变化    添加事件
mapping.bindBidirectional(t2.textProperty(), t.textProperty())
        .bindProperty(t1.textProperty(), t2.textProperty())
        .addListener(t2.textProperty(), (_, _, nv) -> System.out.println("监听到属性变化：" + nv))
        .addEventHandler(t, MouseEvent.MOUSE_CLICKED,  _ -> System.out.println("点击了t"));

// 解绑，移除等一切操作
mapping.dispose();
```

### 2. BDTextArea

- **功能**：通过 ListView 实现的富文本/代码编辑组件，基于虚拟滚动
- **特点**：
    - 可以根据自定义规则渲染文本，支持 ANTLR4 精确分析（Java/JSON）与通用多语言高亮
    - 内置 29 种文件类型、100+ 扩展名识别（XML/HTML/CSS/JS/TS/Python/SQL/Markdown/YAML/Properties/CSV/Shell/C/C++/C#/Go/Rust/Kotlin/PHP/Ruby/Lua/TOML/INI/Batch/Log/Diff 等）
    - 实现了检索、替换、拖拽、图片/节点嵌入
    - 支持撤销/重做、跨段选区、行号槽、当前行高亮、缩进参考线、括号匹配
    - 按段落版本增量刷新，避免每次按键重建所有可见行

#### 快速使用

```java
BDTextArea editor = new BDTextArea();
editor.open(Path.of("src/main/java/com/xx/Demo.java")); // 自动识别文件类型并设置高亮
editor.appendText("// 追加内容\n");
editor.setFileType(BDTextFileType.PYTHON);              // 手动切换语法
editor.setLineNumberVisible(true);
editor.setCurrentLineHighlight(true);
editor.setIndentGuidesVisible(true);
editor.setBracketMatching(true);
editor.save();                                          // 保存到 open() 记录的文件；另存为用 save(path)
```

#### 统一后的公开 API（节选）

| 分类 | 方法 |
|---|---|
| 文本 | `getText()` / `setText(String)` / `getText(start,end)` / `appendText` / `insertText` / `replaceText` / `delete` / `clear()` |
| 行 | `getLineCount()` / `getLineText(int)` / `getLineNum()` |
| 光标与选区 | `getCaretPosition()` / `setCaretPosition` / `moveCaretTo` / `selectAll()` / `select(...)` / `getSelectedText()` / `hasSelection()` |
| 撤销 | `undo()` / `redo()` / `canUndo()` / `canRedo()` |
| 剪贴板 | `copy()` / `cut()` / `paste()`（无选区时按行复制/剪切） |
| 文件 | `open(Path)` / `save()` / `save(Path)` / `reload()` / `getFileType()` / `setFileType(...)` / `isModified()` |
| 外观 | `lineNumberVisible` / `currentLineHighlight` / `indentGuidesVisible` / `bracketMatching` / `gutterWidth` / `indentGuideSpacing` / `gutterMarkersVisible` |
| 选区颜色 | `selectedRangeFill` / `unfocusedSelectedRangeFill`（`caretLineSelectionFill` 仅为兼容保留） |
| 书签/标记 | `toggleBookmark([int])` / `addBookmark` / `removeBookmark` / `getBookmarkLines()` / `nextBookmark()` / `previousBookmark()` / `addMarker(int, BDMarkerType)` / `getMarkers(int)` |
| 跳转 | `goToLine(int)` / `scrollTo(int)` |

#### 编辑器增强功能（IDEA 风格）

- **固定行号槽**：行号/书签位于独立的固定列，水平滚动时只平移文本内容层，行号不移动。
- **书签与行标记**：`BDMarkerType` 支持书签、断点、错误、警告、信息；点击行号槽左侧圆点切换书签，行号槽右键菜单可切换断点/清除标记，`F11` 跳转下一个书签。
- **选区显示**：空白行被选中时整行填充；光标所在行只给真正选中的内容着色，当前行由 `bd-current-line` 背景和 `bd-selection:caret-line` 底边强调线区分，不再用整行深色覆盖选区。失焦时使用 `unfocusedSelectedRangeFill`（默认灰色）并弱化强调线。
- **右键菜单**：撤销/重做、剪切/复制/粘贴、纯文本粘贴、删除、全选、查找/替换、转到行、删除当前行、插入日期时间、书签/断点/清除标记。查找/替换动作由 `BDTextAreaSearch` 自动注册；没有搜索宿主时对应菜单项自动禁用。

```java
BDTextArea editor = new BDTextArea();
BDTextAreaSearch search = new BDTextAreaSearch(editor);

editor.addBookmark(12);
editor.nextBookmark();
editor.goToLine(120);
```

#### 文本搜索增强

`BDTextAreaSearch` 包装编辑器后即可使用完整搜索：

- `Ctrl+F` 查找，`Ctrl+H` / `Ctrl+R` 替换，`Esc` 关闭。
- `F3` 下一个匹配，`Shift+F3` 上一个匹配；搜索框内 `Enter` 下一个、`Shift+Enter` 上一个。
- 支持区分大小写、正则表达式、全字匹配，以及“在所选内容中搜索”。
- 搜索/替换历史（`Alt+Down` 或历史按钮），最多 20 条。
- 结果状态显示“搜索中…”、非法正则错误和当前序号/总数；后台搜索可取消，旧结果不会覆盖新结果。
- 替换按钮按当前匹配块精确替换；全部替换会校验非法正则/非法分组引用，并遵循全字匹配范围。字面量“全部替换”逐块执行以保留未命中区域的节点/样式；正则替换因捕获组展开采用文本级回写。

```java
BDTextAreaSearch searchPane = new BDTextAreaSearch(editor);
searchPane.getSearchBox().setWholeWord(true);
searchPane.getSearchBox().triggerSearchImmediate(editor.getText());
```

#### 样式

编辑器外观由 CSS 样式类控制，已随 7 套主题提供默认值：

- `.bd-gutter` / `.bd-line-number`：固定行号槽
- `.bd-gutter-markers` / `.bd-gutter-marker` / `.bd-marker-*`：书签、断点、错误等行标记
- `.bd-current-line`：IDEA 风格当前行背景
- `.bd-selection:caret-line`
- `.bd-selection:unfocused` / `.bd-selection:unfocused:caret-line`：失焦选区与弱化强调线
- `.bd-caret`：光标
- `.bd-indent-guide`：缩进参考线
- `.bd-bracket-highlight`：括号匹配
- `.bd-horizontal-scroll-bar`：自定义水平滚动条
- `.BDTextarea-java-text` / `.BDTextarea-json-text` / `.BDTextarea-common-text` + token 类（`keyword`、`string`、`line-comment` 等）

#### 性能说明

- `Paragraph` 同时维护 segment 列表和文本缓存，`getLength()` / `getText()` / 全局偏移定位不再反复 `toString()` 或全量扫描。
- 段落带版本号，cell 只在段落内容或语法样式变化时重建节点；光标/选区刷新走轻量路径。
- 全量 ANTLR 分析在后台线程执行，带文本版本校验和 250ms 防抖；超过 25 万字符的 Java 文件自动退化为词法高亮。
- 搜索使用单线程执行器、120ms 输入防抖和搜索代次校验，旧任务结果不会覆盖新结果；简单搜索每个条目只编译一次正则。
- `BDTokenEntryList` 对顺序 token 追加走 O(1) 快路径，避免每次 token 都全量排序。

### 3. BDTabPane

- **功能**：参考IntelliJ IDEA的TabPane实现的布局

### 4. BDStage

- **功能**：参考IntelliJ IDEA的界面布局实现的窗口类

体验请参考demo目录下相应的demo文件。

#### 全项目优化说明

- 列表/树/表格虚拟单元统一由 `updateItem` 驱动，移除了 `itemProperty` 与 `updateItem` 的重复初始化；复用单元时会清理旧节点，减少重复渲染和潜在内存滞留。
- 表格选区刷新不再逐单元强制 `applyCss/layout`，降低大表格框选时的 UI 线程开销。
- `BDMapping.dispose()` 对每个子映射、监听器、回调独立容错，单个释放异常不会再中断其余清理。
- 后台分析/进度任务的 `shutdown` 不再在 UI 线程 `awaitTermination`，避免关闭窗口时卡顿。
- 修复按钮加载态伪类未复位、加载图标切换后旋转动画未重新绑定、加载态背景 CSS 元数据错配等问题。
- 修复 `BDTreeCellInitFactory.openAt()` 的无限循环、集合可见范围在未挂载 Scene 时的 NPE、树/表格搜索源中的空工厂与类型转换问题。
- 公开 API 兼容性：新增 `getLoadFill()`、`isLoadAnimatable()`、`setSelectedPressGraphic()`、`isUncheck()`、`setShortcutKey()` 等规范命名；旧方法保留并标记 `@Deprecated`。
- `BDStageBuilder.build()` 支持重复调用；`BDTab` 未挂载时 `close()`、叶子节点 `removeItem()` 不再抛异常。

## 注意

使用时请添加虚拟机参数：

```
-XX:+UseZGC
-Djavafx.enablePreview=true
--enable-native-access=javafx.graphics
-Djavafx.suppressPreviewWarning=true
```