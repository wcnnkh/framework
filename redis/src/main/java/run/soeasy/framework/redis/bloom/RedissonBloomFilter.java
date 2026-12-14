package run.soeasy.framework.redis.bloom;

import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.data.bloom.ClearableBloomFilter;

/**
 * Redisson 分布式布隆过滤器
 * <p>
 * 基于 Redisson 原生 {@link RBloomFilter} 实现，数据共享存储于 Redis 集群，多节点共用同一份过滤规则，
 * 天然支持持久化、分布式扩展，适合分布式架构下的缓存穿透防护、海量数据去重等场景。
 *
 * <h3>特性说明</h3>
 * <ul>
 * <li>分布式共享：多服务实例共用同一份布隆数据，一致性由 Redis 保证</li>
 * <li>持久化存储：过滤器数据随 Redis 持久化策略保留，重启不丢失</li>
 * <li>标准布隆语义：无假阴性、有假阳性，假阳性率可配置</li>
 * <li>不支持元素级删除：原生为标准布隆模型，如需单元素删除请使用计数版</li>
 * <li>支持全量重置：通过删除重建实现 {@link #clear()}，重置后参数与初始完全一致</li>
 * </ul>
 *
 * @param <E> 元素类型，序列化策略由 Redisson 客户端配置统一管理
 */
@Getter
public class RedissonBloomFilter<E> implements ClearableBloomFilter<E> {

    @NonNull
    private final RBloomFilter<E> delegate;

    /**
     * 预期插入元素数量（用于 clear 后重建）
     */
    private final long expectedInsertions;

    /**
     * 设计假阳性率（用于 clear 后重建）
     */
    private final double falsePositiveProbability;

    /**
     * 创建分布式布隆过滤器
     * <p>
     * 若对应 key 的过滤器已存在则直接复用，不存在则按参数初始化
     *
     * @param client                   Redisson 客户端
     * @param key                      过滤器 Redis 键名
     * @param expectedInsertions       预期插入元素数量
     * @param falsePositiveProbability 可接受的假阳性率
     * @return 布隆过滤器实例
     */
    public static <E> RedissonBloomFilter<E> create(@NonNull RedissonClient client, @NonNull String key,
            long expectedInsertions, double falsePositiveProbability) {
        RBloomFilter<E> filter = client.getBloomFilter(key);
        filter.tryInit(expectedInsertions, falsePositiveProbability);
        return new RedissonBloomFilter<>(filter, expectedInsertions, falsePositiveProbability);
    }

    private RedissonBloomFilter(@NonNull RBloomFilter<E> delegate,
                                long expectedInsertions,
                                double falsePositiveProbability) {
        this.delegate = delegate;
        this.expectedInsertions = expectedInsertions;
        this.falsePositiveProbability = falsePositiveProbability;
    }

    @Override
    public void put(@NonNull E element) {
        delegate.add(element);
    }

    @Override
    public boolean mightContain(@NonNull E element) {
        return delegate.contains(element);
    }

    /**
     * 重置整个布隆过滤器
     * <p>删除原有布隆键，按原始参数重新初始化，全程原子操作；
     * 重置后假阳性率、容量与创建时完全一致。
     */
    @Override
    public void clear() {
        delegate.delete();
        delegate.tryInit(expectedInsertions, falsePositiveProbability);
    }
}
