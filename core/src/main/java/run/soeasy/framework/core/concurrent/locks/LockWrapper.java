package run.soeasy.framework.core.concurrent.locks;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import run.soeasy.framework.core.domain.Wrapper;

public interface LockWrapper<W extends Lock> extends Lock, Wrapper<W> {
	@Override
	default void lock() {
		getSource().lock();
	}

	@Override
	default void lockInterruptibly() throws InterruptedException {
		getSource().lockInterruptibly();
	}

	@Override
	default Condition newCondition() {
		return getSource().newCondition();
	}

	@Override
	default boolean tryLock() {
		return getSource().tryLock();
	}

	@Override
	default boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
		return getSource().tryLock(time, unit);
	}

	@Override
	default void unlock() {
		getSource().unlock();
	}

}
