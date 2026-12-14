package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

class IgnoreStore implements Store {
	static final IgnoreStore INSTANCE = new IgnoreStore();

	@Override
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		return Signal.success();
	}

	@Override
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		return Signal.success();
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataMapping) {
		return Streamable.empty();
	}

	@Override
	public <E extends FieldDescriptor> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataMapping<E> dataMapping) {
		return Streamable.empty();
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		return Signal.success();
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataMapping<E>> batch) {
		return Streamable.empty();
	}

	@Override
	public <E extends FieldAccessor> Signal batchDelete(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.success();
	}

	@Override
	public <E extends FieldAccessor> Signal batchInsert(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.success();
	}

	@Override
	public <E extends FieldAccessor> Signal batchUpdate(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.success();
	}
}
