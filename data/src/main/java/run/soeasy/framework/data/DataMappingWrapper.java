package run.soeasy.framework.data;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import lombok.NonNull;
import run.soeasy.framework.core.domain.KeyValue;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.mapping.property.PropertyMappingWrapper;
import run.soeasy.framework.core.stream.Streamable;

public interface DataMappingWrapper<E extends FieldDescriptor, W extends DataMapping<E>>
		extends DataMapping<E>, PropertyMappingWrapper<E, W> {
	@Override
	default Streamable<String> getAlias() {
		return getSource().getAlias();
	}

	@Override
	default String getName() {
		return getSource().getName();
	}

	@Override
	default PropertyMapping<E> reload() {
		return getSource().reload();
	}

	@Override
	default DataMapping<E> toIndexed() {
		return getSource().toIndexed();
	}

	@Override
	default DataMapping<E> toIndexed(@NonNull Supplier<? extends List<KeyValue<String, E>>> collectionFactory) {
		return getSource().toIndexed(collectionFactory);
	}

	@Override
	default DataMapping<E> toMapped() {
		return getSource().toMapped();
	}

	@Override
	default DataMapping<E> toMapped(@NonNull BinaryOperator<E> mergeFunction) {
		return getSource().toMapped(mergeFunction);
	}

	@Override
	default DataMapping<E> toMapped(@NonNull BinaryOperator<E> mergeFunction,
			@NonNull Supplier<Map<String, E>> mapFactory) {
		return getSource().toMapped(mergeFunction, mapFactory);
	}

	@Override
	default DataMapping<E> toMultiMapped() {
		return getSource().toMultiMapped();
	}

	@Override
	default DataMapping<E> toMultiMapped(@NonNull Supplier<Map<String, Collection<E>>> mapFactory) {
		return getSource().toMultiMapped(mapFactory);
	}

	@Override
	default DataMapping<E> toMultiMapped(@NonNull Supplier<Map<String, Collection<E>>> mapFactory,
			@NonNull Supplier<Collection<E>> collectionFactory) {
		return getSource().toMultiMapped(mapFactory, collectionFactory);
	}

	@Override
	default DataMapping<E> rename(@NonNull String name) {
		return getSource().rename(name);
	}

	@Override
	default <R extends FieldDescriptor> DataMapping<R> reproject(
			@NonNull Function<? super Stream<E>, ? extends Stream<R>> mapper) {
		return getSource().reproject(mapper);
	}
}
