package run.soeasy.framework.core.exchange;

public interface DelayedDispatcher<T> extends Dispatcher<T>, DelayedPublisher<T> {
	@Override
	default BatchDelayedDispatcher<T> batch() {
		return (FakeBatchDelayedDispatcher<T, DelayedDispatcher<T>>) () -> this;
	}
}
