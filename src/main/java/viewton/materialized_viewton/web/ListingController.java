package viewton.materialized_viewton.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import viewton.materialized_viewton.service.ViewtonJooqRepository;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ListingController {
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
}
