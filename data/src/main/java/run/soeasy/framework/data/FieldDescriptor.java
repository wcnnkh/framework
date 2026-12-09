package run.soeasy.framework.data;

import java.util.function.Function;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.stream.Streamable;

public interface FieldDescriptor<T extends AccessibleDescriptor> {
	T getSource();

	String getName();

	boolean isPrimaryKey();

	Streamable<String> getAlias();

	default <R extends AccessibleDescriptor> FieldDescriptor<R> map(@NonNull Function<? super T, ? extends R> mapper) {
		return new FieldDescriptor<R>() {

			@Override
			public R getSource() {
				return mapper.apply(FieldDescriptor.this.getSource());
			}

			@Override
			public String getName() {
				return FieldDescriptor.this.getName();
			}

			@Override
			public boolean isPrimaryKey() {
				return FieldDescriptor.this.isPrimaryKey();
			}

			@Override
			public Streamable<String> getAlias() {
				return FieldDescriptor.this.getAlias();
			}
		};
	}
}
