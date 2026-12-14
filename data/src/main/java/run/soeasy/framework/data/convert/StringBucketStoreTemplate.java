package run.soeasy.framework.data.convert;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.Converter;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.kv.Bucket;
import run.soeasy.framework.data.kv.RegionBucket;
import run.soeasy.framework.data.kv.RegionRule;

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

	private <E extends FieldDescriptor> Bucket<String, Bucket<String, String>> getRegionBucket(
			DataMapping<E> dataMapping) {
		String regionKey = this.dataKeyResolver.resolveRegion(dataMapping);
		Bucket<String, Bucket<String, String>> regionBucket = this.bucket.get(regionKey);
		return regionBucket;
	}

	private <E extends FieldAccessor> Bucket<String, String> getBucket(DataMapping<E> dataMapping) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataMapping);
		String dataKey = this.dataKeyResolver.resolveKey(dataMapping);
		Bucket<String, String> dataBucket = regionBucket.get(dataKey);
		return dataBucket;
	}

	@Override
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		Bucket<String, String> bucket = getBucket(dataMapping);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataMapping, this.converter);
		return bucket.batchDelete(dataBucket.keys());
	}

	@Override
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		Bucket<String, String> bucket = getBucket(dataMapping);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataMapping, this.converter);
		return bucket.batchInsert(dataBucket.queryAll());
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataMapping) {
		Bucket<String, String> bucket = getBucket(dataMapping);
		// 用这种方式来判断是否存在值，如果直接用exists，但实现用的是region升级上来的会导致扫描
		if (!dataMapping.elements().filter((field) -> field.isPrimaryKey())
				.anyMatch((field) -> bucket.exists(field.getName()))) {
			return Streamable.empty();
		}

		return Streamable.singleton(new BucketPropertyMapping<>(dataMapping, bucket,
				TypeDescriptor.valueOf(String.class), TypeDescriptor.valueOf(String.class), this.converter));
	}

	@Override
	public <E extends FieldDescriptor> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataMapping<E> dataMapping) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataMapping);
		return regionBucket.queryAll().map((keyValues) -> {
			Bucket<String, String> bucket = keyValues.getValue();
			return new BucketPropertyMapping<>(dataMapping, bucket, TypeDescriptor.valueOf(String.class),
					TypeDescriptor.valueOf(String.class), this.converter);
		});
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		Bucket<String, String> bucket = getBucket(dataMapping);
		Bucket<String, String> dataBucket = new DescriptorBucketAdapter<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataMapping, this.converter);
		return bucket.batchUpdate(dataBucket.queryAll());
	}

}
