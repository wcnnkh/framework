package run.soeasy.framework.core.exchange;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DelayedEventDispatcher<T> extends EventDispatcher<T> implements DelayedDispatcher<T> {
	@NonNull
	private final ScheduledExecutorService scheduledExecutorService;

	@Override
	public BatchDelayedDispatcher<T> batch() {
		return DelayedDispatcher.super.batch();
	}

	@Override
	public Signal publish(T resource, long delay, @NonNull TimeUnit timeUnit) {
		Task<Object> task = new Task<>(() -> syncPublish(resource));
		scheduledExecutorService.schedule(task, delay, timeUnit);
		return task;
	}
}
