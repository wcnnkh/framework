package run.soeasy.framework.data.jdbc.dialect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import lombok.NonNull;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;
import run.soeasy.framework.data.FieldDescriptor;
import run.soeasy.framework.data.jdbc.Sql;

public class CommonSqlDialect implements SqlDialect {
	static final CommonSqlDialect INSTANCE = new CommonSqlDialect();

	@Override
	public <E extends FieldDescriptor> Sql toQueryAllSql(@NonNull DataMapping<E> dataMapping) {
		return new Sql("select * from " + dataMapping.getName());
	}

	@Override
	public <E extends FieldAccessor> Sql toDeleteSql(@NonNull DataMapping<E> dataMapping) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("select * from " + dataMapping.getName() + " where ");
		Iterator<E> iterator = dataMapping.elements().filter((e) -> e.isPrimaryKey()).toList().iterator();
		while (iterator.hasNext()) {
			E column = iterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.get());
			if (iterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

	@Override
	public <E extends FieldAccessor> Sql toInsertSql(@NonNull DataMapping<E> dataMapping) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("insert into " + dataMapping.getName() + "(");
		Iterator<E> iterator = dataMapping.elements().toList().iterator();
		while (iterator.hasNext()) {
			E column = iterator.next();
			sb.append(column.getName());
			args.add(column.get());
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
	public <E extends FieldAccessor> Sql toQuerySql(@NonNull DataMapping<E> dataMapping) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("select * from " + dataMapping.getName() + " where ");
		Iterator<E> iterator = dataMapping.elements().filter((e) -> e.isPrimaryKey()).toList().iterator();
		while (iterator.hasNext()) {
			E column = iterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.get());
			if (iterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

	@Override
	public <E extends FieldAccessor> Sql toUpdateSql(@NonNull DataMapping<E> dataMapping) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("update " + dataMapping.getName() + " set ");
		List<E> columns = dataMapping.elements().toList();
		Iterator<E> updateIterator = columns.stream().filter((e) -> !e.isPrimaryKey()).iterator();
		while (updateIterator.hasNext()) {
			E column = updateIterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.get());
			if (updateIterator.hasNext()) {
				sb.append(", ");
			}
		}
		sb.append(" where ");
		Iterator<E> whereIterator = columns.stream().filter((e) -> e.isPrimaryKey()).iterator();
		while (whereIterator.hasNext()) {
			E column = whereIterator.next();
			sb.append(column.getName()).append("=?");
			args.add(column.get());
			if (whereIterator.hasNext()) {
				sb.append(" and ");
			}
		}
		return new Sql(sb.toString(), args.toArray());
	}

}
