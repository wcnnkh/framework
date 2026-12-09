package run.soeasy.framework.core.exchange;

import java.util.concurrent.TimeUnit;

import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
public interface BatchDelayedPublisher<T> extends BatchPublisher<T>, DelayedPublisher<Streamable<T>> {
	@Override
	default DelayedPublisher<T> single() {
		return (FakeSingleDelayedPublisher<T, BatchDelayedPublisher<T>>) (() -> this);
	}

	@Override
	default Signal publish(Streamable<T> resource) {
		return DelayedPublisher.super.publish(resource);
	}

	@Override
	default BatchPublisher<T> withDelay(long delay, TimeUnit timeUnit) {
		return (message) -> publish(message, delay, timeUnit);
	}
}
