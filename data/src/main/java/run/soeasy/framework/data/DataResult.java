package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.stream.Streamable;

/**
 * 数据查询结果视图，继承 {@link Streamable}，提供流式遍历能力，同时标记是否存在结果载体。
 *
 * <p>核心契约：
 * <ul>
 * <li>{@link #hasPayload()}：判断是否拿到结果载体。载体存在不代表内部包含元素；
 * 载体存在，但内部集合为空是合法场景（例如缓存命中，缓存值是空集合）。</li>
 * <li>载体存在时，通过 {@link Streamable} 遍历获取元素；</li>
 * <li>载体不存在时，代表没有返回有效载体（例如缓存未命中、数据源无对应结果载体）。</li>
 * </ul>
 *
 * <p>区分边界：
 * <ul>
 * <li>{@link #of(Streamable)} / {@link #empty()}：hasPayload = true，载体存在；empty 是载体存在、无元素；</li>
 * <li>{@link #miss()}：hasPayload = false，不存在载体；</li>
 * <li>查询异常：由上层 Signal / 异常体系抛出，不由本状态承载。</li>
 * </ul>
 *
 * <p>实现约定：
 * <ul>
 * <li>hasPayload 的判断不能消耗底层流；</li>
 * <li>支持延迟流，元素可在遍历的时候才加载；</li>
 * </ul>
 *
 * @param <E> 结果元素类型
 * @author soeasy.run
 */
public interface DataResult<E> extends Streamable<E> {

    /**
     * 使用已有 Streamable 包装为 DataResult。
     * 包装后载体标记为存在，hasPayload = true；
     * 不关心 streamable 内部是否包含元素。
     *
     * @param streamable 原始流，非空
     * @param <E>        元素类型
     * @return 包装后的查询结果载体
     */
    static <E> DataResult<E> of(@NonNull Streamable<E> streamable) {
        return new StreamableResult<>(streamable);
    }

    /**
     * 获取【载体存在、内部无元素】的空结果单例。
     * <p>注意：此实例 hasPayload 返回 true，代表载体存在，只是没有数据。</p>
     *
     * @param <E> 元素类型
     * @return 无元素的结果载体，无状态可复用
     */
    @SuppressWarnings("unchecked")
    static <E> DataResult<E> empty() {
        return (DataResult<E>) StreamableResult.EMPTY;
    }

    /**
     * 获取【不存在载体】的结果单例。
     * <p>注意：此实例 hasPayload 返回 false，代表未拿到载体（如缓存未命中）。</p>
     *
     * @param <E> 元素类型
     * @return 无载体的结果，无状态可复用
     */
    @SuppressWarnings("unchecked")
    static <E> DataResult<E> miss() {
        return (DataResult<E>) StreamableResult.MISS;
    }

    /**
     * 判断是否拿到结果载体。
     * <p>契约：该判断不消耗底层流。</p>
     * <p>true：载体存在，后续可以遍历元素（元素可以为空）；
     * false：没有拿到载体。</p>
     *
     * @return 是否存在结果载体
     */
    boolean hasPayload();
}
