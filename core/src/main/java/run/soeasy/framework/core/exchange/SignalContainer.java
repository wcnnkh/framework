package run.soeasy.framework.core.exchange;

import java.util.ArrayList;
import java.util.Collection;

import lombok.Getter;
import lombok.NonNull;
import run.soeasy.framework.core.stream.Streamable;

@Getter
public class SignalContainer<T extends Signal> extends CollectionContainer<T, Collection<T>> implements Signals<T> {
	private final CompositePattern compositePattern;

	public SignalContainer(@NonNull CompositePattern compositePattern) {
		this(new ArrayList<>(), compositePattern);
	}

	public SignalContainer(@NonNull Collection<T> container, @NonNull CompositePattern compositePattern) {
		super(container);
		this.compositePattern = compositePattern;
	}

	@Override
	public Streamable<T> getElements() {
		return Streamable.of(this);
	}
}
