package run.soeasy.framework.data.orm;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyDescriptor;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;

@Getter
@RequiredArgsConstructor
public class EntityDescriptor<T extends PropertyDescriptor> implements DataDescriptor<T, FieldDescriptor<T>> {
	@NonNull
	private final String name;
	@NonNull
	private final Streamable<String> alias;
	@NonNull
	private final TypeDescriptor typeDescriptor;
	@NonNull
	private final Streamable<FieldDescriptor<T>> fields;
}
