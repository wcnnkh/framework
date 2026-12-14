package run.soeasy.framework.data.kv;

import lombok.NonNull;

public class SimulateRegionCache<K, V, W extends Cache<K, V>> extends SimulateRegionBucket<K, V, W>
		implements RegionCache<K, K, V> {

	public SimulateRegionCache(W underlying, RegionRule<K> regionRule) {
		super(underlying, regionRule);
	}

	@Override
	public @NonNull Cache<K, V> get(@NonNull K regionKey) {
		return new RegionViewCache<>(regionKey, underlying, regionRule);
	}
}
