package run.soeasy.framework.core.function;

final class IgnoreAction<E extends Throwable> implements Action<E> {
	public static final IgnoreAction<?> INSTANCE = new IgnoreAction<>();
	
	@Override
	public void run() throws E {
	}
}
