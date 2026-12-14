package run.soeasy.framework.data.bloom;

import java.util.Arrays;

import lombok.NonNull;

/**
 * 计数式可删除布隆过滤器（内存实现）
 * <p>
 * 基于整型计数器数组实现，支持元素级删除；以空间成本换取删除能力。
 *
 * @param <E> 元素类型
 */
public class CountingRemovableBloomFilter<E> extends AbstractBloomFilter<E> implements RemovableBloomFilter<E> {

	private final int[] counters;

	public static <E> CountingRemovableBloomFilter<E> create(long expectedInsertions, double falsePositiveProbability) {
		if (expectedInsertions <= 0) {
			throw new IllegalArgumentException("Expected insertions must be greater than 0");
		}
		if (falsePositiveProbability <= 0 || falsePositiveProbability >= 1) {
			throw new IllegalArgumentException("False positive probability must be between 0 and 1 (exclusive)");
		}

		int slotSize = calculateOptimalSlotSize(expectedInsertions, falsePositiveProbability);
		int numHashFunctions = calculateOptimalHashCount(expectedInsertions, slotSize);
		return new CountingRemovableBloomFilter<>(slotSize, numHashFunctions, expectedInsertions,
				falsePositiveProbability);
	}

	private CountingRemovableBloomFilter(int slotSize, int numHashFunctions, long expectedInsertions,
			double falsePositiveProbability) {
		super(slotSize, numHashFunctions, expectedInsertions, falsePositiveProbability);
		this.counters = new int[slotSize];
	}

	@Override
	public void put(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		for (int i = 0; i < numHashFunctions; i++) {
			counters[getSlotPosition(h1, h2, i)]++;
		}
	}

	@Override
	public boolean remove(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];

		// 先全量校验，避免部分删除导致假阴性
		for (int i = 0; i < numHashFunctions; i++) {
			if (counters[getSlotPosition(h1, h2, i)] <= 0) {
				return false;
			}
		}
		// 统一递减
		for (int i = 0; i < numHashFunctions; i++) {
			counters[getSlotPosition(h1, h2, i)]--;
		}
		return true;
	}

	@Override
	public boolean mightContain(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		for (int i = 0; i < numHashFunctions; i++) {
			if (counters[getSlotPosition(h1, h2, i)] <= 0) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 估算当前已插入元素数量（近似值）
	 */
	public long approximateElementCount() {
		int activeCount = 0;
		for (int c : counters) {
			if (c > 0)
				activeCount++;
		}
		if (activeCount == 0) {
			return 0;
		}
		double ratio = (double) activeCount / slotSize;
		double count = -slotSize / (double) numHashFunctions * Math.log(1 - ratio);
		return (long) Math.min(count, expectedInsertions);
	}

	@Override
	public void clear() {
	    // 将所有计数器置 0，恢复到空过滤器状态
	    Arrays.fill(counters, 0);
	}
}
