package run.soeasy.framework.core.function;

import lombok.NonNull;

class MappedOption<S, T, E extends Exception, W extends Source<? extends S, ? extends E>>
		extends MappedSource<S, T, E, W> implements Option<T, E> {
	private final Action<E> closeable;

	public MappedOption(W source, Handler<? super S, ? extends E> peeker, Chain<? super S, ? extends T, E> mapper,
			Action<E> closeable) {
		super(source, peeker, mapper);
		this.closeable = closeable;
	}

	@Override
	public final T get() throws E {
		return Option.super.get();
	}

	@Override
	public T orElse(T other) throws E {
		try {
			T value = super.get();
			return value == null ? other : value;
		} finally {
			closeable.run();
		}
	}

	@Override
	public Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedHandle<>(source, peeker, Handler.ignore(), mapper, closeable.andThen(this.closeable));
	}

	@Override
	public Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedScope<>(source, peeker, Handler.ignore(), mapper, closer, closeable);
	}

	@Override
	public <R> Option<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedOption<>(super.source, peeker, super.mapper.andThen(mapper),  closeable);
	}

	@Override
	public Option<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return Option.super.peek(peeker);
	}
}
