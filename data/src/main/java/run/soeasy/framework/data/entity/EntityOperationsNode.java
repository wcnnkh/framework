package run.soeasy.framework.data.entity;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.domain.ParentDiscover;

@Getter
@RequiredArgsConstructor
public class EntityOperationsNode<W extends EntityOperations>
		implements EntityOperationsWrapper<W>, ParentDiscover<EntityOperationsNode<W>> {
	@NonNull
	private final W source;
	private final EntityOperationsNode<W> parent;

	public EntityOperationsNode(@NonNull W source, W parent) {
		this(source, parent == null ? null : new EntityOperationsNode<>(parent, null));
	}
}
