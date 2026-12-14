package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public interface Store {
	static Store ignore() {
		return IgnoreStore.INSTANCE;
	}

	default <E extends FieldAccessor> Signal batchDelete(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::delete));
	}

	default <E extends FieldAccessor> Signal batchInsert(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::insert));
	}

	default <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataMapping<E>> batch) {
		return batch.flatMap((dataMapping) -> query(dataMapping).stream());
	}

	default <E extends FieldAccessor> Signal batchUpdate(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	<E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(@NonNull DataMapping<E> dataMapping);

	<E extends FieldDescriptor> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping);
}
