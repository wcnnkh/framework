package run.soeasy.framework.data.jdbc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.Test;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.function.Pool;
import run.soeasy.framework.core.function.Scope;

public class PoolTest {

	@Test
	public void test() throws SQLException, IOException {
		String createTableSql = "CREATE TABLE IF NOT EXISTS user (" + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ "user_name TEXT NOT NULL," + "age INTEGER)";
		ConnectionFactory connectionFactory = new ConnectionFactory("jdbc:sqlite:embedded_sqlite.db");
		try {
			connectionFactory.map((e) -> e.prepareStatement(createTableSql)).onClose((e) -> {
				e.close();
				System.out.println("关闭prepareStatement");
			}).map((e) -> e.execute()).take().get();
			System.out.println("以下为正式开始测试-----------------------------");
			Scope<ResultSet, SQLException> resultSetPool = connectionFactory
					.map((e) -> e.prepareStatement("select * from user")).onClose((e) -> {
						e.close();
						System.out.println("关闭Stagement");
					}).map((e) -> e.executeQuery()).onClose((e) -> {
						e.close();
						System.out.println("关闭ResultSet");
					});
			try {
				ResultSet resultSet = resultSetPool.get();
				try {
					System.out.println(resultSet.isClosed());
				} finally {
					resultSetPool.close(resultSet);
				}
			}finally {
				resultSetPool.close();
			}
		} finally {
			Files.deleteIfExists(Paths.get("embedded_sqlite.db"));
		}
	}

	@RequiredArgsConstructor
	public static class ConnectionFactory implements Pool<Connection, SQLException> {
		@NonNull
		private final String url;

		@Override
		public Connection get() throws SQLException {
			return DriverManager.getConnection(url);
		}

		@Override
		public void close(Connection target) throws SQLException {
			target.close();
			System.out.println("关闭Connection");
		}
	}
}
