package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapped;

class RenamedFieldDescriptor<W extends FieldDescriptor> extends Wrapped<W> implements FieldDescriptorWrapper<W> {
	private final String name;

	public RenamedFieldDescriptor(@NonNull W source, String name) {
		super(source);
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public FieldDescriptor rename(@NonNull String name) {
		return new RenamedFieldDescriptor<>(getSource(), name);
	}
}
