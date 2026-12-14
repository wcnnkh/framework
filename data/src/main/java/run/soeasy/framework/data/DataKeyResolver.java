package run.soeasy.framework.data;

import lombok.NonNull;

/**
 * 数据键解析器：负责从数据映射中提取并编码分区标识与数据主键
 * <p>与 {@link RegionRule} 配合完成分区路由：
 * <ul>
 * <li>本接口：从业务数据映射中提取分区、主键信息，编码为字符串键</li>
 * <li>{@link RegionRule}：负责字符串键的分段拼接与拆分解析</li>
 * </ul>
 * 所有生成的键均内置转义逻辑，避免分隔符与业务内容冲突，保证与 {@code RegionRule} 双向可逆。
 */
public interface DataKeyResolver {

    /**
     * 创建基于分隔符的键解析器
     * @param token 分隔符
     * @return 分隔符式键解析器实例
     */
    static DataKeyResolver token(@NonNull String token) {
        return new TokenDataKeyResolver(token);
    }

    /**
     * 解析生成完整数据键（分区标识 + 主键组合）
     * <p>生成规则：分区名 + 分隔符 + 主键字段名 + 分隔符 + 主键值；多主键按顺序拼接
     * @param dataMapping 数据映射（可访问值）
     * @param <E> 字段访问器类型
     * @return 编码后的完整数据键，可直接用于存储层路由
     */
    <E extends FieldAccessor> @NonNull String resolveKey(@NonNull DataMapping<E> dataMapping);

    /**
     * 解析生成分区标识
     * <p>默认取数据映射的名称作为分区键，用于定位到对应分区存储
     * @param dataMapping 数据映射描述符
     * @param <E> 字段描述符类型
     * @return 编码后的分区标识
     */
    <E extends FieldDescriptor> @NonNull String resolveRegion(@NonNull DataMapping<E> dataMapping);
}
