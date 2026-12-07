package run.soeasy.framework.data.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Iterator;

import lombok.NonNull;
import run.soeasy.framework.core.collection.CollectionUtils;
import run.soeasy.framework.core.function.Chain;
import run.soeasy.framework.core.function.Handler;
import run.soeasy.framework.core.streaming.Streamable;

public interface PreparedStatementHandle<T extends PreparedStatement> extends StatementHandle<T> {

	default boolean execute() throws SQLException {
		return take().map(PreparedStatement::execute).get();
	}

	default <E> Streamable<E> query(@NonNull Chain<? super ResultSet, ? extends E, ? extends SQLException> mapper) {
		return () -> CollectionUtils
				.unknownSizeStream(new Rows<E>(map((e) -> e.executeQuery()).onClose(ResultSet::close).view(), mapper));
	}

	default int executeUpdate() throws SQLException {
		return take().map(PreparedStatement::executeUpdate).get();
	}

	@Override
	default PreparedStatementHandle<T> peek(Handler<? super T, ? extends SQLException> after) {
		return () -> getSource().peek(after);
	}

	default PreparedStatementHandle<T> setParams(Object... args) {
		return peek(statement -> JdbcUtils.setParams(statement, args));
	}

	default PreparedStatementHandle<T> batch(Iterable<? extends Object[]> batchList) {
		return peek(statement -> {
			Iterator<? extends Object[]> iterator = batchList.iterator();
			while (iterator.hasNext()) {
				Object[] args = iterator.next();
				JdbcUtils.setParams(statement, args);
				statement.addBatch();
			}
		});
	}
}