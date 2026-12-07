package run.soeasy.framework.core.strings;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TokenIndexPlaceholderReplacer implements IndexPlaceholderReplacer {

	/**
	 * 完整占位符文本，作为整体匹配；例如："?"、"{}"、"@@"
	 */
	@NonNull
	private final String placeholder;

	@Override
	public String replace(@NonNull String template, @NonNull PlaceholderResolver placeholderResolver) {
		if (template.isEmpty() || placeholder.isEmpty()) {
			return template;
		}
		final int phLen = placeholder.length();
		final int templateLen = template.length();
		StringBuilder sb = new StringBuilder(template.length() + 16);
		int pos = 0;
		int argIndex = 0;

		while (pos < templateLen) {
			char current = template.charAt(pos);
			// 转义符 \ 处理
			if (current == '\\') {
				// \ + 占位符：转义，原样输出占位符，不替换
				if (pos + phLen + 1 <= templateLen && template.startsWith(placeholder, pos + 1)) {
					sb.append(placeholder);
					pos += 1 + phLen;
					continue;
				}
				// 普通反斜杠（后面不是占位符），直接输出
				sb.append(current);
				pos++;
				continue;
			}

			// 命中完整占位符
			if (pos + phLen <= templateLen && template.startsWith(placeholder, pos)) {
				String val = placeholderResolver.resolvePlaceholder(argIndex);
				if (val == null) {
					sb.append(val);
				} else {
					// 下标不存在，保留原始占位符
					sb.append(placeholder);
				}
				argIndex++;
				pos += phLen;
				continue;
			}

			// 普通字符
			sb.append(current);
			pos++;
		}
		return sb.toString();
	}
}
