package run.soeasy.framework.data.cache;

import java.util.function.Function;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Dispatcher;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.StoreNode;

public class WriteBack<W extends Store> extends StoreNode<W> {
	private final Dispatcher<WriteBackMessage> dispatcher;

	public WriteBack(@NonNull W source, @NonNull W parent, @NonNull Dispatcher<WriteBackMessage> dispatcher) {
		super(source, parent);
		this.dispatcher = dispatcher;
		dispatcher.registerListener((message) -> {
			Signal signal;
			switch (message.getType()) {
			case UPDATE:
				signal = getParent().update(message.getBody());
				break;
			case INSERT:
				signal = getParent().insert(message.getBody());
				break;
			case DELETE:
				signal = getParent().delete(message.getBody());
				break;
			default:
				signal = Signal.failure();
				break;
			}

			if (!signal.sync().isSuccess()) {
				throw new RuntimeException("WriteBack 底层源回写执行失败, signal:" + signal, signal.listenable().cause());
			}
		});
	}

	@Override
	public final <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataMapping<E>> batch) {
		return batch.flatMap((dataDescriptor) -> query(dataDescriptor).stream());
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
	public final <E extends FieldAccessor> Signal batchUpdate(@NonNull Streamable<DataMapping<E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		Signal signal = super.update(dataMapping).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.UPDATE,
					dataMapping.reproject((stream) -> stream.map(Function.identity()))));
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		Signal signal = super.insert(dataMapping).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.INSERT,
					dataMapping.reproject((stream) -> stream.map(Function.identity()))));
		}
		return signal;
	}

	@Override
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		Signal signal = super.delete(dataMapping).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.DELETE,
					dataMapping.reproject((stream) -> stream.map(Function.identity()))));
		}
		return signal;
	}
}
