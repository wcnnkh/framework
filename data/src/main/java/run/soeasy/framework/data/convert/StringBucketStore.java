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
import run.soeasy.framework.data.DataResult;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.RegionBucket;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.cache.DataKeyResolver;

@RequiredArgsConstructor
public class StringBucketStore implements Store {
	@NonNull
	private final RegionBucket<String, String, Bucket<String, String>> bucket;
	@NonNull
	private final DataKeyResolver dataKeyResolver;
	@NonNull
	private final Converter converter;

	private <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> Bucket<String, Bucket<String, String>> getRegionBucket(
			DataDescriptor<T, E> dataDescriptor) {
		String regionKey = this.dataKeyResolver.resolveRegion(dataDescriptor);
		Bucket<String, Bucket<String, String>> regionBucket = this.bucket.query(regionKey);
		return regionBucket;
	}

	private <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Bucket<String, String> getBucket(
			DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataDescriptor);
		String dataKey = this.dataKeyResolver.resolveKey(dataDescriptor);
		Bucket<String, String> dataBucket = regionBucket.query(dataKey);
		return dataBucket;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DataBucket<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchDelete(dataBucket.keys());
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DataBucket<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchInsert(dataBucket.queryAll());
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		return DataResult.of(Streamable.singleton(new BucketPropertyMapping<>(dataDescriptor, bucket,
				TypeDescriptor.valueOf(String.class), TypeDescriptor.valueOf(String.class), this.converter)));
	}

	@Override
	public <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, Bucket<String, String>> regionBucket = getRegionBucket(dataDescriptor);
		return DataResult.of(regionBucket.queryAll().map((keyValues) -> {
			Bucket<String, String> bucket = keyValues.getValue();
			return new BucketPropertyMapping<>(dataDescriptor, bucket, TypeDescriptor.valueOf(String.class),
					TypeDescriptor.valueOf(String.class), this.converter);
		}));
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Bucket<String, String> bucket = getBucket(dataDescriptor);
		Bucket<String, String> dataBucket = new DataBucket<>(TypeDescriptor.valueOf(String.class),
				TypeDescriptor.valueOf(String.class), dataDescriptor, this.converter);
		return bucket.batchUpdate(dataBucket.queryAll());
	}

}
