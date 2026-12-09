package run.soeasy.framework.data.policy;

import java.util.function.Function;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Dispatcher;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;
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
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Streamable<PropertyMapping<PropertyAccessor>> batchQuery(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return batch.flatMap((dataDescriptor) -> query(dataDescriptor).stream());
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
	public final <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal batchUpdate(
			@NonNull Streamable<DataDescriptor<T, E>> batch) {
		return Signal.batch(batch.map(this::update));
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Signal signal = super.update(dataDescriptor).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.UPDATE,
					dataDescriptor.map((field) -> field.map(Function.identity()))));
		}
		return signal;
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Signal signal = super.insert(dataDescriptor).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.INSERT,
					dataDescriptor.map((field) -> field.map(Function.identity()))));
		}
		return signal;

	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Signal signal = super.delete(dataDescriptor).sync();
		if (signal.isSuccess()) {
			dispatcher.publish(new WriteBackMessage(WriteBackType.DELETE,
					dataDescriptor.map((field) -> field.map(Function.identity()))));
		}
		return signal;
	}
}
