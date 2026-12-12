package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface RegionBucket<R, K, V> extends Bucket<R, Bucket<K, V>> {
	@Override
	@NonNull
	Bucket<K, V> query(@NonNull R key);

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
		return query(key).batchUpdate(value.queryAll());
	}

	@Override
	default Signal insert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return query(key).batchInsert(value.queryAll());
	}

	@Override
	default Signal upsert(@NonNull R key, @NonNull Bucket<K, V> value) {
		return query(key).batchUpsert(value.queryAll());
	}
}
