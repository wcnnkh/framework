package run.soeasy.framework.core.function;

import lombok.NonNull;

public interface Scope<T, E extends Exception> extends Handle<T, E>, Pool<T, E> {
	@Override
	default <R> Scope<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedScope<>(this, Handler.ignore(), this::close, mapper, Handler.ignore(), this::close);
	}

	@Override
	default Scope<T, E> onClose(Action<E> closeable) {
		return new MappedScope<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(), this::close,
				closeable.andThen(this::close));
	}

	@Override
	default Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedScope<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(),
				closer.andThen(this::close), this::close);
	}

	default Handle<T, E> view() {
		return new MappedHandle<>(this, Handler.ignore(), this::close, Chain.identity(), this::close);
	}

	@Override
	default Scope<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return new MappedScope<>(this, peeker, Handler.ignore(), Chain.identity(), this::close, this::close);
	}

	@Override
	default Option<T, E> take() {
		return view().take();
	}
}
