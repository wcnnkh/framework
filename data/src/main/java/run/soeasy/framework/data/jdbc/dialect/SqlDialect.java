package run.soeasy.framework.data.jdbc.dialect;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.jdbc.Sql;

public interface SqlDialect {
	<E extends AccessibleDescriptor, F extends FieldDescriptor<E>> Sql toQueryAllSql(
			@NonNull DataDescriptor<E, F> dataDescriptor);

	<E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toDeleteSql(
			@NonNull DataDescriptor<E, F> dataDescriptor);

	<E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toInsertSql(
			@NonNull DataDescriptor<E, F> dataDescriptor);

	<E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toQuerySql(
			@NonNull DataDescriptor<E, F> dataDescriptor);

	<E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toUpdateSql(
			@NonNull DataDescriptor<E, F> dataDescriptor);
}
