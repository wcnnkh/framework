package run.soeasy.framework.core.stream;

import java.util.Enumeration;

import run.soeasy.framework.core.collection.LinkedIterator;

public interface Paged<E> extends Streamable<E>, Enumeration<Paged<E>> {
	default Streamable<? extends Paged<E>> pages() {
		return Streamable.of(() -> new LinkedIterator<>(this, Paged::hasMoreElements, Paged::nextElement));
	}
	
	@Override
	default Paged<E> paged() {
		return this;
	}
}
