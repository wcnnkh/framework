package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.mapping.property.PropertyDescriptorWrapper;
import run.soeasy.framework.core.stream.Streamable;

public interface FieldDescriptorWrapper<W extends FieldDescriptor>
		extends FieldDescriptor, PropertyDescriptorWrapper<W> {
	@Override
	default Streamable<String> getAlias() {
		return getSource().getAlias();
	}

	@Override
	default boolean isPrimaryKey() {
		return getSource().isPrimaryKey();
	}

	@Override
	default FieldDescriptor rename(@NonNull String name) {
		return getSource().rename(name);
	}
}
