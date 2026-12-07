package run.soeasy.framework.data.jdbc;

import java.sql.SQLException;
import java.sql.Statement;

@FunctionalInterface
public interface StatementHandle<T extends Statement> extends JdbcHandle<T> {
	default StatementHandle<T> clearBatch() {
		return () -> map((statement) -> {
			statement.clearBatch();
			return statement;
		});
	}

	default int[] executeBatch() throws SQLException {
		return take().map(Statement::executeBatch).get();
	}

	default long[] executeLargeBatch() throws SQLException, UnsupportedOperationException {
		return take().map(Statement::executeLargeBatch).get();
	}
}