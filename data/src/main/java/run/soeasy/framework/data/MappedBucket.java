package run.soeasy.framework.data;

import java.util.function.Function;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Mapping;
import run.soeasy.framework.core.stream.Streamable;

@RequiredArgsConstructor
class MappedBucket<A, B, K, V, W extends Bucket<A, B>> implements Bucket<K, V> {
	protected final W source;
	protected final Codec<K, A> keyMapper;
	protected final Codec<V, B> valueMapper;

	@Override
	public Signal delete(@NonNull K key) {
		A targetKey = keyMapper.encode(key);
		return source.delete(targetKey);
	}

	@Override
	public boolean exists(@NonNull K key) {
		A targetKey = keyMapper.encode(key);
		return source.exists(targetKey);
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.insert(targetKey, targetValue);
	}

	@Override
	public V query(@NonNull K key) {
		A targetKey = keyMapper.encode(key);
		B targetValue = source.query(targetKey);
		return valueMapper.decode(targetValue);
	}

	@Override
	public Streamable<K> keys() {
		return source.keys().map(keyMapper::decode);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.update(targetKey, targetValue);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		A targetKey = keyMapper.encode(key);
		B targetValue = valueMapper.encode(value);
		return source.upsert(targetKey, targetValue);
	}

	@Override
	public Signal batchDelete(@NonNull Streamable<K> keys) {
		Streamable<A> targetKeys = keys.map(keyMapper::encode);
		return source.batchDelete(targetKeys);
	}

	@Override
	public Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchInsert(targetKeyValues);
	}

	@Override
	public Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchUpdate(targetKeyValues);
	}

	@Override
	public Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		Streamable<KeyValue<A, B>> targetKeyValues = keyValues.map((keyValue) -> KeyValue
				.of(keyMapper.encode(keyValue.getKey()), valueMapper.encode(keyValue.getValue())));
		return source.batchUpdate(targetKeyValues);
	}

	@Override
	public Mapping<K, V> batchQuery(@NonNull Streamable<K> keys) {
		Streamable<A> targetKeys = keys.map(keyMapper::encode);
		Mapping<A, B> mapping = source.batchQuery(targetKeys);
		return mapping.map(
				(keyValue) -> KeyValue.of(keyMapper.decode(keyValue.getKey()), valueMapper.decode(keyValue.getValue())))
				.toMapping(Function.identity());
	}

	@Override
	public Mapping<K, V> queryAll() {
		return source.queryAll().map(
				(keyValue) -> KeyValue.of(keyMapper.decode(keyValue.getKey()), valueMapper.decode(keyValue.getValue())))
				.toMapping(Function.identity());
	}

	@Override
	public <X, Y> Bucket<X, Y> map(@NonNull Codec<X, K> keyMapper, @NonNull Codec<Y, V> valueMapper) {
		return new MappedBucket<>(this.source, this.keyMapper.from(keyMapper), this.valueMapper.from(valueMapper));
	}
}
