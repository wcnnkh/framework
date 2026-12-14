package run.soeasy.framework.redis.bloom;

import org.springframework.data.redis.core.RedisTemplate;

import lombok.NonNull;
import run.soeasy.framework.data.bloom.AbstractBloomFilter;
import run.soeasy.framework.data.bloom.ClearableBloomFilter;

/**
 * Redis 原生位图布隆过滤器
 * <p>基于 Redis 原生位图（SETBIT/GETBIT）实现标准布隆过滤器，
 * 继承 {@link AbstractBloomFilter} 通用计算逻辑，哈希映射与内存版完全一致，元素映射位置统一，可无缝切换实现。
 *
 * <h3>特性说明</h3>
 * <ul>
 * <li>分布式共享：多节点共用同一份位图数据，过滤规则全局一致</li>
 * <li>无额外依赖：仅使用 Redis 原生位图命令，无需安装 RedisBloom 模块</li>
 * <li>标准布隆语义：无假阴性、有假阳性，假阳性率可通过参数配置</li>
 * <li>不支持元素级删除：原生位图无法单元素删除，如需删除请使用计数版或分桶淘汰方案</li>
 * <li>支持全量重置：通过 {@link #clear()} 一次性清空整个位图，恢复初始状态</li>
 * </ul>
 *
 * @param <E> 元素类型，依赖元素的 {@link #hashCode()} 实现哈希映射；自定义类型需保证 hashCode 分布均匀
 */
public class RedisTemplateBloomFilter<E> extends AbstractBloomFilter<E>
        implements ClearableBloomFilter<E> {

    @NonNull
    private final RedisTemplate<String, ?> redisTemplate;

    /**
     * Redis 中位图的键名
     */
    @NonNull
    private final String key;

    /**
     * 创建 Redis 位图布隆过滤器
     * @param redisTemplate Redis 操作模板
     * @param key Redis 位图键名
     * @param expectedInsertions 预期插入元素数量，必须大于0
     * @param falsePositiveProbability 可接受的假阳性率，取值范围 (0, 1)
     * @return 布隆过滤器实例
     * @throws IllegalArgumentException 参数非法时抛出
     */
    public static <E> RedisTemplateBloomFilter<E> create(
            @NonNull RedisTemplate<String, ?> redisTemplate,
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

        return new RedisTemplateBloomFilter<>(
                redisTemplate, key, slotSize, numHashFunctions,
                expectedInsertions, falsePositiveProbability);
    }

    private RedisTemplateBloomFilter(
            @NonNull RedisTemplate<String, ?> redisTemplate,
            @NonNull String key,
            int slotSize, int numHashFunctions,
            long expectedInsertions, double falsePositiveProbability) {
        super(slotSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
        this.redisTemplate = redisTemplate;
        this.key = key;
    }

    @Override
    public void put(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int position = getSlotPosition(h1, h2, i);
            redisTemplate.opsForValue().setBit(key, position, true);
        }
    }

    @Override
    public boolean mightContain(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int position = getSlotPosition(h1, h2, i);
            if (!Boolean.TRUE.equals(redisTemplate.opsForValue().getBit(key, position))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 重置整个布隆过滤器
     * <p>直接删除 Redis 中整个位图键，一次性清空所有位，恢复初始空状态；
     * 后续写入操作会自动重建位图，假阳性率恢复到设计初始值。
     */
    @Override
    public void clear() {
        redisTemplate.delete(key);
    }
}
