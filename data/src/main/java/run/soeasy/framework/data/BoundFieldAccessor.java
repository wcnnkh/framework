package run.soeasy.framework.data;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.convert.value.TypedValueAccessorWrapper;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.core.stream.Streamable;

@Getter
public class BoundFieldAccessor<W extends TypedValueAccessor, E extends FieldDescriptor> extends Wrapped<W>
		implements FieldAccessor, TypedValueAccessorWrapper<W> {
	@NonNull
	private final E fieldDescriptor;

	public BoundFieldAccessor(@NonNull W source, @NonNull E fieldDescriptor) {
		super(source);
		this.fieldDescriptor = fieldDescriptor;
	}

	@Override
	public boolean isPrimaryKey() {
		return fieldDescriptor.isPrimaryKey();
	}

	@Override
	public Streamable<String> getAlias() {
		return fieldDescriptor.getAlias();
	}

	@Override
	public String getName() {
		return fieldDescriptor.getName();
	}
}
