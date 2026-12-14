package run.soeasy.framework.redis.locks;

import java.util.Collections;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import lombok.NonNull;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

/**
 * Redis 可重入分布式锁
 * <p>
 * 基于 Redis Hash 结构 + Lua 脚本实现，严格遵循 Java 标准 {@link Lock} 接口语义；
 * 同一线程多次加锁自动递增重入计数，解锁按计数递减，计数归零释放锁；
 * 自带锁租期，到期自动释放，避免客户端异常导致的死锁。
 * <p>
 * 支持两种续期模式：
 * <ul>
 * <li>手动续期：调用 {@link #renewLease(long, TimeUnit)} 主动刷新锁租期</li>
 * <li>自动看门狗续期：构造传入调度器后，加锁成功自动启动定时续期，持有期间持续有效</li>
 * </ul>
 *
 * <h3>使用方式</h3>
 * <ul>
 * <li>直接实例化：自定义锁键、租期、重试间隔、可选看门狗调度器</li>
 * <li>工厂获取：通过 {@link RedisTemplateLockFactory} 统一配置创建</li>
 * </ul>
 */
public class RedisTemplateReentrantLock implements Lock {

    /**
     * 加锁 Lua 脚本：可重入逻辑
     * KEYS[1]：锁键名
     * ARGV[1]：线程唯一标识
     * ARGV[2]：锁租期（毫秒）
     * 返回：1=加锁成功，0=加锁失败
     */
    private static final RedisScript<Long> LOCK_SCRIPT = new DefaultRedisScript<>(
            "if (redis.call('exists', KEYS[1]) == 0) then "
                    + "redis.call('hset', KEYS[1], ARGV[1], 1); "
                    + "redis.call('pexpire', KEYS[1], ARGV[2]); "
                    + "return 1; "
                    + "elseif (redis.call('hexists', KEYS[1], ARGV[1]) == 1) then "
                    + "redis.call('hincrby', KEYS[1], ARGV[1], 1); "
                    + "redis.call('pexpire', KEYS[1], ARGV[2]); "
                    + "return 1; "
                    + "else "
                    + "return 0; "
                    + "end",
            Long.class);

