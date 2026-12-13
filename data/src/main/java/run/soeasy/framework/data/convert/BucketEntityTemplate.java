package run.soeasy.framework.data.convert;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.Bucket;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.EntityDataMapper;
import run.soeasy.framework.data.EntityOperations;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.RegionBucket;
import run.soeasy.framework.data.cache.DataKeyResolver;

@RequiredArgsConstructor
public class BucketEntityTemplate<V> implements EntityOperations {
	@NonNull
	private final RegionBucket<String, String, V> regionBucket;
	@NonNull
	private final TypeDescriptor bucketValueTypeDescriptor;
	@NonNull
	private final Converter converter;
	@NonNull
	private final EntityDataMapper entityDataMapper;
	@NonNull
	private final DataKeyResolver dataKeyResolver;

	@Override
	public <T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> dataDescriptor = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
		String regionKey = dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String entityKey = dataKeyResolver.resolveKey(dataDescriptor);
		return bucket.delete(entityKey);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> dataDescriptor = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
		String regionKey = dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataDescriptor);
		V value = (V) converter.convert(entity, bucketValueTypeDescriptor);
		return bucket.insert(key, value);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> dataDescriptor = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
		String regionKey = dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataDescriptor);
		if (!bucket.exists(key)) {
			return Streamable.empty();
		}

		V value = bucket.get(key);
		return Streamable.singleton((T) converter.convert(value, typeDescriptor));
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		DataDescriptor<AccessibleDescriptor, FieldDescriptor<AccessibleDescriptor>> dataDescriptor = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass));
		String regionKey = dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		return bucket.queryAll().map((keyValue) -> (T) converter.convert(keyValue.getValue(), typeDescriptor));
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> dataDescriptor = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
		String regionKey = dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataDescriptor);
		V value = (V) converter.convert(entity, bucketValueTypeDescriptor);
		return bucket.update(key, value);
	}

}
