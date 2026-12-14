package run.soeasy.framework.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import lombok.NonNull;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;

public interface DataMapping<E extends FieldDescriptor> extends PropertyMapping<E> {
	static <E extends FieldDescriptor> DataMapping<E> of(@NonNull String name, @NonNull Streamable<String> alias,
			@NonNull Streamable<E> elements) {
		return new StandardDataMapping<>(name, alias, elements);
	}

	Streamable<String> getAlias();

	String getName();

	@Override
	default PropertyMapping<E> reload() {
		return this;
	}

	@Override
	default DataMapping<E> toIndexed() {
		return toIndexed(ArrayList::new);
	}

	@Override
	default DataMapping<E> toIndexed(@NonNull Supplier<? extends List<KeyValue<String, E>>> collectionFactory) {
		return new IndexedDataMapping<>(this, collectionFactory);
	}

	@Override
	default DataMapping<E> toMapped() {
		return toMapped((a, b) -> {
			throw new IllegalStateException(String.format("Duplicate key (conflicting values: %s vs %s)", a, b));
		});
	}

	@Override
	default DataMapping<E> toMapped(@NonNull BinaryOperator<E> mergeFunction) {
		return toMapped(mergeFunction, LinkedHashMap::new);
	}

	@Override
	default DataMapping<E> toMapped(@NonNull BinaryOperator<E> mergeFunction,
			@NonNull Supplier<Map<String, E>> mapFactory) {
		return new MappedDataMapping<>(this, mergeFunction, mapFactory);
	}

	@Override
	default DataMapping<E> toMultiMapped() {
		return toMultiMapped(LinkedHashMap::new);
	}

	@Override
	default DataMapping<E> toMultiMapped(@NonNull Supplier<Map<String, Collection<E>>> mapFactory) {
		return toMultiMapped(mapFactory, ArrayList::new);
	}

	@Override
	default DataMapping<E> toMultiMapped(@NonNull Supplier<Map<String, Collection<E>>> mapFactory,
			@NonNull Supplier<Collection<E>> collectionFactory) {
		return new MultiMappedDataMapping<>(this, mapFactory, collectionFactory);
	}

	default <R extends FieldDescriptor> DataMapping<R> reproject(
			@NonNull Function<? super Stream<E>, ? extends Stream<R>> mapper) {
		return new ReprojectDataMapping<>(this, mapper);
	}

	default DataMapping<E> rename(@NonNull String name) {
		return new RenamedDataMapping<>(this, name);
	}

	default <T extends PropertyAccessor> DataMapping<FieldAccessor> bindAccessor(
			@NonNull PropertyMapping<T> propertyMapping) {
		return reproject((fields) -> {
			return fields.flatMap((field) -> {
				return propertyMapping.getValues(field.getName()).map((property) -> field.bindAccessor(property))
						.stream();
			});
		});
	}
}
