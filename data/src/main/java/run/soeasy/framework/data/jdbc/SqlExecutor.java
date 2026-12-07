package run.soeasy.framework.data.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Stage;
import run.soeasy.framework.core.function.Chain;
import run.soeasy.framework.core.streaming.Streamable;

public interface SqlExecutor {
	Signal execute(@NonNull Sql sql);

	Stage<Integer> executeUpdate(@NonNull Sql sql);

	<T> Streamable<T> query(@NonNull Sql sql,
			@NonNull Chain<? super ResultSet, ? extends T, ? extends SQLException> mapper);
}
