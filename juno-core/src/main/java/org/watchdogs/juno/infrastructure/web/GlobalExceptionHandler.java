package org.watchdogs.juno.infrastructure.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;
import org.watchdogs.juno.domain.exception.transaction.InsufficientFundsException;
import org.watchdogs.juno.domain.exception.wallet.*;
import org.watchdogs.juno.infrastructure.web.common.ApiResponse;
import org.watchdogs.juno.infrastructure.web.dto.transaction.TransactionResponseDTO;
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

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
		return ResponseEntity
			   .status(HttpStatus.METHOD_NOT_ALLOWED)
			   .body(ApiResponse.error(405, "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint"));
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
		return ResponseEntity
			   .status(HttpStatus.NOT_FOUND)
			   .body(ApiResponse.error(404, "Endpoint not found"));
	}

	@ExceptionHandler(WalletNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleWalletNotFound(WalletNotFoundException ex) {
		return ResponseEntity
			   .status(404)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}

	@ExceptionHandler(WalletNotActiveException.class)
	public ResponseEntity<ApiResponse<Void>> handleWalletNotActive(WalletNotActiveException ex) {
		return ResponseEntity
			   .status(400)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}

	@ExceptionHandler(InsufficientFundsException.class)
	public ResponseEntity<ApiResponse<Void>> handleInsufficientFunds(InsufficientFundsException ex) {
		return ResponseEntity
			   .status(422)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}

	@ExceptionHandler(SameWalletTransferException.class)
	public ResponseEntity<ApiResponse<Void>> handleSameWalletTransfer(SameWalletTransferException ex) {
		return ResponseEntity
			   .status(400)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}

	@ExceptionHandler(WalletCurrencyMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleWalletCurrentMismatch(WalletCurrencyMismatchException ex) {
		return ResponseEntity
			   .status(400)
			   .body(ApiResponse.error(404, ex.getMessage()));
	}

	@ExceptionHandler(DuplicateIdempotencyKeyException.class)
	public ResponseEntity<ApiResponse<TransactionResponseDTO>> handleDuplicateIdempotencyKey(DuplicateIdempotencyKeyException ex) {
		return ResponseEntity
			   .status(HttpStatus.CONFLICT)
			   .body(new ApiResponse<>(409, "Transaction with this idempotency key already exists", TransactionResponseDTO.from(ex.getOriginalTransaction()), null));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
		if (ex.getMessage().contains("uq_transactions_idempotency_key")) {
			return ResponseEntity
				   .status(HttpStatus.CONFLICT)
				   .body(ApiResponse.error(409, "Transaction with this idempotency key already exists"));
		}
		return ResponseEntity
			   .status(HttpStatus.CONFLICT)
			   .body(ApiResponse.error(409, "Data integrity violation"));
	}
}
