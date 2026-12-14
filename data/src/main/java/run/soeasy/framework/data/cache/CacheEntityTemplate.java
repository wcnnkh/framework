package run.soeasy.framework.data.cache;

import java.util.concurrent.locks.Lock;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.TypedValue;
import run.soeasy.framework.core.exchange.Dispatcher;
import run.soeasy.framework.core.exchange.Listener;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.bloom.RemovableBloomFilter;
import run.soeasy.framework.data.entity.EntityDataMapper;
import run.soeasy.framework.data.entity.EntityOperations;
import run.soeasy.framework.data.entity.EntityOperationsNode;

@Getter
public class CacheEntityTemplate<W extends EntityOperations> extends EntityOperationsNode<W>
		implements Listener<WriteBackMessage<TypedValue>> {
	@NonNull
	private final RemovableBloomFilter<String> bloomFilter;
	@NonNull
	private final DataKeyResolver dataKeyResolver;
	@NonNull
	private final EntityDataMapper entityDataMapper;
	@NonNull
	private final LockFactory lockFactory;
	@NonNull
	private final Dispatcher<WriteBackMessage<TypedValue>> writeBackDispatcher;

	public CacheEntityTemplate(@NonNull W source, @NonNull W parent,
			@NonNull RemovableBloomFilter<String> bloomFilter, @NonNull EntityDataMapper entityDataMapper,
			@NonNull LockFactory lockFactory, @NonNull DataKeyResolver dataKeyResolver,
			@NonNull Dispatcher<WriteBackMessage<TypedValue>> writeBackDispatcher) {
		super(source, parent);
		this.bloomFilter = bloomFilter;
		this.entityDataMapper = entityDataMapper;
		this.dataKeyResolver = dataKeyResolver;
		this.lockFactory = lockFactory;
		this.writeBackDispatcher = writeBackDispatcher;
		writeBackDispatcher.registerListener(this);
	}

	@Override
	public void accept(@NonNull WriteBackMessage<TypedValue> source) {
		Class<?> entityClass = source.getBody().getReturnTypeDescriptor().getType();
		Object entity = source.getBody().get();
		switch (source.getType()) {
		case UPDATE:
			getParent().update(entityClass, entity).listenable().join();
			break;
		case DELETE:
			getParent().delete(entityClass, entity).listenable().join();
			break;
		case INSERT:
			getParent().insert(entityClass, entity).listenable().join();
			break;
		default:
			break;
		}
	}

	@Override
	public final <T> Signal batchDelete(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return super.batchDelete(entityClass, entities);
	}

	@Override
	public final <T> Signal batchInsert(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return super.batchInsert(entityClass, entities);
	}

	@Override
	public final <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass,
			@NonNull Streamable<T> entities) {
		return super.batchQuery(entityClass, entities);
	}

	@Override
	public final <T> Streamable<T> batchQuery(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities,
			@NonNull TypeDescriptor typeDescriptor) {
		return super.batchQuery(entityClass, entities, typeDescriptor);
	}

	@Override
	public final <T> Signal batchUpdate(@NonNull Class<? extends T> entityClass, @NonNull Streamable<T> entities) {
		return super.batchUpdate(entityClass, entities);
	}

	@Override
	public <T> Signal delete(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		Signal signal = getSource().delete(entityClass, entity);
		if (signal.isSuccess()) {
			DataMapping<FieldAccessor> dataMapping = entityDataMapper
					.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			writeBackDispatcher.publish(new WriteBackMessage<TypedValue>(WriteBackType.DELETE, dataKey,
					TypedValue.of(entity, TypeDescriptor.valueOf(entityClass))));
		}
		return signal;
	}

	@Override
	public final Signal delete(@NonNull Object entity) {
		return super.delete(entity);
	}

	@Override
	public <T> Signal insert(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		Signal signal = getSource().insert(entityClass, entity);
		if (signal.isSuccess()) {
			DataMapping<FieldAccessor> dataMapping = entityDataMapper
					.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			try {
				writeBackDispatcher.publish(new WriteBackMessage<TypedValue>(WriteBackType.INSERT, dataKey,
						TypedValue.of(entity, TypeDescriptor.valueOf(entityClass))));
			} finally {
				bloomFilter.put(dataKey);
			}
		}
		return signal;
	}

	@Override
	public final Signal insert(@NonNull Object entity) {
		return super.insert(entity);
	}

	@Override
	public final <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		return super.query(entityClass, entity);
	}

	@Override
	public <T> Streamable<T> query(@NonNull Class<? extends T> entityClass, @NonNull T entity,
			@NonNull TypeDescriptor typeDescriptor) {
		Streamable<T> elements = getSource().query(entityClass, entity, typeDescriptor);
		if (!elements.isEmpty()) {
			return elements;
		}

		DataMapping<FieldAccessor> dataMapping = entityDataMapper.toDataDescriptor(TypeDescriptor.valueOf(entityClass),
				entity);
		String dataKey = dataKeyResolver.resolveKey(dataMapping);
		if (!bloomFilter.test(dataKey)) {
			return Streamable.empty();
		}

		Lock lock = lockFactory.getLock(getClass().getSimpleName() + "@" + dataKey);
		try {
			lock.lock();
			elements = getSource().query(entityClass, entity, typeDescriptor);
			if (elements.isEmpty()) {
				elements = getParent().query(entityClass, entity, typeDescriptor);
				if (!elements.isEmpty()) {
					Signal signal = getSource().batchInsert(entityClass, elements);
					if (signal.sync().isSuccess()) {
						bloomFilter.put(dataKey);
					}
				}
			}
		} finally {
			lock.unlock();
		}
		return elements;
	}

	@Override
	public final <T> Streamable<T> query(@NonNull T entity) {
		return super.query(entity);
	}

	@Override
	public final <T> Streamable<T> queryAll(@NonNull Class<T> entityClass) {
		return super.queryAll(entityClass);
	}

	@Override
	public final <T> Streamable<T> queryAll(@NonNull Class<T> entityClass, @NonNull TypeDescriptor typeDescriptor) {
		return super.queryAll(entityClass, typeDescriptor);
	}

	@Override
	public <T> Signal update(@NonNull Class<? extends T> entityClass, @NonNull T entity) {
		Signal signal = getSource().update(entityClass, entity);
		if (signal.isSuccess()) {
			DataMapping<FieldAccessor> dataMapping = entityDataMapper
					.toDataDescriptor(TypeDescriptor.valueOf(entityClass), entity);
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			writeBackDispatcher.publish(new WriteBackMessage<TypedValue>(WriteBackType.UPDATE, dataKey,
					TypedValue.of(entity, TypeDescriptor.valueOf(entityClass))));
		}
		return signal;
	}

	@Override
	public final Signal update(@NonNull Object entity) {
		return super.update(entity);
	}
}
