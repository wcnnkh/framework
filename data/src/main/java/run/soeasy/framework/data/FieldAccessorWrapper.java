package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.mapping.property.PropertyAccessorWrapper;

public interface FieldAccessorWrapper<W extends FieldAccessor>
		extends FieldAccessor, PropertyAccessorWrapper<W>, FieldDescriptorWrapper<W> {
	@Override
	default FieldAccessor rename(@NonNull String name) {
		return getSource().rename(name);
	}
}
