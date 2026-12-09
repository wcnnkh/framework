package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;

public interface EntityDataMapper {
	DataDescriptor<AccessibleDescriptor, FieldDescriptor<AccessibleDescriptor>> toDataDescriptor(
			@NonNull TypeDescriptor typeDescriptor);

	DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> toDataDescriptor(
			@NonNull TypeDescriptor typeDescriptor, @NonNull Object entity);

	Object toEntity(@NonNull TypeDescriptor typeDescriptor, @NonNull PropertyMapping<PropertyAccessor> properties);
}
