package run.soeasy.framework.data.entity;

import lombok.NonNull;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

public interface EntityOperations {
	static EntityOperations ignore() {
		return IgnoreEntityOperations.INSTANCE;
	}

	default <T> Signal batchDelete(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.batch(entities.map((entity) -> delete(entityClass, entity)));
	}

	default <T> Signal batchInsert(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.batch(entities.map((entity) -> insert(entityClass, entity)));
	}

	default <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities,
			@NonNull TypeDescriptor typeDescriptor) {
		return entities.flatMap((entity) -> query(entityClass, entity, typeDescriptor).stream());
	}

	default <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return entities.flatMap((entity) -> query(entityClass, entity).stream());
	}

	default <T> Signal batchUpdate(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return Signal.batch(entities.map((entity) -> update(entityClass, entity)));
	}

	<T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity);

	default Signal delete(@NonNull Object entity) {
		return delete(entity.getClass(), entity);
	}

	<T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity);

	default Signal insert(@NonNull Object entity) {
		return insert(entity.getClass(), entity);
	}

	<T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor);

	default <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return query(entityClass, entity, TypeDescriptor.valueOf(entityClass));
	}

	@SuppressWarnings("unchecked")
	default <T> Streamable<T> query(@NonNull T entity) {
		return query((Class<T>) entity.getClass(), entity);
	}

	<T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor);

	default <T> Streamable<T> queryAll(@NonNull Class<T> entityClass) {
		return queryAll(entityClass, TypeDescriptor.valueOf(entityClass));
	}

	<T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity);

	default Signal update(@NonNull Object entity) {
		return update(entity.getClass(), entity);
	}
}
