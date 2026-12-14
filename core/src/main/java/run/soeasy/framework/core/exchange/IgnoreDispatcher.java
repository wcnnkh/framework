package run.soeasy.framework.core.exchange;

import lombok.NonNull;

class IgnoreDispatcher<T> extends IgnorePublisher<T> implements Dispatcher<T> {
	static final IgnoreDispatcher<?> INSTANCE = new IgnoreDispatcher<>();

	@Override
	public Signal registerListener(@NonNull Listener<T> listener) {
		return Signal.success();
	}

}
