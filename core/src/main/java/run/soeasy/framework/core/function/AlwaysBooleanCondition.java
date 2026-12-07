package run.soeasy.framework.core.function;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class AlwaysBooleanCondition<S, E extends Throwable> implements Condition<S, E> {
	/**
	 * 始终返回true的谓词实例。 该实例的{@link #test}方法始终返回true，适用于需要默认通过条件的场景。
	 */
	static final AlwaysBooleanCondition<?, ?> TRUE = new AlwaysBooleanCondition<>(true);

	/**
	 * 始终返回false的谓词实例。 该实例的{@link #test}方法始终返回false，适用于需要默认拒绝条件的场景。
	 */
	static final AlwaysBooleanCondition<?, ?> FALSE = new AlwaysBooleanCondition<>(false);

	/**
	 * 存储固定返回的布尔值。
	 */
	private final boolean value;

	@Override
	public boolean test(S source) throws E {
		return value;
	}
}