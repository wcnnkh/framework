package run.soeasy.framework.data.convert;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.kv.Bucket;

@Getter
@RequiredArgsConstructor
public class BucketPropertyMapping<K, V, E extends FieldDescriptor> implements PropertyMapping<PropertyAccessor> {
	@NonNull
	private final DataMapping<E> dataMapping;
	@NonNull
	private final Bucket<K, V> bucket;
	@NonNull
	private final TypeDescriptor bucketKeyTypeDescriptor;
	@NonNull
	private final TypeDescriptor bucketValueTypeDescriptor;
	@NonNull
	private final Converter converter;

	@Override
	public Streamable<PropertyAccessor> elements() {
		return dataMapping.elements().map((field) -> new BucketPropertyAccessor<>(field, bucket,
				bucketKeyTypeDescriptor, bucketValueTypeDescriptor, converter));
	}
}
