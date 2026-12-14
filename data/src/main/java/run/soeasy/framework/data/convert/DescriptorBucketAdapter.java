package run.soeasy.framework.data.convert;

import java.util.Optional;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.kv.Bucket;

@SuppressWarnings("unchecked")
@RequiredArgsConstructor
public class DescriptorBucketAdapter<K, V, E extends FieldAccessor> implements Bucket<K, V> {
	@NonNull
	private final TypeDescriptor keyTypeDescriptor;
	@NonNull
	private final TypeDescriptor valueTypeDescriptor;
	@NonNull
	private final DataMapping<E> dataMapping;
	@NonNull
	private Converter converter;

	@Override
	public Signal delete(@NonNull K key) {
		return Signal.failure();
	}

	@Override
	public boolean exists(@NonNull K key) {
		return findField(key).isPresent();
	}

	public Optional<E> findField(K key) {
		String fieldName = converter.convert(key, keyTypeDescriptor, String.class);
		return dataMapping.getValues(fieldName).findUnique();
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		return Signal.failure();
	}

	@Override
	public Streamable<K> keys() {
		return dataMapping.elements().map((field) -> {
			return (K) converter.convert(field.getName(), keyTypeDescriptor);
		});
	}

	@Override
	public V get(@NonNull K key) {
		return findField(key).map((field) -> {
			TypeDescriptor dataTypeDescriptor = field.getRequiredTypeDescriptor();
			return (V) converter.convert(field.get(), valueTypeDescriptor, dataTypeDescriptor);
		}).orElse(null);
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		Optional<E> optional = findField(key);
		if (!optional.isPresent()) {
			return Signal.failure();
		}

		return Signal.run(() -> optional.ifPresent((field) -> {
			TypeDescriptor dataTypeDescriptor = field.getRequiredTypeDescriptor();
			Object dataValue = converter.convert(value, valueTypeDescriptor, dataTypeDescriptor);
			field.set(dataValue);
		}));
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		return update(key, value);
	}

}
