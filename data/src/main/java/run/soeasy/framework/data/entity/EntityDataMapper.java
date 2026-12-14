package run.soeasy.framework.data.entity;

import lombok.NonNull;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.FieldDescriptor;

public interface EntityDataMapper {
	DataMapping<FieldDescriptor> toDataDescriptor(@NonNull TypeDescriptor typeDescriptor);

	DataMapping<FieldAccessor> toDataDescriptor(@NonNull TypeDescriptor typeDescriptor, @NonNull Object entity);

	Object toEntity(@NonNull TypeDescriptor typeDescriptor, @NonNull PropertyMapping<PropertyAccessor> properties);
}
