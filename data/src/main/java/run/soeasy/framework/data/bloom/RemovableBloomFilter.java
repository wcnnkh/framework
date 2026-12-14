package run.soeasy.framework.data.bloom;

import lombok.NonNull;

/**
 * 可删除布隆过滤器：支持元素级删除的布隆过滤器扩展
 * <p>
 * 在标准布隆过滤器核心特性的基础上，扩展元素级别的删除能力； 接口仅定义删除能力契约，具体实现方式不做限制（可采用计数布隆、分桶重建等任意方案）。
 *
 * <h3>实现约束</h3>
 * <ul>
 * <li>删除操作不得破坏「无假阴性」的核心承诺：已存在的元素删除后不得被判定为不存在</li>
 * <li>元素本身不存在时执行删除，应无副作用直接返回</li>
 * <li>删除能力通常伴随额外的空间开销或性能开销，需根据场景选型</li>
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
public interface RemovableBloomFilter<E> extends ClearableBloomFilter<E> {

	/**
	 * 删除单个元素
	 * <p>
	 * 仅当元素对应所有标记均有效时执行删除；若元素本身不存在，无副作用直接返回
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
