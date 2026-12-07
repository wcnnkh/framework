package run.soeasy.framework.core.function;

final class IdentityChain<T, E extends Throwable> implements Chain<T, T, E> {
	public static final Chain<?, ?, ?> INSTANCE = new IdentityChain<>();

	@Override
	public T apply(T source) throws E {
		return source;
	}

}