    /**
     * 解锁 Lua 脚本：可重入计数递减
     * KEYS[1]：锁键名
     * ARGV[1]：线程唯一标识
     * 返回：1=解锁成功，0=非当前线程持有锁
     */
    private static final RedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if (redis.call('hexists', KEYS[1], ARGV[1]) == 0) then "
                    + "return 0; "
                    + "end; "
                    + "local count = redis.call('hincrby', KEYS[1], ARGV[1], -1); "
                    + "if (count == 0) then "
                    + "redis.call('del', KEYS[1]); "
                    + "return 1; "
                    + "else "
                    + "return 1; "
                    + "end",
            Long.class);

    /**
     * 续期 Lua 脚本：仅当前线程持有锁时刷新租期
     * KEYS[1]：锁键名
     * ARGV[1]：线程唯一标识
     * ARGV[2]：新租期（毫秒）
     * 返回：1=续期成功，0=锁不存在/非当前线程持有
     */
    private static final RedisScript<Long> RENEW_LEASE_SCRIPT = new DefaultRedisScript<>(
            "if (redis.call('hexists', KEYS[1], ARGV[1]) == 1) then "
                    + "redis.call('pexpire', KEYS[1], ARGV[2]); "
                    + "return 1; "
                    + "else "
                    + "return 0; "
                    + "end",
            Long.class);

    private final String lockKey;
    private final RedisTemplate<String, Object> redisTemplate;
    private final long leaseTimeMs;
    private final long retryIntervalMs;

    /**
     * 看门狗调度器：null 则不启用自动续期
     */
    private final ScheduledExecutorService watchdogExecutor;

    /**
     * 看门狗任务句柄：volatile 保证多线程可见性
     */
    private volatile ScheduledFuture<?> watchdogFuture;

    /**
     * 创建可重入分布式锁（默认租期3秒，重试间隔100毫秒，无自动续期）
     *
     * @param lockKey       锁键名
     * @param redisTemplate Redis 操作模板
     */
    public RedisTemplateReentrantLock(@NonNull String lockKey,
                                       @NonNull RedisTemplate<String, Object> redisTemplate) {
        this(lockKey, redisTemplate, 3000, 100, null);
    }

    /**
     * 创建可重入分布式锁（自定义租期与重试间隔，无自动续期）
     *
     * @param lockKey         锁键名
     * @param redisTemplate   Redis 操作模板
     * @param leaseTimeMs     锁租期，毫秒
     * @param retryIntervalMs 加锁重试间隔，毫秒
     */
    public RedisTemplateReentrantLock(@NonNull String lockKey,
                                       @NonNull RedisTemplate<String, Object> redisTemplate,
                                       long leaseTimeMs,
                                       long retryIntervalMs) {
        this(lockKey, redisTemplate, leaseTimeMs, retryIntervalMs, null);
    }

    /**
     * 创建可重入分布式锁（全参数，支持自动看门狗续期）
     *
     * @param lockKey          锁键名
     * @param redisTemplate    Redis 操作模板
     * @param leaseTimeMs      锁租期，毫秒
     * @param retryIntervalMs  加锁重试间隔，毫秒
     * @param watchdogExecutor 看门狗调度器；传入 null 则不启用自动续期
     */
    public RedisTemplateReentrantLock(@NonNull String lockKey,
                                       @NonNull RedisTemplate<String, Object> redisTemplate,
                                       long leaseTimeMs,
                                       long retryIntervalMs,
                                       ScheduledExecutorService watchdogExecutor) {
        this.lockKey = lockKey;
        this.redisTemplate = redisTemplate;
        this.leaseTimeMs = leaseTimeMs;
        this.retryIntervalMs = retryIntervalMs;
        this.watchdogExecutor = watchdogExecutor;
    }

    /**
     * 获取锁键名
     */
    public String getLockKey() {
        return lockKey;
    }

    private String getThreadId() {
        return String.valueOf(Thread.currentThread().getId());
    }

    /**
     * 手动刷新锁租期
     * <p>仅当前线程持有锁时生效，刷新后锁的过期时间重置为指定时长
     *
     * @param leaseTime 新租期时长
     * @param unit      时间单位
     * @return true=续期成功；false=锁不存在或非当前线程持有
     */
    public boolean renewLease(long leaseTime, @NonNull TimeUnit unit) {
        long leaseMs = unit.toMillis(leaseTime);
        Long result = redisTemplate.execute(
                RENEW_LEASE_SCRIPT,
                Collections.singletonList(lockKey),
                getThreadId(),
                leaseMs
        );
        return result != null && result == 1;
    }

    /**
     * 启动看门狗自动续期
     */
    private void startWatchdog() {
        if (watchdogExecutor == null || watchdogFuture != null) {
            return;
        }
        // 续期周期为租期的 1/3，保证过期前完成续期
        long periodMs = Math.max(leaseTimeMs / 3, 100);
        watchdogFuture = watchdogExecutor.scheduleAtFixedRate(
                () -> {
                    boolean success = renewLease(leaseTimeMs, TimeUnit.MILLISECONDS);
                    // 续期失败则终止看门狗
                    if (!success) {
                        stopWatchdog();
                    }
                },
                periodMs,
                periodMs,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * 停止看门狗
     */
    private void stopWatchdog() {
        ScheduledFuture<?> future = watchdogFuture;
        if (future != null) {
            future.cancel(false);
            watchdogFuture = null;
        }
    }

    @Override
    public void lock() {
        while (!tryLock()) {
            try {
                Thread.sleep(retryIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while acquiring lock", e);
            }
        }
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        while (!tryLock()) {
            Thread.sleep(retryIntervalMs);
        }
    }

    @Override
    public boolean tryLock() {
        Long result = redisTemplate.execute(
                LOCK_SCRIPT,
                Collections.singletonList(lockKey),
                getThreadId(),
                leaseTimeMs
        );
        boolean success = result != null && result == 1;
        if (success) {
            startWatchdog();
        }
        return success;
    }

    @Override
    public boolean tryLock(long time, @NonNull TimeUnit unit) throws InterruptedException {
        long timeoutMs = unit.toMillis(time);
        long startTime = System.currentTimeMillis();
        while (!tryLock()) {
            if (System.currentTimeMillis() - startTime >= timeoutMs) {
                return false;
            }
            Thread.sleep(retryIntervalMs);
        }
        return true;
    }

    @Override
    public void unlock() {
        Long result = redisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(lockKey),
                getThreadId()
        );
        if (result == null || result == 0) {
            throw new IllegalMonitorStateException("Lock not held by current thread");
        }
        // 解锁后停止看门狗
        stopWatchdog();
    }

    @Override
    public Condition newCondition() {
        throw new UnsupportedOperationException("Condition is not supported for Redis distributed lock");
    }
}
