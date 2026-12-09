package run.soeasy.framework.data.policy;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.DataDescriptorWrapper;
import run.soeasy.framework.data.FieldDescriptor;

public class AbsentDataDescriptor<A extends TypedValueAccessor, F extends FieldDescriptor<A>, W extends DataDescriptor<A, F>>
		extends Wrapped<W> implements DataDescriptorWrapper<A, F, W> {

	public AbsentDataDescriptor(@NonNull W source) {
		super(source);
	}
}
