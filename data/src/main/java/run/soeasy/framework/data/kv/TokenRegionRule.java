package run.soeasy.framework.data.kv;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.stream.Streamable;

/**
 * 分隔符式分区规则
 * <p>
 * 转义规则：
 * <ul>
 * <li>转义符：反斜杠 {@code \}</li>
 * <li>业务key中的分隔符会被转义为 {@code \分隔符}，拆分时不会被切断</li>
 * <li>业务key中的反斜杠会被转义为 {@code \\}</li>
 * <li>支持多字符分隔符，全程字面匹配，非正则</li>
 * </ul>
 */
@Getter
@RequiredArgsConstructor
public class TokenRegionRule implements RegionRule<String> {

	@NonNull
	private final String token;

	/**
	 * 编码：分段 → 带转义的复合key
	 */
	@Override
	public String encode(@NonNull Streamable<String> source) {
		return source.map(this::escapeSegment).collect(Collectors.joining(token));
	}

	/**
	 * 解码：复合key → 拆分后的分段（自动过滤空分段）
	 */
	@Override
	public Streamable<String> decode(@NonNull String target) {
		List<String> parts = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		boolean escaped = false;
		int tokenLen = token.length();
		int i = 0;

		while (i < target.length()) {
			if (escaped) {
				// 转义状态：直接追加当前字符，结束转义
				current.append(target.charAt(i));
				escaped = false;
				i++;
			} else {
				if (target.charAt(i) == '\\') {
					// 遇到转义符，进入转义状态
					escaped = true;
					i++;
				} else if (target.startsWith(token, i)) {
					// 遇到未转义的分隔符，完成一个分段
					parts.add(current.toString());
					current.setLength(0);
					i += tokenLen;
				} else {
					// 普通字符
					current.append(target.charAt(i));
					i++;
				}
			}
		}

		// 处理末尾剩余的转义符（异常场景兜底）
		if (escaped) {
			current.append('\\');
		}
		// 最后一个分段
		parts.add(current.toString());

		// 过滤空分段，避免首尾分隔符产生非法空分区
		return Streamable.array(parts.stream().filter(s -> !s.isEmpty()).toArray(String[]::new));
	}

	/**
	 * 单个分段转义：先转义反斜杠，再转义分隔符
	 */
	private String escapeSegment(String segment) {
		// 顺序不可颠倒：必须先转义反斜杠本身，否则转义分隔符产生的反斜杠会被二次转义
		String escaped = segment.replace("\\", "\\\\");
		escaped = escaped.replace(token, "\\" + token);
		return escaped;
	}
}
