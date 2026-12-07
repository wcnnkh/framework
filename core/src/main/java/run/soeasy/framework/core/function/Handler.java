package run.soeasy.framework.core.function;

import lombok.NonNull;

@FunctionalInterface
public interface Handler<S, E extends Throwable> {
	@SuppressWarnings("unchecked")
	public static <S, E extends Throwable> Handler<S, E> ignore() {
		return (Handler<S, E>) IgnoreHandler.INSTANCE;
	}

	void accept(S source) throws E;

	default Handler<S, E> compose(@NonNull Handler<? super S, ? extends E> handler) {
		return (source) -> {
			try {
				handler.accept(source);
			} finally {
				Handler.this.accept(source);
			}
		};
	}

	default Handler<S, E> andThen(@NonNull Handler<? super S, ? extends E> handler) {
		return (source) -> {
			try {
				Handler.this.accept(source);
			} finally {
				handler.accept(source);
			}
		};
	}
}
