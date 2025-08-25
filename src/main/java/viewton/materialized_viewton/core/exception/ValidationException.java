package viewton.materialized_viewton.core.exception;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ValidationException extends RuntimeException {
	private final String code;
	private final String message;

	public ValidationException(
			final String code,
			final String message,
			Object... args
	) {
		this.code = code;
		this.message = String.format(message, args);
	}

	@Override
	public String getMessage() {
		return message;
	}
}
