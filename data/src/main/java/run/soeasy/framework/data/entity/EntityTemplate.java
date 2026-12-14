package run.soeasy.framework.data.entity;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.Store;

@Getter
@RequiredArgsConstructor
public class EntityTemplate implements EntityOperations {
	@NonNull
	private final EntityDataMapper entityDataMapper;
	@NonNull
	private final Store store;

	public <T> Signal batchDelete(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return store.batchDelete(entities
				.map((entity) -> entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity)));
	}

	public <T> Signal batchInsert(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return store.batchInsert(entities
				.map((entity) -> entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity)));
	}

	public <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities,
			@NonNull TypeDescriptor typeDescriptor) {
		return store.batchQuery(entities.map((entity) -> entityDataMapper.toDataDescriptor(typeDescriptor, entity)))
				.map((properties) -> entityClass.cast(entityDataMapper.toEntity(typeDescriptor, properties)));
	}

	public <T> Signal batchUpdate(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return store.batchUpdate(entities
				.map((entity) -> entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity)));
	}

	public <T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return store.delete(entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity));
	}

	public <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return store.insert(entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity));
	}

	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		return store.query(entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity))
				.map((properties) -> entityClass.cast(entityDataMapper.toEntity(typeDescriptor, properties)));
	}

	public <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		return store.queryAll(entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass)))
				.map((properties) -> entityClass.cast(entityDataMapper.toEntity(typeDescriptor, properties)));
	}

	public <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return store.update(entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity));
	}
}
