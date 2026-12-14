package run.soeasy.framework.redis.locks;

import java.util.concurrent.locks.Lock;

import org.redisson.api.RedissonClient;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.concurrent.locks.LockFactory;

/**
 * Redisson 分布式锁工厂
 */
@Getter
@RequiredArgsConstructor
public class RedissonLockFactory implements LockFactory {

	@NonNull
	private final RedissonClient redissonClient;

	@Override
	public Lock getLock(@NonNull String key) {
		return redissonClient.getLock(key);
	}
}
