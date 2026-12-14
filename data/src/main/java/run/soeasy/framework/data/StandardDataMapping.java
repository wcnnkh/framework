package run.soeasy.framework.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.stream.Streamable;

@Getter
@RequiredArgsConstructor
class StandardDataMapping<E extends FieldDescriptor> implements DataMapping<E> {
	private final String name;
	private final Streamable<String> alias;
	private final Streamable<E> elements;

	@Override
	public Streamable<E> elements() {
		return elements;
	}
}
