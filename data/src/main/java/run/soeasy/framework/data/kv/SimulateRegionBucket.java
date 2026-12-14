package run.soeasy.framework.data.kv;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.stream.Streamable;

/**
 * 通用分区模拟装饰器：基于任意底层 Bucket，用 Codec 拼接 key 模拟出一级分区 可无限嵌套复用，无需为每层单独编写实现
 */
@RequiredArgsConstructor
class SimulateRegionBucket<K, V, W extends Bucket<K, V>> implements RegionBucket<K, K, V> {

	// 底层 Bucket，可以是物理原生桶，也可以是另一个分区模拟视图
	protected final W underlying;
	// 分区 key 编解码器
	protected final RegionRule<K> regionRule;

	@Override
	public @NonNull Bucket<K, V> get(@NonNull K regionKey) {
		// 永远返回轻量分区视图，非空
		return new RegionViewBucket<>(regionKey, underlying, regionRule);
	}

	@Override
	public boolean exists(@NonNull K regionKey) {
		// 遍历底层 key 拆分判断，仅遍历直接底层，不会全量跨层扫描
		return underlying.keys().map(regionRule::decode).anyMatch(parts -> parts.getFirst().equals(regionKey));
	}

	@Override
	public Signal delete(@NonNull K regionKey) {
		// 删除该分区下所有数据，仅遍历直接底层
		return underlying.batchDelete(underlying.keys().filter(k -> regionRule.decode(k).getFirst().equals(regionKey)));
	}

	@Override
	public Streamable<K> keys() {
		// 枚举分区，仅遍历直接底层拆分去重
		return underlying.keys().map(regionRule::decode).map(Streamable::getFirst).distinct();
	}
}
