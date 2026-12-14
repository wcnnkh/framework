package run.soeasy.framework.data.kv;

import java.util.function.Function;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Mapping;
import run.soeasy.framework.core.stream.Streamable;

public interface Bucket<K, V> {
	static <K, V> Bucket<K, V> flattened(@NonNull Bucket<K, Bucket<K, V>> regionBucket,
			@NonNull RegionRule<K> regionRule) {
		return new SimulateBucket<>(regionBucket, regionRule);
	}

	default Signal batchDelete(@NonNull Streamable<K> keys) {
		return Signal.batch(keys.map(this::delete));
	}

	default Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return Signal.batch(keyValues.map((keyValue) -> this.insert(keyValue.getKey(), keyValue.getValue())));
	}

	default Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return Signal.batch(keyValues.map((keyValue) -> this.update(keyValue.getKey(), keyValue.getValue())));
	}

	default Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return Signal.batch(keyValues.map((keyValue) -> this.upsert(keyValue.getKey(), keyValue.getValue())));
	}

	Signal delete(@NonNull K key);

	boolean exists(@NonNull K key);

	V get(@NonNull K key);

	default Mapping<K, V> gets(@NonNull Streamable<K> keys) {
		return keys.map((key) -> KeyValue.of(key, get(key))).toMapping(Function.identity());
	}

	Signal insert(@NonNull K key, @NonNull V value);

	Streamable<K> keys();

	default <X, Y> Bucket<X, Y> map(@NonNull Codec<X, K> keyMapper, @NonNull Codec<Y, V> valueMapper) {
		return new MappedBucket<>(this, keyMapper, valueMapper);
	}

	default Mapping<K, V> queryAll() {
		return keys().map((e) -> KeyValue.of(e, get(e))).toMapping(Function.identity());
	}

	default RegionBucket<K, K, V> region(@NonNull RegionRule<K> regionRule) {
		return new SimulateRegionBucket<>(this, regionRule);
	}

	Signal update(@NonNull K key, @NonNull V value);

	Signal upsert(@NonNull K key, @NonNull V value);
}
