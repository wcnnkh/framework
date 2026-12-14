package run.soeasy.framework.data.cache;

import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.data.DataKeyResolver;
import run.soeasy.framework.data.Store;

public class WriteAround<W extends Store> extends CacheAside<W> {

	public WriteAround(@NonNull W source, @NonNull W parent, boolean cacheAside) {
		super(source, parent, cacheAside, false);
	}

	public WriteAround(@NonNull W source, @NonNull W parent, boolean cacheAside, @NonNull LockFactory lockFactory,
			@NonNull DataKeyResolver dataKeyResolver, boolean cacheMissSentinel) {
		super(source, parent, cacheAside, false, lockFactory, dataKeyResolver, cacheMissSentinel);
	}
}
