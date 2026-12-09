package run.soeasy.framework.data;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapped;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.core.stream.StreamableWrapper;

class StreamableResult<E, W extends Streamable<E>> extends Wrapped<W>
		implements DataResult<E>, StreamableWrapper<E, W> {
	public static StreamableResult<?, ?> EMPTY = new StreamableResult<>(Streamable.empty(), true);
	public static StreamableResult<?, ?> MISS = new StreamableResult<>(Streamable.empty(), false);

	private final boolean hasPayload;

	public StreamableResult(@NonNull W source) {
		this(source, true);
	}

	private StreamableResult(@NonNull W source, boolean hasPayload) {
		super(source);
		this.hasPayload = hasPayload;
	}

	@Override
	public boolean hasPayload() {
		return hasPayload;
	}
}
