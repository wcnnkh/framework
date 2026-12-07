package run.soeasy.framework.data.jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import lombok.NonNull;
import run.soeasy.framework.core.exchange.Signal;
import run.soeasy.framework.core.exchange.Stage;
import run.soeasy.framework.core.function.Chain;
import run.soeasy.framework.core.function.Handle;
import run.soeasy.framework.core.streaming.Streamable;

/**
 * 数据库连接工厂接口，定义获取数据库连接（{@link Connection}）的标准方法，
 * 并提供默认方法创建包装后的连接对象（{@link ConnectionHandle}），
 * 是获取和管理数据库连接的核心接口，适配各类数据源（如JDBC驱动、连接池等）。
 * 
 * <p>
 * 该接口通过{@link #getConnection()}提供原始连接获取能力，通过默认方法{@link #acquire()}
 * 将连接包装为支持函数式管道（{@link Handle}）的{@link ConnectionHandle}，简化连接的链式操作与资源管理。
 * 
 * @author soeasy.run
 * @see Connection
 * @see ConnectionWrapped
 * @see Handle
 */
public interface ConnectionFactory extends SqlExecutor {

	Connection getConnection() throws SQLException;

	default ConnectionHandle acquire() {
		// 创建连接管道，绑定关闭操作，再包装为ConnectionWrapped
		return () -> Handle.of(this::getConnection).onClose(Connection::close).view();
	}

	@Override
	default Stage<Boolean> execute(@NonNull Sql sql) {
		return Signal.call(() -> acquire().prepareStatement(sql.getScript()).setParams(sql.getArgs()).execute());
	}

	@Override
	default Stage<Integer> executeUpdate(@NonNull Sql sql) {
		return Signal.call(() -> acquire().prepareStatement(sql.getScript()).setParams(sql.getArgs()).executeUpdate());
	}

	@Override
	default <T> Streamable<T> query(@NonNull Sql sql,
			@NonNull Chain<? super ResultSet, ? extends T, ? extends SQLException> mapper) {
		return acquire().prepareStatement(sql.getScript()).setParams(sql.getArgs()).query(mapper);
	}
}