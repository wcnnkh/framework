package run.soeasy.framework.data.convert;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.data.Bucket;
import run.soeasy.framework.data.FieldDescriptor;

@Getter
@RequiredArgsConstructor
public class BucketPropertyAccessor<K, V, A extends AccessibleDescriptor> implements PropertyAccessor {
	@NonNull
	private final FieldDescriptor<A> fieldDescriptor;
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
					key = (K) converter.convert(fieldDescriptor.getName(), bucketKeyTypeDescriptor);
				}
			}
		}
		return key;
	}

	@Override
	public String getName() {
		return fieldDescriptor.getName();
	}

	@Override
	public TypeDescriptor getReturnTypeDescriptor() {
		return fieldDescriptor.getSource().getReturnTypeDescriptor();
	}

	@Override
	public TypeDescriptor getRequiredTypeDescriptor() {
		return fieldDescriptor.getSource().getRequiredTypeDescriptor();
	}

	@SuppressWarnings("unchecked")
	@Override
	public V get() {
		Object value = bucket.query(getKey());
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
}
