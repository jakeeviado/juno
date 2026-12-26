/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
  private final MockHttpServletRequest request =
      new MockHttpServletRequest("POST", "/api/v1/transaction/transfer");

  @Test
  void idempotencyKeyRaceReturns409SoTheClientCanRetry() {
    var postgres =
        new RuntimeException(
            "ERROR: duplicate key value violates unique constraint \"uq_idempotency_key\"\n"
                + "  Detail: Key (idempotency_key)=(abc) already exists.");

    ResponseEntity<ApiResponse<?>> response =
        handler.handleDataIntegrity(
            new DataIntegrityViolationException("could not execute statement", postgres), request);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().error().code()).isEqualTo(ErrorCode.REQUEST_IN_PROGRESS);
    assertThat(response.getBody().path()).isEqualTo("/api/v1/transaction/transfer");
  }

  @Test
  void otherIntegrityViolationsRemainServerErrors() {
    var postgres =
        new RuntimeException(
            "ERROR: insert or update on table \"ledger_entries\" violates foreign key constraint");

    ResponseEntity<ApiResponse<?>> response =
        handler.handleDataIntegrity(
            new DataIntegrityViolationException("could not execute statement", postgres), request);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().error().code()).isEqualTo(ErrorCode.INTERNAL_ERROR);
  }
}
