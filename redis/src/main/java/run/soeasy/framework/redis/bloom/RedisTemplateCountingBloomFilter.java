package run.soeasy.framework.redis.bloom;

import lombok.NonNull;
import org.springframework.data.redis.core.RedisTemplate;
import run.soeasy.framework.data.bloom.AbstractBloomFilter;
import run.soeasy.framework.data.bloom.RemovableBloomFilter;

/**
 * Redis 计数布隆过滤器（可删除）
 * <p>
 * 基于 Redis Hash 实现计数器，继承通用布隆计算逻辑，支持元素级删除。
 */
public class RedisTemplateCountingBloomFilter<E> extends AbstractBloomFilter<E> implements RemovableBloomFilter<E> {

	@NonNull
	private final RedisTemplate<String, ?> redisTemplate;

	@NonNull
	private final String key;

	public static <E> RedisTemplateCountingBloomFilter<E> create(@NonNull RedisTemplate<String, ?> redisTemplate,
			@NonNull String key, long expectedInsertions, double falsePositiveProbability) {
		if (expectedInsertions <= 0 || falsePositiveProbability <= 0 || falsePositiveProbability >= 1) {
			throw new IllegalArgumentException("Invalid bloom filter parameters");
		}
		int slotSize = calculateOptimalSlotSize(expectedInsertions, falsePositiveProbability);
		int numHashFunctions = calculateOptimalHashCount(expectedInsertions, slotSize);
		return new RedisTemplateCountingBloomFilter<>(redisTemplate, key, slotSize, numHashFunctions,
				expectedInsertions, falsePositiveProbability);
	}

	private RedisTemplateCountingBloomFilter(@NonNull RedisTemplate<String, ?> redisTemplate, @NonNull String key,
			int slotSize, int numHashFunctions, long expectedInsertions, double falsePositiveProbability) {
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
			String slot = String.valueOf(getSlotPosition(h1, h2, i));
			redisTemplate.opsForHash().increment(key, slot, 1);
		}
	}

	@Override
	public boolean remove(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		String[] slots = new String[numHashFunctions];

		// 全量校验
		for (int i = 0; i < numHashFunctions; i++) {
			slots[i] = String.valueOf(getSlotPosition(h1, h2, i));
			Object count = redisTemplate.opsForHash().get(key, slots[i]);
			if (count == null || ((Number) count).intValue() <= 0) {
				return false;
			}
		}

		// 统一递减
		for (String slot : slots) {
			redisTemplate.opsForHash().increment(key, slot, -1);
		}
		return true;
	}

	@Override
	public boolean mightContain(@NonNull E element) {
		int[] baseHashes = getBaseHashes(element);
		int h1 = baseHashes[0];
		int h2 = baseHashes[1];
		for (int i = 0; i < numHashFunctions; i++) {
			String slot = String.valueOf(getSlotPosition(h1, h2, i));
			Object count = redisTemplate.opsForHash().get(key, slot);
			if (count == null || ((Number) count).intValue() <= 0) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void clear() {
		// 直接删除整个 Hash 结构，一次性清空所有计数器
		redisTemplate.delete(key);
	}
}
