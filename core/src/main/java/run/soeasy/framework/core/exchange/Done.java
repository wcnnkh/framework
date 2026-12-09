package run.soeasy.framework.core.exchange;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Done<V> implements Stage<V> {
	static final Stage<?> SUCCESS = new Done<>(null);
	static final Stage<?> FAILURE = new Done<>();

	private final boolean success;
	private final V value;
	private final Function<? super V, ? extends Signal> rollback;
	private volatile Signal signal;

	public Done() {
		this(false, null, null);
	}

	public Done(V value) {
		this(true, value, null);
	}

	public Done(V value, Function<? super V, ? extends Signal> rollback) {
		this(true, value, rollback);
	}

	@Override
	public boolean cancel(boolean mayInterruptIfRunning) {
		return false;
	}

	@Override
	public boolean isCancelled() {
		return false;
	}

	@Override
	public boolean isDone() {
		return true;
	}

	@Override
	public boolean isRollbackSupported() {
		return success && rollback != null;
	}

	@Override
	public Signal rollback() {
		if (rollback != null && isSuccess()) {
			if (signal == null) {
				synchronized (this) {
					if (signal == null) {
						signal = rollback.apply(getNow());
					}
				}
			}
			return signal;
		}
		return Signal.failure();
	}

	@Override
	public V getNow() {
		return value;
	}

	@Override
	public Optional<V> quietly() {
		return Optional.ofNullable(value);
	}

	@Override
	public Optional<V> quietly(long timeout, @NonNull TimeUnit unit) {
		return Optional.ofNullable(value);
	}

	public Done<V> rollback(Function<? super V, ? extends Signal> rollback) {
		if (rollback == this.rollback || (rollback != null && rollback.equals(this.rollback))) {
			return this;
		}

		return new Done<V>(this.success, this.value, rollback);
	}

	@Override
	public V join() {
		if (success) {
			return value;
		}
		throw new NoSuchElementException("No value present");
	}

	@Override
	public final V join(long timeout, @NonNull TimeUnit unit) throws TimeoutException {
		return join();
	}

	@Override
	public Stage<V> sync() {
		return this;
	}

	@Override
	public Stage<V> sync(long timeout, @NonNull TimeUnit unit) throws TimeoutException {
		return this;
	}
}
