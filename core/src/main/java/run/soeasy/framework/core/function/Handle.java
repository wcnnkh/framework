package run.soeasy.framework.core.function;

import lombok.NonNull;

public interface Handle<T, E extends Exception> extends AutoCloseable, Source<T, E> {
	static <T, E extends Exception> Handle<T, E> of(@NonNull Source<T, E> source) {
		return source.onClose(Action.ignore());
	}

	static <T, E extends Exception> Handle<T, E> singleton(T value) {
		return of(() -> value);
	}

	@Override
	void close() throws E;

	@Override
	T get() throws E;

	boolean isClosed();

	@Override
	default <R> Handle<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedScope<>(this, Handler.ignore(), Handler.ignore(), mapper, Handler.ignore(), this::close);
	}

	@Override
	default Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedHandle<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(),
				closeable.andThen(this::close));
	}

	@Override
	default Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedScope<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(), closer, this::close);
	}

	@Override
	default Handle<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return new MappedHandle<>(this, peeker, Handler.ignore(), Chain.identity(), this::close);
	}

	default Option<T, E> take() {
		return new MappedOption<>(this, Handler.ignore(), Chain.identity(), this::close);
	}
}
