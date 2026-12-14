package run.soeasy.framework.data;

import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.convert.value.TypedValueAccessorWrapper;
import run.soeasy.framework.core.stream.Streamable;

class StandardFieldAccessor<W extends TypedValueAccessor> extends StandardFieldDescriptor<W>
		implements FieldAccessor, TypedValueAccessorWrapper<W> {

	public StandardFieldAccessor(W source, String name, boolean primaryKey, Streamable<String> alias) {
		super(source, name, primaryKey, alias);
	}
}
