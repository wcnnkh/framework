package run.soeasy.framework.data.kv;

import java.util.concurrent.TimeUnit;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

@Getter
class TtlBucket<K, V, W extends Cache<K, V>> extends Wrapped<W> implements BucketWrapper<K, V, W> {
	private final long ttl;
	@NonNull
	private final TimeUnit timeUnit;

	public TtlBucket(W source, long ttl, TimeUnit timeUnit) {
		super(source);
		this.ttl = ttl;
		this.timeUnit = timeUnit;
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		return getSource().insert(key, value, ttl, timeUnit);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		return getSource().update(key, value, ttl, timeUnit);
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		return getSource().upsert(key, value, ttl, timeUnit);
	}

	@Override
	public Signal batchInsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchInsert(keyValues, ttl, timeUnit);
	}

	@Override
	public Signal batchUpdate(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchUpdate(keyValues, ttl, timeUnit);
	}

	@Override
	public Signal batchUpsert(@NonNull Streamable<KeyValue<K, V>> keyValues) {
		return getSource().batchUpsert(keyValues, ttl, timeUnit);
	}
}
