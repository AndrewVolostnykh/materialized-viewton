package viewton.materialized_viewton.web;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import viewton.materialized_viewton.service.OpenapiProvider;
import viewton.materialized_viewton.service.TableDSLResolver;

@RestController
@RequestMapping("/openapi")
@RequiredArgsConstructor
public class OpenApiController {

	private final TableDSLResolver tableDSLResolver;
	private final OpenapiProvider openapiProvider;

	@GetMapping("/{tableName}")
	public ResponseEntity<JsonNode> get(
			@PathVariable String tableName,
			HttpServletRequest request
	) {
		return ResponseEntity.ok(
				openapiProvider.buildOpenapi(tableName, baseUrl(request))
		);
	}

	private static String baseUrl(HttpServletRequest req) {
		String scheme = req.getHeader("X-Forwarded-Proto");
		if (scheme == null) {
			scheme = req.getScheme();
		}

		String host = req.getHeader("Host");
		if (host == null) {
			host = req.getServerName() + (
				req.getServerPort() != 80 && req.getServerPort() != 443
					? ":" + req.getServerPort()
					: ""
			);
		}

		return scheme + "://" + host + "/api";
	}
}
