package run.soeasy.framework.redis.cache;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.kv.Cache;

@Getter
@RequiredArgsConstructor
public class RedisTemplateCache<K, V> implements Cache<K, V> {

	@NonNull
	private final RedisTemplate<K, V> redisTemplate;

	// ==================== 基础读写 ====================

	@Override
	public boolean exists(@NonNull K key) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(key));
	}

	@Override
	public V get(@NonNull K key) {
		return redisTemplate.opsForValue().get(key);
	}

	@Override
	public Signal delete(@NonNull K key) {
		try {
			Boolean deleted = redisTemplate.delete(key);
			return Boolean.TRUE.equals(deleted) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 新增：仅当 key 不存在时写入成功
	 */
	@Override
	public Signal insert(@NonNull K key, @NonNull V value) {
		try {
			Boolean success = redisTemplate.opsForValue().setIfAbsent(key, value);
			return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 更新：仅当 key 存在时更新成功
	 */
	@Override
	public Signal update(@NonNull K key, @NonNull V value) {
		try {
			Boolean success = redisTemplate.opsForValue().setIfPresent(key, value);
			return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 覆盖写入：无论 key 是否存在都写入
	 */
	@Override
	public Signal upsert(@NonNull K key, @NonNull V value) {
		try {
			redisTemplate.opsForValue().set(key, value);
			return Signal.success();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	// ==================== 过期能力 ====================

	@Override
	public Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit) {
		try {
			Boolean success = redisTemplate.expire(key, ttl, timeUnit);
			return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	@Override
	public Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		try {
			Boolean success = redisTemplate.opsForValue().setIfAbsent(key, value, ttl, timeUnit);
			return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	@Override
	public Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		try {
			Boolean success = redisTemplate.opsForValue().setIfPresent(key, value, ttl, timeUnit);
			return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	@Override
	public Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
		try {
			redisTemplate.opsForValue().set(key, value, ttl, timeUnit);
			return Signal.success();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	// ==================== 键枚举 ====================
	/**
	 * 全量枚举键（SCAN 增量迭代实现，生产环境安全）
	 * <p>
	 * 避免使用 Redis {@code KEYS} 全量命令导致的实例阻塞，通过游标增量迭代获取所有键。
	 */
	@Override
	public Streamable<K> keys() {
		return keys(1000);
	}

	public Streamable<K> keys(long batchSize) {
		return Streamable.of(() -> redisTemplate.scan(ScanOptions.scanOptions().count(batchSize).build()).stream());
	}
}
