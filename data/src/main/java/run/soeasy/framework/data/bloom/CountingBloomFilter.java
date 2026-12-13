package run.soeasy.framework.data.bloom;

import lombok.NonNull;

/**
 * 计数布隆过滤器（Counting Bloom Filter）：支持元素级删除的布隆过滤器扩展
 * <p>
 * 在标准布隆过滤器的基础上，将每个二进制位替换为计数器（工业界通常为 4 位）： 添加元素时对应计数器递增，删除元素时对应计数器递减，计数器归 0
 * 时判定为元素不存在， 以此在保留布隆核心特性的前提下，实现元素级别的删除能力。
 *
 * <h3>核心权衡</h3>
 * <ul>
 * <li>空间开销：约为标准布隆过滤器的 4 倍，以空间成本换取删除能力</li>
 * <li>计数溢出风险：若单个计数器被过多元素映射导致溢出，会破坏「无假阴性」的核心承诺</li>
 * <li>适用前提：需控制元素总数量在设计容量范围内，避免溢出失效</li>
 * </ul>
 *
 * <h3>适用场景</h3>
 * <ul>
 * <li>需要频繁单元素删除、且元素总量可控的场景</li>
 * <li>数据生命周期较短、需要定期清理的缓存前置拦截</li>
 * </ul>
 *
 * @param <E> 过滤器支持的元素类型
 */
public interface CountingBloomFilter<E> extends BloomFilter<E> {

	/**
	 * 删除单个元素
	 * <p>
	 * 仅当元素对应所有计数器均大于 0 时执行删除；若元素本身不存在，无副作用直接返回
	 * 
	 * @param element 待删除元素，不支持 null
	 * @return 是否执行了删除操作；元素本身不存在时返回 false
	 */
	boolean remove(@NonNull E element);

	/**
	 * 批量删除元素
	 * 
	 * @param elements 待删除元素集合，不支持 null 元素
	 */
	default void removeAll(@NonNull Iterable<E> elements) {
		elements.forEach(this::remove);
	}
}
