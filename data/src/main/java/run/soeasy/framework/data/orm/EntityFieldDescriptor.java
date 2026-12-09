package run.soeasy.framework.data.orm;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.mapping.property.PropertyDescriptor;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.FieldDescriptor;

@RequiredArgsConstructor
@Getter
public class EntityFieldDescriptor<T extends PropertyDescriptor> implements FieldDescriptor<T> {
	@NonNull
	private final T source;
	@NonNull
	private final String name;
	private final boolean primaryKey;
	@NonNull
	private final Streamable<String> alias;
}
