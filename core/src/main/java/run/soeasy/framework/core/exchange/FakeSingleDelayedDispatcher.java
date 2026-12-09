package run.soeasy.framework.core.exchange;

import run.soeasy.framework.core.stream.Streamable;

interface FakeSingleDelayedDispatcher<T, W extends DelayedDispatcher<Streamable<T>>>
		extends DelayedDispatcher<T>, FakeSingleDelayedPublisher<T, W>, FakeSingleDispatcher<T, W> {
}
