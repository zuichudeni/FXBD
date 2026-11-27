package com.xx.UI.complex.search;

import com.xx.UI.ui.BDControl;
import com.xx.UI.ui.BDSkin;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class BDSearchBox extends BDControl {
    private static final String CSS_CLASS_NAME = "bd-search-box";
    // 存储当前搜索结果的索引
    protected final SimpleIntegerProperty searchBlockIndex = new SimpleIntegerProperty(-1);
    // 触发刷新的变量
    final SimpleBooleanProperty refresh = new SimpleBooleanProperty(false);
    final BDSearchPane searchPane;
    private final SimpleBooleanProperty searchCase = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty searchRegex = new SimpleBooleanProperty(false);
    /** 是否只匹配完整单词。 */
    private final SimpleBooleanProperty wholeWord = new SimpleBooleanProperty(false);
    /** 后台搜索是否正在进行。 */
    private final SimpleBooleanProperty searching = new SimpleBooleanProperty(false);
    /** 搜索错误信息（例如非法正则）；空字符串表示无错误。 */
    private final SimpleStringProperty searchError = new SimpleStringProperty("");
    /** 最近搜索/替换记录，供搜索框历史菜单使用。 */
    private final ObservableList<String> searchHistory = FXCollections.observableArrayList();
    private final ObservableList<String> replaceHistory = FXCollections.observableArrayList();
    private final SimpleBooleanProperty retract = new SimpleBooleanProperty(true);
    // 存储搜索片段，key为行号，value为该行搜索结果,目的是为了cell渲染
    private final Map<Integer, List<SearchResult>> searchResults = new HashMap<>();
    // 存储搜索结果数
    private final SimpleIntegerProperty searchBlockCount = new SimpleIntegerProperty(0);
    // 存储搜索结果，一个搜索结果包含至少一个搜索片段（是否换行）
    private final List<SearchBlock> searchBlocks = new ArrayList<>();
    private final SimpleStringProperty searchText = new SimpleStringProperty();
    private final SimpleBooleanProperty searchSelected = new SimpleBooleanProperty(false);
    private final ScheduledExecutorService scheduler;
    /** 单线程搜索执行器，避免每次按键都创建新线程。 */
    private final ExecutorService searchExecutor;
    // 用于管理搜索任务
    private final AtomicReference<Task<Void>> currentSearchTask = new AtomicReference<>();
    /** 搜索代次：旧任务/旧 UI 更新不能覆盖新搜索。 */
    private final java.util.concurrent.atomic.AtomicInteger searchGeneration =
            new java.util.concurrent.atomic.AtomicInteger();
    // 任务状态锁
    private final Object taskLock = new Object();
    private ScheduledFuture<?> scheduledSearch;
    // 添加一个标记，表示是否已关闭
    private volatile boolean disposed = false;

    public BDSearchBox(BDSearchPane searchPane) {
        getStyleClass().add(CSS_CLASS_NAME);
        this.searchPane = searchPane;
        mapping.addDisposeEvent(this::dispose);
        searchPane.getMapping().addChildren(getMapping());

        // 创建单线程调度器，设置线程为守护线程
        this.scheduler = new ScheduledThreadPoolExecutor(1, r -> {
            Thread thread = new Thread(r, "BDSearchBox-Scheduler");
            thread.setDaemon(true);
            return thread;
        });
        this.searchExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "BDSearchBox-Worker");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void refresh() {
        this.refresh.set(!this.refresh.get());
    }

    public boolean isSearchCase() {
        return searchCase.get();
    }

    public void setSearchCase(boolean searchCase) {
        this.searchCase.set(searchCase);
    }

    public SimpleBooleanProperty searchCaseProperty() {
        return searchCase;
    }

    public boolean isSearchRegex() {
        return searchRegex.get();
    }

    public void setSearchRegex(boolean searchRegex) {
        this.searchRegex.set(searchRegex);
    }

    public SimpleBooleanProperty searchRegexProperty() {
        return searchRegex;
    }

    public boolean isWholeWord() {
        return wholeWord.get();
    }

    public void setWholeWord(boolean wholeWord) {
        this.wholeWord.set(wholeWord);
    }

    public SimpleBooleanProperty wholeWordProperty() {
        return wholeWord;
    }

    public boolean isSearching() {
        return searching.get();
    }

    public SimpleBooleanProperty searchingProperty() {
        return searching;
    }

    public String getSearchError() {
        return searchError.get();
    }

    public SimpleStringProperty searchErrorProperty() {
        return searchError;
    }

    public ObservableList<String> getSearchHistory() {
        return searchHistory;
    }

    public ObservableList<String> getReplaceHistory() {
        return replaceHistory;
    }

    /** 记录一次搜索历史（去重、最多 20 条）。 */
    public void addSearchHistory(String text) {
        addHistory(searchHistory, text);
    }

    /** 记录一次替换历史（去重、最多 20 条）。 */
    public void addReplaceHistory(String text) {
        addHistory(replaceHistory, text);
    }

    public void clearSearchHistory() {
        searchHistory.clear();
    }

    public void clearReplaceHistory() {
        replaceHistory.clear();
    }

    private static void addHistory(ObservableList<String> history, String text) {
        if (text == null || text.isEmpty()) return;
        history.remove(text);
        history.addFirst(text);
        while (history.size() > 20) history.removeLast();
    }

    public boolean isRetract() {
        return retract.get();
    }

    public void setRetract(boolean retract) {
        this.retract.set(retract);
    }

    public SimpleBooleanProperty retractProperty() {
        return retract;
    }

    public String getRegularExpression() {
        String searchText = this.searchText.get();
        if (searchText == null || searchText.isEmpty()) {
            return "";
        }
        if (searchRegex.get()) {
            // 直接使用用户输入的正则表达式
            return searchCase.get() ? searchText : "(?i)" + searchText;
        } else {
            // 字面量搜索：Pattern.quote 比逐字符 replaceAll 更快，也不会误伤反斜杠
            String s = Pattern.quote(searchText);
            return searchCase.get() ? s : "(?i)" + s;
        }
    }

    public String getSearchText() {
        return searchText.get();
    }

    public void setSearchText(String searchText) {
        this.searchText.set(searchText);
    }

    public boolean isSearchSelected() {
        return searchSelected.get();
    }

    public void setSearchSelected(boolean searchSelected) {
        this.searchSelected.set(searchSelected);
    }

    public SimpleBooleanProperty searchSelectedProperty() {
        return searchSelected;
    }

    public SimpleStringProperty searchTextProperty() {
        return searchText;
    }

    public Map<Integer, List<SearchResult>> getSearchResults() {
        return new HashMap<>(searchResults); // 返回副本以保证线程安全
    }

    public List<SearchBlock> getSearchBlocks() {
        return new ArrayList<>(searchBlocks); // 返回副本以保证线程安全
    }

    public int getSearchBlockCount() {
        return searchBlockCount.get();
    }

    public ReadOnlyIntegerProperty searchBlockCountProperty() {
        return searchBlockCount;
    }

    public int getSearchBlockIndex() {
        return searchBlockIndex.get();
    }

    public ReadOnlyIntegerProperty searchBlockIndexProperty() {
        return searchBlockIndex;
    }

    public void previousSearchBlock() {
        int index = searchBlockIndex.get();
        if (index > 0) {
            searchBlockIndex.set(index - 1);
        } else if (!searchBlocks.isEmpty()) {
            searchBlockIndex.set(searchBlocks.size() - 1);
        }
    }

    public void nextSearchBlock() {
        int index = searchBlockIndex.get();
        if (index < searchBlocks.size() - 1) {
            searchBlockIndex.set(index + 1);
        } else if (!searchBlocks.isEmpty()) {
            searchBlockIndex.set(0);
        }
    }

    @Override
    protected BDSkin<? extends BDControl> createDefaultSkin() {
        return new BDSearchBoxSkin(this);
    }

    public void triggerSearch(String text, long delayMillis) {
        // 检查是否已关闭
        if (disposed) {
            return;
        }

        synchronized (taskLock) {
            // 立即作废旧任务，不必等延迟结束
            searchGeneration.incrementAndGet();
            // 取消之前计划的搜索
            cancelScheduledSearch();

            // 取消当前正在执行的任务
            cancelCurrentSearchTask();

            // 安排新的搜索任务
            final int generation = searchGeneration.get();
            scheduledSearch = scheduler.schedule(() -> {
                if (!disposed && generation == searchGeneration.get()) {
                    Platform.runLater(() -> {
                        if (!disposed && generation == searchGeneration.get()) search(text);
                    });
                }
            }, delayMillis, TimeUnit.MILLISECONDS);
        }
    }

    // 取消已计划的搜索
    private void cancelScheduledSearch() {
        if (scheduledSearch != null && !scheduledSearch.isDone()) {
            scheduledSearch.cancel(false);
        }
    }

    // 取消当前搜索任务
    private void cancelCurrentSearchTask() {
        Task<Void> task = currentSearchTask.get();
        if (task != null && !task.isDone()) {
            // 只取消，不在 FX 线程等待；任务内部会在自己的循环里检查 isCancelled()
            task.cancel(true);
        }
    }

    // 为了方便使用，添加一个立即搜索的方法
    public void triggerSearchImmediate(String text) {
        triggerSearch(text, 0);
    }

    private void search(String text) {

        // 检查是否已关闭
        if (disposed) {
            return;
        }
        String searchPattern = getRegularExpression();
        if (searchPattern.isEmpty() || text == null || text.isEmpty()) {
            searchGeneration.incrementAndGet();
            clearSearchResultsOnUI();
            resetSearchState();
            searching.set(false);
            searchError.set("");
            refresh();
            return;
        }

        // 新一轮搜索：清空旧高亮，旧任务的结果会被 generation 丢弃
        searchGeneration.incrementAndGet();
        clearSearchResultsOnUI();
        resetSearchState();
        searching.set(true);
        searchError.set("");
        refresh();

        // 当搜索类型为搜索选中内容时，需要获取选中内容的起始行和偏移量
        final int startParagraph = isSearchSelected() ?
                searchPane.bdSearchResource.getSelectedStartParagraph() : 0;
        final int startOffset = isSearchSelected() ?
                searchPane.bdSearchResource.getSelectedOffset() : 0;
        // 创建并执行后台任务
        createAndExecuteSearchTask(text, searchPattern, startParagraph, startOffset);
    }

    private void clearSearchResultsOnUI() {
        searchResults.clear();
        searchBlocks.clear();
    }

    private void resetSearchState() {
        searchBlockIndex.set(-1);
        searchBlockCount.set(0);
    }

    private void createAndExecuteSearchTask(String text, String searchPattern,
                                            int startParagraph, int startOffset) {
        final int generation = searchGeneration.get();
        final boolean whole = isWholeWord();
        final boolean caseSensitive = isSearchCase();
        Task<Void> searchTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    // 预计算行信息，避免在循环中重复计算
                    List<Integer> lineStarts = new ArrayList<>();
                    List<Integer> lineLengths = new ArrayList<>();
                    calculateLineInfo(text, lineStarts, lineLengths);

                    int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
                    Pattern pattern = Pattern.compile(searchPattern, flags);
                    Matcher matcher = pattern.matcher(text);

                    // 在后台线程中收集结果
                    Map<Integer, List<SearchResult>> resultsByLine = new HashMap<>();
                    List<SearchBlock> newSearchBlocks = new ArrayList<>();

                    while (!disposed && !isCancelled() && generation == searchGeneration.get()
                            && matcher.find()) {
                        // 跳过空匹配，避免产生无意义的高亮块
                        if (matcher.start() == matcher.end()) {
                            continue;
                        }
                        if (whole && !isWholeWord(text, matcher.start(), matcher.end())) {
                            continue;
                        }
                        int globalStart = matcher.start();
                        int globalEnd = matcher.end();

                        // 使用二分查找确定起始行和结束行
                        int startLine = findLineIndex(lineStarts, globalStart);
                        int endLine = findLineIndex(lineStarts, globalEnd - 1);

                        if (startLine == -1 || endLine == -1) {
                            continue; // 行定位失败，跳过这个匹配
                        }

                        processMatch(globalStart, globalEnd, startLine, endLine,
                                lineStarts, lineLengths, startParagraph,
                                startOffset, newSearchBlocks, resultsByLine);
                    }

                    // 检查任务状态后再更新UI
                    if (!isCancelled() && !disposed && generation == searchGeneration.get()) {
                        updateSearchResultsOnUI(newSearchBlocks, resultsByLine, generation);
                    }

                } catch (PatternSyntaxException ex) {
                    Platform.runLater(() -> {
                        if (disposed || generation != searchGeneration.get()) return;
                        clearSearchResultsOnUI();
                        resetSearchState();
                        searching.set(false);
                        searchError.set("正则表达式语法错误");
                        refresh();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        if (disposed || generation != searchGeneration.get()) return;
                        clearSearchResultsOnUI();
                        resetSearchState();
                        searching.set(false);
                        searchError.set("搜索失败");
                        refresh();
                    });
                }
                return null;
            }

            private void calculateLineInfo(String text, List<Integer> lineStarts,
                                           List<Integer> lineLengths) {
                lineStarts.add(0);
                int lineStart = 0;
                for (int i = 0; i < text.length(); i++) {
                    if (text.charAt(i) == '\n') {
                        lineLengths.add(i - lineStart);
                        lineStart = i + 1;
                        lineStarts.add(lineStart);
                    }
                }
                // 处理最后一行
                lineLengths.add(text.length() - lineStart);
            }

            private void processMatch(int globalStart, int globalEnd, int startLine,
                                      int endLine, List<Integer> lineStarts,
                                      List<Integer> lineLengths, int startParagraph,
                                      int startOffset, List<SearchBlock> newSearchBlocks,
                                      Map<Integer, List<SearchResult>> resultsByLine) {
                int resultIndex = newSearchBlocks.size();
                SearchBlock searchBlock = new SearchBlock(startLine + startParagraph);
                newSearchBlocks.add(searchBlock);

                // 处理匹配（单行或跨行）
                if (startLine == endLine) {
                    // 单行匹配
                    processSingleLineMatch(globalStart, globalEnd, startLine, lineStarts,
                            lineLengths, startParagraph, startOffset,
                            resultIndex, searchBlock, resultsByLine);
                } else {
                    // 跨行匹配
                    processMultiLineMatch(globalStart, globalEnd, startLine, endLine,
                            lineStarts, lineLengths, startParagraph,
                            startOffset, resultIndex, searchBlock, resultsByLine);
                }
            }

            private void processSingleLineMatch(int globalStart, int globalEnd,
                                                int line, List<Integer> lineStarts,
                                                List<Integer> lineLengths,
                                                int startParagraph, int startOffset,
                                                int resultIndex, SearchBlock searchBlock,
                                                Map<Integer, List<SearchResult>> resultsByLine) {
                int lineStartPos = lineStarts.get(line);
                int selectedBase = line == 0 ? startOffset : 0;
                int lineStartOffset = globalStart - lineStartPos + selectedBase;
                // 匹配可能包含行尾换行符，BDTextAreaContent 的 offset 不允许超过行长度
                int lineEndOffset = Math.min(globalEnd - lineStartPos + selectedBase,
                        lineLengths.get(line) + selectedBase);
                boolean fullLine = (globalStart - lineStartPos == 0 &&
                        globalEnd - lineStartPos == lineLengths.get(line));

                int displayLine = line + startParagraph;
                SearchResult result = new SearchResult(displayLine, lineStartOffset,
                        lineEndOffset, resultIndex, fullLine);
                resultsByLine.computeIfAbsent(displayLine, _ -> new ArrayList<>()).add(result);
                searchBlock.addResult(result);
            }

            private void processMultiLineMatch(int globalStart, int globalEnd,
                                               int startLine, int endLine,
                                               List<Integer> lineStarts,
                                               List<Integer> lineLengths,
                                               int startParagraph, int startOffset,
                                               int resultIndex, SearchBlock searchBlock,
                                               Map<Integer, List<SearchResult>> resultsByLine) {
                // 第一部分：开始行
                int firstLineStartPos = lineStarts.get(startLine);
                int firstLineStart = globalStart - firstLineStartPos;
                int firstLineEnd = lineLengths.get(startLine);

                int displayStartLine = startLine + startParagraph;
                SearchResult firstResult = new SearchResult(displayStartLine,
                        firstLineStart + (startLine == 0 ? startOffset : 0),
                        firstLineEnd + (startLine == 0 ? startOffset : 0),
                        resultIndex, true);
                resultsByLine.computeIfAbsent(displayStartLine, _ -> new ArrayList<>()).add(firstResult);
                searchBlock.addResult(firstResult);

                // 中间行
                for (int line = startLine + 1; line < endLine; line++) {
                    int displayLine = line + startParagraph;
                    SearchResult midResult = new SearchResult(displayLine, 0,
                            lineLengths.get(line), resultIndex, true);
                    resultsByLine.computeIfAbsent(displayLine, _ -> new ArrayList<>()).add(midResult);
                    searchBlock.addResult(midResult);
                }

                // 最后一行
                int lastLineStartPos = lineStarts.get(endLine);
                int lastLineEnd = globalEnd - lastLineStartPos;

                int displayEndLine = endLine + startParagraph;
                SearchResult lastResult = new SearchResult(displayEndLine, 0,
                        lastLineEnd, resultIndex, false);
                resultsByLine.computeIfAbsent(displayEndLine, _ -> new ArrayList<>()).add(lastResult);
                searchBlock.addResult(lastResult);
            }

            private void updateSearchResultsOnUI(List<SearchBlock> newSearchBlocks,
                                                 Map<Integer, List<SearchResult>> resultsByLine,
                                                 int generation) {
                Platform.runLater(() -> {
                    if (disposed || isCancelled() || generation != searchGeneration.get()) return;
                    searchBlocks.clear();
                    searchBlocks.addAll(newSearchBlocks);

                    searchResults.clear();
                    searchResults.putAll(resultsByLine);

                    searchBlockCount.set(newSearchBlocks.size());
                    searchBlockIndex.set(newSearchBlocks.isEmpty() ? -1 : 0);
                    searching.set(false);
                    searchError.set("");
                    addSearchHistory(getSearchText());
                    refresh();
                });
            }
        };
        // 设置并启动任务
        currentSearchTask.set(searchTask);
        try {
            searchExecutor.submit(searchTask);
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            // 已 dispose 时拒绝执行，直接忽略
        }
    }

    /** 判断匹配两侧是否为非单词字符；用于全字匹配。 */
    private static boolean isWholeWord(String text, int start, int end) {
        boolean left = start <= 0 || !isWordChar(text.charAt(start - 1));
        boolean right = end >= text.length() || !isWordChar(text.charAt(end));
        return left && right;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    // 使用二分查找优化行定位
    private int findLineIndex(List<Integer> lineStarts, int position) {        int low = 0;
        int high = lineStarts.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int midVal = lineStarts.get(mid);

            if (midVal <= position) {
                if (mid == lineStarts.size() - 1 || lineStarts.get(mid + 1) > position) {
                    return mid;
                }
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public void dispose() {
        // 防止重复调用
        if (disposed) {
            return;
        }
        disposed = true;
        searchGeneration.incrementAndGet();

        synchronized (taskLock) {
            // 1. 取消计划的搜索任务
            cancelScheduledSearch();

            // 2. 取消当前正在执行的搜索任务
            cancelCurrentSearchTask();

            // 3. 关闭线程池（不阻塞 FX 线程等待）
            shutdownScheduler();
        }

        // 4. 清空数据结构，释放内存
        Platform.runLater(() -> {
            clearSearchResultsOnUI();
            resetSearchState();
            searching.set(false);
        });
    }

    private void shutdownScheduler() {
        if (!scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        if (!searchExecutor.isShutdown()) {
            searchExecutor.shutdownNow();
        }
    }

    /**
     * 清空搜索结果并通知宿主刷新，同时取消正在进行的后台搜索。
     * 可在 FX 线程或后台线程调用。
     */
    public void clearSearch() {
        if (disposed) return;
        searchGeneration.incrementAndGet();
        synchronized (taskLock) {
            cancelScheduledSearch();
            cancelCurrentSearchTask();
        }
        Runnable clear = () -> {
            clearSearchResultsOnUI();
            resetSearchState();
            searching.set(false);
            searchError.set("");
            refresh();
        };
        if (Platform.isFxApplicationThread()) clear.run();
        else Platform.runLater(clear);
    }

    // 存储搜索片段。原因：搜索结果可能跨越多行，因此需要存储多个搜索片段。
    public record SearchResult(int line, int startOffset, int endOffset, int resultIndex, boolean fullLine) {
    }

    // 存储搜索片段。这才是真正的搜索结果。
    public static class SearchBlock {
        private final List<SearchResult> results = new ArrayList<>();
        private final int startLine;

        public SearchBlock(int startLine) {
            this.startLine = startLine;
        }

        public int getStartLine() {
            return startLine;
        }

        public void addResult(SearchResult result) {
            results.add(result);
        }

        public List<SearchResult> getResults() {
            return Collections.unmodifiableList(results);
        }

        public boolean contains(SearchResult result) {
            return results.contains(result);
        }

        @Override
        public String toString() {
            return "SearchBlock{" +
                    "results=" + results +
                    '}';
        }
    }
}