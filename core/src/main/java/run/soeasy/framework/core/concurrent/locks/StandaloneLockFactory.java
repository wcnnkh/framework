package run.soeasy.framework.core.concurrent.locks;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

public class StandaloneLockFactory implements LockFactory {
	private final ConcurrentHashMap<String, CleanableLock> lockMap = new ConcurrentHashMap<>();

	@Override
	public Lock getLock(@NonNull String resource) {
		return lockMap.computeIfAbsent(resource, CleanableLock::new);
	}

	void removeIfMatch(String key, CleanableLock expect) {
		lockMap.remove(key, expect);
	}

	@RequiredArgsConstructor
	private class CleanableLock implements LockWrapper<ReentrantLock> {
		private final String resource;
		private final ReentrantLock delegate = new ReentrantLock();

		@Override
		public ReentrantLock getSource() {
			return delegate;
		}

		@Override
		public void unlock() {
			LockWrapper.super.unlock();
			tryClean();
		}

		private void tryClean() {
			// 持有次数为 0，并且预估没有等待线程，尝试原子删除
			if (delegate.getHoldCount() == 0 && delegate.getQueueLength() == 0) {
				removeIfMatch(resource, this);
			}
		}
	}
}
