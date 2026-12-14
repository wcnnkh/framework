package run.soeasy.framework.data;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class TokenDataKeyResolver implements DataKeyResolver {

	private final String token;

	/**
	 * 转义单个字符串片段：先转义反斜杠本身，再转义分隔符
	 * <p>
	 * 与 {@code TokenRegionRule.escapeSegment} 规则完全一致，保证编解码可逆
	 */
	private String escape(String raw) {
		if (raw == null) {
			return "";
		}
		// 顺序不可颠倒：必须先转义反斜杠，否则转义分隔符产生的反斜杠会被二次转义
		String escaped = raw.replace("\\", "\\\\");
		escaped = escaped.replace(token, "\\" + token);
		return escaped;
	}

	@Override
	public <E extends FieldAccessor> @NonNull String resolveKey(@NonNull DataMapping<E> dataMapping) {
		StringBuilder sb = new StringBuilder();
		// 分区前缀转义后作为第一段
		sb.append(escape(resolveRegion(dataMapping)));

		// 追加主键部分：字段名 + 分隔符 + 字段值，多个主键用分隔符拼接
		boolean first = true;
		for (E field : dataMapping.elements().filter(field -> field.isPrimaryKey()).toList()) {
			if (!first) {
				sb.append(token);
			}
			first = false;

			String fieldName = escape(field.getName());
			String fieldValue = escape(String.valueOf(field.get()));
			sb.append(fieldName).append(token).append(fieldValue);
		}

		return sb.toString();
	}

	@Override
	public <E extends FieldDescriptor> @NonNull String resolveRegion(@NonNull DataMapping<E> dataMapping) {
		return dataMapping.getName();
	}
}
