package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface Cache<K, V> extends Bucket<K, V> {
	default Signal batchExpire(@NonNull Streamable<K> keys, long ttl, @NonNull TimeUnit timeUnit) {
		return Signal.batch(keys.map((key) -> this.expire(key, ttl, timeUnit)));
	}

	default Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		return Signal
				.batch(keyValues.map((keyValue) -> this.insert(keyValue.getKey(), keyValue.getValue(), ttl, timeUnit)));
	}

	default Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		return Signal
				.batch(keyValues.map((keyValue) -> this.update(keyValue.getKey(), keyValue.getValue(), ttl, timeUnit)));
	}

	default Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		return Signal
				.batch(keyValues.map((keyValue) -> this.upsert(keyValue.getKey(), keyValue.getValue(), ttl, timeUnit)));
	}

	Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit);

	Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	@Override
	default <X, Y> Cache<X, Y> map(@NonNull Codec<X, K> keyMapper, @NonNull Codec<Y, V> valueMapper) {
		return new MappedCache<>(this, keyMapper, valueMapper);
	}

	@Override
	default RegionCache<K, K, V> region(@NonNull RegionRule<K> regionRule) {
		return new SimulateRegionCache<>(this, regionRule);
	}

	default Bucket<K, V> ttl(long ttl, @NonNull TimeUnit timeUnit) {
		return new TtlBucket<>(this, ttl, timeUnit);
	}
}
