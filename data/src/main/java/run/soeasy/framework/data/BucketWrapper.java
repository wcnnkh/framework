package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Mapping;
import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
public interface BucketWrapper<K, V, W extends Bucket<K, V>> extends Bucket<K, V>, Wrapper<W> {
	@Override
	default Signal delete(@NonNull K key) {
		return getSource().delete(key);
	}

	@Override
	default boolean exists(@NonNull K key) {
		return getSource().exists(key);
	}

	@Override
	default Signal insert(@NonNull K key, @NonNull V value) {
		return getSource().insert(key, value);
	}

	@Override
	default Streamable<K> keys() {
		return getSource().keys();
	}

	@Override
	default V query(@NonNull K key) {
		return getSource().query(key);
	}

	@Override
	default Signal update(@NonNull K key, @NonNull V value) {
		return getSource().update(key, value);
	}

	@Override
	default Signal upsert(@NonNull K key, @NonNull V value) {
		return getSource().upsert(key, value);
	}

	@Override
	default Signal batchDelete(@NonNull Streamable<K> keys) {
		return getSource().batchDelete(keys);
	}

	@Override
	default Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchInsert(keyValues);
	}

	@Override
	default Mapping<K, V> batchQuery(@NonNull Streamable<K> keys) {
		return getSource().batchQuery(keys);
	}

	@Override
	default Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchUpdate(keyValues);
	}

	@Override
	default Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchUpsert(keyValues);
	}

	@Override
	default <X, Y> Bucket<X, Y> map(@NonNull Codec<X, K> keyMapper, @NonNull Codec<Y, V> valueMapper) {
		return getSource().map(keyMapper, valueMapper);
	}

	@Override
	default Mapping<K, V> queryAll() {
		return getSource().queryAll();
	}

	@Override
	default RegionBucket<K, K, V> region(@NonNull RegionRule<K> regionRule) {
		return getSource().region(regionRule);
	}
}
