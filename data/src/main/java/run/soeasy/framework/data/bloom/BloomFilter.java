package run.soeasy.framework.data.bloom;

import java.util.function.Predicate;

import lombok.NonNull;

/**
 * 布隆过滤器（Bloom Filter）：概率型存在性判断器
 * <p>基于位数组与多重哈希函数实现，以可控的假阳性概率为代价，换取极高的空间效率，
 * 核心特性为<strong>无假阴性（False Negative）</strong>、<strong>有假阳性（False Positive）</strong>。
 *
 * <h3>核心语义约定</h3>
 * <ul>
 * <li>{@link #mightContain(Object)} 返回 {@code false}：元素<strong>一定不存在</strong>，判断 100% 准确</li>
 * <li>{@link #mightContain(Object)} 返回 {@code true}：元素<strong>可能存在</strong>，存在哈希碰撞导致的误判概率</li>
 * </ul>
 *
 * <h3>设计特点</h3>
 * <ul>
 * <li>空间效率极高：亿级元素仅需百兆级内存，远低于精确集合的空间开销</li>
 * <li>基础版不支持元素级删除，如需删除能力请使用 {@link RemovableBloomFilter}</li>
 * <li>继承 {@link Predicate}，无缝接入 Java 函数式生态，可直接用于条件过滤、流处理</li>
 * <li>假阳性率可通过预期插入量、可接受误差率参数配置；超出设计容量后假阳性率会显著上升</li>
 * </ul>
 *
 * <h3>典型适用场景</h3>
 * <ul>
 * <li>缓存穿透防护：拦截不存在的 Key 请求，避免击穿底层存储</li>
 * <li>海量数据去重：大规模数据写入前置拦截，减少无效 IO</li>
 * <li>分区存在性前置判断：避免全量遍历，提升查询性能</li>
 * </ul>
 *
 * @param <E> 过滤器支持的元素类型
 */
public interface BloomFilter<E> extends Predicate<E> {

    /**
     * 添加单个元素到过滤器中
     * @param element 待添加元素，不支持 null
     */
    void put(@NonNull E element);

    /**
     * 批量添加元素
     * @param elements 待添加元素集合，不支持 null 元素
     */
    default void putAll(@NonNull Iterable<E> elements) {
        elements.forEach(this::put);
    }

    /**
     * 判断元素是否可能存在
     * @param element 待判断元素，不支持 null
     * @return {@code false} 元素一定不存在；{@code true} 元素可能存在
     */
    boolean mightContain(@NonNull E element);

    /**
     * Predicate 标准方法，等价于 {@link #mightContain(Object)}
     * <p>用于函数式场景下的条件组合、流过滤
     * @param element 待判断元素
     * @return 匹配结果
     */
    @Override
    default boolean test(@NonNull E element) {
        return mightContain(element);
    }

    /**
     * 批量判断：是否所有元素都可能存在
     * @param elements 待判断元素集合
     * @return 全部可能存在返回 true；任意一个一定不存在返回 false
     */
    default boolean mightContainAll(@NonNull Iterable<E> elements) {
        for (E e : elements) {
            if (!mightContain(e)) {
                return false;
            }
        }
        return true;
    }
}

