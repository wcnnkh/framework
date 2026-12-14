package run.soeasy.framework.data.jdbc.dialect;

import lombok.NonNull;
import run.soeasy.framework.data.entity.EntityDataMapper;
import run.soeasy.framework.data.entity.EntityTemplate;
import run.soeasy.framework.data.jdbc.SqlExecutor;
import run.soeasy.framework.data.jdbc.convert.JdbcMapper;

public class JdbcTemplate extends EntityTemplate {

	public JdbcTemplate(@NonNull SqlExecutor sqlExecutor) {
		super(new JdbcMapper(), new JdbcStore(sqlExecutor));
	}

	public JdbcTemplate(@NonNull EntityDataMapper entityDataMapper, @NonNull SqlDialect sqlDialect,
			@NonNull SqlExecutor sqlExecutor) {
		super(entityDataMapper, new JdbcStore(sqlDialect, sqlExecutor));
	}
}
