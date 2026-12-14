package run.soeasy.framework.redis.locks;

import lombok.NonNull;
import org.springframework.data.redis.core.RedisTemplate;
import run.soeasy.framework.core.concurrent.locks.LockFactory;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.Lock;

/**
 * RedisTemplate 可重入分布式锁工厂
 * <p>统一配置、批量创建 {@link RedisTemplateReentrantLock} 实例；
 * 支持全局配置锁租期、重试间隔、可选看门狗自动续期，适合全局统一锁策略的场景。
 */
public class RedisTemplateLockFactory implements LockFactory {

    @NonNull
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 默认锁租期（毫秒）
     */
    private final long defaultLeaseTimeMs;

    /**
     * 加锁重试间隔（毫秒）
     */
    private final long retryIntervalMs;

    /**
     * 看门狗调度器：null 则所有锁均不启用自动续期
     */
    private final ScheduledExecutorService watchdogExecutor;

    /**
     * 创建锁工厂（默认租期3秒，重试间隔100毫秒，无自动续期）
     * @param redisTemplate Redis 操作模板
     */
    public RedisTemplateLockFactory(@NonNull RedisTemplate<String, Object> redisTemplate) {
        this(redisTemplate, 3000, 100, null);
    }

    /**
     * 创建锁工厂（自定义租期与重试间隔，无自动续期）
     * @param redisTemplate Redis 操作模板
     * @param defaultLeaseTimeMs 默认锁租期，毫秒
     * @param retryIntervalMs 加锁重试间隔，毫秒
     */
    public RedisTemplateLockFactory(@NonNull RedisTemplate<String, Object> redisTemplate,
                                    long defaultLeaseTimeMs,
                                    long retryIntervalMs) {
        this(redisTemplate, defaultLeaseTimeMs, retryIntervalMs, null);
    }

    /**
     * 创建锁工厂（全参数，支持全局看门狗自动续期）
     * @param redisTemplate Redis 操作模板
     * @param defaultLeaseTimeMs 默认锁租期，毫秒
     * @param retryIntervalMs 加锁重试间隔，毫秒
     * @param watchdogExecutor 看门狗调度器；传入 null 则不启用自动续期
     */
    public RedisTemplateLockFactory(@NonNull RedisTemplate<String, Object> redisTemplate,
                                    long defaultLeaseTimeMs,
                                    long retryIntervalMs,
                                    ScheduledExecutorService watchdogExecutor) {
        this.redisTemplate = redisTemplate;
        this.defaultLeaseTimeMs = defaultLeaseTimeMs;
        this.retryIntervalMs = retryIntervalMs;
        this.watchdogExecutor = watchdogExecutor;
    }

    @Override
    public Lock getLock(@NonNull String key) {
        return new RedisTemplateReentrantLock(
                key,
                redisTemplate,
                defaultLeaseTimeMs,
                retryIntervalMs,
                watchdogExecutor
        );
    }
}
