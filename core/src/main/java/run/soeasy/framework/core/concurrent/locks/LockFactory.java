package run.soeasy.framework.core.concurrent.locks;

import java.util.concurrent.locks.Lock;

import lombok.NonNull;

public interface LockFactory {
	/**
	 * 无锁
	 */
	static final LockFactory FREE = (key) -> NoOpLock.NO;

	Lock getLock(@NonNull String key);
}
