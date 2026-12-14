package run.soeasy.framework.data.kv;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

import java.util.Map;

/**
 * 内存 Map 桶实现（原子操作版）
 * <p>所有写入操作均采用 Map 原生原子方法，单操作无检查-执行竞态；
 * 为保证完整原子性与线程安全，请传入线程安全 Map 实现（如 {@link java.util.concurrent.ConcurrentHashMap}）。
 *
 * @param <K> 键类型
 * @param <V> 值类型
 */
@RequiredArgsConstructor
@Getter
public class MapBucket<K, V> implements Bucket<K, V> {

    @NonNull
    private final Map<K, V> map;

    /**
     * 删除：原子移除键，存在则成功
     */
    @Override
    public Signal delete(@NonNull K key) {
        V old = map.remove(key);
        return old != null ? Signal.success() : Signal.failure();
    }

    @Override
    public boolean exists(@NonNull K key) {
        return map.containsKey(key);
    }

    @Override
    public V get(@NonNull K key) {
        return map.get(key);
    }

    /**
     * 新增：原子写入，仅当 key 不存在时成功
     */
    @Override
    public Signal insert(@NonNull K key, @NonNull V value) {
        V old = map.putIfAbsent(key, value);
        return old == null ? Signal.success() : Signal.failure();
    }

    @Override
    public Streamable<K> keys() {
        return Streamable.of(map.keySet());
    }

    /**
     * 更新：原子替换，仅当 key 存在时成功
     */
    @Override
    public Signal update(@NonNull K key, @NonNull V value) {
        V old = map.replace(key, value);
        return old != null ? Signal.success() : Signal.failure();
    }

    /**
     * 覆盖写入：原子写入，无论是否存在均成功
     */
    @Override
    public Signal upsert(@NonNull K key, @NonNull V value) {
        map.put(key, value);
        return Signal.success();
    }
}
