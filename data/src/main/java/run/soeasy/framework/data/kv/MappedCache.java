package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

class MappedCache<A, B, K, V, W extends Cache<A, B>> extends MappedBucket<A, B, K, V, W> implements Cache<K, V> {

	public MappedCache(W source, Codec<K, A> keyMapper, Codec<V, B> valueMapper) {
		super(source, keyMapper, valueMapper);
	}

	@Override
	public Signal batchExpire(@NonNull Streamable<K> keys, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<A> targetKeys = keys.map(keyMapper::encode);
		return source.batchExpire(targetKeys, ttl, timeUnit);
	}

	@Override
	public Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchInsert(targetKeyValues, ttl, timeUnit);
	}

	@Override
	public Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchUpdate(targetKeyValues, ttl, timeUnit);
	}

	@Override
	public Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues, long ttl, @NonNull TimeUnit timeUnit) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchUpsert(targetKeyValues, ttl, timeUnit);
	}

	@Override
	public Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit) {
		A targetKey = keyMapper.encode(key);
		return source.expire(targetKey, ttl, timeUnit);
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.insert(targetKey, targetValue, ttl, timeUnit);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.update(targetKey, targetValue, ttl, timeUnit);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.upsert(targetKey, targetValue, ttl, timeUnit);
	}

	@Override
	public <X, Y> Cache<X, Y> map(@NonNull Codec<X, K> keyMapper, @NonNull Codec<Y, V> valueMapper) {
		return new MappedCache<>(this.source, this.keyMapper.from(keyMapper), this.valueMapper.from(valueMapper));
	}
}
