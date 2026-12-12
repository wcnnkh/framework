package run.soeasy.framework.data;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

@RequiredArgsConstructor
class RegionViewBucket<K, V, W extends Bucket<K, V>> implements Bucket<K, V> {
	protected final K regionKey;
	protected final W underlying;
	protected final RegionRule<K> regionRule;

	public K composeKey(K innerKey) {
		return regionRule.encode(Streamable.array(regionKey, innerKey));
	}

	@Override
	public V query(@NonNull K key) {
		return underlying.query(composeKey(key));
	}

	@Override
	public boolean exists(@NonNull K key) {
		return underlying.exists(composeKey(key));
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		return underlying.insert(composeKey(key), value);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		return underlying.update(composeKey(key), value);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		return underlying.upsert(composeKey(key), value);
	}

	@Override
	public Signal delete(@NonNull K key) {
		return underlying.delete(composeKey(key));
	}

	@Override
	public Streamable<K> keys() {
		// 列出分区内所有 key，仅遍历直接底层过滤
		return underlying.keys().map(regionRule::decode).filter(parts -> parts.getFirst().equals(regionKey))
				.map(parts -> parts.skip(1).getFirst());
	}
}
