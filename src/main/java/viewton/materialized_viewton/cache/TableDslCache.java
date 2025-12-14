package viewton.materialized_viewton.cache;

import org.jooq.Table;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TableDslCache {

	private final Map<Integer, Table<?>> cache = new ConcurrentHashMap<>();

	private Integer hashKey(
		String schema,
		String table
	) {
		// TODO: correct hash key implementation

		return
			Objects.hash(schema, table);
	}

	public Optional<Table<?>> get(
		String schema,
		String tableName
	) {
		return
			Optional.ofNullable(
				cache.get(
					hashKey(schema, tableName)
				)
			);
	}

	public void put(
		Table<?> table,
		String schema,
		String tableName
	) {

	}
}
