package viewton.materialized_viewton.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.jooq.DataType;
import org.jooq.Field;
import org.jooq.Table;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OpenapiProvider {

	private final TableDSLResolver tableDSLResolver;
	private final ObjectMapper om;

	public ObjectNode buildOpenapi(String tableName, String baseUrl) {
		Table<?> table = tableDSLResolver.resolveTableDSL("public", tableName);

		return buildOpenApiForTable(table, baseUrl, "public", tableName);
	}

	private ObjectNode buildOpenApiForTable(Table<?> table, String base, String schema, String name) {
		ObjectNode root = om.createObjectNode();
		root.put("openapi", "3.0.3");

		// --- info ---
		ObjectNode info = root.putObject("info");
		info.put("title", schema + "." + name + " API");
		info.put("version", "1.0.0");

		// --- servers ---
		ArrayNode servers = root.putArray("servers");
		servers.addObject().put("url", base);

		// --- components.schemas ---
		ObjectNode components = root.putObject("components");
		ObjectNode schemas = components.putObject("schemas");

		// 2 схеми: Record (вся таблиця), RecordInput (для POST/PATCH)
		ObjectNode record = schemas.putObject(cap(schema, name) + "Record");
		ObjectNode recordProps = record.putObject("properties");
		ArrayNode reqd = record.putArray("required");

		ObjectNode recordInput = schemas.putObject(cap(schema, name) + "RecordInput");
		ObjectNode inputProps = recordInput.putObject("properties");

		for (Field<?> f : table.fields()) {
			String col = f.getName();
			DataType dt = f.getDataType();
			ObjectNode prop = recordProps.putObject(col);
			mapType(dt, prop);
			if (!dt.nullable()) reqd.add(col);

			// у вхідній схемі зазвичай всі поля optional, крім тих, що NOT NULL без дефолтів
			ObjectNode ip = inputProps.putObject(col);
			mapType(dt, ip);
		}
		record.put("type", "object");
		recordInput.put("type", "object");

		// --- common params (limit/offset/filters) ---
		ObjectNode parameters = components.putObject("parameters");
		parameters.set("limit", param("limit", "query", "integer", "Max rows to return", "50"));
		parameters.set("offset", param("offset", "query", "integer", "Rows to skip", "0"));
		// приклад універсального фільтру (далі можеш згенерувати по кожній колонці)
		parameters.set("filter", param("filter", "query", "string", "Filter expression, e.g. id=eq.123", null));
		parameters.set("fields", param("fields", "query", "string", "Comma-separated projection", null));
		parameters.set("sort", param("sort", "query", "string", "Sort, e.g. -created_at,name", null));

		// --- paths ---
		String path = "/" + schema + "/" + name;
		ObjectNode paths = root.putObject("paths");

		// GET
		ObjectNode get = op("List records",
				"Returns array of " + cap(schema, name) + "Record",
				"get");
		// add params
		addRefParam(get, "#/components/parameters/limit");
		addRefParam(get, "#/components/parameters/offset");
		addRefParam(get, "#/components/parameters/filter");
		addRefParam(get, "#/components/parameters/fields");
		addRefParam(get, "#/components/parameters/sort");
		// response
		respArray(get, 200, cap(schema, name) + "Record");

		// POST
		ObjectNode post = op("Create record", "Creates a new record", "post");
		reqBody(post, cap(schema, name) + "RecordInput", true);
		respOne(post, 201, cap(schema, name) + "Record");

		// PATCH (bulk update by filters)
		ObjectNode patch = op("Update records", "Updates records matching filters", "patch");
		addRefParam(patch, "#/components/parameters/filter");
		reqBody(patch, cap(schema, name) + "RecordInput", false);
		respCount(patch, 200);

		// DELETE (bulk delete by filters)
		ObjectNode del = op("Delete records", "Deletes records matching filters", "delete");
		addRefParam(del, "#/components/parameters/filter");
		respCount(del, 200);

		ObjectNode pathItem = paths.putObject(path);
		pathItem.set("get", get);
		pathItem.set("post", post);
		pathItem.set("patch", patch);
		pathItem.set("delete", del);

		return root;
	}

	private static String cap(String schema, String table) {
		return (schema + "_" + table).replaceAll("[^A-Za-z0-9_]", "_");
	}

	private ObjectNode param(String name, String in, String type, String desc, String defVal) {
		ObjectNode p = om.createObjectNode();
		p.put("name", name);
		p.put("in", in);
		p.put("required", false);
		ObjectNode schema = p.putObject("schema");
		schema.put("type", type);
		if (defVal != null) schema.put("default", defVal);
		if (desc != null) p.put("description", desc);
		return p;
	}

	private ObjectNode op(String summary, String description, String method) {
		ObjectNode n = om.createObjectNode();
		n.put("summary", summary);
		n.put("description", description);
		n.putObject("responses"); // filled later
		return n;
	}

	private void addRefParam(ObjectNode op, String ref) {
		ArrayNode arr = (ArrayNode) op.withArray("parameters");
		ObjectNode o = om.createObjectNode();
		o.putObject("$ref").put("$ref", ref); // small trick to keep $ref key
		// fix $ref nesting
		o.set("$ref", o.get("$ref").get("$ref"));
		arr.add(o);
	}

	private void reqBody(ObjectNode op, String schemaName, boolean required) {
		ObjectNode rb = op.putObject("requestBody");
		rb.put("required", required);
		ObjectNode content = rb.putObject("content");
		ObjectNode app = content.putObject("application/json");
		ObjectNode sch = app.putObject("schema");
		sch.putObject("$ref").put("$ref", "#/components/schemas/" + schemaName);
		sch.set("$ref", sch.get("$ref").get("$ref"));
	}

	private void respArray(ObjectNode op, int code, String itemSchema) {
		ObjectNode responses = (ObjectNode) op.get("responses");
		ObjectNode r = responses.putObject(String.valueOf(code));
		r.put("description", "OK");
		ObjectNode content = r.putObject("content").putObject("application/json");
		ObjectNode schema = content.putObject("schema");
		schema.put("type", "array");
		schema.putObject("items").putObject("$ref").put("$ref", "#/components/schemas/" + itemSchema);
		schema.with("items").set("$ref", schema.get("items").get("$ref").get("$ref"));
	}

	private void respOne(ObjectNode op, int code, String schemaName) {
		ObjectNode responses = (ObjectNode) op.get("responses");
		ObjectNode r = responses.putObject(String.valueOf(code));
		r.put("description", "Created");
		ObjectNode content = r.putObject("content").putObject("application/json");
		ObjectNode schema = content.putObject("schema");
		schema.putObject("$ref").put("$ref", "#/components/schemas/" + schemaName);
		schema.set("$ref", schema.get("$ref").get("$ref"));
	}

	private void respCount(ObjectNode op, int code) {
		ObjectNode responses = (ObjectNode) op.get("responses");
		ObjectNode r = responses.putObject(String.valueOf(code));
		r.put("description", "OK");
		ObjectNode content = r.putObject("content").putObject("application/json");
		ObjectNode schema = content.putObject("schema");
		schema.put("type", "object");
		schema.putObject("properties").putObject("affected").put("type", "integer");
	}

	private void mapType(DataType<?> dt, ObjectNode prop) {
		// дуже спрощене маплення — розшириш під свої типи
		String base = dt.getTypeName().toLowerCase();
		switch (base) {
			case "int2": case "int4": case "int8": case "serial": case "bigserial":
			case "integer": case "bigint": case "smallint":
				prop.put("type", "integer"); break;
			case "numeric": case "decimal": case "float4": case "float8": case "double":
				prop.put("type", "number"); break;
			case "bool": case "boolean":
				prop.put("type", "boolean"); break;
			case "timestamp": case "timestamptz": case "date":
				prop.put("type", "string"); prop.put("format", "date-time"); break;
			case "uuid":
				prop.put("type", "string"); prop.put("format", "uuid"); break;
			case "json": case "jsonb":
				prop.put("type", "object"); break;
			case "text": case "varchar": case "char": default:
				prop.put("type", "string");
		}
		if (!dt.nullable()) prop.put("nullable", false);
		else prop.put("nullable", true);
	}
}
