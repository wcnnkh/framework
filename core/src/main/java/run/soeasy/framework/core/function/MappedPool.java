package run.soeasy.framework.core.function;

import lombok.NonNull;

class MappedPool<S, T, E extends Exception, W extends Source<? extends S, ? extends E>> extends MappedSource<S, T, E, W>
		implements Pool<T, E> {
	private final Handler<? super T, ? extends E> closer;

	public MappedPool(W source, Handler<? super S, ? extends E> peeker, Chain<? super S, ? extends T, E> mapper,
			Handler<? super T, ? extends E> closer) {
		super(source, peeker, mapper);
		this.closer = closer;
	}

	@Override
	public void close(T target) throws E {
		closer.accept(target);
	}

	@Override
	public <R> Scope<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return Pool.super.map(mapper);
	}

	@Override
	public Scope<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedScope<>(source, peeker, Handler.ignore(), mapper, closer, closeable);
	}

	@Override
	public Pool<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedPool<>(source, peeker, mapper, closer.andThen(this.closer));
	}

	@Override
	public Pool<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return Pool.super.peek(peeker);
	}
}
