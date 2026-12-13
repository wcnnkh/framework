package run.soeasy.framework.data.bloom;

import java.util.BitSet;

import lombok.NonNull;

/**
 * 标准内存布隆过滤器实现
 * <p>基于 {@link BitSet} 位数组与双重哈希策略实现，根据预期插入量和可接受假阳性率
 * 自动计算最优位数组长度与哈希函数数量，严格遵循布隆过滤器标准数学模型。
 *
 * <h3>实现特性</h3>
 * <ul>
 * <li>最优参数计算：自动推导最优位数组大小与哈希函数个数，平衡空间开销与假阳性率</li>
 * <li>双重哈希：通过两个基础哈希值生成多个映射位置，无需多个独立哈希函数，兼顾性能与分布均匀性</li>
 * <li>非线程安全：未做同步控制，多线程场景需外部加锁</li>
 * <li>不支持删除：基础版不支持元素级删除，如需删除请使用 {@link CountingBloomFilter}</li>
 * </ul>
 *
 * <h3>参数说明</h3>
 * <ul>
 * <li>预期插入量：需预估元素总数，超出设计容量后假阳性率会显著上升</li>
 * <li>假阳性率：可接受的误判概率，值越小空间开销越大；生产环境推荐 0.01（1%）~ 0.001（0.1%）</li>
 * </ul>
 *
 * @param <E> 元素类型，依赖元素的 {@link #hashCode()} 实现哈希映射；自定义类型需保证 hashCode 分布均匀
 */
public class StandardBloomFilter<E> implements BloomFilter<E> {

    /**
     * 位数组：存储布隆过滤器的位标记
     */
    private final BitSet bits;

    /**
     * 哈希函数数量（k）
     */
    private final int numHashFunctions;

    /**
     * 位数组总长度（m，单位：位）
     */
    private final int bitSize;

    /**
     * 预期插入元素数量（n）
     */
    private final long expectedInsertions;

    /**
     * 设计假阳性率
     */
    private final double falsePositiveProbability;

    /**
     * 双重哈希种子1
     */
    private static final int HASH_SEED_1 = 0x9747b28c;

    /**
     * 双重哈希种子2
     */
    private static final int HASH_SEED_2 = 0x5bd1e995;

    /**
     * 创建标准布隆过滤器
     * @param expectedInsertions 预期插入元素数量，必须大于0
     * @param falsePositiveProbability 可接受的假阳性率，取值范围 (0, 1)
     * @return 布隆过滤器实例
     * @throws IllegalArgumentException 参数非法时抛出
     */
    public static <E> StandardBloomFilter<E> create(long expectedInsertions, double falsePositiveProbability) {
        if (expectedInsertions <= 0) {
            throw new IllegalArgumentException("Expected insertions must be greater than 0");
        }
        if (falsePositiveProbability <= 0 || falsePositiveProbability >= 1) {
            throw new IllegalArgumentException("False positive probability must be between 0 and 1 (exclusive)");
        }

        int bitSize = calculateOptimalBitSize(expectedInsertions, falsePositiveProbability);
        int numHashFunctions = calculateOptimalHashCount(expectedInsertions, bitSize);

        return new StandardBloomFilter<>(bitSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
    }

    /**
     * 私有构造：通过静态工厂创建实例
     */
    private StandardBloomFilter(int bitSize, int numHashFunctions,
                                long expectedInsertions, double falsePositiveProbability) {
        this.bits = new BitSet(bitSize);
        this.numHashFunctions = numHashFunctions;
        this.bitSize = bitSize;
        this.expectedInsertions = expectedInsertions;
        this.falsePositiveProbability = falsePositiveProbability;
    }

    @Override
    public void put(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int position = getBitPosition(h1, h2, i);
            bits.set(position);
        }
    }

    @Override
    public boolean mightContain(@NonNull E element) {
        int[] baseHashes = getBaseHashes(element);
        int h1 = baseHashes[0];
        int h2 = baseHashes[1];

        for (int i = 0; i < numHashFunctions; i++) {
            int position = getBitPosition(h1, h2, i);
            if (!bits.get(position)) {
                // 任意一位为0 → 一定不存在
                return false;
            }
        }
        // 全部位为1 → 可能存在
        return true;
    }

    /**
     * 获取当前设计的假阳性率
     */
    public double getFalsePositiveProbability() {
        return falsePositiveProbability;
    }

    /**
     * 获取预期插入元素数量
     */
    public long getExpectedInsertions() {
        return expectedInsertions;
    }

    /**
     * 获取位数组总长度（位）
     */
    public int getBitSize() {
        return bitSize;
    }

    /**
     * 获取哈希函数数量
     */
    public int getNumHashFunctions() {
        return numHashFunctions;
    }

    /**
     * 估算当前已插入元素数量（近似值）
     * <p>基于位数组中1的占比推算，非精确值
     */
    public long approximateElementCount() {
        int setBits = bits.cardinality();
        if (setBits == 0) {
            return 0;
        }
        // 公式：n = -m/k * ln(1 - X/m)，X为已置1的位数
        double ratio = (double) setBits / bitSize;
        double count = -bitSize / (double) numHashFunctions * Math.log(1 - ratio);
        return (long) Math.min(count, expectedInsertions);
    }

    // ==================== 内部工具方法 ====================

    /**
     * 计算最优位数组大小 m
     * 公式：m = -n * ln(p) / (ln2)²
     * @param n 预期插入量
     * @param p 假阳性率
     */
    private static int calculateOptimalBitSize(long n, double p) {
        double m = -n * Math.log(p) / (Math.log(2) * Math.log(2));
        return (int) Math.ceil(m);
    }

    /**
     * 计算最优哈希函数数量 k
     * 公式：k = (m / n) * ln2
     * @param n 预期插入量
     * @param m 位数组大小
     */
    private static int calculateOptimalHashCount(long n, int m) {
        double k = (m / (double) n) * Math.log(2);
        // 至少1个哈希函数
        return Math.max(1, (int) Math.round(k));
    }

    /**
     * 生成两个基础哈希值（双重哈希策略）
     */
    private int[] getBaseHashes(E element) {
        int hashCode = element.hashCode();
        int h1 = hashCode ^ HASH_SEED_1;
        int h2 = Integer.reverse(hashCode) ^ HASH_SEED_2;
        return new int[]{h1, h2};
    }

    /**
     * 计算第i个哈希对应的位数组位置
     * 双重哈希公式：hash = h1 + i * h2
     */
    private int getBitPosition(int h1, int h2, int i) {
        int hash = h1 + i * h2;
        // 确保非负后取模
        int positiveHash = hash & Integer.MAX_VALUE;
        return positiveHash % bitSize;
    }
}
