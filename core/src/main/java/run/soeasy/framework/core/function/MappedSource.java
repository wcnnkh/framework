package run.soeasy.framework.core.function;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class MappedSource<S, T, E extends Exception, W extends Source<? extends S, ? extends E>> implements Source<T, E> {
	protected final W source;
	protected final Handler<? super S, ? extends E> peeker;
	protected final Chain<? super S, ? extends T, E> mapper;

	@Override
	public T get() throws E {
		S source = this.source.get();
		peeker.accept(source);
		return mapper.apply(source);
	}

	@Override
	public <R> Source<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedSource<>(this.source, peeker, this.mapper.andThen(mapper));
	}

	@Override
	public Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedScope<>(source, peeker, Handler.ignore(), mapper, Handler.ignore(), closeable);
	}

	@Override
	public Pool<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedPool<>(source, peeker, mapper, closer);
	}

	@Override
	public Source<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return Source.super.peek(peeker);
	}
}
