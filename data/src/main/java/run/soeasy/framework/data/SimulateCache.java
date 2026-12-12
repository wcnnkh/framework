package run.soeasy.framework.data;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

class SimulateCache<K, V, B extends Cache<K, V>, W extends RegionCache<K, K, V>>
		extends SimulateBucket<K, V, B, W> implements Cache<K, V> {

	public SimulateCache(W regionBucket, RegionRule<K> regionRule) {
		super(regionBucket, regionRule);
	}

	@Override
	public Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).expire(innerKey, ttl, timeUnit);
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).insert(innerKey, value, ttl, timeUnit);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).update(innerKey, value, ttl, timeUnit);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<K> parts = regionRule.decode(key);
		K regionId = parts.getFirst();
		K innerKey = regionRule.encode(parts.skip(1));
		return regionBucket.query(regionId).upsert(innerKey, value, ttl, timeUnit);
	}
}
