package run.soeasy.framework.data.jdbc;

import java.sql.SQLException;

import run.soeasy.framework.core.function.Handle;
import run.soeasy.framework.core.function.HandleWrapper;

@FunctionalInterface
public interface JdbcHandle<T> extends HandleWrapper<T, SQLException, Handle<T, SQLException>> {
}