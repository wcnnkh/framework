package run.soeasy.framework.core.function;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class ValueOption<T, E extends Exception> implements Option<T, E> {
	public static final Option<?, ?> EMPTY = new ValueOption<>(null);

	private final T value;

	@Override
	public T orElse(T other) throws E {
		return value == null ? other : value;
	}
}
