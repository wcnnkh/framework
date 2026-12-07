package run.soeasy.framework.core.function;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapper;

@FunctionalInterface
public interface HandleWrapper<T, E extends Exception, W extends Handle<T, E>> extends Handle<T, E>, Wrapper<W> {
	@Override
	default void close() throws E {
		getSource().close();
	}

	@Override
	default T get() throws E {
		return getSource().get();
	}

	@Override
	default boolean isClosed() {
		return getSource().isClosed();
	}

	@Override
	default <R> Handle<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return getSource().map(mapper);
	}

	@Override
	default Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return getSource().onClose(closeable);
	}

	@Override
	default Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return getSource().onClose(closer);
	}

	@Override
	default Option<T, E> take() {
		return getSource().take();
	}

	@Override
	default Handle<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return getSource().peek(peeker);
	}
}
