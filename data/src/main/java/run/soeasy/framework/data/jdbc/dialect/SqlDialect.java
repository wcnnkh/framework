package run.soeasy.framework.data.jdbc.dialect;

import lombok.NonNull;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.jdbc.Sql;

public interface SqlDialect {
	<E extends FieldDescriptor> Sql toQueryAllSql(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Sql toDeleteSql(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Sql toInsertSql(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Sql toQuerySql(@NonNull DataMapping<E> dataMapping);

	<E extends FieldAccessor> Sql toUpdateSql(@NonNull DataMapping<E> dataMapping);
}
