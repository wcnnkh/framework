package run.soeasy.framework.data.kv;

import lombok.NonNull;
import run.soeasy.framework.codec.Codec;
import run.soeasy.framework.core.exchange.Signal;

public interface RegionBucketWrapper<R, K, V, W extends RegionBucket<R, K, V>>
		extends RegionBucket<R, K, V>, BucketWrapper<R, Bucket<K, V>, W> {

	@Override
	default Signal upsert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return getSource().upsert(key, value);
	}

	@Override
	default Signal insert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return getSource().insert(key, value);
	}

	@Override
	default Signal update(@NonNull R key, @NonNull Bucket<K, V> value) {
		return getSource().update(key, value);
	}

	@Override
	default @NonNull Bucket<K, V> get(@NonNull R key) {
		return getSource().get(key);
	}

	@Override
	default Bucket<K, V> flatten(@NonNull Codec<K, R> keyMapper, @NonNull RegionRule<K> regionRule) {
		return getSource().flatten(keyMapper, regionRule);
	}
}
