package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.mapping.property.PropertyDescriptor;
import run.soeasy.framework.core.stream.Streamable;

public interface FieldDescriptor extends PropertyDescriptor {
	static FieldDescriptor of(@NonNull AccessibleDescriptor source, @NonNull String name, boolean primaryKey,
			@NonNull Streamable<String> alias) {
		return new StandardFieldDescriptor<>(source, name, primaryKey, alias);
	}

	boolean isPrimaryKey();

	Streamable<String> getAlias();

	@Override
	default FieldDescriptor rename(@NonNull String name) {
		return new RenamedFieldDescriptor<>(this, name);
	}

	default FieldAccessor bindAccessor(@NonNull TypedValueAccessor accessor) {
		return new BoundFieldAccessor<>(accessor, this);
	}
}
