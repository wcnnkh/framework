package run.soeasy.framework.core.function;

import lombok.NonNull;

class MappedScope<S, T, E extends Exception, W extends Source<? extends S, ? extends E>>
		extends MappedHandle<S, T, E, W> implements Scope<T, E> {
	private final Handler<? super T, ? extends E> closer;

	public MappedScope(W source, Handler<? super S, ? extends E> peeker, Handler<S, E> release, Chain<? super S, ? extends T, E> mapper,
			Handler<? super T, ? extends E> closer, Action<E> closeable) {
		super(source, peeker, release, mapper, closeable);
		this.closer = closer;
	}

	@Override
	public void close(T target) throws E {
		closer.accept(target);
	}

	@Override
	public <R> Scope<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return Scope.super.map(mapper);
	}

	@Override
	public Scope<T, E> onClose(@NonNull Action<E> closeable) {
		return Scope.super.onClose(closeable);
	}

	@Override
	public Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return Scope.super.onClose(closer);
	}

	@Override
	public Scope<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return Scope.super.peek(peeker);
	}
}
