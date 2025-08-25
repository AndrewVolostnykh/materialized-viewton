package viewton.materialized_viewton.service;

import core.viewton.ViewtonQueryMapper;
import core.viewton.WherePredicatesConverter;
import core.viewton.dto.ViewtonQuery;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.DataType;
import org.jooq.Field;
import org.jooq.InsertSetMoreStep;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.UniqueKey;
import org.jooq.UpdateSetMoreStep;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ViewtonJooqRepository {
	// TODO: default page size from config

	private final DSLContext dsl;
	private final TableDSLResolver tableDSLResolver;

	public Map<String, Object> saveEntity(
			String schema,
			String tableName,
			Map<String, Object> payload
	) {

		Table table = tableDSLResolver.resolveTableDSL(schema, tableName);

		Map<String, ? extends Field<?>> fields = Arrays.stream(table.fields())
				.collect(Collectors.toMap(f -> f.getName().toLowerCase(), f -> f));

		InsertSetMoreStep<?> ins = null;
		for (var e : payload.entrySet()) {
			Field<?> col = fields.get(e.getKey().toLowerCase());
			if (col == null) continue;
			Object v = coerce(e.getValue(), col);
			ins = (ins == null) ? dsl.insertInto(table).set(col, v)
					: ins.set((Field<Object>) col, v);
		}

		if (ins == null) throw new IllegalArgumentException("No valid columns in payload");

		Record rec = ins.returning(table.fields()).fetchOne();
		return rec.intoMap();
	}

	Object coerce(Object raw, Field<?> f) {
		DataType<?> dt = f.getDataType();
		return dt.convert(raw);
	}

	public List<Map<String, Object>> list(String schema, String tableName, Map<String, String> params) {
		ViewtonQuery viewtonQuery = ViewtonQueryMapper.of(params, 10);

		// TODO: cache table!!!
		Table table = tableDSLResolver.resolveTableDSL(schema, tableName);

		List<? extends Field<?>> fieldsList = Arrays.asList(table.fields());

		Map<String, ? extends Field<?>> fields = resolveAttributes(viewtonQuery, fieldsList);


		Condition whereCondition = buildWhereCondition(viewtonQuery, fields);

		return dsl.select(fieldsList)
				.from(table)
				.where(whereCondition)
				.fetch()
				.stream()
				.map(Record::intoMap)
				.toList();
	}

	private Condition buildWhereCondition(ViewtonQuery viewtonQuery, Map<String, ? extends Field<?>> fields) {
		List<Condition> convert = WherePredicatesConverter.convert(viewtonQuery.getRawWhereClauses(), fields, DSL.noCondition());

		return DSL.and(convert);
	}

	private Map<String, ? extends Field<?>> resolveAttributes(ViewtonQuery rawQuery, List<? extends Field<?>> allFields) {
		if (rawQuery.getAttributes().isEmpty()) {
			return allFields.stream().collect(Collectors.toMap(
					Field::getName,
					f -> f
			));
		}

		return allFields.stream()
				.filter(field -> rawQuery.getAttributes().contains(field.getName()))
				.collect(Collectors.toMap(
						Field::getName,
						f -> f
				));
	}

	public int updateEntity(
			String schema,
			String tableName,
			Map<String, String> params,
			Map<String, Object> payload
	) {
		ViewtonQuery viewtonQuery = ViewtonQueryMapper.of(params, 10);

		Table table = tableDSLResolver.resolveTableDSL(schema, tableName);

		Map<String, ? extends Field<?>> fields = Arrays.stream(table.fields())
				.collect(Collectors.toMap(f -> f.getName().toLowerCase(), f -> f));

		UniqueKey<?> pk = table.getPrimaryKey();
		Condition whereCondition = buildWhereCondition(viewtonQuery, fields);

		UpdateSetMoreStep<?> upd = null;
		for (Field<?> col : table.fields()) {
			if (pk != null && pk.getFields().contains(col)) continue;
			if (!payload.containsKey(col.getName())) continue;
			Object v = coerce(payload.get(col.getName()), col);
			upd = (upd == null) ? dsl.update(table).set(col, v)
					: upd.set((Field<Object>) col, v);
		}

		if (upd == null) return 0;
		return upd.where(whereCondition).execute();
	}
}
