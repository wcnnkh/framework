package run.soeasy.framework.data.entity;

import lombok.NonNull;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface EntityOperationsWrapper<W extends EntityOperations> extends EntityOperations, Wrapper<W> {
	@Override
	default <T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return getSource().delete(entityClass, entity);
	}

	@Override
	default <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return getSource().insert(entityClass, entity);
	}

	@Override
	default <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		return getSource().query(entityClass, entity, typeDescriptor);
	}

	@Override
	default <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		return getSource().queryAll(entityClass, typeDescriptor);
	}

	@Override
	default <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return getSource().update(entityClass, entity);
	}

	@Override
	default <T> Signal batchDelete(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return getSource().batchDelete(entityClass, entities);
	}

	@Override
	default <T> Signal batchInsert(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return getSource().batchInsert(entityClass, entities);
	}

	@Override
	default <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return EntityOperations.super.batchQuery(entityClass, entities);
	}

	@Override
	default <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities,
			@NonNull TypeDescriptor typeDescriptor) {
		return getSource().batchQuery(entityClass, entities, typeDescriptor);
	}

	@Override
	default <T> Signal batchUpdate(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return getSource().batchUpdate(entityClass, entities);
	}

	@Override
	default <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return getSource().query(entityClass, entity);
	}

	@Override
	default <T> Streamable<T> query(@NonNull T entity) {
		return getSource().query(entity);
	}

	@Override
	default Signal delete(@NonNull Object entity) {
		return getSource().delete(entity);
	}

	@Override
	default Signal insert(@NonNull Object entity) {
		return getSource().insert(entity);
	}

	@Override
	default <T> Streamable<T> queryAll(@NonNull Class<T> entityClass) {
		return getSource().queryAll(entityClass);
	}

	@Override
	default Signal update(@NonNull Object entity) {
		return getSource().update(entity);
	}
}
