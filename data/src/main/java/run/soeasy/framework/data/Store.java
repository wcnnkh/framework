package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public interface Store {
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchDelete(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::delete));
	}

	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchInsert(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::insert));
	}

	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return batch.flatMap((dataDescriptor) -> query(dataDescriptor).stream());
	}

	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchUpdate(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	<T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor);

	<T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor);

	<T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor);

	<T extends AccessibleDescriptor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor);

	<T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor);
}
