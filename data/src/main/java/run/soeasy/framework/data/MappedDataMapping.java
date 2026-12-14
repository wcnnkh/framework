package run.soeasy.framework.data;

import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;

import run.soeasy.framework.core.mapping.property.MappedPropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public class MappedDataMapping<E extends FieldDescriptor, W extends DataMapping<E>> extends MappedPropertyMapping<E, W>
		implements DataMappingWrapper<E, W> {
	private static final long serialVersionUID = 1L;

	public MappedDataMapping(W source, BinaryOperator<E> mergeFunction, Supplier<Map<String, E>> mapFactory) {
		super(source, mergeFunction, mapFactory);
	}

	@Override
	public DataMapping<E> reload() {
		return isReloadable() ? new MappedDataMapping<>(source, mergeFunction, mapFactory) : this;
	}

	@Override
	public Streamable<E> elements() {
		return source.elements();
	}

	@Override
	public W getSource() {
		return source;
	}
}
