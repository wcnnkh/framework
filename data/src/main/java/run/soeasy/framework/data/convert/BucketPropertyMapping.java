package run.soeasy.framework.data.convert;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.Bucket;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;

@Getter
@RequiredArgsConstructor
public class BucketPropertyMapping<K, V, A extends AccessibleDescriptor, F extends FieldDescriptor<A>>
		implements PropertyMapping<PropertyAccessor> {
	@NonNull
	private final DataDescriptor<A, F> dataDescriptor;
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
		return dataDescriptor.getFields().map((field) -> new BucketPropertyAccessor<>(field, bucket,
				bucketKeyTypeDescriptor, bucketValueTypeDescriptor, converter));
	}
}
