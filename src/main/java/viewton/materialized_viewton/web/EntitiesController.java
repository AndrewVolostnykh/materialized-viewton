package viewton.materialized_viewton.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import viewton.materialized_viewton.service.ViewtonJooqRepository;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class EntitiesController {
	/// schema + table method?

	private final ViewtonJooqRepository repository;

	@GetMapping("/{tableName}")
	public ResponseEntity<?> getTable(
			@PathVariable String tableName,
			@RequestParam Map<String, String> params) {

		return ResponseEntity.ok(
				repository.list("public", tableName, params)
		);
	}

	/// params in the future: on conflict or something like that
	@PostMapping("/{tableName}")
	public ResponseEntity<?> saveEntity(
			@PathVariable String tableName,
			@RequestBody Map<String, Object> payload
	) {
		return ResponseEntity.ok(
				repository.saveEntity(
						"public",
						tableName,
						payload
				)
		);
	}

	@PutMapping("/{tableName}")
	public ResponseEntity<?> saveEntity(
			@PathVariable String tableName,
			@RequestParam Map<String, String> params,
			@RequestBody Map<String, Object> payload
	) {
		return ResponseEntity.ok(
				repository.updateEntity(
						"public",
						tableName,
						params,
						payload
				)
		);
	}
}
