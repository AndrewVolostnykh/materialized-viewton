package viewton.materialized_viewton.service;

import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;
import core.viewton.ViewtonQueryMapper;
import core.viewton.WherePredicatesConverter;
import core.viewton.dto.ViewtonQuery;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ViewtonJooqRepository {
	// TODO: default page size from config

	private final DSLContext dsl;

	public List<Map<String, Object>> list(String schema, String tableName, Map<String, String> params) {
		ViewtonQuery viewtonQuery = ViewtonQueryMapper.of(params, 10);

		// TODO: cache table!!!
		Optional<Table<?>> tableMeta = dsl.meta().getTables().stream()
				.filter(t -> t.getQualifiedName().first().equals(schema)
						&& t.getQualifiedName().last().equals(tableName))
				.findFirst();
		if (tableMeta.isEmpty()) {
			// replace it with standard exception
			throw new IllegalStateException("Not found " + tableName);
		}

		Table<?> table = DSL.table(DSL.name(schema, tableName));

		List<? extends Field<?>> fieldsList = Arrays.asList(tableMeta.get().fields());

		Map<String, ? extends Field<?>> fields = resolveAttributes(viewtonQuery, fieldsList);

		// todo: move whereCondition to Operator.toCondition ???
		List<Condition> convert = WherePredicatesConverter.convert(viewtonQuery.getRawWhereClauses(), fields, DSL.noCondition());

		Condition whereCondition = DSL.and(convert);

		return dsl.select(fieldsList)
				.from(table)
				.where(whereCondition)
				.fetch()
				.stream()
				.map(Record::intoMap)
				.toList();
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
}
