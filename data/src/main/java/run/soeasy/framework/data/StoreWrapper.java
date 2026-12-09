package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
public interface StoreWrapper<W extends Store> extends Store, Wrapper<W> {
	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		return getSource().delete(dataDescriptor);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		return getSource().insert(dataDescriptor);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		return getSource().query(dataDescriptor);
	}

	@Override
	default <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		return getSource().queryAll(dataDescriptor);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		return getSource().update(dataDescriptor);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchDelete(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return getSource().batchDelete(batch);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchInsert(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return getSource().batchInsert(batch);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return getSource().batchQuery(batch);
	}

	@Override
	default <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchUpdate(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return getSource().batchUpdate(batch);
	}
}
