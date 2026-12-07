package run.soeasy.framework.data.jdbc;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import lombok.NonNull;
import run.soeasy.framework.core.function.Chain;

@FunctionalInterface
public interface ConnectionHandle extends JdbcHandle<Connection> {

	default <P extends Statement> StatementHandle<P> createStatement(
			@NonNull Chain<? super Connection, P, SQLException> function) {
		// 映射连接为目标Statement，并设置关闭时自动关闭Statement
		return () -> map(function).onClose(Statement::close).view();
	}

	default PreparedStatementHandle<PreparedStatement> prepareStatement(@NonNull String script) {
		return () -> createStatement((conn) -> conn.prepareStatement(script));
	}

	default PreparedStatementHandle<CallableStatement> prepareCall(@NonNull String script) {
		return () -> createStatement((conn) -> conn.prepareCall(script));
	}
}