package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;

class RegionViewCache<K, V, W extends Cache<K, V>> extends RegionViewBucket<K, V, W> implements Cache<K, V> {

	public RegionViewCache(K regionKey, W underlying, RegionRule<K> regionRule) {
		super(regionKey, underlying, regionRule);
	}

	@Override
	public Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit) {
		return underlying.expire(composeKey(key), ttl, timeUnit);
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		return underlying.insert(composeKey(key), value, ttl, timeUnit);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		return underlying.update(composeKey(key), value, ttl, timeUnit);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		return underlying.upsert(composeKey(key), value, ttl, timeUnit);
	}
}
