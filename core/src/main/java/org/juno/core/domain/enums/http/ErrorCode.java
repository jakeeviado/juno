/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.domain.enums.http;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Catalog of all known error conditions across the application, grouped by the layer in which they
 * originate (Application, Domain, Infrastructure).
 *
 * <p>Each constant pairs a stable, client-facing error identifier with the {@link HttpStatus} that
 * should be returned for it and a human-readable default message. This allows {@code AppException}
 * subclasses to carry both error identity and HTTP response semantics without the domain layer
 * needing its own separate status-mapping mechanism.
 *
 * <p>Used by {@code GlobalExceptionHandler} to resolve the response status and by {@code ApiError}
 * to populate the {@code code} and {@code message} fields of the error envelope.
 */
@Getter
public enum ErrorCode {

  /** Application */
  VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Invalid request"),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"),

  /** Domain */
  WALLET_NOT_FOUND(HttpStatus.NOT_FOUND, "Wallet not found"),
  TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Transaction not found"),
  WALLET_ALREADY_EXISTS(
      HttpStatus.CONFLICT, "A wallet with this type and currency already exists for your account"),
  INSUFFICIENT_FUNDS(HttpStatus.UNPROCESSABLE_CONTENT, "Wallet balance is too low"),
  DEPOSIT_AMOUNT_INSUFFICIENT(
      HttpStatus.UNPROCESSABLE_CONTENT,
      "Deposit amount must be greater than the calculated transaction fee"),
  SAME_WALLET_TRANSFER(HttpStatus.BAD_REQUEST, "Source and destination wallets must be different"),
  CURRENCY_MISMATCH(
      HttpStatus.BAD_REQUEST, "Source and destination wallets must use the same currency"),
  WALLET_NOT_ACTIVE(
      HttpStatus.UNPROCESSABLE_CONTENT,
      "This wallet is not active and cannot process transactions"),
  DUPLICATE_REQUEST(
      HttpStatus.CONFLICT, "This request was already submitted with different details"),
  INVALID_AMOUNT(HttpStatus.UNPROCESSABLE_CONTENT, "Amount must be greater than zero."),
  ENTITY_NOT_FOUND(HttpStatus.NOT_FOUND, "Entity not found"),
  TRANSACTION_ALREADY_REVERSED(HttpStatus.CONFLICT, "Transaction is already reversed!"),
  TRANSACTION_NOT_COMPLETED(
      HttpStatus.UNPROCESSABLE_CONTENT, "Transaction reversal is not completed"),

  /** Infrastructure */
  EMPTY_RESPONSE(HttpStatus.SERVICE_UNAVAILABLE, "Empty Response from Payment Gateway"),
  UNSUPPORTED_PAYMENT_SOURCE(
      HttpStatus.BAD_REQUEST, "No payment gateway configured for this payment source"),
  INVALID_GATEWAY_SIGNATURE(HttpStatus.BAD_REQUEST, "Invalid Gateway Signature"),
  INVALID_WEBHOOK_SIGNATURE(HttpStatus.BAD_REQUEST, "Invalid Webhook Signature");

  private final HttpStatus status;
  private final String defaultMessage;

  ErrorCode(HttpStatus status, String defaultMessage) {
    this.status = status;
    this.defaultMessage = defaultMessage;
  }
}
