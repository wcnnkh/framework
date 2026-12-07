package run.soeasy.framework.core.function;

import lombok.NonNull;

public interface Action<E extends Throwable> {
	@SuppressWarnings("unchecked")
	static <E extends Exception> Action<E> ignore() {
		return (Action<E>) IgnoreAction.INSTANCE;
	}

	void run() throws E; 

	default Action<E> compose(@NonNull Action<? extends E> action) {
		return () -> {
			try {
				action.run();
			} finally {
				Action.this.run();
			}
		};
	}

	default Action<E> andThen(@NonNull Action<? extends E> action) {
		return () -> {
			try {
				Action.this.run();
			} finally {
				action.run();
			}
		};
	}
}
