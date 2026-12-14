package run.soeasy.framework.data;

import java.util.Collection;
import java.util.Map;
import java.util.function.Supplier;

import run.soeasy.framework.core.mapping.property.MultiMappedPropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public class MultiMappedDataMapping<E extends FieldDescriptor, W extends DataMapping<E>>
		extends MultiMappedPropertyMapping<E, W> implements DataMappingWrapper<E, W> {

	private static final long serialVersionUID = 1L;

	public MultiMappedDataMapping(W source, Supplier<Map<String, Collection<E>>> mapFactory,
			Supplier<Collection<E>> collectionFactory) {
		super(source, mapFactory, collectionFactory);
	}

	@Override
	public DataMapping<E> reload() {
		return isReloadable() ? new MultiMappedDataMapping<>(source, mapFactory, collectionFactory) : this;
	}

	@Override
	public Streamable<E> elements() {
		return source.elements();
	}
}
