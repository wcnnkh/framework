package run.soeasy.framework.core.function;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
final class MappedChain<A, B, C, E extends Throwable> implements Chain<A, C, E> {
	private final Chain<? super A, ? extends B, ? extends E> source;
	private final Chain<? super B, ? extends C, E> mapper;
	private final Handler<? super B, ? extends E> closer;

	@Override
	public C apply(A source) throws E {
		B target = this.source.apply(source);
		try {
			return this.mapper.apply(target);
		} finally {
			this.closer.accept(target);
		}
	}

	@Override
	public <R> Chain<A, R, E> map(@NonNull Chain<? super C, ? extends R, E> mapper,
			@NonNull Handler<? super C, ? extends E> closer) {
		return new MappedChain<>(this.source, this.mapper.map(mapper, closer), this.closer);
	}
}
