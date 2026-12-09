package run.soeasy.framework.data.jdbc.dialect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import lombok.NonNull;
import run.soeasy.framework.core.convert.value.AccessibleDescriptor;
import run.soeasy.framework.core.convert.value.TypedValueAccessor;
import run.soeasy.framework.data.DataDescriptor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.jdbc.Sql;

public class CommonSqlDialect implements SqlDialect {
	static final CommonSqlDialect INSTANCE = new CommonSqlDialect();

	@Override
	public <E extends AccessibleDescriptor, F extends FieldDescriptor<E>> Sql toQueryAllSql(
			@NonNull DataDescriptor<E, F> dataDescriptor) {
		return new Sql("select * from " + dataDescriptor.getName());
	}

	@Override
	public <E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toDeleteSql(
			@NonNull DataDescriptor<E, F> dataDescriptor) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("select * from " + dataDescriptor.getName() + " where ");
		Iterator<F> iterator = dataDescriptor.getFields().filter((e) -> e.isPrimaryKey()).toList().iterator();
		while (iterator.hasNext()) {
			FieldDescriptor<E> column = iterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.getSource().get());
			if (iterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

	@Override
	public <E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toInsertSql(
			@NonNull DataDescriptor<E, F> dataDescriptor) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("insert into " + dataDescriptor.getName() + "(");
		Iterator<F> iterator = dataDescriptor.getFields().toList().iterator();
		while (iterator.hasNext()) {
			FieldDescriptor<E> column = iterator.next();
			sb.append(column.getName());
			args.add(column.getSource().get());
			if (iterator.hasNext()) {
				sb.append(", ");
			}
		}

		sb.append(") values(");
		Iterator<Object> valueIterator = args.iterator();
		while (valueIterator.hasNext()) {
			valueIterator.next();
			sb.append("?");
			if (valueIterator.hasNext()) {
				sb.append(",");
			}
		}
		sb.append(")");
		return new Sql(sb.toString(), args.toArray());
	}

	@Override
	public <E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toQuerySql(
			@NonNull DataDescriptor<E, F> dataDescriptor) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("select * from " + dataDescriptor.getName() + " where ");
		Iterator<F> iterator = dataDescriptor.getFields().filter((e) -> e.isPrimaryKey()).toList().iterator();
		while (iterator.hasNext()) {
			FieldDescriptor<E> column = iterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.getSource().get());
			if (iterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

	@Override
	public <E extends TypedValueAccessor, F extends FieldDescriptor<E>> Sql toUpdateSql(
			@NonNull DataDescriptor<E, F> dataDescriptor) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("update " + dataDescriptor.getName() + " set ");
		List<F> columns = dataDescriptor.getFields().toList();
		Iterator<F> updateIterator = columns.stream().filter((e) -> !e.isPrimaryKey()).iterator();
		while (updateIterator.hasNext()) {
			FieldDescriptor<E> column = updateIterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.getSource().get());
			if (updateIterator.hasNext()) {
				sb.append(", ");
			}
		}
		sb.append(" where ");
		Iterator<F> whereIterator = columns.stream().filter((e) -> e.isPrimaryKey()).iterator();
		while (whereIterator.hasNext()) {
			FieldDescriptor<E> column = whereIterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.getSource().get());
			if (whereIterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

}
