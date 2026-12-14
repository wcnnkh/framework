package run.soeasy.framework.data;

import lombok.NonNull;

public interface DataKeyResolver {
	<E extends FieldAccessor> @NonNull String resolveKey(@NonNull DataMapping<E> dataMapping);

	<E extends FieldDescriptor> @NonNull String resolveRegion(@NonNull DataMapping<E> dataMapping);
}
