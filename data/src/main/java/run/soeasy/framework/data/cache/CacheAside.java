package run.soeasy.framework.data.cache;

import java.util.concurrent.locks.Lock;

import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.StoreNode;

public class CacheAside<W extends Store> extends StoreNode<W> {
	private final boolean writeCacheOnMutate;
	private final LockFactory lockFactory;
	private final DataKeyResolver dataKeyResolver;
	private final boolean cacheAside;
	private final boolean cacheMissSentinel;

	public CacheAside(@NonNull W source, @NonNull W parent, boolean cacheAside, boolean writeCacheOnMutate) {
		super(source, parent);
		this.writeCacheOnMutate = writeCacheOnMutate;
		this.cacheAside = cacheAside;
		this.lockFactory = null;
		this.dataKeyResolver = null;
		this.cacheMissSentinel = false;
	}

	public CacheAside(@NonNull W source, @NonNull W parent, boolean cacheAside, boolean writeCacheOnMutate,
			@NonNull LockFactory lockFactory, @NonNull DataKeyResolver dataKeyResolver, boolean cacheMissSentinel) {
		super(source, parent);
		this.cacheAside = cacheAside;
		this.writeCacheOnMutate = writeCacheOnMutate;
		this.lockFactory = lockFactory;
		this.dataKeyResolver = dataKeyResolver;
		this.cacheMissSentinel = cacheMissSentinel;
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
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataDescriptor) {
		Signal signal = getParent().delete(dataDescriptor).sync();
		if (signal.isSuccess()) {
			getSource().delete(dataDescriptor);
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataDescriptor) {
		Signal signal = getParent().insert(dataDescriptor).sync();
		if (signal.isSuccess()) {
			if (writeCacheOnMutate) {
				getSource().insert(dataDescriptor);
			} else {
				getSource().delete(dataDescriptor);
			}
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataDescriptor) {
		Streamable<PropertyMapping<PropertyAccessor>> resultSet = super.query(dataDescriptor);
		if (lockFactory != null && dataKeyResolver != null && resultSet.isEmpty()) {
			if (!cacheAside) {
				return getParent().query(dataDescriptor);
			}
			Lock lock = lockFactory.getLock(getClass().getSimpleName() + ":"
					+ dataKeyResolver.resolveRegion(dataDescriptor) + dataKeyResolver.resolveKey(dataDescriptor));
			try {
				lock.lock();
				resultSet = getSource().query(dataDescriptor);
				if (resultSet.isEmpty()) {
					resultSet = getParent().query(dataDescriptor);
					if (resultSet.isEmpty()) {
						if (cacheMissSentinel) {
							// 保存空数据
							getSource().insert(new AbsentDataDescriptor<>(dataDescriptor));
						}
					} else {
						Streamable<DataMapping<FieldAccessor>> cache = resultSet
								.map((properties) -> dataDescriptor.bindAccessor(properties));
						getSource().batchInsert(cache);
					}
				}
			} finally {
				lock.unlock();
			}
		}
		return resultSet;
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataDescriptor) {
		Signal signal = getParent().update(dataDescriptor).sync();
		if (signal.isSuccess()) {
			if (writeCacheOnMutate) {
				getSource().update(dataDescriptor);
			} else {
				getSource().delete(dataDescriptor);
			}
		}
		return signal;
	}
}
