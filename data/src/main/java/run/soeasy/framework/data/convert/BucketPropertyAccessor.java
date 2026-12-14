package run.soeasy.framework.data.convert;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyDescriptorWrapper;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.kv.Bucket;

@Getter
@RequiredArgsConstructor
public class BucketPropertyAccessor<K, V, W extends FieldDescriptor>
		implements PropertyAccessor, PropertyDescriptorWrapper<W> {
	@NonNull
	private final W source;
	@NonNull
	private final Bucket<K, V> bucket;
	@NonNull
	private final TypeDescriptor bucketKeyTypeDescriptor;
	@NonNull
	private final TypeDescriptor bucketValueTypeDescriptor;
	@NonNull
	private final Converter converter;

	private volatile K key;

	@SuppressWarnings("unchecked")
	public K getKey() {
		if (key == null) {
			synchronized (this) {
				if (key == null) {
					key = (K) converter.convert(source.getName(), bucketKeyTypeDescriptor);
				}
			}
		}
		return key;
	}

	@SuppressWarnings("unchecked")
	@Override
	public V get() {
		Object value = bucket.get(getKey());
		if (value == null) {
			return null;
		}
		return (V) converter.convert(value, bucketKeyTypeDescriptor);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void set(Object value) {
		V target = (V) converter.convert(value, bucketValueTypeDescriptor);
		bucket.upsert(getKey(), target);
	}

	@Override
	public boolean isReadable() {
		return bucket.exists(getKey());
	}

	@Override
	public PropertyAccessor rename(@NonNull String name) {
		return PropertyAccessor.super.rename(name);
	}
}
