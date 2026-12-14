package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;

class TtlRegionBucket<R, K, V, W extends RegionCache<R, K, V>> extends TtlBucket<R, Bucket<K, V>, W>
		implements RegionBucketWrapper<R, K, V, W> {

	public TtlRegionBucket(@NonNull W source, long ttl, @NonNull TimeUnit timeUnit) {
		super(source, ttl, timeUnit);
	}
}
