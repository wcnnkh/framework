package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Mapping;

public interface Bucket<K, V> {
	V query(@NonNull K key);

	Signal update(@NonNull K key, @NonNull V value);

	Signal insert(@NonNull K key, @NonNull V value);

	Signal delete(@NonNull K key);

	boolean exists(@NonNull K key);

	Signal upsert(@NonNull K key, @NonNull V value);

	Mapping<K, V> queryAll();
}
