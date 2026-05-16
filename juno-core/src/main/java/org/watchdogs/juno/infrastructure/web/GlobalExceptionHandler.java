package org.watchdogs.juno.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.watchdogs.juno.domain.exception.wallet.DuplicateWalletException;
import org.watchdogs.juno.domain.exception.wallet.WalletNotFoundException;
import org.watchdogs.juno.infrastructure.web.common.ApiResponse;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors()
			   .forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		return ResponseEntity
			   .badRequest()
			   .body(new ApiResponse<>(400, "Validation failed", errors, null));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleInvalidEnum(HttpMessageNotReadableException ex) {
		String message = "Invalid request body";

		if (ex.getCause() instanceof InvalidFormatException ife && ife.getTargetType().isEnum()) {
			String allowed = Arrays.stream(ife.getTargetType().getEnumConstants())
				   .map(Object::toString)
				   .collect(Collectors.joining(", "));
			message = String.format("Invalid value '%s'. Allowed values: %s", ife.getValue(), allowed);
		}

		return ResponseEntity
			   .badRequest()
			   .body(ApiResponse.error(400, message));
	}

	@ExceptionHandler(DuplicateWalletException.class)
	public ResponseEntity<ApiResponse<Void>> handleDuplicateWallet(DuplicateWalletException ex) {
		return ResponseEntity
			   .badRequest()
			   .body(ApiResponse.error(400, ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
		return ResponseEntity
			   .internalServerError()
			   .body(ApiResponse.error(500, "An unexpected error occurred"));
	}

	@ExceptionHandler(WalletNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleWalletNotFound(WalletNotFoundException ex) {
		return ResponseEntity
			   .status(404)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}
}
