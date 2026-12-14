package run.soeasy.framework.data.bloom;

/**
 * 布隆过滤器抽象基类
 * <p>
 * 封装所有布隆过滤器通用的参数计算、双重哈希、位置映射逻辑， 具体存储实现（位数组/计数器数组）由子类提供。
 *
 * @param <E> 元素类型
 */
public abstract class AbstractBloomFilter<E> implements BloomFilter<E> {

	/**
	 * 双重哈希种子1
	 */
	private static final int HASH_SEED_1 = 0x9747b28c;

	/**
	 * 双重哈希种子2
	 */
	private static final int HASH_SEED_2 = 0x5bd1e995;

	protected static int calculateOptimalHashCount(long n, int m) {
		double k = (m / (double) n) * Math.log(2);
		return Math.max(1, (int) Math.round(k));
	}

	protected static int calculateOptimalSlotSize(long n, double p) {
		double m = -n * Math.log(p) / (Math.log(2) * Math.log(2));
		return (int) Math.ceil(m);
	}

	/**
	 * 预期插入元素数量（n）
	 */
	protected final long expectedInsertions;

	/**
	 * 设计假阳性率
	 */
	protected final double falsePositiveProbability;

	/**
	 * 哈希函数数量（k）
	 */
	protected final int numHashFunctions;

	// ==================== 公共：参数计算 ====================

	/**
	 * 存储单元总数量（m）
	 */
	protected final int slotSize;

	protected AbstractBloomFilter(int slotSize, int numHashFunctions, long expectedInsertions,
			double falsePositiveProbability) {
		this.slotSize = slotSize;
		this.numHashFunctions = numHashFunctions;
		this.expectedInsertions = expectedInsertions;
		this.falsePositiveProbability = falsePositiveProbability;
	}

	// ==================== 公共：哈希与位置 ====================

	protected int[] getBaseHashes(E element) {
		int hashCode = element.hashCode();
		int h1 = hashCode ^ HASH_SEED_1;
		int h2 = Integer.reverse(hashCode) ^ HASH_SEED_2;
		return new int[] { h1, h2 };
	}

	public long getExpectedInsertions() {
		return expectedInsertions;
	}

	// ==================== 公共：元数据方法 ====================

	public double getFalsePositiveProbability() {
		return falsePositiveProbability;
	}

	public int getNumHashFunctions() {
		return numHashFunctions;
	}

	protected int getSlotPosition(int h1, int h2, int i) {
		int hash = h1 + i * h2;
		int positiveHash = hash & Integer.MAX_VALUE;
		return positiveHash % slotSize;
	}

	public int getSlotSize() {
		return slotSize;
	}
}
