package run.soeasy.framework.data;

import java.util.function.Function;
import java.util.stream.Stream;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyDescriptor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public interface DataDescriptor<A extends AccessibleDescriptor, F extends FieldDescriptor<A>> {
	String getName();

	Streamable<String> getAlias();

	Streamable<F> getFields();
	
	default <T extends AccessibleDescriptor, R extends FieldDescriptor<T>> DataDescriptor<T, R> map(
			@NonNull Function<? super F, ? extends R> mapper) {
		return new DataDescriptor<T, R>() {

			@Override
			public String getName() {
				return DataDescriptor.this.getName();
			}

			@Override
			public Streamable<String> getAlias() {
				return DataDescriptor.this.getAlias();
			}

			@Override
			public Streamable<R> getFields() {
				return DataDescriptor.this.getFields().map(mapper);
			}
		};
	}

	default <T extends AccessibleDescriptor, R extends FieldDescriptor<T>> DataDescriptor<T, R> transform(
			@NonNull Function<? super Stream<F>, ? extends Stream<R>> mapper) {
		return new DataDescriptor<T, R>() {

			@Override
			public String getName() {
				return DataDescriptor.this.getName();
			}

			@Override
			public Streamable<String> getAlias() {
				return DataDescriptor.this.getAlias();
			}

			@Override
			public Streamable<R> getFields() {
				return DataDescriptor.this.getFields().transform(mapper);
			}
		};
	}

	default <T extends PropertyDescriptor> DataDescriptor<T, FieldDescriptor<T>> bindProperties(
			@NonNull PropertyMapping<T> propertyMapping) {
		return transform((fields) -> {
			return fields.filter((field) -> {
				return propertyMapping.getValues(field.getName()).findUnique().isPresent();
			}).map((field) -> {
				return field.map((source) -> propertyMapping.getValues(field.getName()).getFirst());
			});
		});
	}
}
