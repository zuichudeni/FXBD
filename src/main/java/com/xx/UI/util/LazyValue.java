package com.xx.UI.util;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * 线程安全的延迟初始化容器：第一次 {@link #get()} 时执行 supplier，之后复用结果。
 *
 * @param <T> 值类型
 */
public class LazyValue<T> {
    private final Supplier<T> supplier;
    private volatile T value;

    public LazyValue(Supplier<T> supplier) {
        this.supplier = Objects.requireNonNull(supplier, "supplier不能为null");
    }

    public T get() {
        if (value == null) {  // 第一次检查（无锁）
            synchronized (this) {
                if (value == null) {  // 第二次检查（加锁后）
                    value = supplier.get();
                }
            }
        }
        return value;
    }

    public void applyIfNotNone(Apply<T> apply) {
        Objects.requireNonNull(apply, "apply不能为null");
        if (!isNone())
            apply.handle(value);
    }

    public boolean isNone() {
        return value == null;
    }

}