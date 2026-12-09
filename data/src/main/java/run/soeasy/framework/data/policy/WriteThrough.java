package run.soeasy.framework.data.policy;

import lombok.NonNull;
import run.soeasy.framework.core.concurrent.locks.LockFactory;
import run.soeasy.framework.data.Store;

public class WriteThrough<W extends Store> extends CacheAside<W> {

	public WriteThrough(@NonNull W source, @NonNull W parent) {
		super(source, parent, true);
	}

	public WriteThrough(@NonNull W source, @NonNull W parent, @NonNull LockFactory lockFactory,
			@NonNull DataKeyResolver dataKeyResolver, boolean cacheMissSentinel) {
		super(source, parent, true, lockFactory, dataKeyResolver, cacheMissSentinel);
	}
}
