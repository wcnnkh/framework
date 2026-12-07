package run.soeasy.framework.core.function;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class MappedHandle<S, T, E extends Exception, W extends Source<? extends S, ? extends E>> implements Handle<T, E> {
	private final W source;
	private final Handler<? super S, ? extends E> peeker;
	private final Handler<S, E> release;
	private final Chain<? super S, ? extends T, E> mapper;
	private final Action<E> closeable;
	private final AtomicBoolean closed = new AtomicBoolean();
	private volatile Optional<S> optional;

	@Override
	public T get() throws E {
		if (isClosed()) {
			throw new IllegalStateException("closed");
		}

		if (optional == null) {
			synchronized (this) {
				if (optional == null) {
					S source = this.source.get();
					peeker.accept(source);
					optional = Optional.ofNullable(source);
				}
			}
		}
		return mapper.apply(optional.orElse(null));
	}

	@Override
	public <R> Handle<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedHandle<>(source, peeker, release, this.mapper.andThen(mapper), closeable);
	}

	@Override
	public Handle<T, E> onClose(@NonNull Action<E> closeable) {
		return new MappedHandle<>(source, peeker, release, this.mapper, closeable.andThen(this.closeable));
	}

	@Override
	public Scope<T, E> onClose(@NonNull Handler<T, E> closer) {
		return new MappedScope<>(source, peeker, release, mapper, closer, closeable);
	}

	@Override
	public boolean isClosed() {
		return closed.get();
	}

	@Override
	public void close() throws E {
		if (closed.compareAndSet(false, true)) {
			if (optional != null && optional.isPresent()) {
				synchronized (this) {
					if (optional != null && optional.isPresent()) {
						release.accept(optional.get());
					}
				}
			}
			closeable.run();
		}
	}

	@Override
	public Handle<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return Handle.super.peek(peeker);
	}
}
