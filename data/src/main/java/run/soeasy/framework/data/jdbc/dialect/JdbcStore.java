package run.soeasy.framework.data.jdbc.dialect;

import java.util.Map;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Stage;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.logging.LoggerManager;
import run.soeasy.framework.core.mapping.property.MapMapping;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.DataResult;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.Store;
import run.soeasy.framework.data.jdbc.JdbcUtils;
import run.soeasy.framework.data.jdbc.Sql;
import run.soeasy.framework.data.jdbc.SqlExecutor;

@Getter
@RequiredArgsConstructor
public class JdbcStore implements Store {
	private static Logger logger = LoggerManager.getInstance().getLogger(JdbcStore.class);
	@NonNull
	private final SqlDialect sqlDialect;
	@NonNull
	private final SqlExecutor sqlExecutor;

	public JdbcStore(@NonNull SqlExecutor sqlExecutor) {
		this(CommonSqlDialect.INSTANCE, sqlExecutor);
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal delete(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Sql sql = sqlDialect.toDeleteSql(dataDescriptor);
		return executeUpdate(sql);
	}

	protected DataResult<PropertyMapping<PropertyAccessor>> executeQuery(@NonNull Sql sql) {
		if (logger.isTraceEnabled()) {
			logger.trace(sql.toString());
		}
		Streamable<PropertyMapping<PropertyAccessor>> elements = sqlExecutor.query(sql,
				(resultSet) -> new MapMapping(JdbcUtils.getRowValueMap(resultSet),
						TypeDescriptor.map(Map.class, String.class, Object.class)));
		return elements.isEmpty() ? DataResult.miss() : DataResult.of(elements);
	}

	protected Signal executeUpdate(Sql sql) {
		if (logger.isTraceEnabled()) {
			logger.trace(sql.toString());
		}
		Stage<Integer> signal = sqlExecutor.executeUpdate(sql);
		if (signal.isSuccess() && signal.getNow() > 0) {
			return signal;
		}
		return Signal.failure();
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal insert(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Sql sql = sqlDialect.toInsertSql(dataDescriptor);
		return executeUpdate(sql);
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Sql sql = sqlDialect.toQuerySql(dataDescriptor);
		return executeQuery(sql);
	}

	@Override
	public <T extends AccessibleDescriptor, E extends FieldDescriptor<T>> DataResult<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Sql sql = sqlDialect.toQueryAllSql(dataDescriptor);
		return executeQuery(sql);
	}

	@Override
	public <T extends TypedValueAccessor, E extends FieldDescriptor<T>> Signal update(
			@NonNull DataDescriptor<T, E> dataDescriptor) {
		Sql sql = sqlDialect.toUpdateSql(dataDescriptor);
		return executeUpdate(sql);
	}
}
