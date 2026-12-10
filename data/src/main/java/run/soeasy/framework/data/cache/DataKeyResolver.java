package run.soeasy.framework.data.cache;

import java.util.Optional;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;

public interface DataKeyResolver {
	<T extends TypedValueAccessor, E extends FieldDescriptor<T>> Optional<String> resolveDataKey(
			@NonNull DataDescriptor<T, E> dataDescriptor);
	
	<T extends AccessibleDescriptor, E extends FieldDescriptor<T>> Optional<String> resolveKey(
			@NonNull DataDescriptor<T, E> dataDescriptor);
}
