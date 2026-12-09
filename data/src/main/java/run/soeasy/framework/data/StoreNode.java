package run.soeasy.framework.data;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.domain.ParentDiscover;

@Getter
@RequiredArgsConstructor
public class StoreNode<W extends Store> implements StoreWrapper<W>, ParentDiscover<StoreNode<W>> {
	@NonNull
	private final W source;
	private final StoreNode<W> parent;

	public StoreNode(@NonNull W source, W parent) {
		this(source, parent == null ? null : new StoreNode<>(parent, null));
	}
}
