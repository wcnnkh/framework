package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.stream.Streamable;

public interface FieldAccessor extends FieldDescriptor, PropertyAccessor {
	static FieldAccessor of(@NonNull TypedValueAccessor source, @NonNull String name, boolean primaryKey,
			@NonNull Streamable<String> alias) {
		return new StandardFieldAccessor<>(source, name, primaryKey, alias);
	}

	@Override
	default FieldAccessor rename(@NonNull String name) {
		return new RenamedFieldAccessor<>(this, name);
	}

}
