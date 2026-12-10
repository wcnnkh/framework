package run.soeasy.framework.data;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;

public interface Cache<K, V> extends Bucket<K, V> {
	Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit);

	Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit);
}
