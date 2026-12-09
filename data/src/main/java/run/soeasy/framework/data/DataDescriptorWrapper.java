package run.soeasy.framework.data;

import java.util.function.Function;
import java.util.stream.Stream;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.domain.Wrapper;
import run.soeasy.framework.core.mapping.property.PropertyDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

@FunctionalInterface
public interface DataDescriptorWrapper<A extends AccessibleDescriptor, F extends FieldDescriptor<A>, W extends DataDescriptor<A, F>>
		extends DataDescriptor<A, F>, Wrapper<W> {
	@Override
	default Streamable<String> getAlias() {
		return getSource().getAlias();
	}

	@Override
	default Streamable<F> getFields() {
		return getSource().getFields();
	}

	@Override
	default String getName() {
		return getSource().getName();
	}

	@Override
	default <T extends PropertyDescriptor> DataDescriptor<T, FieldDescriptor<T>> bindProperties(
			@NonNull PropertyMapping<T> propertyMapping) {
		return getSource().bindProperties(propertyMapping);
	}

	@Override
	default <T extends AccessibleDescriptor, R extends FieldDescriptor<T>> DataDescriptor<T, R> map(
			@NonNull Function<? super F, ? extends R> mapper) {
		return getSource().map(mapper);
	}

	@Override
	default <T extends AccessibleDescriptor, R extends FieldDescriptor<T>> DataDescriptor<T, R> transform(
			@NonNull Function<? super Stream<F>, ? extends Stream<R>> mapper) {
		return getSource().transform(mapper);
	}
}
