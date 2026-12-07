package run.soeasy.framework.core.logging;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;

class EmptyLogger implements Logger {
	@Override
	public boolean isEnabled(@NonNull Level level) {
		return false;
	}

	@Override
	public Signal log(@NonNull Level level, Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return Signal.success();
	}

}
