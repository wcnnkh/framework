package run.soeasy.framework.core.function;

import lombok.NonNull;

@FunctionalInterface
public interface Source<T, E extends Exception> {
	T get() throws E;

	default <R> Source<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedSource<>(this, Handler.ignore(), mapper);
	}

	default Pool<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedPool<>(this, Handler.ignore(), Chain.identity(), closer);
	}

	default Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedHandle<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(), closeable);
	}

	default Source<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return new MappedSource<>(this, peeker, Chain.identity());
	}
}
