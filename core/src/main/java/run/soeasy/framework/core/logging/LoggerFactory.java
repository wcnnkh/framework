package run.soeasy.framework.core.logging;

import java.lang.reflect.Type;

import lombok.NonNull;

public interface LoggerFactory {
	Logger getLogger(@NonNull Type type);
}
