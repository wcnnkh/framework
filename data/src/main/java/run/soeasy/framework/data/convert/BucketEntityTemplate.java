package run.soeasy.framework.data.convert;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.entity.EntityDataMapper;
import run.soeasy.framework.data.entity.EntityOperations;
import run.soeasy.framework.data.kv.Bucket;
import run.soeasy.framework.data.kv.RegionBucket;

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
		DataMapping<FieldAccessor> dataMapping = entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass),
				entity);
		String regionKey = dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String entityKey = dataKeyResolver.resolveKey(dataMapping);
		return bucket.delete(entityKey);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		DataMapping<FieldAccessor> dataMapping = entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass),
				entity);
		String regionKey = dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataMapping);
		V value = (V) converter.convert(entity, bucketValueTypeDescriptor);
		return bucket.insert(key, value);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		DataMapping<FieldAccessor> dataMapping = entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass),
				entity);
		String regionKey = dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataMapping);
		if (!bucket.exists(key)) {
			return Streamable.empty();
		}

		V value = bucket.get(key);
		return Streamable.singleton((T) converter.convert(value, typeDescriptor));
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		DataMapping<FieldDescriptor> dataMapping = entityDataMapper
				.toDataDescriptor(TypeDescriptor.valueOf(entityClass));
		String regionKey = dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		return bucket.queryAll().map((keyValue) -> (T) converter.convert(keyValue.getValue(), typeDescriptor));
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		DataMapping<FieldAccessor> dataMapping = entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass),
				entity);
		String regionKey = dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, V> bucket = regionBucket.get(regionKey);
		String key = dataKeyResolver.resolveKey(dataMapping);
		V value = (V) converter.convert(entity, bucketValueTypeDescriptor);
		return bucket.update(key, value);
	}

}
