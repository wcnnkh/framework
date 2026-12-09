package run.soeasy.framework.core.concurrent.locks;

import java.util.concurrent.locks.Lock;

import lombok.NonNull;

public interface LockFactory {
	Lock getLock(@NonNull String key);
}
