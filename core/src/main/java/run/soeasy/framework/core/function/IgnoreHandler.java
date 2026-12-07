package run.soeasy.framework.core.function;

final class IgnoreHandler<S, E extends Throwable> implements Handler<S, E> {
	public static final IgnoreHandler<?, ?> INSTANCE = new IgnoreHandler<>();
	
	@Override
	public void accept(S source) throws E {
	}
}
