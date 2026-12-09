package run.soeasy.framework.core.exchange;

import run.soeasy.framework.core.stream.Streamable;

public interface BatchDelayedDispatcher<T>
		extends BatchDispatcher<T>, DelayedDispatcher<Streamable<T>>, BatchDelayedPublisher<T> {

	@Override
	default DelayedDispatcher<T> single() {
		return (FakeSingleDelayedDispatcher<T, BatchDelayedDispatcher<T>>) () -> this;
	}
}
