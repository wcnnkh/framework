package run.soeasy.framework.data.policy;

import lombok.Data;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;

@Data
public class WriteBackMessage {
	private final WriteBackType type;
	private final DataDescriptor<TypedValueAccessor, FieldDescriptor<TypedValueAccessor>> body;
}
