package run.soeasy.framework.data.bloom;

/**
 * 支持整体清空的布隆过滤器。
 *
 * <p>
 * 继承 {@link BloomFilter}，新增 {@link #clear()} 重置能力；
 * 注意：标准布隆过滤器本身不支持删除单个元素，此方法仅将整个过滤器恢复为空初始状态， 不能用来移除某一条数据。
 *
 * @param <E> 元素类型
 */
public interface ClearableBloomFilter<E> extends BloomFilter<E> {

	/**
	 * 清空布隆过滤器，恢复到未写入任何元素的初始状态。
	 * <p>
	 * 契约说明：
	 * <ul>
	 * <li>清空之后 {@link #mightContain(Object)} 对任意元素都返回 false；</li>
	 * <li>该操作是整体重置，<b>不代表支持删除单个元素</b>；</li>
	 * <li>并发场景下，实现类需要自行保证该方法的线程安全语义。</li>
	 * </ul>
	 */
	void clear();
}
