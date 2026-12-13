package run.soeasy.framework.data.convert;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.Bucket;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.RegionBucket;
import run.soeasy.framework.data.RegionRule;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.cache.DataKeyResolver;

@RequiredArgsConstructor
public class StringBucketStoreTemplate implements Store {
	@NonNull
	private final RegionBucket<String, String, Bucket<String, String>> bucket;
	@NonNull
	private final DataKeyResolver dataKeyResolver;
	@NonNull
	private final Converter converter;

	public StringBucketStoreTemplate(@NonNull Bucket<String, String> bucket, @NonNull String token,
			@NonNull DataKeyResolver dataKeyResolver, @NonNull Converter converter) {
		this(bucket.region(RegionRule.token(token)).region(RegionRule.token(token)), dataKeyResolver, converter);
	}

	private <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> Bucket<String, Bucket<String, String>> getRegionBucket(
			DataDescriptor<T, E> dataDescriptor) {
		String regionKey = this.dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, Bucket<String, String>> regionBucket = this.bucket.get(regionKey);
		return regionBucket;
	}

	private <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Bucket<String, String> getBucket(
			DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataDescriptor);
		String dataKey = this.dataKeyResolver.resolveKey(dataDescriptor);
		Bucket<String, String> dataBucket = regionBucket.get(dataKey);
		return dataBucket;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchDelete(dataBucket.keys());
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchInsert(dataBucket.queryAll());
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		// 用这种方式来判断是否存在值，如果直接用exists，但实现用的是region升级上来的会导致扫描
		if (!dataDescriptor.getFields().filter((field) -> field.isPrimaryKey())
				.anyMatch((field) -> bucket.exists(field.getName()))) {
			return Streamable.empty();
		}

		return Streamable.singleton(new BucketPropertyMapping<>(dataDescriptor, bucket,
				TypeDescriptor.valueOf(String.class), TypeDescriptor.valueOf(String.class), this.converter));
	}

	@Override
	public <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataDescriptor);
		return regionBucket.queryAll().map((keyValues) -> {
			Bucket<String, String> bucket = keyValues.getValue();
			return new BucketPropertyMapping<>(dataDescriptor, bucket, TypeDescriptor.valueOf(String.class),
					TypeDescriptor.valueOf(String.class), this.converter);
		});
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchUpdate(dataBucket.queryAll());
	}

}
