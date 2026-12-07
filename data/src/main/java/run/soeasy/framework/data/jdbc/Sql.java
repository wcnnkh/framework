package run.soeasy.framework.data.jdbc;

import java.io.Serializable;
import java.util.Arrays;

import lombok.Data;
import lombok.NonNull;
import run.soeasy.framework.core.streaming.Streamable;
import run.soeasy.framework.core.strings.StringUtils;
import run.soeasy.framework.core.strings.TokenIndexPlaceholderReplacer;

/**
 * SQL语句与参数封装类，用于统一管理SQL字符串及其对应的参数数组，
 * 提供SQL格式化显示、参数与占位符校验、SQL片段截取等功能，方便SQL的构建、调试与处理。
 * 
 * <p>
 * 该类支持将SQL中的占位符（?）与实际参数关联，可生成带实际参数的SQL字符串（便于调试），
 * 并验证参数数量与占位符数量的一致性，避免SQL执行时的参数不匹配问题。
 * 
 * @author soeasy.run
 */
@Data
public class Sql implements Serializable {

	/**
	 * SQL参数占位符常量，对应标准SQL中的"?"
	 */
	private static final String PARAMETER_PLACEHOLDER = "?";

	public static final TokenIndexPlaceholderReplacer PLACEHOLDER_REPLACER = new TokenIndexPlaceholderReplacer(
			PARAMETER_PLACEHOLDER);

	/**
	 * 序列化版本号，确保对象序列化与反序列化的兼容性
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * SQL语句字符串（包含参数占位符"?"）
	 */
	@NonNull
	private final String script;

	/**
	 * SQL语句对应的参数数组，与statement中的"?"一一对应
	 */
	@NonNull
	private final Object[] args;

	public Sql(@NonNull String script, @NonNull Object... args) {
		this.script = script;
		this.args = args;
	}

	/**
	 * 生成可直接执行的SQL字符串（替换占位符为实际参数）
	 * 
	 * <p>
	 * 处理逻辑： 1. 遍历参数数组，依次替换SQL中的"?"占位符； 2. 对null值显示为"null"； 3. 基本类型（非字符型）直接显示值； 4.
	 * 其他类型（如字符串）添加单引号包裹，并转义单引号（避免SQL语法错误）。
	 * 
	 * @return 替换占位符后的SQL字符串（可用于调试或直接执行）
	 */
	public String display() {
		return PLACEHOLDER_REPLACER.replace(script, Streamable.array(args));
	}

	/**
	 * 返回SQL语句与参数的简要描述（用于日志或调试）
	 * 
	 * <p>
	 * 格式： - 无参数：直接返回SQL语句 - 有参数：[SQL语句] - [参数数组toString()]
	 * 
	 * @return SQL与参数的字符串表示
	 */
	@Override
	public String toString() {
		if (args == null || args.length == 0) {
			return script;
		} else {
			StringBuilder sb = new StringBuilder();
			sb.append("[").append(script).append("]");
			sb.append(" - ").append(Arrays.toString(args));
			return sb.toString();
		}
	}

	/**
	 * 判断SQL是否有效（参数数量与占位符数量一致）
	 *
	 * @return 有效（数量一致）返回true，无效返回false
	 */
	public boolean isValid() {
		return args.length == StringUtils.count(script, PARAMETER_PLACEHOLDER);
	}

	/**
	 * 验证参数数量与占位符数量是否一致，不一致则抛出异常
	 *
	 * @throws IllegalStateException 当参数数量与占位符数量不匹配时抛出
	 */
	public void verification() throws IllegalStateException {
		if (!isValid()) {
			throw new IllegalStateException(
					"The number of parameter placeholders is inconsistent with the number of parameters <" + toString()
							+ ">");
		}
	}

	/**
	 * 截取SQL的指定片段，并提取对应的参数，生成新的Sql对象
	 * 
	 * <p>
	 * 逻辑： 1. 先验证原SQL的有效性（参数与占位符数量一致）； 2. 截取SQL字符串从start到end的子串； 3.
	 * 计算截取片段中的占位符数量，提取原参数数组中对应的部分； 4. 返回包含截取片段和对应参数的新Sql对象。
	 * 
	 * @param start 截取起始索引（包含）
	 * @param end   截取结束索引（不包含）
	 * @return 截取后的Sql对象
	 */
	public Sql sub(int start, int end) {
		verification(); // 先验证原SQL有效

		String targetSql = script.substring(start, end);
		Object[] targetParams;

		if (args.length == 0) {
			targetParams = new Object[0];
		} else {
			// 计算截取片段中的占位符数量
			int segmentPlaceholderCount = StringUtils.count(script, start, end, PARAMETER_PLACEHOLDER);
			// 计算原参数数组中对应截取片段的起始索引
			int paramStartIndex = StringUtils.count(script, 0, start, PARAMETER_PLACEHOLDER);

			// 提取对应参数
			targetParams = new Object[segmentPlaceholderCount];
			for (int i = paramStartIndex,
					targetIndex = 0; i < paramStartIndex + segmentPlaceholderCount; i++, targetIndex++) {
				targetParams[targetIndex] = args[i];
			}
		}

		return new Sql(targetSql, targetParams);
	}
}