package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.core.stream.Streamable;

class TtlRegionBucket<R, K, V, W extends RegionCache<R, K, V>> extends TtlBucket<R, Bucket<K, V>, W>
		implements RegionBucket<R, K, V> {

	public TtlRegionBucket(@NonNull W source, long ttl, @NonNull TimeUnit timeUnit) {
		super(source, ttl, timeUnit);
	}

	@Override
	public Streamable<R> keys() {
		return getSource().keys();
	}
}
