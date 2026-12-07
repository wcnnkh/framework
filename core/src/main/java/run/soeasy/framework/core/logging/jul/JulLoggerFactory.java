package run.soeasy.framework.core.logging.jul;

import java.lang.reflect.Type;
import java.util.function.Function;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.logging.Level;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.logging.LoggerFactory;
import run.soeasy.framework.core.strings.IndexPlaceholderReplacer;
import run.soeasy.framework.core.strings.TokenIndexPlaceholderReplacer;

@Getter
@RequiredArgsConstructor
public class JulLoggerFactory implements LoggerFactory {
	private static final Function<Level, java.util.logging.Level> DEFAULT_LEVEL_MAPPING = (level) -> {
		switch (level) {
		case TRACE:
			return java.util.logging.Level.FINEST;
		case DEBUG:
			return java.util.logging.Level.FINE;
		case INFO:
			return java.util.logging.Level.INFO;
		case WARN:
			return java.util.logging.Level.WARNING;
		case ERROR:
			return java.util.logging.Level.SEVERE;
		default:
			return null;
		}
	};
	@NonNull
	private final Function<? super Level, ? extends java.util.logging.Level> levelMapping;
	@NonNull
	private final IndexPlaceholderReplacer placeholderReplacer;

	public JulLoggerFactory() {
		this(new TokenIndexPlaceholderReplacer("{}"));
	}

	public JulLoggerFactory(IndexPlaceholderReplacer placeholderReplacer) {
		this(DEFAULT_LEVEL_MAPPING, placeholderReplacer);
	}

	@Override
	public Logger getLogger(@NonNull Type type) {
		java.util.logging.Logger logger = java.util.logging.Logger.getLogger(type.getTypeName());
		return new JulLogger(logger, levelMapping, placeholderReplacer, type);
	}
}
