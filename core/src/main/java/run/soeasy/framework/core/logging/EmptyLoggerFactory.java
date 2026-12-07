package run.soeasy.framework.core.logging;

import java.lang.reflect.Type;

import lombok.NonNull;

class EmptyLoggerFactory implements LoggerFactory {
	private static final Logger EMPTY = new EmptyLogger();

	@Override
	public Logger getLogger(@NonNull Type type) {
		return EMPTY;
	}
}
