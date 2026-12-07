package run.soeasy.framework.core.function;

public interface Condition<S, E extends Throwable> {
	@SuppressWarnings("unchecked")
	public static <S, E extends Throwable> Condition<S, E> alwaysFalse() {
		return (Condition<S, E>) AlwaysBooleanCondition.FALSE;
	}

	@SuppressWarnings("unchecked")
	public static <S, E extends Throwable> Condition<S, E> alwaysTrue() {
		return (Condition<S, E>) AlwaysBooleanCondition.TRUE;
	}

	boolean test(S source) throws E;
}
