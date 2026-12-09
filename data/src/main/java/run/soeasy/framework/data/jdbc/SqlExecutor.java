package run.soeasy.framework.data.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Stage;
import run.soeasy.framework.core.function.Chain;
import run.soeasy.framework.core.stream.Streamable;

public interface SqlExecutor {
	Signal execute(@NonNull Sql sql);

	Stage<Integer> executeUpdate(@NonNull Sql sql);

	<E> Streamable<E> query(@NonNull Sql sql, Chain<? super ResultSet, ? extends E, ? extends SQLException> mapper);
}
