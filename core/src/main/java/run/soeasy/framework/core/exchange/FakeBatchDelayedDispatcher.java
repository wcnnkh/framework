package run.soeasy.framework.core.exchange;

interface FakeBatchDelayedDispatcher<T, W extends DelayedDispatcher<T>>
		extends BatchDelayedDispatcher<T>, FakeBatchDelayedPublisher<T, W>, FakeBatchDispatcher<T, W> {
}