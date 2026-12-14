package run.soeasy.framework.data;

import lombok.Getter;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptorWrapper;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.core.stream.Streamable;

@Getter
class StandardFieldDescriptor<W extends AccessibleDescriptor> extends Wrapped<W>
		implements FieldDescriptor, AccessibleDescriptorWrapper<W> {
	private final String name;
	private final boolean primaryKey;
	private final Streamable<String> alias;

	public StandardFieldDescriptor(W source, String name, boolean primaryKey, Streamable<String> alias) {
		super(source);
		this.name = name;
		this.primaryKey = primaryKey;
		this.alias = alias;
	}
}
