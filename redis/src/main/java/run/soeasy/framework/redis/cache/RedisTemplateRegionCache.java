package run.soeasy.framework.redis.cache;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.kv.Bucket;
import run.soeasy.framework.data.kv.Cache;
import run.soeasy.framework.data.kv.RegionCache;

/**
 * 注意：所有过期操作均作用于整个分区，Redis Hash 不支持字段级独立 TTL
 * 
 * @param <K>
 * @param <V>
 */
@Getter
@RequiredArgsConstructor
public class RedisTemplateRegionCache<K, V> implements RegionCache<K, K, V> {

	@NonNull
	private final RedisTemplate<K, V> redisTemplate;

	/**
	 * SCAN 单次迭代批量大小
	 */
	private static final int SCAN_BATCH_SIZE = 1000;

	// ==================== 分区级操作 ====================

	@Override
	public boolean exists(@NonNull K key) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(key));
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
	 * 新增分区：仅当分区不存在时写入成功
	 */
	@Override
	public Signal insert(@NonNull K key, @NonNull Bucket<K, V> value) {
		try {
			if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
				return Signal.failure();
			}
			Map<K, V> dataMap = value.queryAll().stream()
					.collect(Collectors.toMap(KeyValue::getKey, KeyValue::getValue));
			redisTemplate.opsForHash().putAll(key, dataMap);
			return Signal.success();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 更新分区：仅当分区存在时覆盖写入
	 */
	@Override
	public Signal update(@NonNull K key, @NonNull Bucket<K, V> value) {
		try {
			if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
				return Signal.failure();
			}
			Map<K, V> dataMap = value.queryAll().stream()
					.collect(Collectors.toMap(KeyValue::getKey, KeyValue::getValue));
			redisTemplate.opsForHash().putAll(key, dataMap);
			return Signal.success();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 覆盖写入分区：无论分区是否存在都写入
	 */
	@Override
	public Signal upsert(@NonNull K key, @NonNull Bucket<K, V> value) {
		try {
			Map<K, V> dataMap = value.queryAll().stream()
					.collect(Collectors.toMap(KeyValue::getKey, KeyValue::getValue));
			redisTemplate.opsForHash().putAll(key, dataMap);
			return Signal.success();
		} catch (Exception e) {
			return Signal.failure(e);
		}
	}

	/**
	 * 枚举所有分区键（SCAN 增量迭代，生产环境安全）
	 */
	@Override
	public Streamable<K> keys() {
		return keys(1000);
	}

	public Streamable<K> keys(long batchSize) {
		return Streamable.of(() -> redisTemplate.scan(ScanOptions.scanOptions().count(batchSize).build()).stream());
	}

	/**
	 * 获取分区缓存视图（轻量代理，不持有数据）
	 */
	@Override
	public Cache<K, V> get(@NonNull K key) {
		return new HashCacheView(key);
	}

	// ==================== 分区内缓存视图 ====================

	/**
	 * Hash 分区缓存视图：代理所有操作到对应 Hash 表
	 * <p>
	 * 注意：所有过期操作均作用于整个分区，Redis Hash 不支持字段级独立 TTL
	 */
	private class HashCacheView implements Cache<K, V> {

		private final K hashKey;

		HashCacheView(K hashKey) {
			this.hashKey = hashKey;
		}

		@Override
		public boolean exists(@NonNull K key) {
			return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(hashKey, key));
		}

		@Override
		public V get(@NonNull K key) {
			@SuppressWarnings("unchecked")
			V value = (V) redisTemplate.opsForHash().get(hashKey, key);
			return value;
		}

		@Override
		public Signal delete(@NonNull K key) {
			try {
				Long deleted = redisTemplate.opsForHash().delete(hashKey, key);
				return deleted != null && deleted > 0 ? Signal.success() : Signal.failure();
			} catch (Exception e) {
				return Signal.failure(e);
			}
		}

		/**
		 * 新增字段：仅当字段不存在时写入成功
		 */
		@Override
		public Signal insert(@NonNull K key, @NonNull V value) {
			try {
				Boolean success = redisTemplate.opsForHash().putIfAbsent(hashKey, key, value);
				return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
			} catch (Exception e) {
				return Signal.failure(e);
			}
		}

		/**
		 * 更新字段：仅当字段存在时更新成功
		 */
		@Override
		public Signal update(@NonNull K key, @NonNull V value) {
			try {
				if (!Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(hashKey, key))) {
					return Signal.failure();
				}
				redisTemplate.opsForHash().put(hashKey, key, value);
				return Signal.success();
			} catch (Exception e) {
				return Signal.failure(e);
			}
		}

		/**
		 * 覆盖写入字段：无论是否存在都写入
		 */
		@Override
		public Signal upsert(@NonNull K key, @NonNull V value) {
			try {
				redisTemplate.opsForHash().put(hashKey, key, value);
				return Signal.success();
			} catch (Exception e) {
				return Signal.failure(e);
			}
		}

		/**
		 * 设置分区过期时间
		 * <p>
		 * 注意：Redis Hash 不支持字段级 TTL，此处对整个分区生效
		 */
		@Override
		public Signal expire(@NonNull K key, long ttl, @NonNull TimeUnit timeUnit) {
			try {
				Boolean success = redisTemplate.expire(hashKey, ttl, timeUnit);
				return Boolean.TRUE.equals(success) ? Signal.success() : Signal.failure();
			} catch (Exception e) {
				return Signal.failure(e);
			}
		}

		@Override
		public Signal insert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
			Signal insertResult = insert(key, value);
			if (insertResult.isSuccess()) {
				expire(key, ttl, timeUnit);
			}
			return insertResult;
		}

		@Override
		public Signal update(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
			Signal updateResult = update(key, value);
			if (updateResult.isSuccess()) {
				expire(key, ttl, timeUnit);
			}
			return updateResult;
		}

		@Override
		public Signal upsert(@NonNull K key, @NonNull V value, long ttl, @NonNull TimeUnit timeUnit) {
			Signal upsertResult = upsert(key, value);
			if (upsertResult.isSuccess()) {
				expire(key, ttl, timeUnit);
			}
			return upsertResult;
		}

		@SuppressWarnings("unchecked")
		public Streamable<K> keys(long batchSize) {
			return Streamable.of(
					() -> redisTemplate.opsForHash().scan(hashKey, ScanOptions.scanOptions().count(batchSize).build())
							.stream().map((entry) -> (K) entry.getKey()));
		}

		/**
		 * 枚举分区内所有字段（HSCAN 增量迭代，避免大 Hash 阻塞）
		 */
		@Override
		public Streamable<K> keys() {
			return keys(SCAN_BATCH_SIZE);
		}

	}
}
