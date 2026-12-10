package run.soeasy.framework.data.cache;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.data.BucketRegion;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.DataResult;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.Store;

@RequiredArgsConstructor
public class BucketStore implements Store {
	@NonNull
	private final BucketRegion<String, String> bucket;
	@NonNull
	private final DataKeyResolver dataKeyResolver;

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

}
