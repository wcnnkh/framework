package run.soeasy.framework.data.cache;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.DataMappingWrapper;
import run.soeasy.framework.data.FieldDescriptor;

public class AbsentDataDescriptor<E extends FieldDescriptor, W extends DataMapping<E>> extends Wrapped<W>
		implements DataMappingWrapper<E, W> {

	public AbsentDataDescriptor(@NonNull W source) {
		super(source);
	}
}
