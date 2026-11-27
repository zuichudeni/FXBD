package com.xx.UI.complex.textArea.content.segment;

import java.util.List;

/**
 * 存储的最小单元基类
 */
public abstract class Segment<T> implements Cloneable {
    private final InitInfo<T> init; // 不可变初始化逻辑
    protected T var;

    public Segment(T var, InitInfo<T> init) {
        this.var = var;
        this.init = init;
    }

    /**
     * 返回该段落的可显示文本。默认实现会调用初始化器格式化。
     * <p>性能提示：该方法可能创建字符串，频繁调用 {@link #getLength()} 的代码应依赖子类覆盖后的 O(1) 实现。</p>
     */
    public String getInfo() {
        return init.formatInfo(var);
    }

    /**
     * 返回该段落在文档中占用的字符数。
     * <p>默认实现通过 {@link #getInfo()} 计算；文本段与节点段会覆盖为 O(1)。</p>
     */
    public int getLength() {
        return getInfo().length();
    }

    protected abstract void replace(int start, int end, String text, List<Segment<?>> segments);

    public final T getVar() {
        return var;
    }

    protected abstract void insertSegment(int index, Segment<?> newSegment, List<Segment<?>> segments);

    /**
     * 获取指定范围的子段
     *
     * @param start 起始位置（包含）
     * @param end   结束位置（不包含）
     * @return 子段
     */
    public abstract Segment<?> getSegment(int start, int end);

    @Override
    abstract public Segment<T> clone();

    @Override
    public String toString() {
        return getInfo();
    }

    public interface InitInfo<T> {
        String formatInfo(T t);
    }

}