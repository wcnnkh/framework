package run.soeasy.framework.data;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

@RequiredArgsConstructor
class SimulateBucket<K, V, B extends Bucket<K, V>, W extends RegionBucket<K, K, V>> implements Bucket<K, V> {
	protected final W regionBucket;
	protected final RegionRule<K> regionRule;

	@Override
	public V query(@NonNull K key) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).query(innerKey);
	}

	@Override
	public boolean exists(@NonNull K key) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).exists(innerKey);
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).insert(innerKey, value);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).update(innerKey, value);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).upsert(innerKey, value);
	}

	@Override
	public Signal delete(@NonNull K key) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).delete(innerKey);
	}

	@Override
	public Streamable<K> keys() {
		// 遍历所有分区，拼接出完整复合 key
		return regionBucket.keys().flatMap(regionId -> regionBucket.query(regionId).keys()
				.map(innerKey -> regionRule.encode(Streamable.array(regionId, innerKey))).stream());
	}
}
