package run.soeasy.framework.core.logging;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;

public interface Logger {

	// region trace
	default boolean isTraceEnabled() {
		return isEnabled(Level.TRACE);
	}

	default Signal trace(@NonNull String template, @NonNull Object... args) {
		return trace(null, template, args);
	}

	default Signal trace(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return log(Level.TRACE, thrown, template, args);
	}
	// endregion

	// region debug
	default boolean isDebugEnabled() {
		return isEnabled(Level.DEBUG);
	}

	default Signal debug(@NonNull String template, @NonNull Object... args) {
		return debug(null, template, args);
	}

	default Signal debug(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return log(Level.DEBUG, thrown, template, args);
	}
	// endregion

	// region info
	default boolean isInfoEnabled() {
		return isEnabled(Level.INFO);
	}

	default Signal info(@NonNull String template, @NonNull Object... args) {
		return info(null, template, args);
	}

	default Signal info(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return log(Level.INFO, thrown, template, args);
	}
	// endregion

	// region warn
	default boolean isWarnEnabled() {
		return isEnabled(Level.WARN);
	}

	default Signal warn(@NonNull String template, @NonNull Object... args) {
		return warn(null, template, args);
	}

	default Signal warn(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return log(Level.WARN, thrown, template, args);
	}
	// endregion

	// region error
	default boolean isErrorEnabled() {
		return isEnabled(Level.ERROR);
	}

	default Signal error(@NonNull String template, @NonNull Object... args) {
		return error(null, template, args);
	}

	default Signal error(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return log(Level.ERROR, thrown, template, args);
	}
	// endregion

	/**
	 * 核心抽象方法：判断指定级别是否开启
	 */
	boolean isEnabled(@NonNull Level level);

	/**
	 * 核心抽象方法：底层日志输出
	 */
	default Signal log(@NonNull Level level, @NonNull String template, @NonNull Object... args) {
		return log(level, null, template, args);
	}

	/**
	 * 核心抽象方法：底层日志输出
	 */
	Signal log(@NonNull Level level, Throwable thrown, @NonNull String template, @NonNull Object... args);
}
