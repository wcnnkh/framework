package run.soeasy.framework.core.exchange;

import java.util.concurrent.TimeUnit;

import run.soeasy.framework.core.stream.Streamable;

interface FakeBatchDelayedPublisher<T, W extends DelayedPublisher<T>>
		extends BatchDelayedPublisher<T>, FakeBatchPublisher<T, W> {
	@Override
	default Signal publish(Streamable<T> elements) {
		return Signal.batch(elements.map(getSource()::publish));
	}

	@Override
	default Signal publish(Streamable<T> resource, long delay, TimeUnit timeUnit) {
		return Signal.batch(resource.map((e) -> getSource().publish(e, delay, timeUnit)));
	}
}
