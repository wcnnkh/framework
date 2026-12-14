package run.soeasy.framework.data;

import java.util.function.Function;
import java.util.stream.Stream;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.stream.Streamable;

@Getter
@RequiredArgsConstructor
public class ReprojectDataMapping<E extends FieldDescriptor, T extends FieldDescriptor, W extends DataMapping<E>>
		implements DataMapping<T> {
	private final W source;
	private final Function<? super Stream<E>, ? extends Stream<T>> mapper;

	@Override
	public Streamable<String> getAlias() {
		return source.getAlias();
	}

	@Override
	public String getName() {
		return source.getName();
	}

	@Override
	public Streamable<T> elements() {
		return source.elements().transform(mapper);
	}
}
