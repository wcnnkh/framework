package run.soeasy.framework.core.exchange;

import java.util.concurrent.TimeUnit;

import run.soeasy.framework.core.stream.Streamable;

interface FakeSingleDelayedPublisher<T, W extends DelayedPublisher<Streamable<T>>>
		extends DelayedPublisher<T>, FakeSinglePublisher<T, W> {

	@Override
	default Signal publish(T resource) {
		return getSource().publish(Streamable.singleton(resource));
	}

	@Override
	default Signal publish(T resource, long delay, TimeUnit timeUnit) {
		return getSource().publish(Streamable.singleton(resource), delay, timeUnit);
	}
}