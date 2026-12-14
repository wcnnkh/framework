package run.soeasy.framework.data.entity;

import lombok.NonNull;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

class IgnoreEntityOperations implements EntityOperations {
	static final IgnoreEntityOperations INSTANCE = new IgnoreEntityOperations();
	
	@Override
	public <T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return Signal.success();
	}

	@Override
	public <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return Signal.success();
	}

	@Override
	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		return Streamable.empty();
	}

	@Override
	public <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		return Streamable.empty();
	}

	@Override
	public <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return Signal.success();
	}

	@Override
	public <T> Signal batchDelete(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.success();
	}

	@Override
	public <T> Signal batchInsert(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.success();
	}

	@Override
	public <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Streamable.empty();
	}

	@Override
	public <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities,
			@NonNull TypeDescriptor typeDescriptor) {
		return Streamable.empty();
	}

	@Override
	public <T> Signal batchUpdate(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.success();
	}

	@Override
	public Signal delete(@NonNull Object entity) {
		return Signal.success();
	}

	@Override
	public Signal insert(@NonNull Object entity) {
		return Signal.success();
	}

	@Override
	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return Streamable.empty();
	}

	@Override
	public <T> Streamable<T> query(@NonNull T entity) {
		return Streamable.empty();
	}

	@Override
	public <T> Streamable<T> queryAll(@NonNull Class<T> entityClass) {
		return Streamable.empty();
	}
}
