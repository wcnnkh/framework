package run.soeasy.framework.core.logging.jul;

import java.lang.reflect.Type;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.logging.FacadeLogger;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.strings.IndexPlaceholderReplacer;
import run.soeasy.framework.core.type.ClassUtils;

@Getter
@RequiredArgsConstructor
class JulLogger implements Logger {
	@NonNull
	private final java.util.logging.Logger logger;
	@NonNull
	private final Function<? super run.soeasy.framework.core.logging.Level, ? extends Level> levelMapping;
	@NonNull
	private final IndexPlaceholderReplacer placeholderReplacer;
	@NonNull
	private final Type type;

	@Override
	public boolean isEnabled(run.soeasy.framework.core.logging.@NonNull Level level) {
		Level julLevel = levelMapping.apply(level);
		if (julLevel == null) {
			return false;
		}
		return logger.isLoggable(julLevel);
	}

	private StackTraceElement getStackTraceElement() {
		StackTraceElement[] stackTraceElements = new Throwable().getStackTrace();
		for (StackTraceElement stackTraceElement : stackTraceElements) {
			// 快速判断
			if (FacadeLogger.class.getName().equals(stackTraceElement.getClassName())
					|| JulLogger.class.getName().equals(stackTraceElement.getClassName())
					|| Logger.class.getName().equals(stackTraceElement.getClassName())) {
				continue;
			}

			// 不可以是Logger的继承类
			Class<?> sourceClass = Signal
					.call(() -> ClassUtils.getClass(stackTraceElement.getClassName(), Logger.class.getClassLoader()))
					.getNow();
			if (sourceClass != null && Logger.class.isAssignableFrom(sourceClass)) {
				continue;
			}

			return stackTraceElement;
		}
		return null;
	}

	@Override
	public Signal log(run.soeasy.framework.core.logging.@NonNull Level level, Throwable thrown,
			@NonNull String template, @NonNull Object... args) {
		Level julLevel = levelMapping.apply(level);
		if (julLevel == null) {
			return Signal.failure();
		}

		if (!logger.isLoggable(julLevel)) {
			return Signal.failure();
		}

		String msg = placeholderReplacer.replaceIndex(template, args);
		LogRecord record = new LogRecord(julLevel, msg);
		record.setThrown(thrown);
		record.setSourceClassName(type.getTypeName());

		StackTraceElement stackTraceElement = getStackTraceElement();
		if (stackTraceElement != null) {
			record.setSourceClassName(stackTraceElement.getClassName());
			record.setSourceMethodName(
					stackTraceElement.getMethodName() + "[" + stackTraceElement.getLineNumber() + "]");
		}
		logger.log(record);
		return Signal.success();
	}
}
