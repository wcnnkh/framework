package run.soeasy.framework.data;

import lombok.NonNull;

class RenamedFieldAccessor<W extends FieldAccessor> extends RenamedFieldDescriptor<W>
		implements FieldAccessorWrapper<W> {

	public RenamedFieldAccessor(@NonNull W source, String name) {
		super(source, name);
	}

	@Override
	public FieldAccessor rename(@NonNull String name) {
		return new RenamedFieldAccessor<>(getSource(), name);
	}
}
