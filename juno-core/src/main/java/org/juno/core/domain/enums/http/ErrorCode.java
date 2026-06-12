package org.juno.core.domain.enums.http;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Catalog of all known error conditions across the application, grouped by
 * the layer in which they originate (Application, Domain, Infrastructure).
 * <p>
 * Each constant pairs a stable, client-facing error identifier with the
 * {@link HttpStatus} that should be returned for it and a human-readable
 * default message. This allows {@code AppException} subclasses to carry
 * both error identity and HTTP response semantics without the domain
 * layer needing its own separate status-mapping mechanism.
 * <p>
 * Used by {@code GlobalExceptionHandler} to resolve the response status
 * and by {@code ApiError} to populate the {@code code} and {@code message}
 * fields of the error envelope.
 */
@Getter
public enum ErrorCode {

    /** Application */
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST,"Invalid request"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred"),

    /** Domain */
    WALLET_NOT_FOUND(HttpStatus.NOT_FOUND,"Wallet not found"),
    WALLET_ALREADY_EXISTS(HttpStatus.CONFLICT,"A wallet with this type and currency already exists for your account"),
    INSUFFICIENT_FUNDS(HttpStatus.UNPROCESSABLE_CONTENT, "Wallet balance is too low"),
    SAME_WALLET_TRANSFER(HttpStatus.BAD_REQUEST,"Source and destination wallets must be different"),
    CURRENCY_MISMATCH(HttpStatus.BAD_REQUEST, "Source and destination wallets must use the same currency"),
    WALLET_NOT_ACTIVE(HttpStatus.UNPROCESSABLE_CONTENT, "This wallet is not active and cannot process transactions"),
    DUPLICATE_REQUEST(HttpStatus.CONFLICT, "This request was already submitted with different details"),
    INVALID_AMOUNT(HttpStatus.UNPROCESSABLE_CONTENT, "Amount must be greater than zero."),

    /** Infrastructure */
    EMPTY_RESPONSE(HttpStatus.SERVICE_UNAVAILABLE, "Empty Response from Payment Gateway");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }
}