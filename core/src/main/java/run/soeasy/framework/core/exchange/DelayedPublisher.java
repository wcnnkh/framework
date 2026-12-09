package run.soeasy.framework.core.exchange;

import java.util.concurrent.TimeUnit;

import lombok.NonNull;

public interface DelayedPublisher<T> extends Publisher<T> {
	default BatchDelayedPublisher<T> batch() {
		return (FakeBatchDelayedPublisher<T, DelayedPublisher<T>>) (() -> this);
	}

	@Override
	default Signal publish(T resource) {
		return publish(resource, 0, TimeUnit.SECONDS);
	}

	Signal publish(T resource, long delay, @NonNull TimeUnit timeUnit);

	default Publisher<T> withDelay(long delay, TimeUnit timeUnit) {
		return (message) -> publish(message, delay, timeUnit);
	}
}
