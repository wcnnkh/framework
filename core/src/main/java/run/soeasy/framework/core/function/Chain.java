package run.soeasy.framework.core.function;

import lombok.NonNull;

@FunctionalInterface
public interface Chain<S, T, E extends Throwable> {
	@SuppressWarnings("unchecked")
	public static <T, E extends Throwable> Chain<T, T, E> identity() {
		return (Chain<T, T, E>) IdentityChain.INSTANCE;
	}

	default <R> Chain<S, R, E> andThen(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return (source) -> mapper.apply(Chain.this.apply(source));
	}

	T apply(S source) throws E;

	default <R> Chain<R, T, E> compose(@NonNull Chain<? super R, ? extends S, ? extends E> mapper) {
		return (source) -> Chain.this.apply(mapper.apply(source));
	}

	default <R> Chain<S, R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper,
			@NonNull Handler<? super T, ? extends E> closer) {
		return new MappedChain<>(this, mapper, closer);
	}
}
