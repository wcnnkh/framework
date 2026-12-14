package run.soeasy.framework.data.kv;

import lombok.NonNull;
import run.soeasy.framework.codec.DirectCodec;
import run.soeasy.framework.core.stream.Streamable;

public interface RegionRule<K> extends DirectCodec<Streamable<K>, K> {
	@Override
	Streamable<K> decode(@NonNull K key);

	@Override
	K encode(@NonNull Streamable<K> regions);

	public static RegionRule<String> token(@NonNull String token) {
		return new TokenRegionRule(token);
	}
}
