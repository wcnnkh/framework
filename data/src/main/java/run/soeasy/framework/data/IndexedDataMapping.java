package run.soeasy.framework.data;

import java.util.Collection;
import java.util.function.Supplier;

import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.mapping.property.IndexedPropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public class IndexedDataMapping<E extends FieldDescriptor, W extends DataMapping<E>>
		extends IndexedPropertyMapping<E, W> implements DataMappingWrapper<E, W> {
	private static final long serialVersionUID = 1L;

	public IndexedDataMapping(W source, Supplier<? extends Collection<KeyValue<String, E>>> collectionFactory) {
		super(source, collectionFactory);
	}

	@Override
	public Streamable<E> elements() {
		return source.elements();
	}

	@Override
	public DataMapping<E> reload() {
		return isReloadable() ? new IndexedDataMapping<>(source, collectionFactory) : this;
	}

	@Override
	public W getSource() {
		return source;
	}
}
