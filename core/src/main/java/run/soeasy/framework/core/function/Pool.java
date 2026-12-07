package run.soeasy.framework.core.function;

import lombok.NonNull;

public interface Pool<T, E extends Exception> extends Source<T, E> {
	void close(T target) throws E;

	@Override
	default <R> Scope<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedScope<>(this, Handler.ignore(), this::close, mapper, Handler.ignore(), Action.ignore());
	}

	@Override
	default Pool<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedPool<>(this, Handler.ignore(), Chain.identity(), closer.andThen(this::close));
	}

	@Override
	default Pool<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return new MappedPool<>(this, peeker, Chain.identity(), this::close);
	}

	@Override
	default Scope<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedScope<>(this, Handler.ignore(), Handler.ignore(), Chain.identity(), this::close, closeable);
	}
	
	default Handle<T, E> lease() {
		return new MappedHandle<>(this, Handler.ignore(), this::close, Chain.identity(), Action.ignore());
	}
}
