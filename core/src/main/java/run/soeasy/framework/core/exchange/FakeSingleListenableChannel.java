package run.soeasy.framework.core.exchange;

import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
interface FakeSingleListenableChannel<T, W extends ListenableChannel<Streamable<T>>>
		extends ListenableChannel<T>, FakeSingleChannel<T, W>, FakeSingleDispatcher<T, W> {
}