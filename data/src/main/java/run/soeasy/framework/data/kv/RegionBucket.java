package run.soeasy.framework.data.kv;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface RegionBucket<R, K, V> extends Bucket<R, Bucket<K, V>> {
	@Override
	@NonNull
	Bucket<K, V> get(@NonNull R key);

	@Override
	boolean exists(@NonNull R key);

	@Override
	Signal delete(@NonNull R key);

	/**
	 * 获取所有分区
	 */
	@Override
	Streamable<R> keys();

	@Override
	default Signal update(@NonNull R key, @NonNull Bucket<K, V> value) {
		return get(key).batchUpdate(value.queryAll());
	}

	@Override
	default Signal insert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return get(key).batchInsert(value.queryAll());
	}

	@Override
	default Signal upsert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return get(key).batchUpsert(value.queryAll());
	}

	default Bucket<K, V> flatten(@NonNull Codec<K, R> keyMapper, @NonNull RegionRule<K> regionRule) {
		return Bucket.flattened(map(keyMapper, Codec.identity()), regionRule);
	}
}
