package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
public interface StoreWrapper<W extends Store> extends Store, Wrapper<W> {

	@Override
	default <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		return getSource().delete(dataMapping);
	}

	@Override
	default <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		return getSource().insert(dataMapping);
	}

	@Override
	default <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataMapping) {
		return getSource().query(dataMapping);
	}

	@Override
	default <E extends FieldDescriptor> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataMapping<E> dataMapping) {
		return getSource().queryAll(dataMapping);
	}

	@Override
	default <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		return getSource().update(dataMapping);
	}

	@Override
	default <E extends FieldAccessor> Signal batchDelete(@NonNull Streamable<DataMapping<E>> batch) {
		return getSource().batchDelete(batch);
	}

	@Override
	default <E extends FieldAccessor> Signal batchInsert(@NonNull Streamable<DataMapping<E>> batch) {
		return getSource().batchInsert(batch);
	}

	@Override
	default <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataMapping<E>> batch) {
		return getSource().batchQuery(batch);
	}

	@Override
	default <E extends FieldAccessor> Signal batchUpdate(@NonNull Streamable<DataMapping<E>> batch) {
		return getSource().batchUpdate(batch);
	}
}
