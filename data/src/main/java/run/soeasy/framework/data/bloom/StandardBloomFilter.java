package run.soeasy.framework.data.bloom;

import java.util.BitSet;

import lombok.NonNull;

/**
 * 标准内存布隆过滤器实现
 * <p>
 * 基于位数组实现，不支持元素级删除；如需删除请使用 {@link CountingRemovableBloomFilter}。
 *
 * @param <E> 元素类型
 */
public class StandardBloomFilter<E> extends AbstractBloomFilter<E> {

	private final BitSet bits;

	public static <E> StandardBloomFilter<E> create(long expectedInsertions, double falsePositiveProbability) {
		if (expectedInsertions <= 0) {
			throw new IllegalArgumentException("Expected insertions must be greater than 0");
		}
		if (falsePositiveProbability <= 0 || falsePositiveProbability >= 1) {
			throw new IllegalArgumentException("False positive probability must be between 0 and 1 (exclusive)");
		}

		int slotSize = calculateOptimalSlotSize(expectedInsertions, falsePositiveProbability);
		int numHashFunctions = calculateOptimalHashCount(expectedInsertions, slotSize);
		return new StandardBloomFilter<>(slotSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
	}

	private StandardBloomFilter(int slotSize, int numHashFunctions, long expectedInsertions,
			double falsePositiveProbability) {
		super(slotSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
		this.bits = new BitSet(slotSize);
	}

	@Override
	public void put(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		for (int i = 0; i < numHashFunctions; i++) {
			bits.set(getSlotPosition(h1, h2, i));
		}
	}

	@Override
	public boolean mightContain(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		for (int i = 0; i < numHashFunctions; i++) {
			if (!bits.get(getSlotPosition(h1, h2, i))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 估算当前已插入元素数量（近似值）
	 */
	public long approximateElementCount() {
		int setBits = bits.cardinality();
		if (setBits == 0) {
			return 0;
		}
		double ratio = (double) setBits / slotSize;
		double count = -slotSize / (double) numHashFunctions * Math.log(1 - ratio);
		return (long) Math.min(count, expectedInsertions);
	}
}
