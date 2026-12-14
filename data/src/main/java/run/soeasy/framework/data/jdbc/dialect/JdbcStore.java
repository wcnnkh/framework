package run.soeasy.framework.data.jdbc.dialect;

import java.util.Map;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.convert.TypeDescriptor;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Stage;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.logging.LoggerManager;
import run.soeasy.framework.core.mapping.property.MapMapping;
import run.soeasy.framework.core.mapping.property.PropertyAccessor;
import run.soeasy.framework.core.mapping.property.PropertyMapping;
import run.soeasy.framework.core.stream.Streamable;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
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
	public <E extends FieldAccessor> Signal delete(@NonNull DataMapping<E> dataMapping) {
		Sql sql = sqlDialect.toDeleteSql(dataMapping);
		return executeUpdate(sql);
	}

	protected Streamable<PropertyMapping<PropertyAccessor>> executeQuery(@NonNull Sql sql) {
		if (logger.isTraceEnabled()) {
			logger.trace(sql.toString());
		}
		return sqlExecutor.query(sql, (resultSet) -> new MapMapping(JdbcUtils.getRowValueMap(resultSet),
				TypeDescriptor.map(Map.class, String.class, Object.class)));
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
	public <E extends FieldAccessor> Signal insert(@NonNull DataMapping<E> dataMapping) {
		Sql sql = sqlDialect.toInsertSql(dataMapping);
		return executeUpdate(sql);
	}

	@Override
	public <E extends FieldAccessor> Streamable<PropertyMapping<PropertyAccessor>> query(
			@NonNull DataMapping<E> dataMapping) {
		Sql sql = sqlDialect.toQuerySql(dataMapping);
		return executeQuery(sql);
	}

	@Override
	public <E extends FieldDescriptor> Streamable<PropertyMapping<PropertyAccessor>> queryAll(
			@NonNull DataMapping<E> dataMapping) {
		Sql sql = sqlDialect.toQueryAllSql(dataMapping);
		return executeQuery(sql);
	}

	@Override
	public <E extends FieldAccessor> Signal update(@NonNull DataMapping<E> dataMapping) {
		Sql sql = sqlDialect.toUpdateSql(dataMapping);
		return executeUpdate(sql);
	}
}
