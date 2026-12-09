package run.soeasy.framework.core.stream;

import java.util.NoSuchElementException;

import lombok.NonNull;
import run.soeasy.framework.core.domain.Wrapped;

class SinglePaged<E, W extends Streamable<E>> extends Wrapped<W> implements Paged<E>, StreamableWrapper<E, W> {

	public SinglePaged(@NonNull W source) {
		super(source);
	}

	@Override
	public Paged<E> paged() {
		return this;
	}

	@Override
	public boolean hasMoreElements() {
		return false;
	}

	@Override
	public Paged<E> nextElement() {
		throw new NoSuchElementException();
	}
}
