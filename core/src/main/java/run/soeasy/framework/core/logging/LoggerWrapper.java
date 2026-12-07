package run.soeasy.framework.core.logging;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.exchange.Signal;

@FunctionalInterface
public interface LoggerWrapper<W extends Logger> extends Logger, Wrapper<W> {

	@Override
	default boolean isEnabled(@NonNull Level level) {
		return getSource().isEnabled(level);
	}

	@Override
	default Signal log(@NonNull Level level, Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().log(level, thrown, template, args);
	}

	@Override
	default Signal log(@NonNull Level level, @NonNull String template, @NonNull Object... args) {
		return getSource().log(level, template, args);
	}

	@Override
	default boolean isTraceEnabled() {
		return getSource().isTraceEnabled();
	}

	@Override
	default Signal trace(@NonNull String template, @NonNull Object... args) {
		return getSource().trace(template, args);
	}

	@Override
	default Signal trace(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().trace(thrown, template, args);
	}

	@Override
	default boolean isDebugEnabled() {
		return getSource().isDebugEnabled();
	}

	@Override
	default Signal debug(@NonNull String template, @NonNull Object... args) {
		return getSource().debug(template, args);
	}

	@Override
	default Signal debug(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().debug(thrown, template, args);
	}

	@Override
	default boolean isInfoEnabled() {
		return getSource().isInfoEnabled();
	}

	@Override
	default Signal info(@NonNull String template, @NonNull Object... args) {
		return getSource().info(template, args);
	}

	@Override
	default Signal info(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().info(thrown, template, args);
	}

	@Override
	default boolean isWarnEnabled() {
		return getSource().isWarnEnabled();
	}

	@Override
	default Signal warn(@NonNull String template, @NonNull Object... args) {
		return getSource().warn(template, args);
	}

	@Override
	default Signal warn(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().warn(thrown, template, args);
	}

	@Override
	default boolean isErrorEnabled() {
		return getSource().isErrorEnabled();
	}

	@Override
	default Signal error(@NonNull String template, @NonNull Object... args) {
		return getSource().error(template, args);
	}

	@Override
	default Signal error(Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getSource().error(thrown, template, args);
	}
}
