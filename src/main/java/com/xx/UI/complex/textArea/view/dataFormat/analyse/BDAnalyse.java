package com.xx.UI.complex.textArea.view.dataFormat.analyse;

import com.xx.UI.complex.textArea.content.BDTextAreaContent;
import com.xx.UI.complex.textArea.content.segment.Paragraph;
import javafx.application.Platform;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BDAnalyse<T extends Enum<?> & Analyse.BDTextEnum<T>> implements Analyse<T> {
    private static final Logger LOGGER = Logger.getLogger(BDAnalyse.class.getName());
    final Map<Integer, List<DataBlock<T, ?>>> dataBlockCacheMap = new ConcurrentHashMap<>();
    final Map<Integer, BDTokenEntryList<T>> tokenEntryCacheMap = new ConcurrentHashMap<>();
    private final AtomicBoolean processing = new AtomicBoolean(false);
    private volatile boolean shutdown;
    /**
     * 文本版本号。增量编辑会递增；后台全量分析完成时版本不一致则丢弃结果，
     * 防止旧文本的 token 覆盖新缓存。
     */
    private final java.util.concurrent.atomic.AtomicLong revision =
            new java.util.concurrent.atomic.AtomicLong();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "BDAnalyse-Worker");
        thread.setDaemon(true); // 设置为守护线程
        return thread;
    });
    private final Object taskLock = new Object();
    private final AtomicReference<TaskContext<T>> currentTaskContext = new AtomicReference<>();
    boolean rendering = true;

    @Override
    public final List<DataBlock<T, ?>> transform(
            int paragraphIndex,
            final Paragraph paragraph,
            BDTokenEntryList<T> tokenEntryList) {
        Objects.requireNonNull(paragraph);
        List<DataBlock<T, ?>> list = new ArrayList<>();
        if (tokenEntryList == null || tokenEntryList.getTokenEntries().isEmpty()) {
            paragraph.getSegments()
                    .stream()
                    .map(segment -> new DataBlock<>(getUndefinedType(), segment, null))
                    .forEach(list::add);
        } else {
            tokenEntryList.checkTokenEntries(paragraph)
                    .forEach(list::addAll);
        }
        return list;
    }

    @Override
    public final Map<Integer, BDTokenEntryList<T>> transformTokenEntry(String text) {
        Map<Integer, BDTokenEntryList<T>> map = new ConcurrentHashMap<>();
        List<BDToken<T>> tokens = getBDToken(text);

        for (BDToken<T> token : tokens) {
            final int paraIndex = token.getParagraphIndex();
            BDTokenEntryList<T> entryList = map.computeIfAbsent(paraIndex,
                    _ -> new BDTokenEntryList<>(getUndefinedType()));

            List<BDToken.Range<T>> ranges = token.getRanges();
            if (!ranges.isEmpty()) {
                for (BDToken.Range<T> range : ranges) {
                    entryList.addTokenEntry(new BDTokenEntry<>(
                            range.start(),
                            range.end(),
                            range.type(),
                            range.info()
                    ));
                }
            }
        }
        return map;
    }

    public boolean isTaskRunning() {
        TaskContext<T> context = currentTaskContext.get();
        return context != null && !context.future.isDone();
    }

    public boolean wasLastTaskCancelled() {
        TaskContext<T> context = currentTaskContext.get();
        return context != null && context.cancellationFlag.get();
    }

    public void setTextAsync(String text, Runnable onComplete) {
        if (!rendering || shutdown) return;
        synchronized (taskLock) {
            if (shutdown) return;
            // 取消当前正在运行的任务
            cancelCurrentTask();

            // 创建新的任务上下文
            AtomicBoolean cancellationFlag = new AtomicBoolean(false);
            TaskContext<T> newContext = new TaskContext<>(
                    null, // 将在提交任务后设置
                    cancellationFlag,
                    onComplete != null ? onComplete : () -> {
                    }
            );

            // 提交新任务，并记录本次分析对应的文本版本
            long taskRevision = revision.incrementAndGet();
            TaskContext<T> finalNewContext = newContext;
            Future<?> future;
            try {
                future = executor.submit(() ->
                        processTextAsync(text, cancellationFlag, finalNewContext.completionCallback, taskRevision));
            } catch (java.util.concurrent.RejectedExecutionException e) {
                // 工厂已 dispose / 线程池已关闭：忽略迟到的分析请求
                return;
            }

            // 更新任务上下文
            newContext = new TaskContext<>(future, cancellationFlag, newContext.completionCallback);
            currentTaskContext.set(newContext);
        }
    }

    private void processTextAsync(String text, AtomicBoolean cancellationFlag,
                                  Runnable completionCallback, long taskRevision) {
        // 线程开始执行时设置处理状态
        processing.set(true);

        try {
            // 检查任务是否已被取消
            if (Thread.interrupted() || cancellationFlag.get()) {
                return;
            }

            // 执行文本转换
            Map<Integer, BDTokenEntryList<T>> tempTokenEntryMap = transformTokenEntry(text);

            // 再次检查取消状态与文本版本
            if (cancellationFlag.get() || taskRevision != revision.get()) {
                return;
            }

            // 安全更新共享状态
            synchronized (taskLock) {
                // 只有在任务未被取消、且文本没有被增量编辑时才更新缓存
                if (!cancellationFlag.get() && taskRevision == revision.get()) {
                    tokenEntryCacheMap.clear();
                    dataBlockCacheMap.clear();
                    tokenEntryCacheMap.putAll(tempTokenEntryMap);
                } else {
                    return;
                }
            }

            // 只有在任务成功完成时才回调
            Platform.runLater(() -> {
                if (!cancellationFlag.get() && taskRevision == revision.get()) {
                    try {
                        completionCallback.run();
                    } catch (Exception e) {
                        // 防止回调异常影响后续处理
                        LOGGER.log(Level.WARNING, "分析完成回调执行失败", e);
                    }
                }
            });
        } catch (CancellationException e) {
            // 任务被取消，正常退出
        } catch (Exception e) {
            // 记录异常但不抛出，避免影响后续任务
            LOGGER.log(Level.WARNING, "文本分析失败", e);
            // 可以考虑在这里执行错误回调
        } finally {
            // 确保处理状态被重置
            processing.set(false);
        }
    }

    private void cancelCurrentTask() {
        TaskContext<T> currentContext = currentTaskContext.get();
        if (currentContext != null && !currentContext.future.isDone()) {
            // 设置取消标志并中断；不要在 FX 线程上等待 future，
            // 否则一次全量语法分析会把 UI 卡住最多 100ms。
            currentContext.cancellationFlag.set(true);
            currentContext.future.cancel(true);
        }
    }

    // 检查任务状态
    public boolean isProcessing() {
        return processing.get();
    }

    public void setProcessing(boolean processing) {
        this.processing.set(processing);
    }

    public void cancelCurrentTaskIfRunning() {
        synchronized (taskLock) {
            cancelCurrentTask();
        }
    }

    // 关闭线程池（在不再需要时调用）
    public void shutdown() {
        shutdown = true;
        synchronized (taskLock) {
            cancelCurrentTask();
            // 优雅关闭但不等待：等待会让 FX 线程卡顿，线程为守护线程可安全退出
            executor.shutdown();
        }
    }

    // 强制关闭
    public void shutdownNow() {
        shutdown = true;
        synchronized (taskLock) {
            cancelCurrentTask();
            executor.shutdownNow();
        }
    }

    public Map<Integer, BDTokenEntryList<T>> getTokenEntryCacheMap() {
        return tokenEntryCacheMap;
    }

    public List<DataBlock<T, ?>> getDataBlock(int paragraphIndex, Paragraph paragraph) {
        return dataBlockCacheMap.computeIfAbsent(paragraphIndex,
                _ -> transform(paragraphIndex, paragraph, tokenEntryCacheMap.get(paragraphIndex)));
    }

    void append(int paragraphIndex, int offset, List<Paragraph> paragraphs) {
        if (paragraphs == null || paragraphs.isEmpty()) throw new IllegalArgumentException("变化的段落不能为空");
        revision.incrementAndGet();
        T type = getUndefinedType();
        BDTokenEntryList<T> entryList = tokenEntryCacheMap.get(paragraphIndex);
        if (entryList != null) {
            T type1 = entryList.getType(offset);
            type = type1 == null ? type : type1;
            entryList.addTokenEntry(offset, paragraphs.getFirst(), type);
        }
        if (paragraphs.size() > 1) {
            addParagraphIndex(paragraphIndex + 1, paragraphs.size() - 1);
            BDTokenEntryList<T> suffix = null;
            if (entryList != null) {
                // 先取出 offset 之后的旧 token，再插入第一行，避免把刚插入的内容又 remove 掉
                suffix = entryList.remove(offset);
                entryList.addTokenEntry(offset, paragraphs.getFirst(), type);
            }
            // 中间行使用未定义类型占位；最后一行需要保留原行尾 token 并整体右移
            for (int i = 1; i < paragraphs.size() - 1; i++) {
                BDTokenEntryList<T> value = new BDTokenEntryList<>(type);
                value.addTokenEntry(new BDTokenEntry<>(0, paragraphs.get(i).getLength(), type, null));
                tokenEntryCacheMap.put(paragraphIndex + i, value);
            }
            BDTokenEntryList<T> lastRow = new BDTokenEntryList<>(type);
            int lastLength = paragraphs.getLast().getLength();
            if (lastLength > 0) {
                lastRow.addTokenEntry(new BDTokenEntry<>(0, lastLength, type, null));
            }
            if (suffix != null) {
                for (BDTokenEntry<T> entry : suffix.getTokenEntries()) {
                    lastRow.addTokenEntry(new BDTokenEntry<>(
                            entry.getStart() + lastLength,
                            entry.getEnd() + lastLength,
                            entry.getType(),
                            entry.getInfo()));
                }
            }
            tokenEntryCacheMap.put(paragraphIndex + paragraphs.size() - 1, lastRow);
        }
        dataBlockCacheMap.clear();
    }

    void append(int paragraphIndex, int offset, List<Paragraph> paragraphs, T type) {
        if (paragraphs == null || paragraphs.isEmpty()) throw new IllegalArgumentException("变化的段落不能为空");
        revision.incrementAndGet();
        BDTokenEntryList<T> entryList = tokenEntryCacheMap.get(paragraphIndex);
        if (entryList == null) {
            entryList = new BDTokenEntryList<>(type.undefinedType());
            entryList.addTokenEntry(new BDTokenEntry<>(0, 0, type.undefinedType(), null));
            tokenEntryCacheMap.put(paragraphIndex, entryList);
        }

        if (paragraphs.size() > 1) {
            addParagraphIndex(paragraphIndex + 1, paragraphs.size() - 1);
            BDTokenEntryList<T> suffix = entryList.remove(offset);
            entryList.addTokenEntry(offset, paragraphs.getFirst(), type);
            for (int i = 1; i < paragraphs.size() - 1; i++) {
                BDTokenEntryList<T> value = new BDTokenEntryList<>(type);
                value.addTokenEntry(new BDTokenEntry<>(0, paragraphs.get(i).getLength(), type, null));
                tokenEntryCacheMap.put(paragraphIndex + i, value);
            }
            BDTokenEntryList<T> lastRow = new BDTokenEntryList<>(type);
            int lastLength = paragraphs.getLast().getLength();
            if (lastLength > 0) {
                lastRow.addTokenEntry(new BDTokenEntry<>(0, lastLength, type, null));
            }
            for (BDTokenEntry<T> entry : suffix.getTokenEntries()) {
                lastRow.addTokenEntry(new BDTokenEntry<>(
                        entry.getStart() + lastLength,
                        entry.getEnd() + lastLength,
                        entry.getType(),
                        entry.getInfo()));
            }
            tokenEntryCacheMap.put(paragraphIndex + paragraphs.size() - 1, lastRow);
        } else entryList.addTokenEntry(offset, paragraphs.getFirst(), type);
        dataBlockCacheMap.clear();
    }

    //    这是插入多行，递增插入起始行以下的所有行index
    private void addParagraphIndex(int startParagraphIndex, int line) {
        if (line < 1) return;
        // 获取需要移动的键（已排序）
        List<Integer> keys = new ArrayList<>(tokenEntryCacheMap.keySet());
        Collections.sort(keys);

        // 从大到小处理键值，避免覆盖
        for (int i = keys.size() - 1; i >= 0; i--) {
            int key = keys.get(i);
            if (key >= startParagraphIndex) {
                // 直接修改键值（避免创建新条目）
                BDTokenEntryList<T> value = tokenEntryCacheMap.remove(key);
                if (value == null) continue;
                tokenEntryCacheMap.put(key + line, value);
            }
        }
    }

    void delete(int startParagraphIndex, int startOffset, int endParagraphIndex, int endOffset, List<Paragraph> paragraphs) {
        if (paragraphs == null || paragraphs.isEmpty()) throw new IllegalArgumentException("变化的段落不能为空");
        revision.incrementAndGet();
        if (paragraphs.size() == 1) {
            if (tokenEntryCacheMap.containsKey(startParagraphIndex))
                tokenEntryCacheMap.get(startParagraphIndex).remove(startOffset, endOffset);
        } else {
            if (tokenEntryCacheMap.containsKey(startParagraphIndex)) {
                BDTokenEntryList<T> startEntryList = tokenEntryCacheMap.get(startParagraphIndex);
                startEntryList.remove(startOffset);
                if (tokenEntryCacheMap.containsKey(endParagraphIndex)) {
                    tokenEntryCacheMap.get(endParagraphIndex).remove(0, endOffset);
                    tokenEntryCacheMap.get(endParagraphIndex).getTokenEntries().forEach(tokenEntry -> startEntryList.addTokenEntry(new BDTokenEntry<>(startOffset + tokenEntry.getStart(), startOffset + tokenEntry.getEnd(), tokenEntry.getType(), tokenEntry.getInfo())));
                }
            }
            for (int i = 1; i < paragraphs.size(); i++)
                tokenEntryCacheMap.remove(startParagraphIndex + i);
            moveUpParagraphIndex(startParagraphIndex + 1, paragraphs.size() - 1);
        }
        dataBlockCacheMap.clear();
    }

    private void moveUpParagraphIndex(int startParagraphIndex, int line) {
        if (line <= 0) return; // 无效移动行数直接返回

        // 获取需要移动的键（已排序）
        List<Integer> keys = new ArrayList<>(tokenEntryCacheMap.keySet());
        Collections.sort(keys); // 升序排列

        // 从小到大处理键值，避免覆盖
        for (int key : keys) {
            if (key >= startParagraphIndex) {
                // 计算新键值（上移）
                int newKey = key - line;

                // 检查新键值有效性
                if (newKey < 0) {
                    throw new IllegalArgumentException("移动导致段落索引变为负数: " + newKey);
                }

                // 先移除旧键值对
                BDTokenEntryList<T> value = tokenEntryCacheMap.remove(key);

                // 检查目标位置是否被占用（仅限小于startParagraphIndex的键）
                if (tokenEntryCacheMap.containsKey(newKey) && newKey < startParagraphIndex) {
                    throw new IllegalStateException("目标位置已被未移动段落占用: " + newKey);
                }

                // 放入新位置
                tokenEntryCacheMap.put(newKey, value);
            }
        }
    }

    public DataBlockEntry<T> getDataBlockEntry(BDTextAreaContent.Point point) {
        if (dataBlockCacheMap.containsKey(point.paragraph())) {
            List<DataBlock<T, ?>> dataBlocks = dataBlockCacheMap.get(point.paragraph());
            int tempLen = 0;

            for (int i = 0; i < dataBlocks.size(); i++) {
                DataBlock<T, ?> dataBlock = dataBlocks.get(i);
                int blockLength = dataBlock.getSegment().getLength();

                if (tempLen == point.offset()) {
                    return new DataBlockEntry<>(i > 0 ? dataBlocks.get(i - 1) : null, dataBlock);
                }

                if (tempLen + blockLength == point.offset()) {
                    return new DataBlockEntry<>(dataBlock,
                            (i < dataBlocks.size() - 1) ? dataBlocks.get(i + 1) : null);
                }

                if (tempLen + blockLength > point.offset()) {
                    return new DataBlockEntry<>(dataBlock, dataBlock);
                }

                tempLen += blockLength;
            }
        }
        return null;
    }

    // 任务上下文，封装任务相关状态
    private static class TaskContext<T extends Enum<?> & Analyse.BDTextEnum<T>> {
        final Future<?> future;
        final AtomicBoolean cancellationFlag;
        final Runnable completionCallback;
        final long creationTime;

        TaskContext(Future<?> future, AtomicBoolean cancellationFlag,
                    Runnable completionCallback) {
            this.future = future;
            this.cancellationFlag = cancellationFlag;
            this.completionCallback = completionCallback;
            this.creationTime = System.currentTimeMillis();
        }
    }

    public record DataBlockEntry<T extends Enum<?> & Analyse.BDTextEnum<T>>(DataBlock<T, ?> left,
                                                                            DataBlock<T, ?> right) {
    }
}
