package run.soeasy.framework.redis.bloom;

import lombok.NonNull;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import run.soeasy.framework.data.bloom.AbstractBloomFilter;
import run.soeasy.framework.data.bloom.RemovableBloomFilter;

/**
 * Redisson 计数布隆过滤器（可删除）
 * <p>基于 Redisson RMap 实现计数存储，继承 {@link AbstractBloomFilter} 通用计算逻辑，
 * 哈希映射与所有布隆实现完全对齐，支持元素级删除、分布式共享。
 *
 * <h3>核心权衡</h3>
 * <ul>
 * <li>空间开销：约为标准位图布隆的 4 倍，以空间成本换取删除能力</li>
 * <li>分布式共享：多节点共用同一份计数器数据，过滤规则全局一致</li>
 * <li>原子性：单槽增减为原子操作，跨槽操作非原子；并发删除同元素可能出现短暂计数不一致</li>
 * <li>无假阴性承诺：删除采用先校验后递减策略，保证核心语义不被破坏</li>
 * </ul>
 *
 * @param <E> 元素类型，序列化策略由 Redisson 客户端统一管理
 */
public class RedissonCountingBloomFilter<E> extends AbstractBloomFilter<E>
        implements RemovableBloomFilter<E> {

    /**
     * 计数器映射：key=槽位索引，value=计数
     */
    @NonNull
    private final RMap<Integer, Integer> counters;

    /**
     * 创建计数布隆过滤器
     */
    public static <E> RedissonCountingBloomFilter<E> create(
            @NonNull RedissonClient client,
            @NonNull String key,
            long expectedInsertions,
            double falsePositiveProbability) {
        if (expectedInsertions <= 0) {
            throw new IllegalArgumentException("Expected insertions must be greater than 0");
        }
        if (falsePositiveProbability <= 0 || falsePositiveProbability >= 1) {
            throw new IllegalArgumentException("False positive probability must be between 0 and 1 (exclusive)");
        }

        int slotSize = calculateOptimalSlotSize(expectedInsertions, falsePositiveProbability);
        int numHashFunctions = calculateOptimalHashCount(expectedInsertions, slotSize);
        RMap<Integer, Integer> counters = client.getMap(key);
        return new RedissonCountingBloomFilter<>(
                counters, slotSize, numHashFunctions,
                expectedInsertions, falsePositiveProbability);
    }

    private RedissonCountingBloomFilter(
            @NonNull RMap<Integer, Integer> counters,
            int slotSize, int numHashFunctions,
            long expectedInsertions, double falsePositiveProbability) {
        super(slotSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
        this.counters = counters;
    }

    @Override
    public void put(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int slot = getSlotPosition(h1, h2, i);
            counters.addAndGet(slot, 1);
        }
    }

    @Override
    public boolean remove(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];
        int[] slots = new int[numHashFunctions];

        // 第一步：全量校验所有槽计数均大于 0
        for (int i = 0; i < numHashFunctions; i++) {
            int slot = getSlotPosition(h1, h2, i);
            slots[i] = slot;
            Integer count = counters.get(slot);
            if (count == null || count <= 0) {
                return false;
            }
        }

        // 第二步：所有槽计数器递减
        for (int slot : slots) {
            counters.addAndGet(slot, -1);
        }
        return true;
    }

    @Override
    public boolean mightContain(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int slot = getSlotPosition(h1, h2, i);
            Integer count = counters.get(slot);
            if (count == null || count <= 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void clear() {
        counters.clear();
    }
}
