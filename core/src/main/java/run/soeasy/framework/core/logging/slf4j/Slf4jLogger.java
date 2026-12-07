package run.soeasy.framework.core.logging.slf4j;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.logging.Level;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.strings.IndexPlaceholderReplacer;

@Getter
@RequiredArgsConstructor
class Slf4jLogger implements Logger {
	@NonNull
	private final org.slf4j.Logger logger;
	@NonNull
	private final IndexPlaceholderReplacer placeholderReplacer;

	@Override
	public boolean isEnabled(@NonNull Level level) {
		switch (level) {
		case DEBUG:
			return logger.isDebugEnabled();
		case ERROR:
			return logger.isErrorEnabled();
		case INFO:
			return logger.isInfoEnabled();
		case TRACE:
			return logger.isTraceEnabled();
		case WARN:
			return logger.isWarnEnabled();
		default:
			return false;
		}
	}

	@Override
	public Signal log(@NonNull Level level, Throwable thrown, @NonNull String template, @NonNull Object... args) {
		if (!isEnabled(level)) {
			return Signal.failure();
		}
		String message = placeholderReplacer.replaceIndex(template, args);
		switch (level) {
		case DEBUG:
			logger.debug(message, thrown);
			return Signal.success();
		case ERROR:
			logger.error(message, thrown);
			return Signal.success();
		case INFO:
			logger.info(message, thrown);
			return Signal.success();
		case TRACE:
			logger.trace(message, thrown);
			return Signal.success();
		case WARN:
			logger.warn(message, thrown);
			return Signal.success();
		default:
			return Signal.failure();
		}
	}

}
