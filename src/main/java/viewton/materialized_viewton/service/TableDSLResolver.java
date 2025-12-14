package viewton.materialized_viewton.service;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Table;
import org.springframework.stereotype.Service;
import viewton.materialized_viewton.cache.TableDslCache;
import viewton.materialized_viewton.core.exception.ValidationException;

@Service
@RequiredArgsConstructor
public class TableDSLResolver {

	private final DSLContext dsl;
	private final TableDslCache tableDslCache;

	// TODO: add cache for tables. It is not correct to read DSL every time
	public Table<?> resolveTableDSL(String schema, String tableName) {
		if (tableDslCache.get(schema, tableName).isPresent()) {
			return tableDslCache.get(schema, tableName).get();
		}

		Table<?> tableDsl = dsl.meta().getTables().stream()
				.filter(table -> table.getQualifiedName().first().equals(schema)
						&& table.getQualifiedName().last().equals(tableName))
				.findFirst()
				.orElseThrow(() -> new ValidationException(
						"TABLE_NOT_FOUND",
						"Table %s with schema %s not found",
						tableName,
						schema
				));

		tableDslCache.put(tableDsl, schema, tableName);

		return tableDsl;
	}
}
