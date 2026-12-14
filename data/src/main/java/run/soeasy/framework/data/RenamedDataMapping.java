package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapped;

class RenamedDataMapping<E extends FieldDescriptor, W extends DataMapping<E>> extends Wrapped<W>
		implements DataMappingWrapper<E, W> {
	private final String name;

	public RenamedDataMapping(@NonNull W source, String name) {
		super(source);
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public DataMapping<E> rename(@NonNull String name) {
		return new RenamedDataMapping<>(getSource(), name);
	}
}
