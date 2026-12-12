package run.soeasy.framework.data.cache;

import java.util.concurrent.locks.Lock;

import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.DataResult;
import run.soeasy.framework.data.FieldDescriptor;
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
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchDelete(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::delete));
	}

	@Override
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchInsert(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::insert));
	}

	@Override
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return batch.flatMap((dataDescriptor) -> query(dataDescriptor).stream());
	}

	@Override
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchUpdate(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Signal signal = getParent().delete(dataDescriptor).sync();
		if (signal.isSuccess()) {
			getSource().delete(dataDescriptor);
		}
		return signal;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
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
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		DataResult<PropertyMapping<PropertyAccessor>> resultSet = super.query(dataDescriptor);
		if (lockFactory != null && dataKeyResolver != null && !resultSet.hasPayload()) {
			if (!cacheAside) {
				return getParent().query(dataDescriptor);
			}
			Lock lock = lockFactory.getLock(getClass().getSimpleName() + ":"
					+ dataKeyResolver.resolveRegion(dataDescriptor) + dataKeyResolver.resolveKey(dataDescriptor));
			try {
				lock.lock();
				resultSet = getSource().query(dataDescriptor);
				if (!resultSet.hasPayload()) {
					resultSet = getParent().query(dataDescriptor);
					if (resultSet.hasPayload()) {
						Streamable<DataDescriptor<PropertyAccessor, FieldDescriptor<PropertyAccessor>>> cache = resultSet
								.map((properties) -> dataDescriptor.bindProperties(properties));
						getSource().batchInsert(cache);
					} else {
						if (cacheMissSentinel) {
							// 保存空数据
							getSource().insert(new AbsentDataDescriptor<>(dataDescriptor));
						}
					}
				}
			} finally {
				lock.unlock();
			}
		}
		return resultSet;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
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
