package run.soeasy.framework.retry;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Trace;
import run.soeasy.framework.core.function.Chain;
import run.soeasy.framework.core.function.Handler;

public interface RetryExecutor{
	<T, E extends Throwable> Trace<T> submit(
			@NonNull Chain<? super RetryContext, ? extends T, ? extends E> retryFunction);

	default <E extends Throwable> Signal execute(
			@NonNull Handler<? super RetryContext, ? extends E> retryConsumer) {
		return submit((retryContext) -> {
			retryConsumer.accept(retryContext);
			return null;
		});
	}
}
