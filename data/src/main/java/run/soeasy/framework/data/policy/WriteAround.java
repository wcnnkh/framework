package run.soeasy.framework.data.policy;

import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.data.Store;

public class WriteAround<W extends Store> extends CacheAside<W> {

	public WriteAround(@NonNull W source, @NonNull W parent) {
		super(source, parent, false);
	}

	public WriteAround(@NonNull W source, @NonNull W parent, @NonNull LockFactory lockFactory,
			@NonNull DataKeyResolver dataKeyResolver, boolean cacheMissSentinel) {
		super(source, parent, false, lockFactory, dataKeyResolver, cacheMissSentinel);
	}
}
