package run.soeasy.framework.core.function;

import java.util.NoSuchElementException;
import java.util.Optional;

import lombok.NonNull;

/**
 * 和jdk的Optional行为一致，实现懒加载
 * 
 * @param <T>
 * @param <E>
 */
@FunctionalInterface
public interface Option<T, E extends Exception> extends Source<T, E> {
	@SuppressWarnings("unchecked")
	static <T, E extends Exception> Option<T, E> empty() {
		return (Option<T, E>) ValueOption.EMPTY;
	}

	static <T, E extends Exception> Option<T, E> of(@NonNull Source<? extends T, ? extends E> source) {
		return new MappedOption<>(source, Handler.ignore(), Chain.identity(), Action.ignore());
	}

	static <T, E extends Exception> Option<T, E> value(T value) {
		return new ValueOption<T, E>(value);
	}

	default <R> Option<R, E> chain(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return new MappedOption<>(this, Handler.ignore(), mapper, Action.ignore());
	}

	default Option<T, E> filter(@NonNull Condition<? super T, ? extends E> filter) {
		return map((e) -> filter.test(e) ? e : null);
	}

	default <U> Option<U, E> flatMap(@NonNull Chain<? super T, ? extends Option<U, E>, ? extends E> mapper) throws E {
		return chain((e) -> e == null ? (Option<U, E>) null : mapper.apply(e)).orElse(empty());
	}

	@Override
	default T get() throws E, NoSuchElementException {
		return Optional.ofNullable(orElse(null)).get();
	}

	default void ifPresent(@NonNull Handler<? super T, ? extends E> consumer) throws E {
		peek(consumer).orElse(null);
	}

	default boolean isPresent() throws E {
		return orElse(null) != null;
	}

	@Override
	default <R> Option<R, E> map(@NonNull Chain<? super T, ? extends R, E> mapper) {
		return chain((e) -> e == null ? null : mapper.apply(e));
	}

	T orElse(T other) throws E;

	default T orElseGet(@NonNull Source<? extends T, ? extends E> other) throws E {
		return chain((e) -> e == null ? other.get() : e).get();
	}

	default <X extends Throwable> T orElseThrow(@NonNull Source<? extends X, ? extends E> exceptionSupplier)
			throws E, X {
		T value = orElse(null);
		if (value == null) {
			throw exceptionSupplier.get();
		}
		return value;
	}

	@Override
	default Option<T, E> peek(@NonNull Handler<? super T, ? extends E> peeker) {
		return map((e) -> {
			peeker.accept(e);
			return e;
		});
	}
}
