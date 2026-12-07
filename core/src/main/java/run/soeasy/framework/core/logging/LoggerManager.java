package run.soeasy.framework.core.logging;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.spi.SystemServiceDiscoverer;
import run.soeasy.framework.core.streaming.Streamable;

public final class LoggerManager implements LoggerFactory {
	private static final String[] SUPPORTS = new String[] {
			"run.soeasy.framework.core.logging.slf4j.Slf4jLoggerFactory",
			"run.soeasy.framework.core.logging.jul.JulLoggerFactory" };

	private static final EmptyLoggerFactory EMPTY_LOGGER_FACTORY = new EmptyLoggerFactory();
	private static volatile LoggerManager instance;

	public static LoggerManager getInstance() {
		if (instance == null) {
			synchronized (LoggerManager.class) {
				if (instance == null) {
					instance = new LoggerManager();
				}
			}
		}
		return instance;
	}

	private final Map<Type, FacadeLogger> loggerMap = new ConcurrentHashMap<>();
	private volatile LoggerFactory loggerFactory;

	public LoggerFactory getLoggerFactory() {
		if (loggerFactory == null) {
			synchronized (this) {
				if (loggerFactory == null) {
					setLoggerFactory(SystemServiceDiscoverer
							.load(LoggerFactory.class, Streamable.array(SUPPORTS), LoggerManager.class.getClassLoader())
							.findFirst().orElse(EMPTY_LOGGER_FACTORY));
				}
			}
		}
		return loggerFactory;
	}

	public synchronized void setLoggerFactory(@NonNull LoggerFactory loggerFactory) {
		if (loggerFactory == this.loggerFactory) {
			return;
		}
		this.loggerFactory = loggerFactory;
		for (Entry<Type, FacadeLogger> entry : loggerMap.entrySet()) {
			Logger logger = loggerFactory.getLogger(entry.getKey());
			entry.getValue().setSource(logger);
		}
	}

	@Override
	public Logger getLogger(@NonNull Type type) {
		return loggerMap.computeIfAbsent(type, k -> new FacadeLogger(getLoggerFactory().getLogger(k)));
	}

	// ====================== 静态快捷方法 ======================
	public static boolean isEnabled(@NonNull Type type, @NonNull Level level) {
		return getInstance().getLogger(type).isEnabled(level);
	}

	public static Signal log(@NonNull Type type, @NonNull Level level, @NonNull String template,
			@NonNull Object... args) {
		return getInstance().getLogger(type).log(level, template, args);
	}

	public static Signal log(@NonNull Type type, @NonNull Level level, Throwable thrown, @NonNull String template,
			@NonNull Object... args) {
		return getInstance().getLogger(type).log(level, thrown, template, args);
	}

	public static boolean isTraceEnabled(@NonNull Type type) {
		return getInstance().getLogger(type).isTraceEnabled();
	}

	public static Signal trace(@NonNull Type type, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).trace(template, args);
	}

	public static Signal trace(@NonNull Type type, Throwable thrown, @NonNull String template,
			@NonNull Object... args) {
		return getInstance().getLogger(type).trace(thrown, template, args);
	}

	public static boolean isDebugEnabled(@NonNull Type type) {
		return getInstance().getLogger(type).isDebugEnabled();
	}

	public static Signal debug(@NonNull Type type, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).debug(template, args);
	}

	public static Signal debug(@NonNull Type type, Throwable thrown, @NonNull String template,
			@NonNull Object... args) {
		return getInstance().getLogger(type).debug(thrown, template, args);
	}

	public static boolean isInfoEnabled(@NonNull Type type) {
		return getInstance().getLogger(type).isInfoEnabled();
	}

	public static Signal info(@NonNull Type type, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).info(template, args);
	}

	public static Signal info(@NonNull Type type, Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).info(thrown, template, args);
	}

	public static boolean isWarnEnabled(@NonNull Type type) {
		return getInstance().getLogger(type).isWarnEnabled();
	}

	public static Signal warn(@NonNull Type type, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).warn(template, args);
	}

	public static Signal warn(@NonNull Type type, Throwable thrown, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).warn(thrown, template, args);
	}

	public static boolean isErrorEnabled(@NonNull Type type) {
		return getInstance().getLogger(type).isErrorEnabled();
	}

	public static Signal error(@NonNull Type type, @NonNull String template, @NonNull Object... args) {
		return getInstance().getLogger(type).error(template, args);
	}

	public static Signal error(@NonNull Type type, Throwable thrown, @NonNull String template,
			@NonNull Object... args) {
		return getInstance().getLogger(type).error(thrown, template, args);
	}
}
