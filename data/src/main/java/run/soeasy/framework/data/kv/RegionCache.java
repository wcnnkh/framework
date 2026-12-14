package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface RegionCache<R, K, V> extends Cache<R, Bucket<K, V>>, RegionBucket<R, K, V> {
	@Override
	Cache<K, V> get(@NonNull R key);

	@Override
	Signal delete(@NonNull R key);

	@Override
	boolean exists(@NonNull R key);

	@Override
	default Signal expire(@NonNull R key, long ttl, @NonNull TimeUnit timeUnit) {
		Cache<K, V> region = get(key);
		Streamable<K> keys = region.keys();
		return region.batchExpire(keys, ttl, timeUnit);
	}

	@Override
	default Signal insert(@NonNull R key, @NonNull Bucket<K, V> value, long ttl, @NonNull TimeUnit timeUnit) {
		return get(key).batchInsert(value.queryAll(), ttl, timeUnit);
	}

	@Override
	default Signal update(@NonNull R key, @NonNull Bucket<K, V> value, long ttl, @NonNull TimeUnit timeUnit) {
		return get(key).batchUpdate(value.queryAll(), ttl, timeUnit);
	}

	@Override
	default Signal upsert(@NonNull R key, @NonNull Bucket<K, V> value, long ttl, @NonNull TimeUnit timeUnit) {
		return get(key).batchUpsert(value.queryAll(), ttl, timeUnit);
	}

	@Override
	default RegionBucket<R, K, V> ttl(long ttl, @NonNull TimeUnit timeUnit) {
		return new TtlRegionBucket<>(this, ttl, timeUnit);
	}
}
