package run.soeasy.framework.data.cache;

import java.util.concurrent.locks.Lock;
import java.util.function.Function;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.core.exchange.Dispatcher;
import run.soeasy.framework.core.exchange.Listener;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.StoreNode;
import run.soeasy.framework.data.bloom.RemovableBloomFilter;

@Getter
public class CacheStoreTemplate<W extends Store> extends StoreNode<W>
		implements Listener<WriteBackMessage<DataMapping<FieldAccessor>>> {
	@NonNull
	private final RemovableBloomFilter<String> bloomFilter;
	@NonNull
	private final DataKeyResolver dataKeyResolver;
	@NonNull
	private final LockFactory lockFactory;
	@NonNull
	private final Dispatcher<WriteBackMessage<DataMapping<FieldAccessor>>> writeBackDispatcher;

	public CacheStoreTemplate(@NonNull W source, @NonNull W parent,
			@NonNull RemovableBloomFilter<String> bloomFilter, @NonNull DataKeyResolver dataKeyResolver,
			@NonNull LockFactory lockFactory,
			@NonNull Dispatcher<WriteBackMessage<DataMapping<FieldAccessor>>> writeBackDispatcher) {
		super(source, parent);
		this.bloomFilter = bloomFilter;
		this.dataKeyResolver = dataKeyResolver;
		this.lockFactory = lockFactory;
		this.writeBackDispatcher = writeBackDispatcher;
		writeBackDispatcher.registerListener(this);
	}

	@Override
	public void accept(@NonNull WriteBackMessage<DataMapping<FieldAccessor>> source) {
		switch (source.getType()) {
		case UPDATE:
			getParent().update(source.getBody()).listenable().join();
			break;
		case DELETE:
			getParent().delete(source.getBody()).listenable().join();
			break;
		case INSERT:
			getParent().insert(source.getBody()).listenable().join();
			break;
		default:
			break;
		}
	}

	@Override
	public final <E extends FieldAccessor> Signal batchDelete(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::delete));
	}

	@Override
	public final <E extends FieldAccessor> Signal batchInsert(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::insert));
	}

	@Override
	public final <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataMapping<E>> batch) {
		return batch.flatMap((dataDescriptor) -> query(dataDescriptor).stream());
	}

	@Override
	public final <E extends FieldAccessor> Signal batchUpdate(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	@Override
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		Signal signal = getSource().delete(dataMapping).sync();
		if (signal.isSuccess()) {
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			try {
				signal = writeBackDispatcher.publish(new WriteBackMessage<>(WriteBackType.DELETE, dataKey,
						dataMapping.reproject((stream) -> stream.map(Function.identity()))));
			} finally {
				bloomFilter.remove(dataKey);
			}
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		Signal signal = getSource().insert(dataMapping).sync();
		if (signal.isSuccess()) {
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			try {
				signal = writeBackDispatcher.publish(new WriteBackMessage<>(WriteBackType.INSERT, dataKey,
						dataMapping.reproject((stream) -> stream.map(Function.identity()))));
			} finally {
				bloomFilter.put(dataKey);
			}
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataDescriptor) {
		Streamable<PropertyMapping<PropertyAccessor>> resultSet = getSource().query(dataDescriptor);
		if (!resultSet.isEmpty()) {
			return resultSet;
		}

		String dataKey = dataKeyResolver.resolveKey(dataDescriptor);
		if (!bloomFilter.test(dataKey)) {
			return Streamable.empty();
		}

		Lock lock = lockFactory.getLock(getClass().getSimpleName() + "@" + dataKey);
		try {
			lock.lock();
			resultSet = getSource().query(dataDescriptor);
			if (resultSet.isEmpty()) {
				resultSet = getParent().query(dataDescriptor);
				if (!resultSet.isEmpty()) {
					Streamable<DataMapping<FieldAccessor>> cache = resultSet
							.map((properties) -> dataDescriptor.bindAccessor(properties));
					Signal signal = getSource().batchInsert(cache);
					if (signal.sync().isSuccess()) {
						bloomFilter.put(dataKey);
					}
				}
			}
		} finally {
			lock.unlock();
		}
		return resultSet;
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		Signal signal = getSource().update(dataMapping).sync();
		if (signal.isSuccess()) {
			String dataKey = dataKeyResolver.resolveKey(dataMapping);
			signal = writeBackDispatcher.publish(new WriteBackMessage<>(WriteBackType.UPDATE, dataKey,
					dataMapping.reproject((stream) -> stream.map(Function.identity()))));
		}
		return signal;
	}
}
